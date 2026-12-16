plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.cincikgames.tikla"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cincikgames.tikla"
        minSdk = 26
        targetSdk = 34
        versionCode = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
        versionName = "1.0." + (System.getenv("GITHUB_RUN_NUMBER") ?: "0")
    }

    signingConfigs {
        // Diğer Cincik uygulamalarıyla aynı sabit test anahtarı (bkz. ../app/debug.keystore.b64).
        getByName("debug") {
            storeFile = file("../../app/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        // Gerçek imza: anahtar dosyası ve şifresi depoda DEĞİL; CI'da GitHub gizli
        // değişkenlerinden gelir (CINCIK_RELEASE_KEYSTORE yolu, CINCIK_RELEASE_PASSWORD).
        // İkisi de yoksa imzalı sürüm derlenmez.
        val ks = System.getenv("CINCIK_RELEASE_KEYSTORE")?.takeIf { it.isNotEmpty() }
        val pw = System.getenv("CINCIK_RELEASE_PASSWORD")?.takeIf { it.isNotEmpty() }
        if (ks != null && pw != null) {
            create("release") {
                storeFile = file(ks)
                storeType = "PKCS12"
                storePassword = pw
                keyAlias = "cincik"
                keyPassword = pw
            }
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
        }
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    testImplementation("junit:junit:4.13.2")
}
