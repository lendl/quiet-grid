package com.quietgrid.engine

import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.junit.Test

class EngineArchitectureTest {
    private val sources = listOf("src", "engine/src").map(::File).first { File(it, "commonMain").isDirectory }

    @Test
    fun `engine module has no Android dependencies`() {
        val files = sources.walkTopDown().filter { it.extension == "kt" && !it.parentFile.path.contains("Test") }.toList()
        assertTrue(files.any { "commonMain" in it.path })
        val offenders = files.filter { file ->
            file.useLines { lines -> lines.any { it.startsWith("import android.") || it.startsWith("import androidx.") } }
        }
        assertEquals(emptyList(), offenders.map { it.path })
    }
}
