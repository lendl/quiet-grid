import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTargetWithSimulatorTests

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.power-assert")
}

@OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
powerAssert {
    functions.set(rootProject.extra["powerAssertFunctions"] as List<String>)
}

val iosTargetsEnabled = providers.gradleProperty("quietgrid.ios").orNull == "true"

kotlin {
    android {
        namespace = "com.quietgrid.shared"
        compileSdk = 37
        minSdk = 26
        withHostTest { }
        androidResources { enable = true }
        compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
    }
    if (iosTargetsEnabled) {
        listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
            target.binaries.framework {
                baseName = "Shared"
                isStatic = true
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(project(":engine"))
            implementation("org.jetbrains.compose.runtime:runtime:1.12.2")
            implementation("org.jetbrains.compose.ui:ui:1.12.2")
            implementation("org.jetbrains.compose.foundation:foundation:1.12.2")
            implementation("org.jetbrains.compose.animation:animation:1.12.2")
            implementation("org.jetbrains.compose.material3:material3:1.9.0")
            implementation("org.jetbrains.compose.material:material-icons-extended:1.7.3")
            api("org.jetbrains.compose.components:components-resources:1.12.2")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel:2.11.0")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
            implementation("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-savedstate:2.11.0")
            implementation("org.jetbrains.androidx.navigation:navigation-compose:2.10.0-rc01")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.12.0")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json-okio:1.12.0")
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.7.1")
            api("androidx.room:room-runtime:2.8.5")
            api("androidx.datastore:datastore-preferences-core:1.3.0")
            api("com.squareup.okio:okio:3.17.0")
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
        }
        androidMain.dependencies {
            implementation("androidx.sqlite:sqlite-framework:2.6.2")
            implementation("androidx.activity:activity-compose:1.13.0")
            implementation("androidx.core:core-ktx:1.19.1")
        }
        if (iosTargetsEnabled) {
            iosMain.dependencies {
                implementation("androidx.sqlite:sqlite-bundled:2.6.2")
                implementation("org.jetbrains.androidx.navigationevent:navigationevent-compose:1.1.0")
            }
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
        }
    }
}

dependencies {
    add("kspAndroid", "androidx.room:room-compiler:2.8.5")
    if (iosTargetsEnabled) {
        add("kspIosArm64", "androidx.room:room-compiler:2.8.5")
        add("kspIosSimulatorArm64", "androidx.room:room-compiler:2.8.5")
    }
}

abstract class GenerateThemeCountsTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.NAME_ONLY)
    abstract val puzzleFiles: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val counts = sortedMapOf<String, MutableMap<String, MutableMap<String, MutableMap<String, Int>>>>()
        puzzleFiles.files.sortedBy { it.name }.forEach { file ->
            val game = file.name.substringBefore("_puzzles")
            @Suppress("UNCHECKED_CAST")
            val entries = groovy.json.JsonSlurper().parse(file) as List<Map<String, Any?>>
            entries.forEach { entry ->
                val tier = entry["difficulty"] as String? ?: file.name.substringAfter("_puzzles_").substringBefore(".json")
                val locale = entry["locale"] as String? ?: "en"
                val theme = entry["themeId"] as String
                val byTheme = counts.getOrPut(game) { sortedMapOf() }
                    .getOrPut(tier) { sortedMapOf() }
                    .getOrPut(locale) { sortedMapOf() }
                byTheme[theme] = (byTheme[theme] ?: 0) + 1
            }
        }
        val root = outputDir.get().asFile
        root.deleteRecursively()
        val out = root.resolve("files")
        out.mkdirs()
        out.resolve("theme_counts.json").writeText(groovy.json.JsonOutput.toJson(counts))
    }
}

val generateThemeCounts = tasks.register<GenerateThemeCountsTask>("generateThemeCounts") {
    puzzleFiles.from(
        fileTree("src/commonMain/composeResources/files") {
            include("wordsearch_puzzles_*.json", "themeclear_puzzles.json")
        }
    )
    outputDir.set(layout.buildDirectory.dir("generated/themeCounts/composeResources"))
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.quietgrid.shared.resources"
    val themeCounts = generateThemeCounts.flatMap { it.outputDir }
    customDirectory("androidMain", themeCounts)
    customDirectory("iosMain", themeCounts)
}

if (iosTargetsEnabled) {
    providers.gradleProperty("iosSimulatorDevice").orNull?.let { device ->
        kotlin.targets.withType<KotlinNativeTargetWithSimulatorTests>().configureEach {
            testRuns.named("test") { deviceId = device }
        }
    }
}
