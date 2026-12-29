# Nova City Launcher

مشروع Android Studio (Kotlin + Jetpack Compose). لم يتم بناؤه أو تجربته أثناء كتابته،
فتوقع تحتاج تصلح أخطاء بسيطة في أول بناء.

## البناء
1. ثبت Android Studio على كمبيوتر وافتح فولدر المشروع.
2. انتظر Sync (يحمل Gradle والمكتبات، يحتاج إنترنت).
3. Build ▸ Build APK(s).

## الإعدادات: `NovaConfig.kt`
| الحقل | شن تحط |
|---|---|
| `SERVER_HOST` / `SERVER_PORT` | IP وبورت السيرفر (يستعمل لعدد اللاعبين) |
| `API_BASE_URL` | رابط الباك اند بتاعك (Discord + التفعيل) |
| `DISCORD_CLIENT_ID` | من Discord Developer Portal |
| `RESOURCES_URL` | رابط مباشر لملف المدينة zip |
| `DISCORD_URL` / `INSTAGRAM_URL` / `YOUTUBE_URL` | روابط السوشيال |
| `GAME_ACTIVITY` | كلاس نشاط عميل اللعبة (انظر "الجزء الناقص") |

## الجزء الناقص (مهم)
اللانشر ما فيه عميل اللعبة. عميل SA-MP للموبايل (المكتبات native) لازم تجيبه انت وتكون
مرخص لك، وتدمجه في المشروع، وبعدها تحط اسم كلاسه في `GAME_ACTIVITY`.
`GameLauncher.kt` يمرر للعبة: host, port, nickname, chat_lines, native_keyboard, game_dir, auth_token.
عدلها حسب اللي يتوقعه العميل.

## الباك اند المطلوب (غير مضمن)
- `GET  {API}/auth/callback?code=...` : يبدل الكود بتوكن Discord ويحول المتصفح إلى `novacity://discord-auth?token=XXXX`
- `GET  {API}/me` مع `Authorization: Bearer XXXX` : يرجع `{"username":"name","activated":true}`
- في الـ redirect URIs في Discord لازم تضيف `{API}/auth/callback`.
- سكربت السيرفر يتحقق من نفس التفعيل قبل ما يسمح بالدخول.

## ملف المدينة
- يتحمل لـ `Android/data/com.novacity.launcher/files/game/` ويتفك هناك، ويكمل لو انقطع.
- الـ zip يتفك كما هو، فلازم هيكله الداخلي يطابق اللي العميل يتوقعه.
- الرابط لازم يكون مباشر. روابط Google Drive الكبيرة تعطي صفحة وسطية والتحميل يفشل.

## الواجهة
- شاشة تحميل: 5 صور (`loading_0..4`) تتبدل كل 4.5 ثانية، لوقو Nova، وموسيقى.
- رئيسية: حساب Discord، إعدادات، عدد اللاعبين المباشر، موارد اللعبة، السوشيال، العب الآن.
- "العب الآن" مقفول لحد ما: الحساب مسجل + مفعل + الموارد منزلة.
- مراحل الدخول: تهيئة اللاعب، الاتصال بالسيرفر، جاري الدخول، الدخول إلى المدينة.
- الإعدادات: الاسم، أسطر الشات، كيبورد الجهاز، الموسيقى، مستوى الصوت.
