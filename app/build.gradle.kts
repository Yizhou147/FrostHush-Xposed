import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.frosthush.islandunlock"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.frosthush.islandunlock"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Xposed 模块不要求特定签名，release 直接用 debug 签名，云编译开箱即用
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }
    androidResources {
        // 不压缩 dex，方便 LSPosed 作为 Xposed 模块加载
        noCompress += "dex"
    }
    packaging {
        // 现代 API 的入口/作用域/属性文件在 META-INF/xposed 下，需合并进 APK
        resources {
            merges += "META-INF/xposed/*"
        }
    }
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

dependencies {
    // LSPosed 现代 Xposed API（libxposed），版本 101
    compileOnly(libs.libxposed)
}
