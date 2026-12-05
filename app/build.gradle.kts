plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.talifan11.sovenok"
    compileSdk = 35

    val keystorePath: String? = System.getenv("SOVENOK_KEYSTORE")
    val agentBaseUrl = (System.getenv("SOVENOK_AGENT_BASE_URL")
        ?: "https://83-222-24-64.sslip.io/agent-api/api/v1")
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
    val agentToken = (System.getenv("SOVENOK_AGENT_TOKEN")
        ?: "")
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
    val agentInviteCode = (System.getenv("SOVENOK_AGENT_INVITE_CODE")
        ?: "sovenok-alpha")
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")

    defaultConfig {
        applicationId = "com.talifan11.sovenok"
        minSdk = 26
        targetSdk = 35
        versionCode = 13
        versionName = "0.0.12-alpha"
        buildConfigField("String", "AGENT_BASE_URL", "\"$agentBaseUrl\"")
        buildConfigField("String", "AGENT_TOKEN", "\"$agentToken\"")
        buildConfigField("String", "AGENT_INVITE_CODE", "\"$agentInviteCode\"")
    }

    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("SOVENOK_STORE_PASSWORD")
                keyAlias = System.getenv("SOVENOK_KEY_ALIAS")
                keyPassword = System.getenv("SOVENOK_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (keystorePath != null) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")

    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")

    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
