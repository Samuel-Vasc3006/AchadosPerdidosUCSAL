plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.achadosperdidosucsal"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.achadosperdidosucsal"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("org.osmdroid:osmdroid-android:6.1.20")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.activity:activity:1.10.0")
    implementation("androidx.core:core:1.15.0")
}
