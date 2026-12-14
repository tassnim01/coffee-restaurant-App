// Fix environment variable conflict and leading space in ANDROID_USER_HOME / ANDROID_PREFS_ROOT
run {
    val userHome = System.getProperty("user.home") ?: ""
    if (userHome.isNotEmpty()) {
        val cleanPath = java.io.File(userHome, ".android").absolutePath
        fun cleanMap(map: MutableMap<String, String>) {
            val keysToRemove = map.keys.filter { it.equals("ANDROID_PREFS_ROOT", ignoreCase = true) }
            for (k in keysToRemove) { map.remove(k) }
            val userHomeKeys = map.keys.filter { it.equals("ANDROID_USER_HOME", ignoreCase = true) }
            for (k in userHomeKeys) { map[k] = cleanPath }
            if (userHomeKeys.isEmpty()) { map["ANDROID_USER_HOME"] = cleanPath }
        }
        try {
            val env = System.getenv()
            val field = env.javaClass.getDeclaredField("m")
            field.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            cleanMap(field.get(env) as MutableMap<String, String>)
        } catch (_: Throwable) {}
        try {
            val pe = Class.forName("java.lang.ProcessEnvironment")
            val f1 = pe.getDeclaredField("theEnvironment")
            f1.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            cleanMap(f1.get(null) as MutableMap<String, String>)
            val f2 = pe.getDeclaredField("theCaseInsensitiveEnvironment")
            f2.isAccessible = true
            @Suppress("UNCHECKED_CAST")
            cleanMap(f2.get(null) as MutableMap<String, String>)
        } catch (_: Throwable) {}
    }
}

pluginManagement {
    val flutterSdkPath =
        run {
            val properties = java.util.Properties()
            file("local.properties").inputStream().use { properties.load(it) }
            val flutterSdkPath = properties.getProperty("flutter.sdk")
            require(flutterSdkPath != null) { "flutter.sdk not set in local.properties" }
            flutterSdkPath
        }

    includeBuild("$flutterSdkPath/packages/flutter_tools/gradle")

    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("dev.flutter.flutter-plugin-loader") version "1.0.0"
    id("com.android.application") version "9.1.0" apply false
    // START: FlutterFire Configuration
    id("com.google.gms.google-services") version("4.4.4") apply false
    // END: FlutterFire Configuration
    id("org.jetbrains.kotlin.android") version "2.4.0" apply false
}

include(":app")
