# Contributing to Carbon

[فارسی پایین همین صفحه است.](#مشارکت-در-کربن)

Every kind of help counts, and most of it needs no code. Thank you for taking the time to improve Carbon.

## Start here

| I want to… | Where to start |
|---|---|
| Ask a question, propose a feature or share connection results | [Discussions](https://github.com/sinamp00/Carbon/discussions) |
| Report a reproducible problem | [Bug report](https://github.com/sinamp00/Carbon/issues/new/choose) |
| Report a security vulnerability | [Private vulnerability report](https://github.com/sinamp00/Carbon/security/advisories/new) ([policy](SECURITY.md)) |
| Fix a translation, documentation or code | Follow the steps below and submit a focused pull request |

Search existing issues and discussions first. If you have the same problem, add useful new details to the existing report instead of opening a duplicate.

## Without code

- **Test a connection.** Report Carbon and Android versions, operator and network type (4G, 5G, Wi-Fi), built-in connection option or protocol tested, approximate time to connect, and whether reconnecting or switching networks works. Failed tests help too. Only share details you feel comfortable making public.
- **Report a bug** in [Issues](https://github.com/sinamp00/Carbon/issues/new/choose). Include steps to reproduce, what you expected, what happened, and whether it happens every time. The app log under Settings can help. Inspect and redact credentials, subscription URLs, IP addresses, private server information and identifying details. Do not share full exports, keys or tokens.
- **Fix a translation.** The texts are in `shared/src/commonMain/composeResources/values*/strings.xml`: English, Persian, Spanish, Russian and Chinese. Preserve placeholder types and indices, and keep the original string IDs. Check that the translated text fits on screen. Website translations are separate in [docs](docs); store listings live in [fastlane](fastlane).
- **Improve a guide.** If the setup or update instructions were confusing, propose clearer wording or a small documentation pull request. No Android build is needed for a documentation-only change.

## With code

1. For anything larger than a small fix, open an issue or a discussion first, so that nobody works for nothing.
2. Fork, and make a branch from `main`.
3. For an Android developer build, use JDK 21 (the Gradle daemon and release workflow use it), JDK 17 for the Java/Kotlin compilation toolchains, Android SDK Platform 37, and Bash with curl and unzip (Linux/macOS or WSL with the SDK installed). From the repository root:

   ```sh
   ./tools/get-cores.sh android     # the ready-made native engines
   ./gradlew :app:assembleDebug
   ```
   Debug APKs are in `app/build/outputs/apk/debug/`. The debug application ID ends in `.debug`, so it can be installed alongside official Carbon under normal Android installation rules. Use the APK matching your device architecture. Never request the official signing key or upload your debug build as an official release.

   The engine versions are pinned in [tools/cores.txt](tools/cores.txt). If a pinned asset or checksum cannot be downloaded or verified, report the exact engine name, version and error. Do not bypass checksum verification, swap in an unreviewed binary or claim a clean build succeeded without evidence.

4. For changes to the release verifier, you can run lightweight tests without Android SDK, native engines or Gradle:

   ```sh
   PYTHONPATH=tools python3 -m unittest discover -s tools/tests -p test_verify_release.py -v
   ```

   For app changes, add or update targeted tests when possible and try the relevant behavior on a compatible device. Include the results and any limitations in your pull request. The repository currently cancels workflow runs triggered by fork pull requests; a missing CI run is not evidence that tests passed.
5. Submit a focused pull request against main. Use the pull-request template, link any related issue, explain the change and its testing, and include sanitized before/after screenshots for visible changes. Keep unrelated refactors outside the PR.

### Where things are

| Folder | What is in it |
|---|---|
| `app` | the Android app: the VPN service, the engines' controllers, Mozilla, sharing |
| `carbon-engine` | starts the native engines and builds their configurations |
| `shared` | screens, settings and server formats, shared with the desktop app |
| `desktop` | the desktop app |
| `docs` | Project website, user guides and assets |
| `fastlane` | Store metadata and screenshots |
| `tools` | scripts, and the list of engine builds in `cores.txt` |

### What is not accepted

- Ads, trackers, hidden data collection or unexpected transmission of personal data
- Closed-source code, or engine binaries without a source
- Keys, tokens or other people's private servers or subscription links
- Unverified claims about filtering, performance, privacy or security

## License

Carbon is [AGPL-3.0](LICENSE), and what you contribute is under the same license. Security problems go through [SECURITY.md](SECURITY.md), not a public issue.

---

<div dir="rtl">

# مشارکت در کربن

هر کمکی ارزش دارد و بیشترش برنامه‌نویسی نمی‌خواهد. ممنون که برای بهتر شدن کربن وقت می‌گذارید.

- سؤال، پیشنهاد یا نتیجهٔ آزمایش اتصال: [گفتگوها](https://github.com/sinamp00/Carbon/discussions)
- گزارش مشکلی که می‌توان دوباره ایجاد کرد: [گزارش باگ](https://github.com/sinamp00/Carbon/issues/new/choose)
- گزارش آسیب‌پذیری امنیتی: [گزارش خصوصی امنیتی](https://github.com/sinamp00/Carbon/security/advisories/new) طبق [سیاست امنیتی](SECURITY.md)

ابتدا مشکلات و گفتگوهای قبلی را جست‌وجو کنید. اگر همین مشکل قبلاً گزارش شده، اطلاعات تازه را به همان گزارش اضافه کنید.

## بدون کدنویسی

- **اتصال را آزمایش کنید.** نسخهٔ کربن و اندروید، نام اپراتور، نوع شبکه (۴G، ۵G یا وای‌فای)، روش اتصال، زمان تقریبی اتصال و نتیجهٔ اتصال مجدد یا تغییر شبکه را بنویسید. نتیجهٔ ناموفق هم مفید است. فقط اطلاعاتی را منتشر کنید که با عمومی شدنشان مشکلی ندارید.
- **مشکل را گزارش کنید.** مراحل تکرار مشکل، نتیجهٔ مورد انتظار، نتیجهٔ واقعی و دفعات وقوع را بنویسید. گزارش برنامه در تنظیمات می‌تواند کمک کند. قبل از انتشار، اطلاعات ورود، لینک اشتراک، نشانی IP، سرور خصوصی و اطلاعات هویتی را حذف کنید. کلید و توکن را ارسال نکنید.
- **ترجمه را بهتر کنید.** متن‌های برنامه در [منابع ترجمه](shared/src/commonMain/composeResources) هستند؛ نام و جایگاه متغیرهای متن و شناسهٔ رشته‌ها را حفظ کنید و خوانایی متن را روی صفحه بررسی کنید. ترجمهٔ سایت در [این پوشه](docs) و متن فروشگاه‌ها در [این پوشه](fastlane) قرار دارد.
- **مستندات را اصلاح کنید.** برای توضیح بهتر نصب و به‌روزرسانی، لازم نیست برنامه را بیلد کنید.

## با کدنویسی

1. برای هر چیزی بزرگ‌تر از یک اصلاح کوچک، اول یک گفتگو باز کنید تا کار کسی هدر نرود.
2. مخزن را فورک کنید و از `main` یک شاخه بسازید.
3. برای بیلد آزمایشی اندروید، نسخهٔ ۲۱ برنامهٔ `JDK` برای اجرای Gradle، نسخهٔ ۱۷ برای ابزارهای کامپایل، پلتفرم ۳۷ کیت توسعهٔ اندروید و پوستهٔ Bash با curl و unzip لازم است. دستورها در بخش انگلیسی هستند. بیلد آزمایشی شناسهٔ جداگانه دارد و به کلید امضای رسمی احتیاج ندارد. آن را به عنوان نسخهٔ رسمی منتشر نکنید. اگر دانلود فایل‌های موتور یا بررسی هش ناموفق است، خطا را گزارش کنید؛ از بررسی هش صرف‌نظر نکنید.
4. هر درخواست فقط یک موضوع داشته باشد. بنویسید چه خراب بود، چه عوض شد و چطور تست کردید. برای تغییر ظاهر، تصاویر قبل/بعد بدون اطلاعات شخصی اضافه کنید. نبودن اجرای CI برای فورک به معنی موفقیت تست نیست.

**پذیرفته نمی‌شود:** تبلیغ و ردیاب، کد بسته، فایل موتور بدون سورس، و کلید یا سرور خصوصی دیگران.

</div>
