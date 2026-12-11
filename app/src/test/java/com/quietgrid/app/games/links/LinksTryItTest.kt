package com.quietgrid.app.games.links

import com.quietgrid.engine.links.extendLinksStroke
import com.quietgrid.engine.links.isValidLinksSolution
import com.quietgrid.engine.links.startLinksStroke
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.Test

class LinksTryItTest {

    private val puzzle = LINKS_TRY_IT_PUZZLE

    private fun draw(session: LinksSession, path: List<Int>): LinksSession {
        var stroke = assertNotNull(startLinksStroke(puzzle, session.paths, path.first()))
        path.drop(1).forEach { stroke = extendLinksStroke(puzzle, stroke, it) }
        return commitLinksStroke(session, stroke)
    }

    @Test
    fun `the try-it solution is a valid links solution`() {
        assertTrue(isValidLinksSolution(puzzle.size, puzzle.endpoints, puzzle.solution))
    }

    @Test
    fun `connecting the first pair moves to filling the board`() {
        val session = draw(createLinksSession(puzzle), puzzle.solution[0])

        assertEquals(LinksTryItStep.FILL, linksTryItCurrentStep(session))
    }

    @Test
    fun `linking the second pair the short way leaves cells empty`() {
        val connected = draw(createLinksSession(puzzle), puzzle.solution[0])
        val session = draw(connected, puzzle.endpoints[1])

        assertEquals(LinksStatus.PLAYING, session.status)
    }

    @Test
    fun `drawing both solution paths solves the board`() {
        val session = draw(draw(createLinksSession(puzzle), puzzle.solution[0]), puzzle.solution[1])

        assertNull(linksTryItCurrentStep(session))
    }
}
