plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.power-assert")
    id("com.android.compose.screenshot")
    id("jacoco")
    id("io.github.takahirom.roborazzi")
    id("androidx.baselineprofile")
}

@OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
powerAssert {
    functions.set(rootProject.extra["powerAssertFunctions"] as List<String>)
    includedSourceSets.set(listOf("debugUnitTest"))
}

android {
    namespace = "com.quietgrid.app"
    compileSdk = 37
    buildToolsVersion = "37.0.0"

    defaultConfig {
        applicationId = "com.quietgrid.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 50
        versionName = "1.20.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        val playStoreBuild = providers.gradleProperty("quietgrid.store").orNull == "play"
        buildConfigField("boolean", "PLAY_STORE_BUILD", playStoreBuild.toString())
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        create("release") {
            storeFile = file(System.getenv("ANDROID_KEYSTORE_PATH") ?: "debug.keystore")
            storePassword = System.getenv("ANDROID_STORE_PASSWORD") ?: "android"
            keyAlias = System.getenv("ANDROID_KEY_ALIAS") ?: "androiddebugkey"
            keyPassword = System.getenv("ANDROID_KEY_PASSWORD") ?: "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
        getByName("debug") {
            signingConfig = signingConfigs.getByName("debug")
            enableUnitTestCoverage = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    experimentalProperties["android.experimental.enableScreenshotTest"] = true

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            val recordingStoreArt = gradle.startParameter.taskNames.any { "recordRoborazzi" in it } ||
                providers.gradleProperty("roborazzi.test.record").orNull == "true"
            all { test ->
                if (!recordingStoreArt) test.exclude("com/quietgrid/app/storeart/**")
            }
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    androidResources {
        noCompress += listOf("cvr", "ttf")
    }

    lint {
        disable += "MissingTranslation"
        checkGeneratedSources = true
    }
}

abstract class SyncSharedStringsTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val stringFiles: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun sync() {
        val out = outputDir.get().asFile
        out.deleteRecursively()
        stringFiles.files.sorted().forEach { file ->
            val xml = file.readText()
            val name = "${file.parentFile.name}/${file.name}"
            if ("\\'" in xml || "\\\"" in xml) {
                throw GradleException(
                    "$name escapes a quote with a backslash. Write plain ' and \" in the shared strings: " +
                        "iOS shows the backslash, and this task adds the Android escapes."
                )
            }
            val numbered = Regex("%\\d+\\$[sd]")
            val formatted = xml.replace(Regex("(<(string|item)(?=[\\s>])[^>]*)>([^<]*)(?=<)")) { element ->
                val (open, tag, text) = element.destructured
                when {
                    "formatted=\"false\"" in open -> element.value
                    numbered.containsMatchIn(text) -> "$open>" + text.replace(Regex("%(?!\\d+\\$[sd])"), "%%")
                    tag == "string" && '%' in text && "formatted=" !in open -> "$open formatted=\"false\">$text"
                    else -> element.value
                }
            }
            out.resolve(name).apply { parentFile.mkdirs() }.writeText(
                formatted.replace(Regex(">[^<]*<")) { text -> text.value.replace("'", "\\'").replace("\"", "\\\"") }
            )
        }
        writeKeepList(out)
    }

    private fun writeKeepList(out: File) {
        val defaults = stringFiles.files.single { it.parentFile.name == "values" && it.name == "strings.xml" }
        val document = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(defaults)
        val keep = listOf("string" to "string", "plurals" to "plurals", "string-array" to "array").flatMap { (tag, type) ->
            val nodes = document.getElementsByTagName(tag)
            (0 until nodes.length).map { "@$type/" + (nodes.item(it) as org.w3c.dom.Element).getAttribute("name") }
        }
        out.resolve("raw/keep_shared_strings.xml").apply { parentFile.mkdirs() }.writeText(
            "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                "<resources xmlns:tools=\"http://schemas.android.com/tools\" tools:keep=\"${keep.joinToString(",")}\" />\n"
        )
    }
}

abstract class CheckLegacyResourcePathsTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val legacyFiles: ConfigurableFileCollection

    @get:Internal
    abstract val projectDir: DirectoryProperty

    @TaskAction
    fun check() {
        val found = legacyFiles.files.map { it.relativeTo(projectDir.get().asFile).invariantSeparatorsPath }.sorted()
        if (found.isNotEmpty()) {
            throw GradleException(
                "Puzzle banks and strings live in shared/src/commonMain/composeResources " +
                    "(files/ and values*/strings.xml). Move these: ${found.joinToString()}"
            )
        }
    }
}

abstract class CheckPermissionsTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    @get:Input
    abstract val allowedPermissions: SetProperty<String>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun check() {
        val androidNs = "http://schemas.android.com/apk/res/android"
        val factory = javax.xml.parsers.DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        val document = factory.newDocumentBuilder().parse(mergedManifest.get().asFile)
        val declared = listOf("uses-permission", "uses-permission-sdk-23").flatMap { tag ->
            val nodes = document.getElementsByTagName(tag)
            (0 until nodes.length).map { (nodes.item(it) as org.w3c.dom.Element).getAttributeNS(androidNs, "name") }
        }.toSortedSet()
        report.get().asFile.apply { parentFile.mkdirs() }.writeText(declared.joinToString("\n", postfix = "\n"))
        val unexpected = declared - allowedPermissions.get()
        if (unexpected.isNotEmpty()) {
            throw GradleException(
                "Permissions not on the allowlist: ${unexpected.joinToString()}. " +
                    "Remove them with tools:node=\"remove\" in app/src/main/AndroidManifest.xml, " +
                    "or add them to allowedPermissions in app/build.gradle.kts if the app really needs them."
            )
        }
    }
}

val checkLegacyResourcePaths = tasks.register<CheckLegacyResourcePathsTask>("checkLegacyResourcePaths") {
    legacyFiles.from(fileTree("src/main/assets"), fileTree("src/main/res") { include("values*/strings.xml") })
    projectDir.set(layout.projectDirectory)
}

tasks.named("preBuild") { dependsOn(checkLegacyResourcePaths) }

val syncSharedStrings = tasks.register<SyncSharedStringsTask>("syncSharedStrings") {
    stringFiles.from(fileTree("../shared/src/commonMain/composeResources") { include("values*/strings.xml") })
}

androidComponents {
    onVariants { variant ->
        variant.sources.res?.addGeneratedSourceDirectory(syncSharedStrings, SyncSharedStringsTask::outputDir)
    }
    onVariants(selector().withBuildType("release")) { variant ->
        variant.outputs.forEach { output ->
            (output as com.android.build.api.variant.impl.VariantOutputImpl).outputFileName.set(
                output.versionName.map { "quiet-grid-v$it.apk" }
            )
        }
    }
    onVariants { variant ->
        val variantName = variant.name.replaceFirstChar { it.uppercase() }
        val checkPermissions = tasks.register<CheckPermissionsTask>("check${variantName}Permissions") {
            mergedManifest.set(variant.artifacts.get(com.android.build.api.artifact.SingleArtifact.MERGED_MANIFEST))
            allowedPermissions.set(
                variant.applicationId.map { appId ->
                    setOf(
                        "android.permission.POST_NOTIFICATIONS",
                        "android.permission.VIBRATE",
                        "android.permission.RECEIVE_BOOT_COMPLETED",
                        "$appId.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
                    )
                }
            )
            report.set(layout.buildDirectory.file("reports/permissions/${variant.name}.txt"))
        }
        tasks.matching { it.name == "assemble$variantName" }.configureEach { dependsOn(checkPermissions) }
        tasks.named("check") { dependsOn(checkPermissions) }
    }
}

dependencies {
    implementation(project(":engine"))
    implementation(project(":shared"))
    baselineProfile(project(":baselineprofile"))
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.core:core-ktx:1.19.1")
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-process:2.11.0")
    implementation("androidx.navigation:navigation-compose:2.10.2")
    implementation("androidx.datastore:datastore-preferences:1.3.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json-okio:1.13.0")
    implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.8.0")
    implementation("androidx.work:work-runtime-ktx:2.12.0")
    implementation("androidx.glance:glance-appwidget:1.2.0")
    implementation("androidx.glance:glance-material3:1.2.0")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit:2.4.21")
    testImplementation("org.jetbrains.kotlin:kotlin-power-assert-runtime:2.4.21")
    testImplementation("androidx.glance:glance-appwidget-testing:1.2.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    testImplementation("io.mockk:mockk:1.14.12")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation(platform("androidx.compose:compose-bom:2026.09.00"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation("androidx.test.ext:junit:1.3.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.79.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.79.0")
    testImplementation("com.lemonappdev:konsist:0.18.1")

    androidTestImplementation(platform("androidx.compose:compose-bom:2026.09.00"))
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    screenshotTestImplementation("com.android.tools.screenshot:screenshot-validation-api:0.0.1-alpha17")
    screenshotTestImplementation("androidx.compose.ui:ui-tooling")
}
