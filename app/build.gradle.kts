import org.gradle.api.tasks.bundling.AbstractArchiveTask
import java.util.Properties

// Reproducible builds: disable baseline profiles
apply(from = "fix-baseline-profiles.gradle")

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val skipBootstrapCheck =
    (project.findProperty("skipBootstrapCheck") as? String)?.toBoolean() == true

android {
    namespace = "com.shellspace.desktop"
    compileSdk = 36
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "com.shellspace.desktop"
        minSdk = 26
        targetSdk = 36
        versionCode = 5
        versionName = "1.3.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
        // Host binaries (libbash/libproot/libloader) target arm64-v8a;
        // x86_64 devices run them via native translation bridge.
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
        buildConfigField(
            "String",
            "DEFAULT_ROOTFS_BASE",
            "\"https://github.com/ayush-code303/ShellSpace/releases/download/rootfs\""
        )
    }

    androidResources {
        @Suppress("UnstableApiUsage")
        ignoreAssetsPattern = "!.svn:!.git:.*:!CVS:!thumbs.db:!picasa.ini:!*.scc:*~"
        // Keep archives STORED uncompressed inside the APK.
        @Suppress("UnstableApiUsage")
        noCompress += listOf("xz", "tar")
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    val keystorePropertiesFile = rootProject.file("keystore.properties")
    val keystoreProperties = Properties()
    if (keystorePropertiesFile.exists()) {
        keystoreProperties.load(keystorePropertiesFile.inputStream())
    }

    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
            packaging {
                resources.excludes.add("META-INF/**")
            }
        }
        release {
            if (keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            packaging {
                resources.excludes.add("META-INF/**")
                resources.excludes.add("**.prof")
                resources.excludes.add("assets/dexopt/baseline.prof")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    testOptions {
        unitTests {
            // android.util.Log etc. are stubs in JVM unit tests — return defaults.
            isReturnDefaultValues = true
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
        jniLibs {
            // W^X host binaries must be extracted to nativeLibraryDir so ET_DYN loader can exec them.
            useLegacyPackaging = true
        }
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

// Reproducible builds configuration
tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

// Fail-closed host bootstrap staging task for com.shellspace.desktop.
// Pass -PskipBootstrapCheck=true ONLY for JVM unit tests / Kotlin compile checks in CI.
val shellspaceAppId = "com.shellspace.desktop"
tasks.register<Exec>("packageHostAssets") {
    group = "build"
    description = "Stage host bootstrap + jniLibs from native/bootstrap/$shellspaceAppId"
    workingDir = rootProject.projectDir
    commandLine("bash", "scripts/package_host_assets.sh", shellspaceAppId)

    val bootstrapTree = fileTree(rootProject.file("native/bootstrap/$shellspaceAppId"))
    inputs.files(bootstrapTree)
    outputs.file(file("src/main/assets/bootstrap.tar"))
    outputs.dir(file("src/main/jniLibs"))

    onlyIf { !skipBootstrapCheck }

    doFirst {
        val required = listOf(
            rootProject.file("native/bootstrap/$shellspaceAppId/bootstrap.tar"),
            rootProject.file("native/bootstrap/$shellspaceAppId/jniLibs/arm64-v8a/libbash.so"),
            rootProject.file("native/bootstrap/$shellspaceAppId/jniLibs/arm64-v8a/libproot.so"),
            rootProject.file("native/bootstrap/$shellspaceAppId/jniLibs/arm64-v8a/libloader.so"),
            rootProject.file("native/bootstrap/$shellspaceAppId/jniLibs/arm64-v8a/libloader32.so"),
            rootProject.file("native/bootstrap/$shellspaceAppId/jniLibs/arm64-v8a/libpulseaudio.so"),
            rootProject.file("native/bootstrap/$shellspaceAppId/jniLibs/arm64-v8a/libpactl.so")
        )
        val missing = required.filter { !it.isFile }
        if (missing.isNotEmpty()) {
            throw GradleException(
                "Host bootstrap assets missing for applicationId '$shellspaceAppId':\n" +
                    missing.joinToString("\n") { "  - $it" } +
                    "\n\nBuild the bootstrap first (or trigger .github/workflows/build-bootstrap.yml):\n" +
                    "  ./scripts/build_packages_for_appid.sh $shellspaceAppId --list termux-lib-ssot\n" +
                    "  ./scripts/assemble_bootstrap.py --package-name $shellspaceAppId --mode full\n" +
                    "  ./scripts/verify_bootstrap.sh $shellspaceAppId\n\n" +
                    "For Kotlin compilation / JVM tests without native bootstrap:\n" +
                    "  ./gradlew :app:testDebugUnitTest -PskipBootstrapCheck=true"
            )
        }
    }
}

if (!skipBootstrapCheck) {
    tasks.matching {
        it.name.startsWith("assemble") ||
            it.name.startsWith("bundle") ||
            it.name == "preBuild"
    }.configureEach {
        dependsOn("packageHostAssets")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)

    // Glassmorphism FX
    implementation(libs.haze)
    implementation(libs.haze.materials)

    // Permissions
    implementation(libs.accompanist.permissions)

    // Networking & elevated ADB helper
    implementation(libs.okhttp)
    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)

    // Embedded terminal (termux-app GPLv3 — compiled from source for 16 KB alignment)
    implementation(libs.termux.terminal.view) {
        exclude(group = "com.github.termux.termux-app", module = "terminal-emulator")
    }
    implementation(project(":terminal-emulator"))

    // Embedded Termux:X11 display server (GPLv3 — same-package rendering)
    implementation(project(":termux-x11"))

    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation("org.json:json:20180813")
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
