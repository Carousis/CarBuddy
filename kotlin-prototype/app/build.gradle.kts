plugins {
    id("com.android.application") version "9.3.1"
}

android {
    namespace = "com.carousis.carbuddy.prototype"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.carousis.carbuddy.kotlindiagnostics"
        minSdk = 24
        targetSdk = 36
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 1
        versionName = "0.0.1.05-kotlin-diag"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    signingConfigs {
        create("release") {
            System.getenv("CARBUDDY_KEYSTORE_PATH")?.let { storeFile = file(it) }
            storePassword = System.getenv("CARBUDDY_KEYSTORE_PASSWORD")
            keyPassword = System.getenv("CARBUDDY_KEYSTORE_PASSWORD")
            keyAlias = "carbuddy"
            storeType = "PKCS12"
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
