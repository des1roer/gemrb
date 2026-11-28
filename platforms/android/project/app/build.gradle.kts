plugins {
    id("com.android.application")
}

val work = providers.gradleProperty("gemrb.work").get()
val gameData = providers.gradleProperty("gemrb.gameData").orNull?.takeIf { it.isNotBlank() }
val gameType = providers.gradleProperty("gemrb.gameType").get()
// Different game folders need different ids: unpacked files of one build would otherwise linger in the other's data
val appId = providers.gradleProperty("gemrb.appId").orNull?.takeIf { it.isNotBlank() } ?: "com.des1roer.gemrb.$gameType"
val appLabel = providers.gradleProperty("gemrb.appLabel").orNull?.takeIf { it.isNotBlank() }
    ?: if (gameData != null) "Icewind Dale 2 (GemRB)" else "GemRB"
val repo = rootProject.file("../../..")
val sdlJava = "$work/src/SDL2-2.32.10/SDL2-2.32.10/android-project/app/src/main/java"
val python = "$work/src/python-3.14.10-aarch64-linux-android/prefix"
val ndkSysrootLib = "C:/Android/Sdk/ndk/28.2.13676358/toolchains/llvm/prebuilt/windows-x86_64/sysroot/usr/lib/aarch64-linux-android"

val nativeLibsDir = layout.buildDirectory.dir("bundle/jniLibs")
val assetsDir = layout.buildDirectory.dir("bundle/assets")

android {
    namespace = "com.des1roer.gemrb"
    compileSdk = 35
    ndkVersion = "28.2.13676358"

    defaultConfig {
        applicationId = appId
        minSdk = 28
        targetSdk = 35
        versionCode = 1
        versionName = "0.9.5-1"
        ndk { abiFilters += "arm64-v8a" }
        manifestPlaceholders["appLabel"] = appLabel
        buildConfigField("String", "GAME_TYPE", "\"$gameType\"")
    }

    buildFeatures { buildConfig = true }

    sourceSets["main"].apply {
        java.srcDir(sdlJava)
        jniLibs.srcDir(nativeLibsDir)
        assets.srcDir(assetsDir)
    }

    // SDL dlopens libmain.so by path from nativeLibraryDir, so the libraries must be extracted.
    packaging { jniLibs { useLegacyPackaging = true } }

    androidResources {
        // Stored, not deflated: the launcher streams everything out on first run.
        noCompress += ""
        // The default pattern drops "_*" directories, which Python's stdlib is full of.
        ignoreAssetsPattern = "!.svn:!.git"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

val syncNativeLibs = tasks.register<Sync>("syncNativeLibs") {
    into(nativeLibsDir.map { it.dir("arm64-v8a") })
    from("$work/build/gemrb/gemrb") { include("libmain.so") }
    from("$work/prefix/lib") { include("libSDL2.so", "libopenal.so") }
    from(ndkSysrootLib) { include("libc++_shared.so") }
    from("$python/lib") { include("libpython3.14.so", "lib*_python.so") }
}

val pythonStdlibExcludes = listOf(
    "**/__pycache__/**", "test/**", "idlelib/**", "tkinter/**", "turtledemo/**", "ensurepip/**",
    "pydoc_data/**", "site-packages/**", "**/*.gz",
)

// Windows-only parts of the PC release (ReBuild and GOG installs): the engine never reads them.
val gameExcludes = listOf(
    "*.exe", "*.dll", "*.cmd", "*.db", "*.rar", "ddraw.ini", "manual/**", "uninstall/**", "shaders/**",
    "screenshots/**", "mpsave/**", "Original_DDraw*",
    "goggame*", "goglog.ini", "*.ico", "*.pdf", "*.htm", "eula.txt", "weidu.log", "ddrawfix/**", "setup-ddrawfix*",
    "unins*", "*.lnk", "webcache.zip",
)

val syncBundledAssets = tasks.register<Sync>("syncBundledAssets") {
    into(assetsDir)
    into("python/lib/python3.14") {
        from("$python/lib/python3.14")
        exclude(pythonStdlibExcludes)
    }
    into("gemrb") {
        from("$repo/gemrb") { include("GUIScripts/**", "override/**", "unhardcoded/**") }
        exclude("**/__pycache__/**")
    }
    if (gameData != null) {
        into("game") {
            from(gameData)
            exclude(gameExcludes)
            isCaseSensitive = false
        }
    }
    doLast {
        val root = assetsDir.get().asFile
        val lines = root.walkTopDown()
            .filter { it.isFile && it.name != "bundle.manifest" }
            .map { "${it.length()}\t${it.relativeTo(root).invariantSeparatorsPath}" }
            .sorted()
            .toList()
        File(root, "bundle.manifest").writeText(lines.joinToString("\n", postfix = "\n"))
    }
}

tasks.named("preBuild") { dependsOn(syncNativeLibs, syncBundledAssets) }
