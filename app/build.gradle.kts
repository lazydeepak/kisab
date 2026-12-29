import java.security.MessageDigest

plugins {
    id("com.android.application")
}

val releaseKeystorePath = providers.environmentVariable("KISAB_KEYSTORE_PATH")
val releaseKeystorePassword = providers.environmentVariable("KISAB_KEYSTORE_PASSWORD")
val releaseKeyAlias = providers.environmentVariable("KISAB_KEY_ALIAS")
val releaseKeyPassword = providers.environmentVariable("KISAB_KEY_PASSWORD")

val hasReleaseSigning = listOf(
    releaseKeystorePath,
    releaseKeystorePassword,
    releaseKeyAlias,
    releaseKeyPassword
).all { it.isPresent && it.get().isNotBlank() }

val appVersionCode = 6
val appVersionName = "0.3.0"
val configuredUpdateManifestUrl = providers.gradleProperty("kisab.privateUpdateManifestUrl")
    .orNull
    ?.trim()
    .orEmpty()
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")

// Private-build expiry: immutable compile-time millis for this APK (not install date).
// Override with -Pkisab.privateBuildExpiresAtEpochMillis=... and/or
// -Pkisab.privateBuildExpiryEnabled=true|false when packaging a private drop.
val dayMillis = 24L * 60L * 60L * 1000L
val buildTimeEpochMillis = System.currentTimeMillis()
val configuredExpiryEnabled = providers.gradleProperty("kisab.privateBuildExpiryEnabled")
    .map { it.equals("true", ignoreCase = true) }
val configuredExpiryMillis = providers.gradleProperty("kisab.privateBuildExpiresAtEpochMillis")
    .map { it.toLong() }

android {
    namespace = "com.susankhya.kisab"
    compileSdk = 36

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.susankhya.kisab"
        minSdk = 26
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Safe defaults: expiry machinery off unless a flavor/build type opts in.
        buildConfigField("boolean", "PRIVATE_BUILD_EXPIRY_ENABLED", "false")
        buildConfigField("long", "PRIVATE_BUILD_EXPIRES_AT_EPOCH_MILLIS", "0L")
        buildConfigField("String", "PRIVATE_UPDATE_MANIFEST_URL", "\"$configuredUpdateManifestUrl\"")
        buildConfigField("boolean", "STORE_BUILD", "false")
    }

    // Channel flavors: "private" is the pilot OTA channel (self-update +
    // expiry machinery, REQUEST_INSTALL_PACKAGES via src/private manifest);
    // "play" is the Google Play channel (no install permission, expiry off
    // by default, STORE_BUILD gates private update UI/code paths).
    flavorDimensions += "channel"

    productFlavors {
        create("private") {
            dimension = "channel"
            buildConfigField("boolean", "STORE_BUILD", "false")
            buildConfigField(
                "boolean",
                "PRIVATE_BUILD_EXPIRY_ENABLED",
                (configuredExpiryEnabled.orNull ?: true).toString()
            )
        }
        create("play") {
            dimension = "channel"
            buildConfigField("boolean", "STORE_BUILD", "true")
            buildConfigField(
                "boolean",
                "PRIVATE_BUILD_EXPIRY_ENABLED",
                (configuredExpiryEnabled.orNull ?: false).toString()
            )
        }
    }

    signingConfigs {
        create("release") {
            if (hasReleaseSigning) {
                storeFile = file(releaseKeystorePath.get())
                storePassword = releaseKeystorePassword.get()
                keyAlias = releaseKeyAlias.get()
                keyPassword = releaseKeyPassword.get()
            }
        }
    }

    buildTypes {
        getByName("debug") {
            // Developer/debug APKs: policy present but far in the future so daily work is not locked.
            val debugExpiry = configuredExpiryMillis.orNull
                ?: (buildTimeEpochMillis + 365L * dayMillis)
            // PRIVATE_BUILD_EXPIRY_ENABLED defaults are flavor-defined (see productFlavors).
            buildConfigField("long", "PRIVATE_BUILD_EXPIRES_AT_EPOCH_MILLIS", "${debugExpiry}L")
        }
        getByName("release") {
            isMinifyEnabled = false
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            // Private/preview release drops: 90-day build lifetime unless overridden.
            // PRIVATE_BUILD_EXPIRY_ENABLED defaults are flavor-defined: private=true, play=false
            // (still overridable with -Pkisab.privateBuildExpiryEnabled=true|false).
            val releaseExpiry = configuredExpiryMillis.orNull
                ?: (buildTimeEpochMillis + 90L * dayMillis)
            buildConfigField("long", "PRIVATE_BUILD_EXPIRES_AT_EPOCH_MILLIS", "${releaseExpiry}L")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

tasks.register("verifyReleaseSigningInputs") {
    group = "verification"
    description = "Fails clearly when release signing inputs are missing or incomplete."
    doFirst {
        if (!hasReleaseSigning) {
            throw GradleException(
                "Release signing inputs are missing. Set all of KISAB_KEYSTORE_PATH, " +
                    "KISAB_KEYSTORE_PASSWORD, KISAB_KEY_ALIAS, and KISAB_KEY_PASSWORD " +
                    "(environment variables locally, repository secrets in CI) to build a " +
                    "signed release. Debug builds do not require these inputs."
            )
        }
    }
}

tasks.matching {
    (it.name.startsWith("package") || it.name.startsWith("bundle")) && it.name.endsWith("Release")
}.configureEach {
    dependsOn("verifyReleaseSigningInputs")
}

tasks.register("printVersionInfo") {
    group = "help"
    description = "Prints the application versionName and versionCode."
    doLast {
        println("versionName=${android.defaultConfig.versionName}")
        println("versionCode=${android.defaultConfig.versionCode}")
    }
}

tasks.register("verifyReleaseMetadata") {
    group = "verification"
    description = "Validates version metadata and requires version-matched release notes without reading signing secrets."
    doLast {
        require(Regex("[0-9]+\\.[0-9]+\\.[0-9]+").matches(appVersionName)) {
            "versionName must use MAJOR.MINOR.PATCH form: $appVersionName"
        }
        require(appVersionCode > 0) { "versionCode must be positive: $appVersionCode" }
        val releaseNotes = rootProject.file("docs/release/RELEASE_NOTES_${appVersionName}.md")
        require(releaseNotes.isFile) {
            "Release notes are required at ${releaseNotes.relativeTo(rootProject.projectDir)}"
        }
    }
}

val evidenceFile = layout.buildDirectory.file("reports/verification/local-ci-evidence.json")

// Verified Git commit identity for this build. Deterministic: the repository is always a
// git checkout (local dev and CI), so HEAD is well-defined and stable for a clean tree.
val gitCommitSha = runCatching {
    val execResult = providers.exec {
        commandLine("git", "rev-parse", "HEAD")
        isIgnoreExitValue = true
    }
    val sha = execResult.standardOutput.asText.get().trim()
    if (sha.isNotEmpty() && !sha.startsWith("fatal")) sha else "local-dev"
}.getOrElse { "local-dev" }

// Runs before the gates so a failed/new verification can never leave a stale "passed" artifact.
// The task is forced to always run (never up-to-date) and deletes any previously written evidence.
val invalidateLocalVerificationEvidence = tasks.register("invalidateLocalVerificationEvidence") {
    group = "verification"
    description = "Deletes any existing local verification evidence before the gates run, so a failed gate cannot leave a stale PASS artifact."
    outputs.upToDateWhen { false }
    doLast {
        evidenceFile.get().asFile.delete()
    }
}

val writeLocalVerificationEvidence = tasks.register("writeLocalVerificationEvidence") {
    group = "verification"
    description = "Writes machine-readable evidence after all local CI gates pass."
    dependsOn(
        "invalidateLocalVerificationEvidence",
        "testPrivateDebugUnitTest",
        "lintPrivateDebug",
        "assemblePrivateDebug",
        "compilePrivateDebugAndroidTestKotlin"
    )
    val debugApk = layout.buildDirectory.file("outputs/apk/private/debug/app-private-debug.apk")
    inputs.file(debugApk)
    inputs.property("versionName", appVersionName)
    inputs.property("versionCode", appVersionCode)
    inputs.property("commitSha", gitCommitSha)
    inputs.property("gradleVersion", gradle.gradleVersion)
    inputs.property("javaVersion", System.getProperty("java.version"))
    outputs.file(evidenceFile)
    doLast {
        val apk = debugApk.get().asFile
        require(apk.isFile) { "Debug APK was not produced at $apk" }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(apk.readBytes())
            .joinToString("") { byte -> "%02x".format(byte) }
        val report = evidenceFile.get().asFile
        report.parentFile.mkdirs()
        report.writeText(
            """{
  "schemaVersion": 1,
  "status": "passed",
  "versionName": "$appVersionName",
  "versionCode": $appVersionCode,
  "commitSha": "$gitCommitSha",
  "gradleVersion": "${gradle.gradleVersion}",
  "javaVersion": "${System.getProperty("java.version")}",
  "tasks": [
    ":app:testPrivateDebugUnitTest",
    ":app:lintPrivateDebug",
    ":app:assemblePrivateDebug",
    ":app:compilePrivateDebugAndroidTestKotlin"
  ],
  "debugApk": {
    "path": "app/build/outputs/apk/private/debug/app-private-debug.apk",
    "sizeBytes": ${apk.length()},
    "sha256": "$digest"
  }
}
"""
        )
        logger.lifecycle("Local CI evidence: ${report.relativeTo(rootProject.projectDir)}")
    }
}

tasks.register("verifyLocal") {
    group = "verification"
    description = "Runs the complete repeatable local CI gate and writes evidence."
    dependsOn(writeLocalVerificationEvidence)
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("androidx.activity:activity-ktx:1.13.1")
    implementation("androidx.work:work-runtime-ktx:2.12.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20261213")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")

    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test:core:1.7.0")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
}
