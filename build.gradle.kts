// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}


buildscript {
    repositories {
        // Huawei repo cho HMS / AGC plugin
        maven { url = uri("https://developer.huawei.com/repo/") }
        google()
        mavenCentral()
    }
    dependencies {
        // Android Gradle Plugin
        classpath("com.android.tools.build:gradle:7.4.2")

        // AGC (agconnect) plugin - dùng để đọc agconnect-services.json và 1 số task của Huawei
        classpath("com.huawei.agconnect:agcp:1.9.1.301")

        // Kotlin Gradle Plugin
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:1.9.0")
    }
}