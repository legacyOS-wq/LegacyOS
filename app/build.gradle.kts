plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val legacyKeystorePath = System.getenv("LEGACY_OS_KEYSTORE")
    ?: "${System.getProperty("user.home")}/legacy-os-signing/legacy-os-upload.jks"
val legacyStorePassword = System.getenv("LEGACY_OS_STORE_PASSWORD")
val legacyKeyPassword = System.getenv("LEGACY_OS_KEY_PASSWORD")
val legacyKeyAlias = System.getenv("LEGACY_OS_KEY_ALIAS") ?: "legacyos-upload"
val legacyKeystoreFile = rootProject.file(legacyKeystorePath)
val legacySigningConfigured =
    !legacyStorePassword.isNullOrBlank() &&
    !legacyKeyPassword.isNullOrBlank() &&
    legacyKeystoreFile.isFile

android {
    if (legacySigningConfigured) {
        signingConfigs {
            create("release") {
                storeFile = legacyKeystoreFile
                storePassword = legacyStorePassword
                keyAlias = legacyKeyAlias
                keyPassword = legacyKeyPassword
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    namespace = "com.legacy.os"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.legacy.os"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        compose = true
    }

    buildTypes {
        getByName("release") {
            if (legacySigningConfigured) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = false
        }
    }
}

tasks.configureEach {
    if (name == "packageRelease") {
        doFirst {
            if (!legacySigningConfigured) {
                throw GradleException(
                    "Release signing is not configured. Set LEGACY_OS_STORE_PASSWORD and " +
                        "LEGACY_OS_KEY_PASSWORD, and ensure LEGACY_OS_KEYSTORE points to the " +
                        "existing keystore. Do not put credentials in source control."
                )
            }
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}

kotlin {
    jvmToolchain(17)
}
