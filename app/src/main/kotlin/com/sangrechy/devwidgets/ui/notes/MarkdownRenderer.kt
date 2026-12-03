package com.sangrechy.devwidgets.ui.notes

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.MotionEvent
import android.webkit.MimeTypeMap
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import org.commonmark.ext.autolink.AutolinkExtension
import org.commonmark.ext.gfm.strikethrough.StrikethroughExtension
import org.commonmark.ext.gfm.tables.TablesExtension
import org.commonmark.ext.task.list.items.TaskListItemsExtension
import org.commonmark.parser.Parser
import org.commonmark.renderer.html.HtmlRenderer
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.net.URLEncoder
import java.util.Locale

/**
 * Full CommonMark + GitHub-Flavored Markdown (GFM) renderer supporting:
 * - Headings, nested lists, blockquotes, horizontal rules, inline & fenced code blocks
 * - GFM tables, strikethrough, task checkboxes (- [x] / - [ ]), autolinks
 * - Standard Markdown images (![alt](src)), HTML <img>, and Obsidian embeds (![[img.png]] / ![[img.png|400]])
 * - Relative repo images resolved locally or downloaded on-demand via authenticated GitHub API
 */
object MarkdownHtmlEngine {

    private val extensions = listOf(
        TablesExtension.create(),
        StrikethroughExtension.create(),
        TaskListItemsExtension.create(),
        AutolinkExtension.create()
    )

    private val parser: Parser = Parser.builder()
        .extensions(extensions)
        .build()

    private val renderer: HtmlRenderer = HtmlRenderer.builder()
        .extensions(extensions)
        .escapeHtml(false)
        .percentEncodeUrls(false)
        .build()

    private val obsidianImageRegex = Regex("!\\[\\[([^\\]|]+?)(?:\\|([^\\]]+))?]]")
    private val imageExtRegex = Regex("\\.(png|jpe?g|gif|webp|svg|bmp|ico|avif)$", RegexOption.IGNORE_CASE)

    /**
     * Converts Obsidian `![[file.png]]` or `![[file.png|400]]` embeds into standard Markdown/HTML
     * while leaving fenced code blocks untouched.
     */
    fun preprocessObsidianEmbeds(markdown: String): String {
        val lines = markdown.replace("\r\n", "\n").split("\n")
        val out = StringBuilder(markdown.length + 64)
        var inFence = false
        for (i in lines.indices) {
            val line = lines[i]
            val trimmed = line.trimStart()
            if (trimmed.startsWith("```") || trimmed.startsWith("~~~")) {
                inFence = !inFence
                out.append(line)
            } else if (inFence) {
                out.append(line)
            } else {
                val transformed = obsidianImageRegex.replace(line) { match ->
                    val rawTarget = match.groupValues[1].trim()
                    val modifier = match.groupValues[2].trim()
                    val encodedTarget = encodePathSegments(rawTarget)
                    if (imageExtRegex.containsMatchIn(rawTarget)) {
                        val widthPx = modifier.substringBefore('x').toIntOrNull()
                        val alt = rawTarget.substringAfterLast('/')
                        if (widthPx != null && widthPx > 0) {
                            "<img src=\"$encodedTarget\" alt=\"${escapeAttr(alt)}\" style=\"max-width:${widthPx}px;\" />"
                        } else {
                            "![${alt}]($encodedTarget)"
                        }
                    } else {
                        match.value
                    }
                }
                out.append(transformed)
            }
            if (i < lines.lastIndex) out.append('\n')
        }
        return out.toString()
    }

    fun renderBodyHtml(markdown: String): String {
        val preprocessed = preprocessObsidianEmbeds(markdown)
        val document = parser.parse(preprocessed)
        val rawHtml = renderer.render(document)
        // Wrap tables in horizontally scrollable containers so wide tables never clip or break layout
        return rawHtml
            .replace("<table>", "<div class=\"table-wrap\"><table>")
            .replace("</table>", "</table></div>")
    }

    fun renderFullDarkHtml(markdown: String): String {
        val bodyHtml = renderBodyHtml(markdown)
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
            <meta charset="UTF-8"/>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=4.0, user-scalable=yes"/>
            <style>
              * { box-sizing: border-box; }
              html, body {
                margin: 0;
                padding: 0;
                background: #111318;
                color: #E2E2E9;
                font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
                font-size: 15px;
                line-height: 1.7;
                word-wrap: break-word;
                overflow-wrap: anywhere;
                -webkit-font-smoothing: antialiased;
              }
              body {
                padding: 18px 20px 56px 20px;
              }
              h1, h2, h3, h4, h5, h6 {
                color: #F1F3F9;
                font-weight: 500;
                line-height: 1.32;
                margin-top: 24px;
                margin-bottom: 10px;
              }
              h1 { font-size: 24px; border-bottom: 1px solid #282A2F; padding-bottom: 8px; }
              h2 { font-size: 19.5px; border-bottom: 1px solid #22252A; padding-bottom: 6px; }
              h3 { font-size: 17px; color: #A8C7FA; }
              h4 { font-size: 15.5px; color: #D3E3FD; }
              p { margin: 10px 0; }
              a { color: #A8C7FA; text-decoration: none; border-bottom: 1px solid rgba(168,199,250,0.35); }
              strong { color: #FFFFFF; font-weight: 600; }
              em { color: #DAE2F9; }
              del { color: #8E9099; }
              ul, ol { padding-left: 24px; margin: 10px 0; }
              li { margin: 5px 0; }
              li > ul, li > ol { margin: 4px 0; }
              input[type="checkbox"] {
                accent-color: #81C995;
                width: 16px;
                height: 16px;
                margin-right: 6px;
                vertical-align: middle;
              }
              code {
                background: #282A2F;
                color: #D3E3FD;
                padding: 2px 6px;
                border-radius: 6px;
                font-family: ui-monospace, 'Cascadia Code', 'Fira Code', Menlo, monospace;
                font-size: 13px;
              }
              pre {
                background: #191C20;
                border-radius: 16px;
                padding: 14px 16px;
                overflow-x: auto;
                -webkit-overflow-scrolling: touch;
                margin: 14px 0;
              }
              pre code {
                background: transparent;
                color: #E2E2E9;
                padding: 0;
                font-size: 13px;
                line-height: 1.55;
                white-space: pre;
                word-wrap: normal;
                overflow-wrap: normal;
              }
              blockquote {
                border-left: 3.5px solid #A8C7FA;
                margin: 14px 0;
                padding: 10px 14px;
                color: #C4C6D0;
                background: #191C20;
                border-radius: 0 12px 12px 0;
              }
              blockquote p { margin: 4px 0; }
              hr {
                border: none;
                border-top: 1px solid #282A2F;
                margin: 22px 0;
              }
              img {
                display: block;
                max-width: 100%;
                height: auto;
                margin: 16px auto;
                border-radius: 16px;
                background: #191C20;
              }
              .table-wrap {
                width: 100%;
                overflow-x: auto;
                -webkit-overflow-scrolling: touch;
                margin: 14px 0;
                border-radius: 12px;
                background: #191C20;
              }
              table {
                border-collapse: collapse;
                width: 100%;
                min-width: 320px;
                font-size: 13.5px;
              }
              th, td {
                padding: 10px 12px;
                border-bottom: 1px solid #282A2F;
                text-align: left;
              }
              tr:last-child td { border-bottom: none; }
              thead th {
                background: #1D2024;
                color: #E2E2E9;
                font-weight: 600;
              }
              kbd {
                background: #282A2F;
                border-radius: 6px;
                padding: 2px 6px;
                font-size: 12px;
                font-family: monospace;
              }
            </style>
            </head>
            <body>$bodyHtml</body>
            </html>
        """.trimIndent()
    }

    fun buildBaseUrlForNote(relativeNotePath: String): String {
        val parent = relativeNotePath.trim('/').substringBeforeLast('/', "")
        return if (parent.isBlank()) {
            "https://notes.local/res/"
        } else {
            "https://notes.local/res/${encodePathSegments(parent)}/"
        }
    }

    private fun encodePathSegments(path: String): String {
        return path.split('/').joinToString("/") { seg ->
            if (seg == "." || seg == ".." || seg.isEmpty()) seg
            else URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
        }
    }

    private fun escapeAttr(text: String): String = text
        .replace("&", "&amp;")
        .replace("\"", "&quot;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}

/**
 * WebView subclass that cleanly claims touch events so scrolling, horizontal table/code panning,
 * and pinch-to-zoom never get stolen by parent Compose containers.
 */
class TouchFriendlyWebView(context: Context) : WebView(context) {
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        when (event?.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_POINTER_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        return super.onTouchEvent(event)
    }
}

@Composable
fun FullPageMarkdownWebView(
    markdown: String,
    relativeNotePath: String,
    onResolveLocalAsset: (String) -> File?,
    onFetchAuthenticatedUrl: (String) -> Pair<String, ByteArray>?,
    modifier: Modifier = Modifier
) {
    val html = remember(markdown) { MarkdownHtmlEngine.renderFullDarkHtml(markdown) }
    val baseUrl = remember(relativeNotePath) { MarkdownHtmlEngine.buildBaseUrlForNote(relativeNotePath) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            TouchFriendlyWebView(ctx).apply {
                setBackgroundColor(android.graphics.Color.parseColor("#111318"))
                isVerticalScrollBarEnabled = true
                isHorizontalScrollBarEnabled = false
                settings.apply {
                    javaScriptEnabled = false
                    allowFileAccess = false
                    allowContentAccess = false
                    loadsImagesAutomatically = true
                    blockNetworkImage = false
                    builtInZoomControls = true
                    displayZoomControls = false
                    useWideViewPort = false
                    loadWithOverviewMode = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    cacheMode = WebSettings.LOAD_DEFAULT
                }
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                        val url = request?.url?.toString() ?: return false
                        if (url.startsWith("http://") || url.startsWith("https://")) {
                            if (request.url.host == "notes.local") return false
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                ctx.startActivity(intent)
                            }
                            return true
                        }
                        return false
                    }

                    override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                        val uri = request?.url ?: return null
                        val host = uri.host.orEmpty().lowercase(Locale.US)

                        if (host == "notes.local") {
                            val reqPath = uri.path.orEmpty().trimStart('/')
                            val file = onResolveLocalAsset(reqPath) ?: return null
                            val mime = guessMimeType(file.name)
                            return runCatching {
                                WebResourceResponse(mime, null, FileInputStream(file))
                            }.getOrNull()
                        }

                        if (host == "github.com" || host == "raw.githubusercontent.com" || host == "user-images.githubusercontent.com") {
                            val fetched = onFetchAuthenticatedUrl(uri.toString())
                            if (fetched != null) {
                                val (mime, bytes) = fetched
                                val resolvedMime = if (mime == "application/octet-stream") {
                                    guessMimeType(uri.lastPathSegment.orEmpty())
                                } else mime
                                return WebResourceResponse(resolvedMime, null, ByteArrayInputStream(bytes))
                            }
                        }

                        return super.shouldInterceptRequest(view, request)
                    }
                }
            }
        },
        update = { webView ->
            val currentTag = webView.tag as? Pair<*, *>
            if (currentTag?.first != baseUrl || currentTag.second != html) {
                webView.tag = baseUrl to html
                webView.loadDataWithBaseURL(baseUrl, html, "text/html", "UTF-8", null)
            }
        }
    )
}

private fun guessMimeType(filename: String): String {
    val ext = filename.substringAfterLast('.', "").lowercase(Locale.US)
    return when (ext) {
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "webp" -> "image/webp"
        "gif" -> "image/gif"
        "svg" -> "image/svg+xml"
        "bmp" -> "image/bmp"
        "ico" -> "image/x-icon"
        "avif" -> "image/avif"
        "pdf" -> "application/pdf"
        else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
    }
}
