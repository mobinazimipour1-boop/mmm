package com.mobin.jarvismobile

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONObject
import org.json.JSONArray
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.OutputStream
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketTimeoutException
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.util.Collections
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : Activity() {
    companion object {
        private const val PORT = 8765
        private const val MAX_BODY_BYTES = 16 * 1024
        private const val PAIR_WINDOW_MS = 5 * 60 * 1000L
        private const val MAX_PAIR_ATTEMPTS = 5
    }

    @Volatile private var serverRunning = false
    @Volatile private var serverSocket: ServerSocket? = null
    @Volatile private var accessToken: String? = null
    @Volatile private var pairingCode: String = newPairingCode()
    @Volatile private var pairCreatedAt: Long = System.currentTimeMillis()
    @Volatile private var pairAttempts = 0
    private val closing = AtomicBoolean(false)

    private lateinit var stateText: TextView
    private lateinit var addressText: TextView
    private lateinit var codeText: TextView
    private lateinit var serverButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        refreshConnectionDetails()
        startServer()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(24))
            setBackgroundColor(0xFF071321.toInt())
        }
        scroll.addView(layout)

        fun addText(text: String, size: Float, color: Int, bold: Boolean = false): TextView {
            val view = TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
                setPadding(0, dp(8), 0, dp(8))
            }
            layout.addView(view)
            return view
        }

        addText("J.A.R.V.I.S  MOBILE", 24f, 0xFF65E8FF.toInt(), true)
        addText("اتصال محلی گوشی به JARVIS کامپیوتر", 16f, 0xFFEAF8FF.toInt(), true)
        addText(
            "گوشی و کامپیوتر باید به یک شبکهٔ Wi-Fi وصل باشند. این برنامه به ADB یا Wireless Debugging نیاز ندارد.",
            14f, 0xFFB5C9D8.toInt()
        )
        stateText = addText("وضعیت: در حال آماده‌سازی...", 14f, 0xFF4BE3A2.toInt(), true)
        addressText = addText("نشانی شبکه: در حال بررسی...", 15f, 0xFFEAF8FF.toInt(), true)
        codeText = addText("کد جفت‌سازی: ------", 24f, 0xFFFFD166.toInt(), true)
        serverButton = Button(this).apply {
            text = "توقف سرور"
            setOnClickListener {
                if (serverRunning) {
                    stopServer()
                    text = "شروع سرور"
                } else {
                    rotatePairingCode()
                    startServer()
                    text = "توقف سرور"
                }
            }
        }
        layout.addView(serverButton)

        addText("قابلیت‌های مجاز", 17f, 0xFF65E8FF.toInt(), true)
        addText(
            "• گزارش مقدار حافظهٔ آزاد، بدون خواندن یا فهرست‌کردن فایل‌ها\n" +
            "• نمایش مدل، نسخهٔ Android و درصد باتری\n" +
            "• کم‌وزیادکردن صدای رسانه\n" +
            "• ارسال فهرست نام برنامه‌های دارای آیکون اجرا به JARVIS کامپیوتر؛ بدون ورود دستی Package Name",
            14f, 0xFFEAF8FF.toInt()
        )
        addText("محدودیت‌های امنیتی", 17f, 0xFFFFD166.toInt(), true)
        addText(
            "این برنامه به عکس‌ها، پیام‌ها، مخاطبان، اسناد یا فایل‌های شخصی دسترسی ندارد. " +
            "هیچ فرمانی برای به‌روزرسانی، پاک‌کردن اطلاعات، بازنشانی کارخانه، قالب‌بندی، " +
            "نصب/حذف برنامه یا تغییر تنظیمات امنیتی در سرور آن تعریف نشده است.",
            14f, 0xFFB5C9D8.toInt()
        )
        addText(
            "برای آزمایش اولیه، برنامه را باز نگه دار. کد جفت‌سازی موقت است و پس از ۵ دقیقه منقضی می‌شود. " +
            "فقط به کامپیوتری که به آن اعتماد داری وصل شو.",
            12f, 0xFF819CB2.toInt()
        )
        setContentView(scroll)
        window.decorView.keepScreenOn = true
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun refreshConnectionDetails() {
        val ip = findWifiIpv4()
        addressText.text = if (ip == null) {
            "نشانی شبکه پیدا نشد؛ Wi-Fi را بررسی کن. پورت: $PORT"
        } else {
            "نشانی اتصال: $ip:$PORT"
        }
        codeText.text = "کد جفت‌سازی: $pairingCode"
    }

    private fun findWifiIpv4(): String? {
        return try {
            val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
            val addresses = interfaces
                .filter { it.isUp && !it.isLoopback }
                .flatMap { Collections.list(it.inetAddresses) }
                .filterIsInstance<Inet4Address>()
                .filter { !it.isLoopbackAddress && it.isSiteLocalAddress }
            addresses.firstOrNull { it.hostAddress.startsWith("192.168.") }?.hostAddress
                ?: addresses.firstOrNull()?.hostAddress
        } catch (_: Exception) {
            null
        }
    }

    @Synchronized
    private fun rotatePairingCode() {
        pairingCode = newPairingCode()
        pairCreatedAt = System.currentTimeMillis()
        pairAttempts = 0
        accessToken = null
        refreshConnectionDetails()
    }

    private fun startServer() {
        if (serverRunning) return
        closing.set(false)
        serverRunning = true
        stateText.text = "وضعیت: سرور محلی روشن است؛ منتظر اتصال JARVIS کامپیوتر..."
        val thread = Thread({
            try {
                val socketServer = ServerSocket()
                socketServer.reuseAddress = true
                socketServer.bind(InetSocketAddress("0.0.0.0", PORT), 8)
                socketServer.soTimeout = 1000
                serverSocket = socketServer
                runOnUiThread { stateText.text = "وضعیت: آمادهٔ جفت‌سازی روی Wi-Fi" }
                while (serverRunning && !closing.get()) {
                    try {
                        val client = socketServer.accept()
                        Thread({ handleClient(client) }, "JARVIS-Mobile-client").start()
                    } catch (_: SocketTimeoutException) {
                        // Periodically re-check the stop flag.
                    }
                }
                socketServer.close()
            } catch (e: Exception) {
                if (serverRunning) {
                    runOnUiThread { stateText.text = "خطای سرور: ${e.message}" }
                }
            } finally {
                serverRunning = false
                serverSocket = null
                runOnUiThread {
                    if (!isFinishing) stateText.text = "وضعیت: سرور متوقف است"
                }
            }
        }, "JARVIS-Mobile-server")
        thread.isDaemon = true
        thread.start()
    }

    private fun stopServer() {
        serverRunning = false
        closing.set(true)
        try { serverSocket?.close() } catch (_: Exception) {}
        accessToken = null
        runOnUiThread { stateText.text = "وضعیت: سرور متوقف است" }
    }

    private data class HttpRequest(
        val method: String,
        val path: String,
        val headers: Map<String, String>,
        val body: String
    )

    private fun handleClient(socket: Socket) {
        socket.use { client ->
            client.soTimeout = 5000
            try {
                val request = readHttpRequest(client.getInputStream())
                if (request == null) {
                    writeJson(client.getOutputStream(), 400, errorJson("درخواست ناقص است."))
                    return
                }
                val response = routeRequest(request)
                val status = response.optInt("_http", 200)
                response.remove("_http")
                writeJson(client.getOutputStream(), status, response)
            } catch (e: Exception) {
                try { writeJson(client.getOutputStream(), 400, errorJson("درخواست قابل پردازش نیست.")) }
                catch (_: Exception) {}
            }
        }
    }

    private fun readHttpRequest(inputStream: java.io.InputStream): HttpRequest? {
        val input = BufferedInputStream(inputStream)
        val headerBuffer = ByteArrayOutputStream()
        val marker = byteArrayOf(13, 10, 13, 10)
        var matched = 0
        while (headerBuffer.size() < 16 * 1024) {
            val next = input.read()
            if (next < 0) return null
            headerBuffer.write(next)
            if (next.toByte() == marker[matched]) {
                matched++
                if (matched == marker.size) break
            } else {
                matched = if (next == 13) 1 else 0
            }
        }
        if (matched != marker.size) return null
        val headerText = headerBuffer.toString("UTF-8")
        val lines = headerText.split("\r\n")
        val first = lines.firstOrNull()?.split(" ") ?: return null
        if (first.size < 2) return null
        val headers = mutableMapOf<String, String>()
        for (line in lines.drop(1)) {
            val separator = line.indexOf(':')
            if (separator > 0) {
                headers[line.substring(0, separator).trim().lowercase(Locale.US)] =
                    line.substring(separator + 1).trim()
            }
        }
        val length = headers["content-length"]?.toIntOrNull() ?: 0
        if (length < 0 || length > MAX_BODY_BYTES) return null
        val bytes = ByteArray(length)
        if (length > 0) DataInputStream(input).readFully(bytes)
        val body = String(bytes, StandardCharsets.UTF_8)
        return HttpRequest(first[0], first[1].substringBefore('?'), headers, body)
    }

    private fun writeJson(output: OutputStream, status: Int, json: JSONObject) {
        val bytes = json.toString().toByteArray(StandardCharsets.UTF_8)
        val reason = when (status) {
            200 -> "OK"
            400 -> "Bad Request"
            401 -> "Unauthorized"
            404 -> "Not Found"
            429 -> "Too Many Requests"
            else -> "Error"
        }
        val head = "HTTP/1.1 $status $reason\r\n" +
            "Content-Type: application/json; charset=utf-8\r\n" +
            "Content-Length: ${bytes.size}\r\n" +
            "Connection: close\r\n" +
            "Cache-Control: no-store\r\n\r\n"
        output.write(head.toByteArray(StandardCharsets.US_ASCII))
        output.write(bytes)
        output.flush()
    }

    private fun routeRequest(request: HttpRequest): JSONObject {
        if (request.method != "POST") return errorJson("فقط درخواست POST پذیرفته می‌شود.").put("_http", 400)
        val body = try { JSONObject(request.body) } catch (_: Exception) { JSONObject() }
        if (request.path == "/pair") {
            if (System.currentTimeMillis() - pairCreatedAt > PAIR_WINDOW_MS) {
                return errorJson("کد جفت‌سازی منقضی شده؛ سرور را دوباره راه‌اندازی کن.").put("_http", 401)
            }
            if (pairAttempts >= MAX_PAIR_ATTEMPTS) {
                return errorJson("تعداد تلاش‌های جفت‌سازی بیش از حد مجاز است.").put("_http", 429)
            }
            pairAttempts++
            if (body.optString("code") != pairingCode) {
                return errorJson("کد جفت‌سازی اشتباه است.").put("_http", 401)
            }
            val currentToken = accessToken ?: secureToken().also { accessToken = it }
            runOnUiThread { stateText.text = "وضعیت: JARVIS کامپیوتر جفت شد." }
            return JSONObject().put("ok", true).put("token", currentToken)
        }
        if (request.path != "/command") return errorJson("مسیر درخواست شناخته نشد.").put("_http", 404)
        val expected = accessToken
        val supplied = request.headers["authorization"] ?: ""
        if (expected.isNullOrEmpty() || supplied != "Bearer $expected") {
            return errorJson("مجوز اتصال معتبر نیست.").put("_http", 401)
        }
        return executeSafeCommand(body)
    }

    private fun executeSafeCommand(body: JSONObject): JSONObject {
        return try {
            when (body.optString("command")) {
                "get_status" -> statusJson()
                "get_storage" -> storageJson()
                "list_apps" -> listAppsJson()
                "volume_up" -> changeMediaVolume(+1)
                "volume_down" -> changeMediaVolume(-1)
                "set_media_volume" -> setMediaVolume(body.optInt("level", -1))
                "open_app" -> openApp(body.optString("package"))
                else -> errorJson("این فرمان در فهرست مجاز JARVIS Mobile وجود ندارد.")
            }
        } catch (e: SecurityException) {
            errorJson("Android اجازهٔ اجرای این فرمان را نداد.")
        } catch (e: Exception) {
            errorJson("اجرای فرمان ناموفق بود: ${e.message}")
        }
    }

    private fun storageBytesAvailable(): Long {
        val stats = StatFs(Environment.getDataDirectory().absolutePath)
        return stats.availableBytes
    }

    private fun storageJson(): JSONObject {
        val free = storageBytesAvailable()
        return JSONObject()
            .put("ok", true)
            .put("free_storage_bytes", free)
            .put("free_storage_gb", String.format(Locale.US, "%.2f", free / (1024.0 * 1024.0 * 1024.0)))
            .put("storage_scope", "available system storage only; no file listing")
    }

    private fun statusJson(): JSONObject {
        val batteryIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra("level", -1) ?: -1
        val scale = batteryIntent?.getIntExtra("scale", -1) ?: -1
        val batteryPercent = if (level >= 0 && scale > 0) (level * 100 / scale) else -1
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val free = storageBytesAvailable()
        return JSONObject()
            .put("ok", true)
            .put("model", "${Build.MANUFACTURER} ${Build.MODEL}".trim())
            .put("android", Build.VERSION.RELEASE)
            .put("battery_percent", batteryPercent)
            .put("free_storage_bytes", free)
            .put("free_storage_gb", String.format(Locale.US, "%.2f", free / (1024.0 * 1024.0 * 1024.0)))
            .put("music_volume", audio.getStreamVolume(AudioManager.STREAM_MUSIC))
            .put("music_volume_max", audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC))
    }

    private fun changeMediaVolume(delta: Int): JSONObject {
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val current = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val next = (current + delta).coerceIn(0, max)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, next, AudioManager.FLAG_SHOW_UI)
        return JSONObject().put("ok", true).put("music_volume", next).put("music_volume_max", max)
    }

    private fun setMediaVolume(level: Int): JSONObject {
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (level !in 0..max) return errorJson("سطح صدا باید بین ۰ و $max باشد.")
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, level, AudioManager.FLAG_SHOW_UI)
        return JSONObject().put("ok", true)
            .put("music_volume", audio.getStreamVolume(AudioManager.STREAM_MUSIC))
            .put("music_volume_max", max)
    }

    private data class LauncherApp(val label: String, val packageName: String)

    /**
     * Returns only apps that expose a normal launcher icon (MAIN + LAUNCHER).
     * This does not read files, messages, contacts, or private app data.
     */
    private fun getLaunchableApps(): List<LauncherApp> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        return packageManager.queryIntentActivities(launcherIntent, 0)
            .mapNotNull { resolved ->
                val activityInfo = resolved.activityInfo ?: return@mapNotNull null
                val pkg = activityInfo.packageName ?: return@mapNotNull null
                val label = resolved.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                if (pkg == packageName || pkg.isBlank()) return@mapNotNull null
                LauncherApp(
                    label = if (label.isBlank()) pkg else label,
                    packageName = pkg
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase(Locale.ROOT) }
    }

    private fun listAppsJson(): JSONObject {
        val appsArray = JSONArray()
        val apps = getLaunchableApps()
        for (app in apps) {
            appsArray.put(
                JSONObject()
                    .put("name", app.label)
                    .put("package", app.packageName)
            )
        }
        return JSONObject()
            .put("ok", true)
            .put("count", apps.size)
            .put("apps", appsArray)
            .put("scope", "launcher-visible apps only")
    }

    private fun openApp(packageName: String): JSONObject {
        if (!packageName.matches(Regex("[A-Za-z0-9_]+(\\.[A-Za-z0-9_]+)+"))) {
            return errorJson("نام بستهٔ برنامه معتبر نیست.")
        }
        val isVisibleLauncherApp = getLaunchableApps().any { it.packageName == packageName }
        if (!isVisibleLauncherApp) {
            return errorJson("این برنامه در فهرست برنامه‌های قابل اجرا نیست.")
        }
        val intent: Intent = packageManager.getLaunchIntentForPackage(packageName)
            ?: return errorJson("برنامه پیدا نشد یا قابل اجرا نیست.")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
        return JSONObject().put("ok", true).put("message", "درخواست بازکردن برنامه ارسال شد.")
    }

    private fun errorJson(message: String): JSONObject = JSONObject().put("ok", false).put("error", message)

    private fun newPairingCode(): String = (100000 + SecureRandom().nextInt(900000)).toString()

    private fun secureToken(): String {
        val bytes = ByteArray(32)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    override fun onDestroy() {
        stopServer()
        super.onDestroy()
    }
}
