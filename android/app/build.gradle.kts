plugins {
    id("com.android.application")
}
android {
    namespace = "com.findmate.android"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.findmate.android"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.core:core:1.15.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("com.google.android.gms:play-services-location:21.3.0")
}
