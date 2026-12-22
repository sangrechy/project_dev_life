package com.sangrechy.devwidgets.data

import com.sangrechy.devwidgets.data.model.AccountStatus
import com.sangrechy.devwidgets.data.network.DevApiService
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger

/**
 * Blackbox unit test suite exercising [DevApiService] end-to-end through a mocked [OkHttpClient]
 * interceptor without touching external networks.
 */
class DevApiBlackboxTest {

    private fun fakeClient(handler: (Request) -> Response): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain -> handler(chain.request()) }
            .build()
    }

    private fun jsonResponse(
        request: Request,
        body: String,
        code: Int = 200,
        message: String = "OK"
    ): Response {
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(message)
            .body(body.toResponseBody("application/json".toMediaType()))
            .build()
    }

    private fun Request.readBodyUtf8(): String {
        val buffer = Buffer()
        body?.writeTo(buffer)
        return buffer.readUtf8()
    }

    @Test
    fun normalizeToken_stripsAuthPrefixesAndWhitespace() {
        assertEquals("ghp_abc123", DevApiService.normalizeToken("  Bearer ghp_abc123  "))
        assertEquals("ghp_abc123", DevApiService.normalizeToken("bearer ghp_abc123"))
        assertEquals("ghp_abc123", DevApiService.normalizeToken("token ghp_abc123"))
        assertEquals("ghp_abc123", DevApiService.normalizeToken("Token ghp_abc123"))
        assertEquals("ghp_raw", DevApiService.normalizeToken("  ghp_raw  "))
        assertEquals("", DevApiService.normalizeToken("   "))
    }

    @Test
    fun fetchLeetCodeStats_blankUsername_returnsNotConfiguredWithoutNetworkCall() = runBlocking {
        val callCount = AtomicInteger(0)
        val service = DevApiService(
            fakeClient {
                callCount.incrementAndGet()
                fail("Network should not be called for blank username")
                throw AssertionError()
            }
        )

        val stats = service.fetchLeetCodeStats("   ")

        assertEquals(AccountStatus.NOT_CONFIGURED, stats.status)
        assertEquals(0, callCount.get())
    }

    @Test
    fun fetchLeetCodeStats_validUserJson_parsesStatsCalendarSubmissionsAndTags() = runBlocking {
        var capturedRequest: Request? = null
        var capturedBody = ""

        val mockJson = """
        {
          "data": {
            "matchedUser": {
              "username": "coder_pro",
              "submitStatsGlobal": {
                "acSubmissionNum": [
                  { "difficulty": "All", "count": 250 },
                  { "difficulty": "Easy", "count": 120 },
                  { "difficulty": "Medium", "count": 100 },
                  { "difficulty": "Hard", "count": 30 }
                ]
              },
              "submissionCalendar": "{\"1700000000\": 3, \"1700086400\": 5}",
              "tagProblemCounts": {
                "advanced": [
                  { "tagName": "Dynamic Programming", "tagSlug": "dynamic-programming", "problemsSolved": 42 },
                  { "tagName": "Segment Tree", "tagSlug": "segment-tree", "problemsSolved": 0 }
                ],
                "intermediate": [
                  { "tagName": "Hash Table", "tagSlug": "hash-table", "problemsSolved": 65 }
                ],
                "fundamental": [
                  { "tagName": "Array", "tagSlug": "array", "problemsSolved": 110 }
                ]
              }
            },
            "recentAcSubmissionList": [
              { "title": "Two Sum", "titleSlug": "two-sum", "timestamp": 1700000000 }
            ]
          }
        }
        """.trimIndent()

        val service = DevApiService(
            fakeClient { request ->
                capturedRequest = request
                capturedBody = request.readBodyUtf8()
                jsonResponse(request, mockJson)
            }
        )

        val stats = service.fetchLeetCodeStats("  coder_pro  ")

        assertEquals("https://leetcode.com/graphql", capturedRequest?.url.toString())
        assertEquals("POST", capturedRequest?.method)
        assertEquals(
            "coder_pro",
            JSONObject(capturedBody).getJSONObject("variables").getString("username")
        )

        assertEquals(AccountStatus.CONNECTED, stats.status)
        assertEquals("coder_pro", stats.username)
        assertEquals(250, stats.totalSolved)
        assertEquals(120, stats.easySolved)
        assertEquals(100, stats.mediumSolved)
        assertEquals(30, stats.hardSolved)

        assertEquals(2, stats.submissionCalendar.size)
        assertEquals(3, stats.submissionCalendar[1700000000L])
        assertEquals(5, stats.submissionCalendar[1700086400L])

        assertEquals(1, stats.recentSubmissions.size)
        assertEquals("Two Sum", stats.recentSubmissions[0].title)
        assertEquals("two-sum", stats.recentSubmissions[0].titleSlug)
        assertEquals(1700000000L, stats.recentSubmissions[0].timestamp)

        assertEquals(3, stats.topicTags.size)
        assertEquals("Dynamic Programming", stats.topicTags[0].name)
        assertEquals("Advanced", stats.topicTags[0].category)
        assertEquals(42, stats.topicTags[0].solvedCount)
        assertEquals("Hash Table", stats.topicTags[1].name)
        assertEquals("Intermediate", stats.topicTags[1].category)
        assertEquals("Array", stats.topicTags[2].name)
        assertEquals("Fundamental", stats.topicTags[2].category)
    }

    @Test
    fun fetchLeetCodeStats_missingAllDifficulty_fallsBackToDifficultySum() = runBlocking {
        val mockJson = """
        {
          "data": {
            "matchedUser": {
              "username": "sum_user",
              "submitStatsGlobal": {
                "acSubmissionNum": [
                  { "difficulty": "Easy", "count": 10 },
                  { "difficulty": "Medium", "count": 5 },
                  { "difficulty": "Hard", "count": 2 }
                ]
              },
              "submissionCalendar": "{}"
            }
          }
        }
        """.trimIndent()

        val service = DevApiService(fakeClient { req -> jsonResponse(req, mockJson) })
        val stats = service.fetchLeetCodeStats("sum_user")

        assertEquals(AccountStatus.CONNECTED, stats.status)
        assertEquals(17, stats.totalSolved)
        assertEquals(10, stats.easySolved)
        assertEquals(5, stats.mediumSolved)
        assertEquals(2, stats.hardSolved)
    }

    @Test
    fun fetchLeetCodeStats_zeroSolved_retainsZeroWithoutFakeData() = runBlocking {
        val mockJson = """
        {
          "data": {
            "matchedUser": {
              "username": "newbie",
              "submitStatsGlobal": {
                "acSubmissionNum": [
                  { "difficulty": "All", "count": 0 },
                  { "difficulty": "Easy", "count": 0 },
                  { "difficulty": "Medium", "count": 0 },
                  { "difficulty": "Hard", "count": 0 }
                ]
              },
              "submissionCalendar": "{}"
            }
          }
        }
        """.trimIndent()

        val service = DevApiService(fakeClient { req -> jsonResponse(req, mockJson) })
        val stats = service.fetchLeetCodeStats("newbie")

        assertEquals(AccountStatus.CONNECTED, stats.status)
        assertEquals("newbie", stats.username)
        assertEquals(0, stats.totalSolved)
        assertEquals(0, stats.easySolved)
        assertEquals(0, stats.mediumSolved)
        assertEquals(0, stats.hardSolved)
        assertTrue(stats.submissionCalendar.isEmpty())
    }

    @Test
    fun fetchLeetCodeStats_userNotFound_failsGracefully() = runBlocking {
        val mockJson = """
        {
          "data": {
            "matchedUser": null
          }
        }
        """.trimIndent()

        val service = DevApiService(fakeClient { req -> jsonResponse(req, mockJson) })
        val stats = service.fetchLeetCodeStats("ghost_user")

        assertEquals(AccountStatus.FAILED, stats.status)
        assertTrue(stats.statusMessage.contains("ghost_user"))
    }

    @Test
    fun fetchLeetCodeStats_http503_returnsFailedStatus() = runBlocking {
        val service = DevApiService(
            fakeClient { req -> jsonResponse(req, "{}", code = 503, message = "Service Unavailable") }
        )

        val stats = service.fetchLeetCodeStats("coder_pro")

        assertEquals(AccountStatus.FAILED, stats.status)
        assertTrue(stats.statusMessage.contains("HTTP 503"))
    }

    @Test
    fun fetchGitHubStats_authenticatedGraphQL_parsesContributionsLanguagesAndEventSummaries() = runBlocking {
        val graphQlPayload = """
        {
          "data": {
            "user": {
              "login": "sangrechy",
              "name": "Sangrechy",
              "contributionsCollection": {
                "contributionCalendar": {
                  "totalContributions": 420,
                  "weeks": [
                    {
                      "contributionDays": [
                        { "date": "2026-01-15", "contributionCount": 7 },
                        { "date": "2026-01-16", "contributionCount": 0 }
                      ]
                    }
                  ]
                },
                "totalCommitContributions": 300,
                "totalPullRequestContributions": 60,
                "totalIssueContributions": 35,
                "totalPullRequestReviewContributions": 25,
                "restrictedContributionsCount": 0
              },
              "repositories": {
                "nodes": [
                  { "name": "project_dev_life", "isPrivate": false, "primaryLanguage": { "name": "Kotlin" } },
                  { "name": "widgets-core", "isPrivate": true, "primaryLanguage": { "name": "Kotlin" } },
                  { "name": "ml-scripts", "isPrivate": false, "primaryLanguage": { "name": "Python" } }
                ]
              }
            },
            "viewer": { "login": "sangrechy" }
          }
        }
        """.trimIndent()

        val rawEvents = """
        [
          { "type": "PushEvent", "repo": { "name": "sangrechy/project_dev_life" }, "created_at": "2026-01-15T10:00:00Z", "payload": { "commits": [{}, {}, {}] } },
          { "type": "PullRequestEvent", "repo": { "name": "sangrechy/project_dev_life" }, "created_at": "2026-01-15T09:00:00Z", "payload": { "action": "opened" } },
          { "type": "IssuesEvent", "repo": { "name": "sangrechy/project_dev_life" }, "created_at": "2026-01-15T08:00:00Z", "payload": { "action": "closed" } },
          { "type": "WatchEvent", "repo": { "name": "sangrechy/project_dev_life" }, "created_at": "2026-01-15T07:00:00Z", "payload": {} },
          { "type": "ForkEvent", "repo": { "name": "sangrechy/project_dev_life" }, "created_at": "2026-01-15T06:00:00Z", "payload": {} },
          { "type": "CreateEvent", "repo": { "name": "sangrechy/project_dev_life" }, "created_at": "2026-01-15T05:00:00Z", "payload": {} }
        ]
        """.trimIndent()

        val seenAuthHeaders = mutableListOf<String?>()

        val service = DevApiService(
            fakeClient { req ->
                seenAuthHeaders.add(req.header("Authorization"))
                when (req.url.toString()) {
                    "https://api.github.com/graphql" -> jsonResponse(req, graphQlPayload)
                    "https://api.github.com/user/events?per_page=100" -> jsonResponse(req, rawEvents)
                    else -> {
                        fail("Unexpected URL: ${req.url}")
                        throw AssertionError()
                    }
                }
            }
        )

        val stats = service.fetchGitHubStats("sangrechy", "  Bearer ghp_valid_token  ")

        assertTrue(seenAuthHeaders.all { it == "Bearer ghp_valid_token" })
        assertEquals(AccountStatus.CONNECTED, stats.status)
        assertTrue(stats.isAuthenticated)
        assertEquals("sangrechy", stats.username)
        assertEquals(420, stats.totalContributions)
        assertEquals(300, stats.commitsCount)
        assertEquals(60, stats.pullRequestsCount)
        assertEquals(35, stats.issuesCount)
        assertEquals(25, stats.reviewsCount)
        assertEquals(7, stats.contributionDays["2026-01-15"])

        assertEquals(2, stats.topLanguages.size)
        assertEquals("Kotlin", stats.topLanguages[0].name)
        assertEquals(2, stats.topLanguages[0].repoCount)
        assertEquals("#A97BFF", stats.topLanguages[0].colorHex)
        assertEquals("Python", stats.topLanguages[1].name)
        assertEquals(1, stats.topLanguages[1].repoCount)
        assertEquals("#3572A5", stats.topLanguages[1].colorHex)

        assertEquals(6, stats.recentEvents.size)
        assertEquals("project_dev_life", stats.recentEvents[0].repoName)
        assertEquals("Pushed 3 commit(s)", stats.recentEvents[0].actionSummary)
        assertEquals("PR: opened", stats.recentEvents[1].actionSummary)
        assertEquals("Issue: closed", stats.recentEvents[2].actionSummary)
        assertEquals("Starred repo", stats.recentEvents[3].actionSummary)
        assertEquals("Forked repo", stats.recentEvents[4].actionSummary)
        assertEquals("Created branch/tag", stats.recentEvents[5].actionSummary)
    }

    @Test
    fun fetchGitHubStats_unauthorizedToken_failsImmediatelyWithoutFallback() = runBlocking {
        val service = DevApiService(
            fakeClient { req ->
                when (req.url.toString()) {
                    "https://api.github.com/graphql" ->
                        jsonResponse(req, """{"message":"Bad credentials"}""", code = 401, message = "Unauthorized")
                    else -> {
                        fail("Should not call fallback endpoints on HTTP 401: ${req.url}")
                        throw AssertionError()
                    }
                }
            }
        )

        val stats = service.fetchGitHubStats("sangrechy", "ghp_expired")

        assertEquals(AccountStatus.FAILED, stats.status)
        assertFalse(stats.isAuthenticated)
        assertTrue(stats.statusMessage.contains("401"))
    }

    @Test
    fun fetchGitHubStats_graphQl502_fallsBackToAuthenticatedRest() = runBlocking {
        val service = DevApiService(
            fakeClient { req ->
                when (req.url.toString()) {
                    "https://api.github.com/graphql" ->
                        jsonResponse(req, "{}", code = 502, message = "Bad Gateway")
                    "https://api.github.com/users/sangrechy" ->
                        jsonResponse(req, """{"login":"sangrechy"}""")
                    "https://api.github.com/user/events?per_page=100" ->
                        jsonResponse(req, "[]")
                    "https://api.github.com/users/sangrechy/events?per_page=100" ->
                        jsonResponse(req, "[]")
                    "https://api.github.com/users/sangrechy/repos?per_page=50&sort=updated" ->
                        jsonResponse(req, """[{"language":"Kotlin"}]""")
                    "https://github-contributions-api.jogruber.de/v4/sangrechy?y=last" ->
                        jsonResponse(
                            req,
                            """{"total":{"lastYear":100},"contributions":[{"date":"2026-02-01","count":4}]}"""
                        )
                    else -> {
                        fail("Unexpected URL: ${req.url}")
                        throw AssertionError()
                    }
                }
            }
        )

        val stats = service.fetchGitHubStats("sangrechy", "ghp_valid")

        assertEquals(AccountStatus.CONNECTED, stats.status)
        assertTrue(stats.isAuthenticated)
        assertEquals(100, stats.totalContributions)
        assertEquals(70, stats.commitsCount)
        assertEquals(15, stats.pullRequestsCount)
        assertEquals(8, stats.issuesCount)
        assertEquals(7, stats.reviewsCount)
        assertEquals(4, stats.contributionDays["2026-02-01"])
        assertEquals(1, stats.topLanguages.size)
        assertEquals("Kotlin", stats.topLanguages[0].name)
    }

    @Test
    fun fetchGitHubStats_publicZeroContributions_setsCommitsToZeroNotOne() = runBlocking {
        val service = DevApiService(
            fakeClient { req ->
                assertNull("Public requests must not send Authorization header", req.header("Authorization"))
                when (req.url.toString()) {
                    "https://api.github.com/users/inactive_dev" ->
                        jsonResponse(req, """{"login":"inactive_dev"}""")
                    "https://api.github.com/users/inactive_dev/events?per_page=100" ->
                        jsonResponse(req, "[]")
                    "https://api.github.com/users/inactive_dev/repos?per_page=50&sort=updated" ->
                        jsonResponse(req, "[]")
                    "https://github-contributions-api.jogruber.de/v4/inactive_dev?y=last" ->
                        jsonResponse(req, """{"total":{"lastYear":0},"contributions":[]}""")
                    else -> {
                        fail("Unexpected URL: ${req.url}")
                        throw AssertionError()
                    }
                }
            }
        )

        val stats = service.fetchGitHubStats("inactive_dev", "")

        assertEquals(AccountStatus.CONNECTED, stats.status)
        assertFalse(stats.isAuthenticated)
        assertEquals(0, stats.totalContributions)
        assertEquals(0, stats.commitsCount)
        assertEquals(0, stats.pullRequestsCount)
        assertEquals(0, stats.issuesCount)
        assertEquals(0, stats.reviewsCount)
    }

    @Test
    fun fetchGitHubStats_publicUserNotFound_returnsFailedStatus() = runBlocking {
        val service = DevApiService(
            fakeClient { req ->
                when (req.url.toString()) {
                    "https://api.github.com/users/missing_user" ->
                        jsonResponse(req, """{"message":"Not Found"}""", code = 404, message = "Not Found")
                    else -> {
                        fail("Unexpected URL after 404 user check: ${req.url}")
                        throw AssertionError()
                    }
                }
            }
        )

        val stats = service.fetchGitHubStatsPublic("missing_user")

        assertEquals(AccountStatus.FAILED, stats.status)
        assertFalse(stats.isAuthenticated)
        assertTrue(stats.statusMessage.contains("missing_user"))
    }

    @Test
    fun checkForAppUpdate_detectsNewerReleaseAndExtractsApkUrl() = runBlocking {
        val releasePayload = """
        {
          "tag_name": "v2.5.0",
          "name": "Dev Life v2.5.0",
          "body": "Bug fixes and widget improvements",
          "html_url": "https://github.com/sangrechy/project_dev_life/releases/tag/v2.5.0",
          "assets": [
            { "name": "checksums.txt", "browser_download_url": "https://example.com/checksums.txt" },
            { "name": "dev-life-v2.5.0.apk", "browser_download_url": "https://example.com/dev-life-v2.5.0.apk" }
          ]
        }
        """.trimIndent()

        val service = DevApiService(fakeClient { req -> jsonResponse(req, releasePayload) })

        val newer = service.checkForAppUpdate("2.4.0")
        assertTrue(newer.hasUpdate)
        assertEquals("v2.5.0", newer.latestVersion)
        assertEquals("https://example.com/dev-life-v2.5.0.apk", newer.downloadUrl)
        assertNull(newer.error)

        val same = service.checkForAppUpdate("v2.5.0")
        assertFalse(same.hasUpdate)

        val ahead = service.checkForAppUpdate("2.6.0")
        assertFalse(ahead.hasUpdate)
    }

    @Test
    fun checkForAppUpdate_rateLimited_returnsHelpfulError() = runBlocking {
        val service = DevApiService(
            fakeClient { req -> jsonResponse(req, "{}", code = 403, message = "Forbidden") }
        )

        val info = service.checkForAppUpdate("2.4.0")

        assertFalse(info.hasUpdate)
        assertTrue(info.error?.contains("rate limit", ignoreCase = true) == true)
    }
}
