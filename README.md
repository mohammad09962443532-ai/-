# بسته انتشار APK اصلی XStudio

این بسته، خود فایل APK ارسالی را بدون تغییر نگه می‌دارد.

## نکته مهم
- این بسته سورس کد Android Studio نیست.
- GitHub Actions این APK را کامپایل نمی‌کند؛ چون APK از قبل کامپایل شده است.
- گردش‌کار GitHub فقط فایل اصلی را به‌عنوان Artifact منتشر می‌کند.
- امضا، فعال‌سازی، اشتراک و محدودیت‌های داخل APK تغییر نمی‌کنند.
- برای ساخت نسخه قابل‌ویرایش یا تغییر قانونی منطق برنامه، سورس اصلی یا اجازه و مواد توسعه لازم است.

## انتشار با Termux

1. این پوشه را از ZIP بیرون بیاور.
2. در Termux وارد همین پوشه شو.
3. دستورهای زیر را اجرا کن و آدرس مخزن خودت را جایگزین کن:

```bash
pkg update -y
pkg install git -y
git init
git branch -M main
git add .
git commit -m "Add original XStudio APK and release workflow"
git remote add origin https://github.com/mohammad09962443532-ai/-.git
git push -u origin main
```

اگر مخزن از قبل فایل یا تاریخچه دارد، قبل از push وضعیت آن را بررسی کن تا تغییرات قبلی بازنویسی نشود.

## دریافت فایل از GitHub
پس از اجرای workflow، وارد مخزن GitHub شو:
Actions → آخرین اجرای موفق → Artifacts
و فایل XStudio-original-apk را دریافت کن.

## بررسی یکپارچگی فایل
SHA-256 فایل اصلی:

`2d6cad9191ee8a8ac6704b0a5485050959675f6c1e47483701719adc6b6f4db8`
