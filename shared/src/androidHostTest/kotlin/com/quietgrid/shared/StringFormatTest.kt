package com.quietgrid.shared

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class StringFormatTest {
    private val numbered = Regex("%\\d+\\$[sd]")
    private val stray = Regex("%[A-Za-z%.\\d]")

    @Test
    fun `strings use only numbered placeholders`() {
        val files = File("src/commonMain/composeResources")
            .listFiles { dir -> dir.name.startsWith("values") }.orEmpty()
            .flatMap { dir -> dir.listFiles { file -> file.extension == "xml" }.orEmpty().toList() }
            .sorted()
        assertTrue(files.isNotEmpty(), "no values*/ string files found under src/commonMain/composeResources")
        val offenders = files.flatMap { file ->
            val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            listOf("string", "item").flatMap { tag ->
                val nodes = document.getElementsByTagName(tag)
                (0 until nodes.length).mapNotNull { index ->
                    val node = nodes.item(index)
                    val text = node.textContent
                    val owner = if (tag == "item") node.parentNode else node
                    val name = owner.attributes?.getNamedItem("name")?.nodeValue
                    "${file.parentFile.name}/${file.name} $name: $text".takeIf {
                        stray.containsMatchIn(text.replace(numbered, ""))
                    }
                }
            }
        }
        assertEquals(emptyList(), offenders, "${offenders.size} strings use unnumbered or escaped format specifiers")
    }
}
