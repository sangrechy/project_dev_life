package com.sangrechy.devwidgets.ui.notes

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

class MarkdownRendererTest {

    @Test
    fun standardMarkdownImages_renderAsHtmlImgTags() {
        val md = "# Architecture\n\n![System Diagram](./images/arch.png)\n\n![Remote](https://example.com/photo.jpg)"
        val html = MarkdownHtmlEngine.renderBodyHtml(md)

        assertTrue(html.contains("<img src=\"./images/arch.png\" alt=\"System Diagram\""))
        assertTrue(html.contains("<img src=\"https://example.com/photo.jpg\" alt=\"Remote\""))
        assertFalse(html.contains("!<a"))
    }

    @Test
    fun obsidianImageEmbeds_convertProperlyOutsideCodeBlocks() {
        val md = """
            Here is an embed:
            ![[my diagram.png]]
            ![[assets/flow.jpg|360]]

            ```markdown
            ![[keep_literal.png]]
            ```
        """.trimIndent()

        val html = MarkdownHtmlEngine.renderBodyHtml(md)
        assertTrue(html.contains("src=\"my%20diagram.png\""))
        assertTrue(html.contains("src=\"assets/flow.jpg\""))
        assertTrue(html.contains("max-width:360px"))
        assertTrue(html.contains("![[keep_literal.png]]"))
    }

    @Test
    fun gfmTablesTaskListsAndStrikethrough_renderProperly() {
        val md = """
            | Algo | Time |
            | --- | --- |
            | BFS | O(V+E) |

            - [x] Done task
            - [ ] Pending task
            - ~~Deprecated~~
        """.trimIndent()

        val html = MarkdownHtmlEngine.renderBodyHtml(md)
        assertTrue(html.contains("<div class=\"table-wrap\"><table>"))
        assertTrue(html.contains("<th>Algo</th>"))
        assertTrue(html.contains("<td>BFS</td>"))
        assertTrue(html.contains("type=\"checkbox\""))
        assertTrue(html.contains("<del>Deprecated</del>"))
    }

    @Test
    fun buildBaseUrlForNote_encodesParentFoldersUnderRes() {
        assertEquals(
            "https://notes.local/res/",
            MarkdownHtmlEngine.buildBaseUrlForNote("Quick.md")
        )
        assertEquals(
            "https://notes.local/res/CS%20Fundamentals/OS/",
            MarkdownHtmlEngine.buildBaseUrlForNote("CS Fundamentals/OS/Deadlock.md")
        )
    }
}
