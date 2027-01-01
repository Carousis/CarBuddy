plugins {
    id("com.android.application") version "9.3.1"
}

android {
    namespace = "com.carousis.carbuddy.prototype"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.carousis.carbuddy.kotlintest"
        minSdk = 24
        targetSdk = 36
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 1
        versionName = "0.0.5.06-kotlin"
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all {
                it.maxHeapSize = "2g"
                it.testLogging.events("passed", "failed", "skipped")
                it.testLogging.exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
                // Robolectric also resolves its Android SDK jars at test runtime.
                it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2/")
                it.systemProperty("robolectric.dependency.repo.id", "google-maven-central")
            }
        }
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
    testImplementation("org.robolectric:robolectric:4.16.1")
}
