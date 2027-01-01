package com.starnet6000.launcher.data

import android.util.Xml
import androidx.compose.ui.graphics.Color
import com.starnet6000.launcher.model.EpgMediaType
import com.starnet6000.launcher.model.FootballLeague
import com.starnet6000.launcher.model.MatchItem
import com.starnet6000.launcher.model.MovieGuideItem
import com.starnet6000.launcher.model.SatelliteOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedInputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.zip.GZIPInputStream

class EpgAndSportsRepository {

    private data class ClubAlias(
        val clubId: String,
        val nameAr: String,
        val color: Color
    )

    private val knownClubAliases: Map<String, ClubAlias> = mapOf(
        "al ahly" to ClubAlias("ahly", "الأهلي", Color(0xFFDC2626)),
        "zamalek" to ClubAlias("zamalek", "الزمالك", Color(0xFF991B1B)),
        "pyramids" to ClubAlias("pyramids", "بيراميدز", Color(0xFF1D4ED8)),
        "ceramica" to ClubAlias("ceramica", "سيراميكا كليوباترا", Color(0xFFB45309)),
        "petrojet" to ClubAlias("petrojet", "بتروجت", Color(0xFF1E40AF)),
        "al masry" to ClubAlias("masry", "المصري", Color(0xFF16A34A)),
        "al hilal" to ClubAlias("hilal", "الهلال", Color(0xFF1D4ED8)),
        "al nassr" to ClubAlias("nassr", "النصر", Color(0xFFEAB308)),
        "al ahli" to ClubAlias("ahli_sa", "الأهلي السعودي", Color(0xFF10B981)),
        "al ittihad" to ClubAlias("ittihad_sa", "الاتحاد", Color(0xFFEAB308)),
        "al fateh" to ClubAlias("fateh", "الفتح", Color(0xFF16A34A)),
        "abha" to ClubAlias("abha", "أبها", Color(0xFF0284C7)),
        "neom" to ClubAlias("neom", "نيوم", Color(0xFFEA580C)),
        "leeds" to ClubAlias("leeds", "ليدز يونايتد", Color(0xFFF59E0B)),
        "everton" to ClubAlias("eve", "إيفرتون", Color(0xFF1D4ED8)),
        "liverpool" to ClubAlias("lfc", "ليفربول", Color(0xFFB91C1C)),
        "arsenal" to ClubAlias("ars", "آرسنال", Color(0xFFEF4444)),
        "real madrid" to ClubAlias("rma", "ريال مدريد", Color(0xFF1E3A8A)),
        "barcelona" to ClubAlias("bar", "برشلونة", Color(0xFF1D4ED8)),
        "bayern" to ClubAlias("bayern", "بايرن ميونخ", Color(0xFFDC2626)),
        "inter" to ClubAlias("int", "إنتر ميلان", Color(0xFF1D4ED8)),
        "ac milan" to ClubAlias("acm", "ميلان", Color(0xFFDC2626)),
        "paris saint" to ClubAlias("psg", "باريس سان جيرمان", Color(0xFF1E3A8A))
    )

    private fun resolveClub(rawName: String, fallbackColor: Color): ClubAlias {
        val lower = rawName.lowercase(Locale.ROOT)
        val matched = knownClubAliases.entries.firstOrNull { lower.contains(it.key) }?.value
        return matched ?: ClubAlias(
            clubId = lower.replace(Regex("[^a-z0-9]+"), "_").trim('_'),
            nameAr = rawName,
            color = fallbackColor
        )
    }

    /**
     * Fetches REAL today's matches in parallel across all selected leagues from ESPN Scoreboard API,
     * converting UTC kickoff timestamps accurately into the receiver's local timezone (e.g., Cairo EET),
     * loading real 500px PNG team logos, and translating major clubs into Arabic.
     */
    suspend fun fetchLiveMatches(selectedLeagues: Set<FootballLeague>): List<MatchItem> =
        withContext(Dispatchers.IO) {
            val todayParam = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
            val uniqueSlugs = selectedLeagues.distinctBy { it.espnSlug }

            val liveList = coroutineScope {
                uniqueSlugs.map { league ->
                    async { fetchLeagueMatches(league, todayParam) }
                }.awaitAll().flatten()
            }

            if (liveList.isNotEmpty()) {
                liveList
            } else {
                StbContentFeed.curatedMatches.filter { it.leagueOption in selectedLeagues }
                    .ifEmpty { StbContentFeed.curatedMatches }
            }
        }

    private fun fetchLeagueMatches(league: FootballLeague, dateParam: String): List<MatchItem> {
        val results = mutableListOf<MatchItem>()
        val url = "https://site.api.espn.com/apis/site/v2/sports/soccer/${league.espnSlug}/scoreboard?dates=$dateParam"
        val jsonText = httpGetText(url, timeoutMs = 6_000) ?: return results
        val nowMs = System.currentTimeMillis()
        val localClockFmt = SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = TimeZone.getDefault() }

        runCatching {
            val root = JSONObject(jsonText)
            val events = root.optJSONArray("events") ?: return@runCatching
            for (i in 0 until events.length().coerceAtMost(10)) {
                val ev = events.getJSONObject(i)
                val comp = ev.optJSONArray("competitions")?.optJSONObject(0) ?: continue
                val competitors = comp.optJSONArray("competitors") ?: continue
                if (competitors.length() < 2) continue

                val homeObj = competitors.getJSONObject(0)
                val awayObj = competitors.getJSONObject(1)
                val homeTeamObj = homeObj.getJSONObject("team")
                val awayTeamObj = awayObj.getJSONObject("team")

                val rawHome = homeTeamObj.optString("shortDisplayName", homeTeamObj.optString("displayName"))
                val rawAway = awayTeamObj.optString("shortDisplayName", awayTeamObj.optString("displayName"))
                val homeResolved = resolveClub(rawHome, league.accentColor)
                val awayResolved = resolveClub(rawAway, Color(0xFF0284C7))

                val statusObj = ev.optJSONObject("status")
                val statusType = statusObj?.optJSONObject("type")
                val stateStr = statusType?.optString("state").orEmpty()
                val shortDetail = statusType?.optString("shortDetail").orEmpty()
                val kickoffMs = parseIsoUtcMillis(ev.optString("date"))

                val homeScore = homeObj.optString("score", "0")
                val awayScore = awayObj.optString("score", "0")

                val (scoreOrTime, flipL, flipR, statusAr) = if (stateStr == "pre") {
                    val localTime = if (kickoffMs != null) localClockFmt.format(Date(kickoffMs)) else "20:00"
                    val parts = localTime.split(":")
                    val remainLabel = if (kickoffMs != null && kickoffMs > nowMs) {
                        val diffMin = ((kickoffMs - nowMs) / 60_000L).coerceAtLeast(1L)
                        val hrs = diffMin / 60
                        val mins = diffMin % 60
                        if (hrs > 0) String.format(Locale.US, "بعد %d:%02d ساعة", hrs, mins) else "بعد $mins دقيقة"
                    } else {
                        "اليوم"
                    }
                    Quad(localTime, parts.getOrElse(0) { "20" }, parts.getOrElse(1) { "00" }, remainLabel)
                } else if (stateStr == "in") {
                    Quad("$homeScore - $awayScore", homeScore, awayScore, "مباشر • $shortDetail")
                } else {
                    Quad("$homeScore - $awayScore", homeScore, awayScore, "انتهت")
                }

                val hLogo = homeTeamObj.optString("logo").takeIf { it.startsWith("http") }
                    ?: homeTeamObj.optString("id").takeIf { it.isNotBlank() }?.let { "https://a.espncdn.com/i/teamlogos/soccer/500/$it.png" }
                val aLogo = awayTeamObj.optString("logo").takeIf { it.startsWith("http") }
                    ?: awayTeamObj.optString("id").takeIf { it.isNotBlank() }?.let { "https://a.espncdn.com/i/teamlogos/soccer/500/$it.png" }

                results.add(
                    MatchItem(
                        id = "live_${league.id}_${ev.optString("id", i.toString())}",
                        leagueOption = league,
                        homeClubId = homeResolved.clubId,
                        awayClubId = awayResolved.clubId,
                        homeTeam = homeResolved.nameAr,
                        awayTeam = awayResolved.nameAr,
                        homeLogoUrl = hLogo,
                        awayLogoUrl = aLogo,
                        scoreOrTime = scoreOrTime,
                        flipLeft = flipL,
                        flipRight = flipR,
                        statusLabel = statusAr,
                        league = league.nameAr,
                        channel = league.defaultBroadcastChannel,
                        satelliteAr = league.defaultSatAr,
                        homeColor = homeResolved.color,
                        awayColor = awayResolved.color
                    )
                )
            }
        }
        return results
    }

    private data class Quad(val scoreOrTime: String, val flipL: String, val flipR: String, val statusAr: String)

    /**
     * Fetches live XMLTV EPG filtered to CURRENTLY AIRING ("يُعرض الآن") and UPCOMING TONIGHT ("لاحقاً"),
     * then enriches missing posters via TMDB (if key set) OR 100% FREE Apple iTunes Movie Search + TVMaze!
     */
    suspend fun fetchEpgAndPosters(
        selectedSatellites: Set<SatelliteOption>,
        customXmltvUrl: String,
        tmdbApiKey: String
    ): List<MovieGuideItem> = withContext(Dispatchers.IO) {
        val parsedItems = mutableListOf<MovieGuideItem>()

        if (customXmltvUrl.startsWith("http")) {
            val primarySat = selectedSatellites.firstOrNull() ?: SatelliteOption.NILESAT
            parsedItems += parseXmltvFeed(customXmltvUrl, primarySat, maxItems = 20)
        } else {
            val targets = selectedSatellites.take(3)
            val fetched = coroutineScope {
                targets.map { sat ->
                    async { parseXmltvFeed(sat.defaultEpgUrl, sat, maxItems = 8) }
                }.awaitAll().flatten()
            }
            parsedItems += fetched
        }

        // Enrich real posters in parallel (up to 12 items) using TMDB -> Free iTunes Movies -> Free TVMaze
        val enriched = coroutineScope {
            parsedItems.mapIndexed { idx, item ->
                async {
                    if (item.posterUrl != null || idx >= 12) item
                    else item.copy(posterUrl = lookupPosterUrl(item.title, item.mediaType, tmdbApiKey))
                }
            }.awaitAll()
        }

        val curatedFiltered = StbContentFeed.curatedEpgGuide.filter { it.satelliteOption in selectedSatellites }
        if (enriched.isNotEmpty()) {
            (enriched + curatedFiltered).distinctBy { "${it.title}_${it.channel}" }
        } else {
            curatedFiltered.ifEmpty { StbContentFeed.curatedEpgGuide }
        }
    }

    private fun parseXmltvFeed(
        urlStr: String,
        satellite: SatelliteOption,
        maxItems: Int
    ): List<MovieGuideItem> {
        val results = mutableListOf<MovieGuideItem>()
        val nowMs = System.currentTimeMillis()
        val windowEndMs = nowMs + 10L * 60L * 60L * 1000L // Next 10 hours
        val localClockFmt = SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = TimeZone.getDefault() }

        var conn: HttpURLConnection? = null
        try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 7_000
                readTimeout = 15_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "StarNet6000Launcher/2.0")
            }
            if (conn.responseCode !in 200..299) return emptyList()

            val rawStream: InputStream = BufferedInputStream(conn.inputStream, 32 * 1024)
            val stream = if (urlStr.endsWith(".gz", ignoreCase = true)) GZIPInputStream(rawStream) else rawStream

            stream.use { input ->
                val parser = Xml.newPullParser()
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                parser.setInput(input, null)

                val channelNames = mutableMapOf<String, String>()
                var event = parser.eventType
                var curChannelId: String? = null
                var curProgChannel: String? = null
                var curProgStart: String? = null
                var curProgStop: String? = null
                var curTitle: String? = null
                var curDesc: String? = null
                var curCategory: String? = null
                var curIcon: String? = null
                var scannedProgrammes = 0

                while (event != XmlPullParser.END_DOCUMENT && results.size < maxItems && scannedProgrammes < 4000) {
                    when (event) {
                        XmlPullParser.START_TAG -> {
                            when (parser.name) {
                                "channel" -> curChannelId = parser.getAttributeValue(null, "id")
                                "display-name" -> if (curChannelId != null) {
                                    val name = parser.nextText().trim()
                                    if (name.isNotEmpty() && !channelNames.containsKey(curChannelId)) {
                                        channelNames[curChannelId] = name
                                    }
                                }
                                "programme" -> {
                                    scannedProgrammes++
                                    curProgChannel = parser.getAttributeValue(null, "channel")
                                    curProgStart = parser.getAttributeValue(null, "start")
                                    curProgStop = parser.getAttributeValue(null, "stop")
                                    curTitle = null
                                    curDesc = null
                                    curCategory = null
                                    curIcon = null
                                }
                                "title" -> if (curProgChannel != null && curTitle == null) curTitle = parser.nextText().trim()
                                "desc" -> if (curProgChannel != null && curDesc == null) curDesc = parser.nextText().trim()
                                "category" -> if (curProgChannel != null && curCategory == null) curCategory = parser.nextText().trim()
                                "icon" -> if (curProgChannel != null && curIcon == null) curIcon = parser.getAttributeValue(null, "src")
                            }
                        }
                        XmlPullParser.END_TAG -> {
                            if (parser.name == "channel") {
                                curChannelId = null
                            } else if (parser.name == "programme" && curProgChannel != null) {
                                val title = curTitle?.takeIf { it.isNotBlank() }
                                val startMs = parseXmltvMillis(curProgStart)
                                val stopMs = parseXmltvMillis(curProgStop)

                                val isRelevantTime = if (startMs != null && stopMs != null) {
                                    stopMs > nowMs && startMs <= windowEndMs
                                } else {
                                    true
                                }

                                if (title != null && isRelevantTime) {
                                    val chName = channelNames[curProgChannel] ?: curProgChannel
                                    val mediaType = classifyEpgType(curCategory, title, curDesc)
                                    val isLive = startMs != null && stopMs != null && startMs <= nowMs && stopMs >= nowMs
                                    val startStr = if (startMs != null) localClockFmt.format(Date(startMs)) else formatXmltvTime(curProgStart)
                                    val stopStr = if (stopMs != null) localClockFmt.format(Date(stopMs)) else formatXmltvTime(curProgStop)
                                    val statusText = when {
                                        isLive && stopMs != null -> {
                                            val remMin = ((stopMs - nowMs) / 60_000L).coerceAtLeast(1L)
                                            "يُعرض الآن، متبقٍ $remMin دقيقة"
                                        }
                                        startMs != null && startMs > nowMs -> {
                                            val diffMin = ((startMs - nowMs) / 60_000L).coerceAtLeast(1L)
                                            val h = diffMin / 60
                                            val m = diffMin % 60
                                            if (h > 0) "يبدأ بعد $h ساعة و$m دقيقة" else "يبدأ بعد $m دقيقة"
                                        }
                                        else -> "يُعرض اليوم على $chName"
                                    }
                                    val tagAr = when (mediaType) {
                                        EpgMediaType.MOVIE -> "فيلم"
                                        EpgMediaType.SERIES -> "مسلسل"
                                        EpgMediaType.SHOW -> "برنامج"
                                        EpgMediaType.ALL -> "عرض"
                                    }
                                    results.add(
                                        MovieGuideItem(
                                            id = "xml_${satellite.id}_${results.size}",
                                            title = title,
                                            mediaType = mediaType,
                                            metaAr = "$tagAr • $chName",
                                            metaEn = chName,
                                            plotAr = curDesc?.takeIf { it.isNotBlank() } ?: "$tagAr يُعرض على قناة $chName",
                                            time = startStr,
                                            endTime = stopStr,
                                            statusAr = statusText,
                                            isLiveNow = isLive,
                                            channel = chName,
                                            satelliteOption = satellite,
                                            satellite = satellite.nameAr,
                                            tag = tagAr,
                                            posterUrl = curIcon?.takeIf { it.startsWith("http") },
                                            colorStart = if (isLive) Color(0xFFB91C1C) else Color(0xFF1D4ED8),
                                            colorEnd = Color(0xFF0F172A)
                                        )
                                    )
                                }
                                curProgChannel = null
                            }
                        }
                    }
                    event = parser.next()
                }
            }
        } catch (_: Exception) {
            // graceful fallback
        } finally {
            conn?.disconnect()
        }
        return results
    }

    /**
     * Real Poster Lookup:
     * 1) TMDB API (if user provided an API key — returns Arabic posters)
     * 2) Apple iTunes Movie/TV Search API (100% FREE, NO KEY — returns 600x600 real cinema posters!)
     * 3) TVMaze Search API (100% FREE, NO KEY — great for TV series & shows!)
     */
    private fun lookupPosterUrl(title: String, mediaType: EpgMediaType, tmdbApiKey: String): String? {
        val cleanTitle = title.replace(Regex("\\(\\d{4}\\)"), "").trim()
        val encoded = runCatching { URLEncoder.encode(cleanTitle, "UTF-8") }.getOrNull() ?: return null

        if (tmdbApiKey.isNotBlank()) {
            val tmdbUrl = "https://api.themoviedb.org/3/search/multi?api_key=$tmdbApiKey&language=ar&query=$encoded"
            val json = httpGetText(tmdbUrl, timeoutMs = 4_000)
            if (json != null) {
                val posterPath = runCatching {
                    val arr = JSONObject(json).optJSONArray("results")
                    if (arr != null && arr.length() > 0) {
                        arr.getJSONObject(0).optString("poster_path").takeIf { it.startsWith("/") }
                    } else null
                }.getOrNull()
                if (posterPath != null) return "https://image.tmdb.org/t/p/w500$posterPath"
            }
        }

        // Free no-key iTunes Movie / TV artwork lookup
        val itunesMedia = if (mediaType == EpgMediaType.SERIES) "tvShow" else "movie"
        val itunesUrl = "https://itunes.apple.com/search?term=$encoded&media=$itunesMedia&limit=1"
        val itunesJson = httpGetText(itunesUrl, timeoutMs = 3_500)
        if (itunesJson != null) {
            val art = runCatching {
                val arr = JSONObject(itunesJson).optJSONArray("results")
                if (arr != null && arr.length() > 0) {
                    arr.getJSONObject(0).optString("artworkUrl100")
                        .takeIf { it.startsWith("http") }
                        ?.replace("100x100bb", "600x600bb")
                } else null
            }.getOrNull()
            if (art != null) return art
        }

        // Free no-key TVMaze lookup
        val mazeUrl = "https://api.tvmaze.com/singlesearch/shows?q=$encoded"
        val mazeJson = httpGetText(mazeUrl, timeoutMs = 3_500)
        if (mazeJson != null) {
            return runCatching {
                JSONObject(mazeJson).optJSONObject("image")?.optString("medium")?.takeIf { it.startsWith("http") }
            }.getOrNull()
        }
        return null
    }

    private fun parseIsoUtcMillis(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        val patterns = listOf("yyyy-MM-dd'T'HH:mm'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")
        for (p in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(p, Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }.parse(raw)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    private fun parseXmltvMillis(raw: String?): Long? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()
        val patterns = listOf("yyyyMMddHHmmss Z", "yyyyMMddHHmmssZ", "yyyyMMddHHmmss")
        for (p in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(p, Locale.US).parse(trimmed)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    private fun classifyEpgType(category: String?, title: String, desc: String?): EpgMediaType {
        val combined = "${category.orEmpty()} $title ${desc.orEmpty()}".lowercase(Locale.ROOT)
        return when {
            listOf("movie", "film", "فيلم", "cinema", "سينما").any { combined.contains(it) } -> EpgMediaType.MOVIE
            listOf("series", "episode", "مسلسل", "drama", "دراما", "season", "حلقة").any { combined.contains(it) } -> EpgMediaType.SERIES
            else -> EpgMediaType.SHOW
        }
    }

    private fun formatXmltvTime(raw: String?): String {
        if (raw == null || raw.length < 12) return "20:00"
        return "${raw.substring(8, 10)}:${raw.substring(10, 12)}"
    }

    private fun httpGetText(urlStr: String, timeoutMs: Int): String? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                requestMethod = "GET"
                setRequestProperty("User-Agent", "StarNet6000Launcher/2.0")
            }
            if (conn.responseCode in 200..299) conn.inputStream.bufferedReader().use { it.readText() } else null
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
