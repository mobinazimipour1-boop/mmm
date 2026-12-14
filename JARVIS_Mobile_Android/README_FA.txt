JARVIS Mobile — نسخهٔ آزمایشی برای Android 15

ساخت APK در ویندوز با Android Studio
1) Android Studio را از وب‌سایت رسمی Android Developers نصب کن.
2) فایل ZIP پروژه را Extract کن.
3) در Android Studio از File > Open پوشهٔ JARVIS_Mobile_Android را انتخاب کن.
4) منتظر بمان Gradle Sync تمام شود. اگر برای نصب Android SDK Platform 35 یا Gradle اجازه خواست، نصب را تأیید کن.
5) از منوی Build > Build Bundle(s) / APK(s) > Build APK(s) را انتخاب کن.
6) پس از پیام BUILD SUCCESSFUL، روی Locate کلیک کن. مسیر معمول APK:
   app\build\outputs\apk\debug\app-debug.apk

کاربرد
- اتصال JARVIS ویندوز به گوشی از طریق Wi-Fi محلی
- بدون ADB و بدون Wireless Debugging
- خواندن فقط مقدار فضای آزاد حافظه؛ بدون فهرست‌کردن یا خواندن فایل‌ها
- نمایش مدل، نسخهٔ اندروید و درصد باتری
- کم‌وزیادکردن صدای رسانه
- بازکردن برنامه با نام بسته (package name)

محدودیت‌های امنیتی
- هیچ API برای خواندن عکس‌ها، اسناد، پیام‌ها، مخاطبان یا فایل‌های شخصی وجود ندارد.
- هیچ فرمانی برای Factory Reset، پاک‌کردن داده، Format، به‌روزرسانی، نصب/حذف برنامه یا تغییر تنظیمات امنیتی وجود ندارد.
- برنامه مجوز حافظهٔ گسترده، مخاطبان، پیامک، میکروفون، دوربین یا Accessibility درخواست نمی‌کند.
- جفت‌سازی با کد شش‌رقمی موقت و توکن تصادفی انجام می‌شود. توکن فقط در حافظهٔ همان نشست نگهداری می‌شود.

اتصال
1) گوشی و کامپیوتر را به یک Wi-Fi خصوصی و مورداعتماد وصل کن.
2) JARVIS Mobile را باز و سرور محلی را روشن نگه دار.
3) IP:PORT و کد شش‌رقمی روی صفحهٔ گوشی نمایش داده می‌شود.
4) در JARVIS ویندوز روی WI-FI PHONE بزن، سپس IP:PORT و کد را وارد کن.
5) از PHONE CONTROLS برای دیدن فضای آزاد و کنترل صدای رسانه/بازکردن برنامه استفاده کن.

نکات
- برای نسخهٔ آزمایشی، برنامه باید روی گوشی باز بماند.
- این نمونه در شبکهٔ محلی از HTTP استفاده می‌کند؛ فقط روی Wi-Fi خصوصی و مورداعتماد استفاده شود، نه شبکهٔ عمومی.
- اگر گوشی و کامپیوتر روی شبکهٔ Guest یا شبکه‌ای با Client/AP Isolation باشند، همدیگر را نمی‌بینند.
- مقدار حافظه فقط آمار کلی فضای قابل‌استفاده است؛ هیچ نام یا محتوای فایلی خوانده نمی‌شود.


اعتبار سازندگان / Credits
Publisher: Mobin Azimi Pour
Creators: Mobin Azimi Pour & ChatGPT
AI assistance: ChatGPT (OpenAI). This is an independent project and is not an official OpenAI product.
