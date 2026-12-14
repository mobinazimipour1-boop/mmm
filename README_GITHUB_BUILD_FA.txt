ساخت APK جارویس با GitHub Actions (بدون نصب Android Studio روی ویندوز)

این بسته، سورس برنامه و یک Workflow آماده دارد که APK را روی سرور ساخت GitHub می‌سازد.
این روش هنوز نیازمند دسترسی به GitHub است و APK تا زمان اجرای موفق Workflow ساخته نشده است.

مهم: هنگام ساخت مخزن GitHub، گزینه Private را انتخاب کن. پروژه را Public نکن.

مراحل:
1) وارد حساب GitHub شو و یک مخزن جدید بساز؛ نام پیشنهادی: jarvis-mobile-build
2) حتماً مخزن را Private انتخاب کن.
3) فایل‌های این بسته را Extract کن.
4) محتویات پوشه را در مخزن قرار بده، طوری که در ریشهٔ مخزن این دو مورد دیده شوند:
   - پوشه JARVIS_Mobile_Android
   - پوشه .github
   همچنین فایل JARVIS_v12_0.py و فایل‌های README هم در ریشه هستند.
5) مطمئن شو مسیر زیر در مخزن وجود دارد:
   .github/workflows/build-apk.yml
6) تغییرات را Commit کن.
7) به تب Actions برو و Workflow با نام Build JARVIS Mobile APK را باز کن.
8) اگر خودکار اجرا نشد، Run workflow را بزن.
9) پس از پایان موفق، داخل همان اجرای Workflow بخش Artifacts را پیدا کن.
10) فایل JARVIS-Mobile-APK را دانلود و Extract کن؛ فایل داخل آن app-debug.apk است.

نکات:
- اگر Workflow قرمز/ناموفق شد، روی همان اجرا کلیک کن و متن اولین خطای قرمز را ارسال کن.
- هرگز رمز حساب، کد ورود، یا کلید خصوصی را ارسال نکن.
- این APK نسخهٔ Debug آزمایشی است، نه نسخهٔ انتشار امضاشده.
- در این پروژه برای خواندن محتویات فایل‌های شخصی یا پاک‌کردن/بازنشانی گوشی قابلیتی در نظر گرفته نشده است.


اعتبار پروژه:
Publisher: Mobin Azimi Pour
Creators: Mobin Azimi Pour & ChatGPT
