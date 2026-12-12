plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.matrix.unfollower"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.matrix.unfollower"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
    }
}
