package com.quietgrid.app

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.container.KoScope
import com.lemonappdev.konsist.api.declaration.KoFileDeclaration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppArchitectureTest {
    private val gamesPackage = "com.quietgrid.app.games."
    private val emptySavedStateHandle = Regex("""(?<!\w)SavedStateHandle\(\s*\)""")
    private val minSharedCommonFiles = 500

    private val knownCrossGameImports = setOf(
        "guessbynumbers" to "wordguess",
        "killersudoku" to "sudoku",
        "minesweeper" to "blockfill",
        "minisudoku" to "sudoku",
        "starbattle" to "animaldoku",
        "sudoku" to "minisudoku",
    )

    @Test
    fun `games do not import other games beyond the known list`() {
        val found = productionScope
            .files
            .flatMap { file ->
                val owner = gameOfPackage(file.packagee?.name) ?: return@flatMap emptyList()
                file.imports.mapNotNull { import ->
                    val target = gameOfImport(import.name)
                    if (target != null && target != owner) owner to target else null
                }
            }
            .toSet()

        assertEquals(
            "New cross-game imports; move shared code to a shared package instead",
            emptySet<Pair<String, String>>(),
            found - knownCrossGameImports,
        )
        assertEquals(
            "Cross-game imports removed; drop them from knownCrossGameImports",
            emptySet<Pair<String, String>>(),
            knownCrossGameImports - found,
        )
    }

    @Test
    fun `production code never builds an empty SavedStateHandle`() {
        val offenders = productionScope.files
            .filter { emptySavedStateHandle.containsMatchIn(it.text) }
            .map { it.path }
        assertEquals(emptyList<String>(), offenders)
    }

    @Test
    fun `app code does not use Hilt or Dagger`() {
        val offenders = Konsist.scopeFromModule("app").files
            .filter { file -> file.imports.any { i -> listOf("dagger.", "javax.inject.", "androidx.hilt.").any(i.name::startsWith) } }
            .map { it.path }
        assertEquals(emptyList<String>(), offenders)
    }

    @Test
    fun `view models do not take a Context`() {
        val offenders = productionScope
            .classes()
            .filter { it.name.endsWith("ViewModel") }
            .filter { viewModel ->
                viewModel.primaryConstructor?.parameters.orEmpty().any { it.type.name.substringAfterLast('.') == "Context" }
            }
            .map { it.name }
            .sorted()
        assertEquals(emptyList<String>(), offenders)
    }

    @Test
    fun `code that moves to shared uses no Android or JVM API`() {
        val offenders = productionScope.files
            .filter { it.isPortable() }
            .flatMap { file -> file.imports.map { it.name }.filter(::isPlatformImport).map { "${file.path}: $it" } }
        assertEquals(emptyList<String>(), offenders)
    }

    @Test
    fun `code that moves to shared calls no JVM-only API that needs no import`() {
        val offenders = productionScope.files
            .filter { it.isPortable() }
            .flatMap { file -> file.jvmOnlyCallNames().map { "${file.path}: $it" } }
        assertEquals(emptyList<String>(), offenders)
    }

    @Test
    fun `movable code uses no Android-only API beyond the known list`() {
        val sharedCommonFiles = sharedCommonScope.files
        assertTrue(
            "Expected the moved app code in shared/src/commonMain: at least $minSharedCommonFiles files, found ${sharedCommonFiles.size}",
            sharedCommonFiles.size >= minSharedCommonFiles,
        )
        val expected = javaClass.getResourceAsStream("/movable-code-offenders.txt")!!
            .bufferedReader().readLines().filter { it.isNotBlank() }.toSet()
        val movableAppFiles = appMainScope.files.filter { it.isMovable() }
        val found = (movableAppFiles + sharedCommonFiles)
            .flatMap { file ->
                val importOffenders = file.imports.map { it.name }.filter(::isMovableOffenderImport)
                (importOffenders + file.jvmOnlyCallNames()).distinct().map { "${file.appRelativePath()}: $it" }
            }
            .toSortedSet()
        assertEquals(
            "Movable code uses Android-only API missing from movable-code-offenders.txt",
            emptyList<String>(),
            (found - expected).toList(),
        )
        assertEquals(
            "Stale lines in movable-code-offenders.txt; delete them",
            emptyList<String>(),
            (expected - found).toList().sorted(),
        )
    }

    private fun KoFileDeclaration.appRelativePath(): String =
        path.replace(Char(92), '/').substringAfter("com/quietgrid/app/", relativePath())

    private fun KoFileDeclaration.isMovable(): Boolean {
        val relative = path.replace(Char(92), '/').substringAfter("com/quietgrid/app/", "")
        if (relative.isEmpty()) return false
        if (relative in unmovableRootFiles) return false
        return unmovableFolders.none(relative::startsWith)
    }

    private fun isMovableOffenderImport(name: String): Boolean =
        movableOffenderPrefixes.any(name::startsWith) || name in movableOffenderImports

    private fun KoFileDeclaration.jvmOnlyCallNames(): List<String> {
        val imported = imports.map { it.name }.toSet()
        return jvmOnlyCalls
            .filter { (name, pattern) -> pattern.containsMatchIn(text) && importsMakingCallPortable[name] !in imported }
            .map { it.first }
    }

    private val unmovableRootFiles = setOf(
        "MainActivity.kt",
        "QuietGridApplication.kt",
        "AndroidAppGraph.kt",
        "LaunchRequestIntents.kt",
    )
    private val unmovableFolders = listOf("platform/", "widget/", "notifications/")
    private val movableOffenderPrefixes = listOf(
        "android.",
        "java.",
        "javax.",
        "androidx.activity.",
        "androidx.core.",
        "androidx.compose.ui.res.",
        "androidx.compose.ui.tooling.",
        "com.quietgrid.app.platform.Android",
        "com.quietgrid.app.widget.",
        "com.quietgrid.app.notifications.",
    )
    private val movableOffenderImports = setOf(
        "com.quietgrid.app.R",
        "androidx.compose.ui.platform.LocalContext",
        "androidx.compose.ui.platform.LocalConfiguration",
        "androidx.compose.ui.platform.LocalView",
        "androidx.annotation.StringRes",
        "androidx.annotation.PluralsRes",
        "androidx.annotation.ArrayRes",
        "androidx.annotation.DrawableRes",
        "androidx.annotation.Keep",
        "com.quietgrid.app.appGraph",
        "com.quietgrid.app.MainActivity",
        "com.quietgrid.app.QuietGridApplication",
        "com.quietgrid.app.platform.AppLocale",
        "com.quietgrid.app.platform.ProcessAppForeground",
    )

    private val jvmOnlyCalls = listOf(
        "System" to Regex("""(?<![\w.])System(\.|::)"""),
        "Charsets" to Regex("""(?<![\w.])Charsets\."""),
        "@Volatile" to Regex("""@Volatile\b"""),
        "synchronized" to Regex("""(?<![\w.])synchronized\s*\("""),
        "Math" to Regex("""(?<![\w.])Math\."""),
        "Thread" to Regex("""(?<![\w.])Thread\."""),
        "::class.java" to Regex("""::class\.java\b"""),
        "javaClass" to Regex("""\.javaClass\b"""),
        "String.format" to Regex("""String\.format\(|"\.format\("""),
        "Dispatchers.IO" to Regex("""(?<![\w.])Dispatchers\.IO\b"""),
        "qualified java or android name" to Regex("""(?m)^(?!import |package ).*(?<![\w.])(javax?|android)\.[a-z]"""),
    )
    private val importsMakingCallPortable = mapOf(
        "@Volatile" to "kotlin.concurrent.Volatile",
        "Dispatchers.IO" to "kotlinx.coroutines.IO",
    )

    private fun KoFileDeclaration.isPortable(): Boolean {
        val path = path.replace(Char(92), '/').substringAfter("com/quietgrid/app/", "")
        if (path.isEmpty()) return false
        val name = path.substringAfterLast('/')
        return path.startsWith("data/") || path.startsWith("core/") || path.startsWith("session/") ||
            (path.startsWith("games/") && portableGameSuffixes.any(name::endsWith)) ||
            (path.startsWith("ui/") && name.endsWith("ViewModel.kt"))
    }

    private fun isPlatformImport(name: String): Boolean {
        if (platformPrefixes.any(name::startsWith)) return true
        if (!name.startsWith("androidx.")) return false
        return allowedAndroidx.none(name::startsWith)
    }

    private val portableGameSuffixes = listOf("ViewModel.kt", "PuzzleBank.kt", "Logic.kt", "Models.kt")
    private val platformPrefixes = listOf("android.", "java.", "javax.")
    private val allowedAndroidx = listOf(
        "androidx.lifecycle.ViewModel",
        "androidx.lifecycle.viewModelScope",
        "androidx.lifecycle.SavedStateHandle",
        "androidx.annotation.",
        "androidx.room.",
        "androidx.sqlite.",
        "androidx.datastore.",
        "androidx.compose.runtime.",
        "androidx.compose.ui.graphics.",
    )

    private fun gameOfPackage(name: String?): String? =
        name?.takeIf { it.startsWith(gamesPackage) }
            ?.removePrefix(gamesPackage)
            ?.substringBefore('.')

    private fun gameOfImport(name: String): String? =
        name.takeIf { it.startsWith(gamesPackage) }
            ?.removePrefix(gamesPackage)
            ?.takeIf { '.' in it }
            ?.substringBefore('.')

    private companion object {
        val projectScope: KoScope = Konsist.scopeFromProject()
        val appMainScope: KoScope = projectScope.slice { it.relativePath().startsWith("app/src/main/") }
        val sharedCommonScope: KoScope = projectScope.slice { it.relativePath().startsWith("shared/src/commonMain/") }
        val productionScope: KoScope = appMainScope + sharedCommonScope

        fun KoFileDeclaration.relativePath(): String = projectPath.replace(Char(92), '/').trimStart('/')
    }
}
