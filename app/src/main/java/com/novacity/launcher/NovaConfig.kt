package com.novacity.launcher

/**
 * كل الإعدادات اللي تحتاج تبدلها في مكان واحد.
 */
object NovaConfig {
    const val SERVER_NAME = "Nova City"

    // بيانات السيرفر (لاستعلام عدد اللاعبين ولتمريرها للعبة)
    const val SERVER_HOST = "51.83.49.125"
    const val SERVER_PORT = 10145
    const val MAX_PLAYERS = 100

    // الباك اند الخاص بك (تسجيل الدخول بـ Discord + التحقق من التفعيل)
    const val API_BASE_URL = "https://your-domain.com/api"
    const val DISCORD_CLIENT_ID = "YOUR_DISCORD_CLIENT_ID"

    // رابط مباشر لملف المدينة (zip). لازم يبدأ التحميل مباشرة بدون صفحة وسطية.
    const val RESOURCES_URL = "https://your-host.com/NovaCity_files.zip"

    // الروابط الاجتماعية
    const val DISCORD_URL = "https://discord.gg/YOUR_INVITE"
    const val INSTAGRAM_URL = "https://instagram.com/YOUR_PAGE"
    const val YOUTUBE_URL = "https://youtube.com/@YOUR_CHANNEL"

    // اسم كلاس نشاط اللعبة (العميل) اللي يشغل SA-MP. اتركه فاضي لحد ما توصل العميل.
    // مثال: "com.your.client.GameActivity"
    const val GAME_ACTIVITY = ""

    val LOADING_IMAGES = listOf(
        R.drawable.loading_0,
        R.drawable.loading_1,
        R.drawable.loading_2,
        R.drawable.loading_3,
        R.drawable.loading_4,
    )
}
