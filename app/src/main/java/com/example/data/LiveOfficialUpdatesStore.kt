package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.liveOfficialUpdatesDataStore by preferencesDataStore(
    name = "tarapur_live_official_updates_cache"
)

enum class AutoLiveUpdateCategory(
    val id: String,
    val label: String,
    val hindiLabel: String
) {
    TARAPUR_MUNGER("tarapur_munger", "Tarapur & Munger", "तारापुर व मुंगेर"),
    LAND_BHUMI("land_bhumi", "Jameen / Bhumi", "बिहार भूमि व सर्वे"),
    SCHOLARSHIP("scholarship", "Scholarship", "छात्रवृत्ति"),
    MUNGER_UNIVERSITY("munger_university", "Munger Univ", "मुंगेर विश्वविद्यालय"),
    SARKARI_BHARTI("sarkari_bharti", "Sarkari Bharti", "सरकारी भर्ती"),
    SARKARI_YOJANA("sarkari_yojana", "Sarkari Yojana", "सरकारी योजना");

    companion object {
        fun fromId(raw: String?): AutoLiveUpdateCategory {
            val cleaned = raw?.trim()?.lowercase().orEmpty()
            return entries.firstOrNull {
                it.id.equals(cleaned, ignoreCase = true) ||
                    it.name.equals(cleaned, ignoreCase = true)
            } ?: when {
                "tarapur" in cleaned || "munger_nic" in cleaned || "nagar" in cleaned || "civic" in cleaned -> TARAPUR_MUNGER
                "land" in cleaned || "bhumi" in cleaned || "bhu" in cleaned || "survey" in cleaned || "parimarjan" in cleaned || "jameen" in cleaned -> LAND_BHUMI
                "scholar" in cleaned || "pms" in cleaned || "medha" in cleaned -> SCHOLARSHIP
                "univ" in cleaned || "umis" in cleaned || "college" in cleaned -> MUNGER_UNIVERSITY
                "bharti" in cleaned || "job" in cleaned || "bpsc" in cleaned || "bssc" in cleaned || "btsc" in cleaned || "csbc" in cleaned -> SARKARI_BHARTI
                else -> SARKARI_YOJANA
            }
        }
    }
}

data class LiveOfficialUpdateItem(
    val id: String,
    val category: AutoLiveUpdateCategory,
    val titleHindi: String,
    val summaryHindi: String,
    val statusOrDateBadge: String,
    val sourceLabel: String,
    val sourceDomain: String,
    val sourceUrl: String,
    val extraSources: List<GroundedWebSource> = emptyList(),
    val isUrgent: Boolean = false
)

data class CachedLiveUpdatesBundle(
    val items: List<LiveOfficialUpdateItem>,
    val fetchedAtMillis: Long,
    val usedLiveGoogleSearch: Boolean,
    val searchQueries: List<String> = emptyList()
) {
    fun isFresh(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (fetchedAtMillis <= 0L || items.isEmpty()) return false
        return (nowMillis - fetchedAtMillis) in 0L until LiveOfficialUpdatesCacheStore.CACHE_TTL_MS
    }

    fun formattedLastUpdatedTime(): String {
        if (fetchedAtMillis <= 0L) return "Verified Portals"
        val nowCal = Calendar.getInstance()
        val fetchedCal = Calendar.getInstance().apply { timeInMillis = fetchedAtMillis }
        val sameDay = nowCal.get(Calendar.YEAR) == fetchedCal.get(Calendar.YEAR) &&
            nowCal.get(Calendar.DAY_OF_YEAR) == fetchedCal.get(Calendar.DAY_OF_YEAR)
        val pattern = if (sameDay) "hh:mm a" else "dd MMM, hh:mm a"
        val formatted = SimpleDateFormat(pattern, Locale.getDefault()).format(Date(fetchedAtMillis))
        return if (sameDay) "Today $formatted" else formatted
    }
}

object OfficialDomainValidator {

    data class OfficialPortalMeta(
        val domain: String,
        val label: String,
        val url: String
    )

    val VERIFIED_PORTALS: List<OfficialPortalMeta> = listOf(
        OfficialPortalMeta("tarapurnagarpanchayat.in", "Tarapur Nagar Panchayat", "https://www.tarapurnagarpanchayat.in/"),
        OfficialPortalMeta("munger.nic.in", "Munger District NIC", "https://munger.nic.in/"),
        OfficialPortalMeta("biharbhumi.bihar.gov.in", "Bihar Bhumi", "https://biharbhumi.bihar.gov.in/"),
        OfficialPortalMeta("bhuabhilekh.bihar.gov.in", "Bihar Bhu-Abhilekh", "https://bhuabhilekh.bihar.gov.in/bhu-lekh/"),
        OfficialPortalMeta("land.bihar.gov.in", "Apna Khata RoR 2025", "https://land.bihar.gov.in/Ror2025/RoR.aspx"),
        OfficialPortalMeta("bhunaksha.bihar.gov.in", "Bihar Bhu-Naksha", "https://bhunaksha.bihar.gov.in/"),
        OfficialPortalMeta("bhulagan.bihar.gov.in", "Bihar Bhu-Lagan", "https://bhulagan.bihar.gov.in/"),
        OfficialPortalMeta("parimarjanplus.bihar.gov.in", "Parimarjan Plus", "https://parimarjanplus.bihar.gov.in/"),
        OfficialPortalMeta("dlrs.bihar.gov.in", "DLRS Special Survey", "https://dlrs.bihar.gov.in/services"),
        OfficialPortalMeta("pmsonline.bihar.gov.in", "PMS Scholarship", "https://pmsonline.bihar.gov.in/"),
        OfficialPortalMeta("medhasoft.bihar.gov.in", "MedhaSoft Bihar", "https://medhasoft.bihar.gov.in/"),
        OfficialPortalMeta("mungeruniversity.ac.in", "Munger University", "https://mungeruniversity.ac.in/"),
        OfficialPortalMeta("bpsc.bihar.gov.in", "BPSC Bihar", "https://bpsc.bihar.gov.in/"),
        OfficialPortalMeta("bssc.bihar.gov.in", "BSSC Bihar", "https://bssc.bihar.gov.in/"),
        OfficialPortalMeta("csbc.bihar.gov.in", "CSBC Bihar Police", "https://csbc.bihar.gov.in/"),
        OfficialPortalMeta("btsc.bihar.gov.in", "BTSC Bihar", "https://btsc.bihar.gov.in/"),
        OfficialPortalMeta("udyami.bihar.gov.in", "Udyami Yojana Bihar", "https://udyami.bihar.gov.in/"),
        OfficialPortalMeta("7nishchay-yuvaupmission.bihar.gov.in", "7 Nishchay Yuva Mission", "https://www.7nishchay-yuvaupmission.bihar.gov.in/")
    )

    private val BLOCKED_THIRD_PARTY_HINTS = listOf(
        "blogspot",
        "wordpress",
        "sarkariresult",
        "fastjobsearchers",
        "biharhelp",
        "dshelpingforever",
        "rojgarresult",
        "freejobalert",
        "youtube.com",
        "youtu.be",
        "facebook.com",
        "instagram.com",
        "twitter.com",
        "x.com",
        "wikipedia.org",
        "jagran",
        "livehindustan",
        "bhaskar",
        "prabhatkhabar",
        "news18",
        "aajtak",
        "abplive",
        "shiksha.com",
        "collegedunia"
    )

    fun extractHost(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) return ""
        return runCatching {
            val normalized = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                "https://$trimmed"
            }
            URL(normalized).host.orEmpty().lowercase(Locale.ROOT).removePrefix("www.")
        }.getOrDefault("")
    }

    fun isOfficialHost(host: String): Boolean {
        val h = host.trim().lowercase(Locale.ROOT).removePrefix("www.")
        if (h.isBlank() || "." !in h) return false
        if (BLOCKED_THIRD_PARTY_HINTS.any { it in h }) return false
        return h.endsWith(".gov.in") ||
            h.endsWith(".nic.in") ||
            h.endsWith(".ac.in") ||
            h == "tarapurnagarpanchayat.in" ||
            h.endsWith(".tarapurnagarpanchayat.in")
    }

    /**
     * Ultra-strict government portal validator: allows ONLY `.gov.in` or `.nic.in` domains.
     * Rejects `.ac.in`, `.in`, `.com`, `.org`, blogs, private news sites, and social networks.
     */
    fun isStrictGovOrNicHost(host: String): Boolean {
        val h = host.trim().lowercase(Locale.ROOT).removePrefix("www.")
        if (h.isBlank() || "." !in h) return false
        if (BLOCKED_THIRD_PARTY_HINTS.any { it in h }) return false
        return h.endsWith(".gov.in") || h.endsWith(".nic.in")
    }

    fun isStrictGovOrNicUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!(trimmed.startsWith("https://") || trimmed.startsWith("http://"))) return false
        val host = extractHost(trimmed)
        return isStrictGovOrNicHost(host)
    }

    fun isStrictOfficialUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (!(trimmed.startsWith("https://") || trimmed.startsWith("http://"))) return false
        val host = extractHost(trimmed)
        return isOfficialHost(host)
    }

    /**
     * Resolves a Gemini Grounding chunk (`uri` + `title`) into a strict verified official source.
     * - Direct `.gov.in` / `.nic.in` / `.ac.in` / `tarapurnagarpanchayat.in` URLs are kept as-is.
     * - Google `vertexaisearch.cloud.google.com` grounding redirects are resolved to the verified
     *   official portal URL ONLY if `title` proves an official government/university domain.
     * - Any unofficial third-party blog/news portal is discarded (returns null).
     */
    fun resolveStrictGroundedSource(rawUri: String, rawTitle: String): GroundedWebSource? {
        val uri = rawUri.trim()
        val title = rawTitle.trim()
        if (isStrictOfficialUrl(uri)) {
            val host = extractHost(uri)
            val catalogMatch = VERIFIED_PORTALS.firstOrNull { host == it.domain || host.endsWith(".${it.domain}") }
            return GroundedWebSource(
                title = title.ifBlank { catalogMatch?.label ?: host },
                url = uri,
                domain = host,
                isOfficialGovt = true
            )
        }

        // Check if Gemini returned a Google grounding redirect whose title identifies an official domain
        val uriHost = extractHost(uri)
        val isGoogleRedirect = "vertexaisearch.cloud.google.com" in uriHost || "google.com" in uriHost
        if (isGoogleRedirect && title.isNotBlank()) {
            val domainRegex = Regex("""([a-zA-Z0-9-]+\.)+(gov\.in|nic\.in|ac\.in)|tarapurnagarpanchayat\.in""", RegexOption.IGNORE_CASE)
            val matchedDomain = domainRegex.find(title)?.value?.lowercase(Locale.ROOT)?.removePrefix("www.")
            if (matchedDomain != null && isOfficialHost(matchedDomain)) {
                val catalogMatch = VERIFIED_PORTALS.firstOrNull {
                    matchedDomain == it.domain || matchedDomain.endsWith(".${it.domain}")
                }
                val directUrl = catalogMatch?.url ?: "https://$matchedDomain/"
                return GroundedWebSource(
                    title = catalogMatch?.label ?: matchedDomain,
                    url = directUrl,
                    domain = catalogMatch?.domain ?: matchedDomain,
                    isOfficialGovt = true
                )
            }
        }
        return null
    }

    fun filterOfficialSources(sources: List<GroundedWebSource>): List<GroundedWebSource> {
        val seen = LinkedHashSet<String>()
        return sources.mapNotNull { src ->
            if (!isStrictOfficialUrl(src.url)) return@mapNotNull null
            val host = extractHost(src.url)
            if (!seen.add(src.url.lowercase(Locale.ROOT))) return@mapNotNull null
            src.copy(domain = host.ifBlank { src.domain }, isOfficialGovt = true)
        }
    }

    /**
     * Filters grounded web sources so ONLY official `.gov.in` and `.nic.in` URLs survive.
     */
    fun filterStrictGovOrNicSources(sources: List<GroundedWebSource>): List<GroundedWebSource> {
        val seen = LinkedHashSet<String>()
        return sources.mapNotNull { src ->
            if (!isStrictGovOrNicUrl(src.url)) return@mapNotNull null
            val host = extractHost(src.url)
            if (!isStrictGovOrNicHost(host)) return@mapNotNull null
            if (!seen.add(src.url.lowercase(Locale.ROOT))) return@mapNotNull null
            src.copy(domain = host, isOfficialGovt = true)
        }
    }

    fun defaultOfficialPortalForCategory(category: AutoLiveUpdateCategory): OfficialPortalMeta {
        return when (category) {
            AutoLiveUpdateCategory.TARAPUR_MUNGER -> VERIFIED_PORTALS[0]
            AutoLiveUpdateCategory.LAND_BHUMI -> VERIFIED_PORTALS[2]
            AutoLiveUpdateCategory.SCHOLARSHIP -> VERIFIED_PORTALS[9]
            AutoLiveUpdateCategory.MUNGER_UNIVERSITY -> VERIFIED_PORTALS[11]
            AutoLiveUpdateCategory.SARKARI_BHARTI -> VERIFIED_PORTALS[12]
            AutoLiveUpdateCategory.SARKARI_YOJANA -> VERIFIED_PORTALS[16]
        }
    }

    fun matchCatalogPortalByHint(hint: String, category: AutoLiveUpdateCategory): OfficialPortalMeta {
        val h = hint.lowercase(Locale.ROOT)
        return when {
            "tarapurnagarpanchayat" in h || "नगर पंचायत" in h || "ward" in h ->
                VERIFIED_PORTALS.first { it.domain == "tarapurnagarpanchayat.in" }
            "munger.nic" in h || "dm munger" in h || "officer" in h || "मुंगेर जिला" in h ->
                VERIFIED_PORTALS.first { it.domain == "munger.nic.in" }
            "bhuabhilekh" in h || "khatiyan" in h || "खतियान" in h || "bhu-lekh" in h ->
                VERIFIED_PORTALS.first { it.domain == "bhuabhilekh.bihar.gov.in" }
            "ror2025" in h || "apna khata" in h || "अपना खाता" in h || "land.bihar.gov.in" in h ->
                VERIFIED_PORTALS.first { it.domain == "land.bihar.gov.in" }
            "bhunaksha" in h || "naksha" in h || "नक्शा" in h ->
                VERIFIED_PORTALS.first { it.domain == "bhunaksha.bihar.gov.in" }
            "bhulagan" in h || "lagan" in h || "लगान" in h || "rasid" in h ->
                VERIFIED_PORTALS.first { it.domain == "bhulagan.bihar.gov.in" }
            "parimarjan" in h || "परिमार्जन" in h ->
                VERIFIED_PORTALS.first { it.domain == "parimarjanplus.bihar.gov.in" }
            "dlrs" in h || "special survey" in h || "विशेष सर्वेक्षण" in h || "सर्वे" in h ->
                VERIFIED_PORTALS.first { it.domain == "dlrs.bihar.gov.in" }
            "biharbhumi" in h || "dakhil" in h || "दाखिल" in h || "jamabandi" in h || "lpc" in h || "e-mapi" in h ->
                VERIFIED_PORTALS.first { it.domain == "biharbhumi.bihar.gov.in" }
            "medhasoft" in h || "मेधासॉफ्ट" in h || "protsahan" in h ->
                VERIFIED_PORTALS.first { it.domain == "medhasoft.bihar.gov.in" }
            "pmsonline" in h || "post matric" in h || "छात्रवृत्ति" in h ->
                VERIFIED_PORTALS.first { it.domain == "pmsonline.bihar.gov.in" }
            "mungeruniversity" in h || "umis" in h || "मुंगेर विश्वविद्यालय" in h ->
                VERIFIED_PORTALS.first { it.domain == "mungeruniversity.ac.in" }
            "btsc" in h -> VERIFIED_PORTALS.first { it.domain == "btsc.bihar.gov.in" }
            "bssc" in h -> VERIFIED_PORTALS.first { it.domain == "bssc.bihar.gov.in" }
            "csbc" in h || "police" in h || "सिपाही" in h -> VERIFIED_PORTALS.first { it.domain == "csbc.bihar.gov.in" }
            "bpsc" in h -> VERIFIED_PORTALS.first { it.domain == "bpsc.bihar.gov.in" }
            "7nishchay" in h || "student credit" in h || "kyp" in h ->
                VERIFIED_PORTALS.first { it.domain == "7nishchay-yuvaupmission.bihar.gov.in" }
            "udyami" in h || "उद्यमी" in h ->
                VERIFIED_PORTALS.first { it.domain == "udyami.bihar.gov.in" }
            else -> defaultOfficialPortalForCategory(category)
        }
    }
}

class LiveOfficialUpdatesCacheStore(private val context: Context) {

    private val bundleJsonKey = stringPreferencesKey("cached_live_official_updates_v1")

    suspend fun loadCachedBundle(): CachedLiveUpdatesBundle? {
        return runCatching {
            val prefs = context.applicationContext.liveOfficialUpdatesDataStore.data
                .catch { err ->
                    if (err is IOException) emit(emptyPreferences()) else throw err
                }
                .first()
            val raw = prefs[bundleJsonKey].orEmpty()
            if (raw.isBlank()) return null
            deserializeBundle(raw)
        }.getOrNull()
    }

    suspend fun saveBundle(bundle: CachedLiveUpdatesBundle) {
        runCatching {
            val serialized = serializeBundle(bundle)
            context.applicationContext.liveOfficialUpdatesDataStore.edit { prefs ->
                prefs[bundleJsonKey] = serialized
            }
        }
    }

    private fun serializeBundle(bundle: CachedLiveUpdatesBundle): String {
        val root = JSONObject()
        root.put("fetchedAtMillis", bundle.fetchedAtMillis)
        root.put("usedLiveGoogleSearch", bundle.usedLiveGoogleSearch)
        root.put("searchQueries", JSONArray(bundle.searchQueries))
        val arr = JSONArray()
        bundle.items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("category", item.category.id)
                put("titleHindi", item.titleHindi)
                put("summaryHindi", item.summaryHindi)
                put("statusOrDateBadge", item.statusOrDateBadge)
                put("sourceLabel", item.sourceLabel)
                put("sourceDomain", item.sourceDomain)
                put("sourceUrl", item.sourceUrl)
                put("isUrgent", item.isUrgent)
                val extras = JSONArray()
                item.extraSources.forEach { src ->
                    extras.put(
                        JSONObject().apply {
                            put("title", src.title)
                            put("url", src.url)
                            put("domain", src.domain)
                            put("isOfficialGovt", src.isOfficialGovt)
                        }
                    )
                }
                put("extraSources", extras)
            }
            arr.put(obj)
        }
        root.put("items", arr)
        return root.toString()
    }

    private fun deserializeBundle(raw: String): CachedLiveUpdatesBundle? {
        val root = JSONObject(raw)
        val fetchedAt = root.optLong("fetchedAtMillis", 0L)
        val usedSearch = root.optBoolean("usedLiveGoogleSearch", false)
        val queriesArr = root.optJSONArray("searchQueries")
        val queries = buildList {
            if (queriesArr != null) {
                for (i in 0 until queriesArr.length()) {
                    val q = queriesArr.optString(i, "").trim()
                    if (q.isNotBlank()) add(q)
                }
            }
        }
        val itemsArr = root.optJSONArray("items") ?: return null
        val items = buildList {
            for (i in 0 until itemsArr.length()) {
                val obj = itemsArr.optJSONObject(i) ?: continue
                val url = obj.optString("sourceUrl", "").trim()
                if (!OfficialDomainValidator.isStrictOfficialUrl(url)) continue
                val extrasArr = obj.optJSONArray("extraSources")
                val extras = buildList {
                    if (extrasArr != null) {
                        for (j in 0 until extrasArr.length()) {
                            val s = extrasArr.optJSONObject(j) ?: continue
                            val sUrl = s.optString("url", "").trim()
                            if (!OfficialDomainValidator.isStrictOfficialUrl(sUrl)) continue
                            add(
                                GroundedWebSource(
                                    title = s.optString("title", "").ifBlank { OfficialDomainValidator.extractHost(sUrl) },
                                    url = sUrl,
                                    domain = s.optString("domain", "").ifBlank { OfficialDomainValidator.extractHost(sUrl) },
                                    isOfficialGovt = true
                                )
                            )
                        }
                    }
                }
                add(
                    LiveOfficialUpdateItem(
                        id = obj.optString("id", "live_$i"),
                        category = AutoLiveUpdateCategory.fromId(obj.optString("category")),
                        titleHindi = obj.optString("titleHindi", ""),
                        summaryHindi = obj.optString("summaryHindi", ""),
                        statusOrDateBadge = obj.optString("statusOrDateBadge", "Official Portal"),
                        sourceLabel = obj.optString("sourceLabel", "Official Portal"),
                        sourceDomain = obj.optString("sourceDomain", OfficialDomainValidator.extractHost(url)),
                        sourceUrl = url,
                        extraSources = extras,
                        isUrgent = obj.optBoolean("isUrgent", false)
                    )
                )
            }
        }
        if (items.isEmpty()) return null
        return CachedLiveUpdatesBundle(
            items = items,
            fetchedAtMillis = fetchedAt,
            usedLiveGoogleSearch = usedSearch,
            searchQueries = queries
        )
    }

    companion object {
        const val CACHE_TTL_MS: Long = 6L * 60L * 60L * 1000L // 6 hours

        val DEFAULT_VERIFIED_FALLBACK_ITEMS: List<LiveOfficialUpdateItem> = listOf(
            LiveOfficialUpdateItem(
                id = "default_tarapur_np_munger",
                category = AutoLiveUpdateCategory.TARAPUR_MUNGER,
                titleHindi = "तारापुर नगर पंचायत (17 Wards) व मुंगेर जिला Notices",
                summaryHindi = "Holding Tax, वार्ड शिकायत, टेंडर व मुंगेर DM/SDO कार्यालय के ताज़ा आधिकारिक आदेश व Officer Directory सीधे सत्यापित पोर्टल पर देखें।",
                statusOrDateBadge = "Official Civic Portal",
                sourceLabel = "Tarapur Nagar Panchayat",
                sourceDomain = "tarapurnagarpanchayat.in",
                sourceUrl = "https://www.tarapurnagarpanchayat.in/",
                extraSources = listOf(
                    GroundedWebSource("Munger District NIC", "https://munger.nic.in/", "munger.nic.in", true)
                ),
                isUrgent = false
            ),
            LiveOfficialUpdateItem(
                id = "default_bihar_bhumi_mutation",
                category = AutoLiveUpdateCategory.LAND_BHUMI,
                titleHindi = "Bihar Bhumi — Dakhil-Kharij, Jamabandi, LPC व e-Mapi",
                summaryHindi = "ऑनलाइन दाखिल-खारिज (Mutation), Jamabandi Panji, LPC आवेदन, Parimarjan Plus सुधार व ऑनलाइन Bhu-Lagan रसीद सीधे बिहार सरकार के पोर्टल से जांचें।",
                statusOrDateBadge = "Online Services Active",
                sourceLabel = "Bihar Bhumi",
                sourceDomain = "biharbhumi.bihar.gov.in",
                sourceUrl = "https://biharbhumi.bihar.gov.in/",
                extraSources = listOf(
                    GroundedWebSource("Parimarjan Plus", "https://parimarjanplus.bihar.gov.in/", "parimarjanplus.bihar.gov.in", true),
                    GroundedWebSource("Bhu-Lagan Bihar", "https://bhulagan.bihar.gov.in/", "bhulagan.bihar.gov.in", true)
                ),
                isUrgent = false
            ),
            LiveOfficialUpdateItem(
                id = "default_bhu_abhilekh_survey",
                category = AutoLiveUpdateCategory.LAND_BHUMI,
                titleHindi = "Bihar Bhu-Abhilekh, RoR 2025, Bhu-Naksha व DLRS Land Survey",
                summaryHindi = "डिजिटल खतियान (Khatiyan), Apna Khata RoR 2025, गांव का नक्शा (Bhu-Naksha) और Bihar Special Land Survey (DLRS) फॉर्म व स्टेटस आधिकारिक लिंक पर देखें।",
                statusOrDateBadge = "Special Survey & RoR",
                sourceLabel = "Bihar Bhu-Abhilekh",
                sourceDomain = "bhuabhilekh.bihar.gov.in",
                sourceUrl = "https://bhuabhilekh.bihar.gov.in/bhu-lekh/",
                extraSources = listOf(
                    GroundedWebSource("Apna Khata RoR 2025", "https://land.bihar.gov.in/Ror2025/RoR.aspx", "land.bihar.gov.in", true),
                    GroundedWebSource("Bhu-Naksha Bihar", "https://bhunaksha.bihar.gov.in/", "bhunaksha.bihar.gov.in", true),
                    GroundedWebSource("DLRS Special Survey", "https://dlrs.bihar.gov.in/services", "dlrs.bihar.gov.in", true)
                ),
                isUrgent = false
            ),
            LiveOfficialUpdateItem(
                id = "default_bihar_scholarship_pms",
                category = AutoLiveUpdateCategory.SCHOLARSHIP,
                titleHindi = "Bihar Scholarship — PMS Online व MedhaSoft Deadlines",
                summaryHindi = "Post Matric Scholarship (BC/EBC/SC/ST) Finalization और 10th/12th/Graduation MedhaSoft DBT Payment Status जांचें। Aadhaar-Bank NPCI Seeding जरूरी है।",
                statusOrDateBadge = "Check Last Date",
                sourceLabel = "PMS Online Bihar",
                sourceDomain = "pmsonline.bihar.gov.in",
                sourceUrl = "https://pmsonline.bihar.gov.in/",
                extraSources = listOf(
                    GroundedWebSource("MedhaSoft Bihar", "https://medhasoft.bihar.gov.in/", "medhasoft.bihar.gov.in", true)
                ),
                isUrgent = true
            ),
            LiveOfficialUpdateItem(
                id = "default_munger_university_notice",
                category = AutoLiveUpdateCategory.MUNGER_UNIVERSITY,
                titleHindi = "Munger University — Exam Form, Admission & Results",
                summaryHindi = "UG/PG Exam Form तिथि, UMIS एडमिशन, Admit Card व Semester Results की ताज़ा सूचना सिर्फ आधिकारिक mungeruniversity.ac.in पोर्टल से पुष्टि करें।",
                statusOrDateBadge = "University Notices",
                sourceLabel = "Munger University",
                sourceDomain = "mungeruniversity.ac.in",
                sourceUrl = "https://mungeruniversity.ac.in/",
                isUrgent = false
            ),
            LiveOfficialUpdateItem(
                id = "default_bihar_bharti_yojana",
                category = AutoLiveUpdateCategory.SARKARI_BHARTI,
                titleHindi = "Bihar Sarkari Bharti (BPSC / BSSC / CSBC / BTSC) व Udyami Yojana",
                summaryHindi = "बिहार सरकारी भर्ती विज्ञापन, Admit Card, Exam Date व मुख्यमंत्री उद्यमी योजना अपडेट्स सीधे आधिकारिक .gov.in पोर्टल पर देखें।",
                statusOrDateBadge = "Official Bharti Portals",
                sourceLabel = "BPSC Bihar",
                sourceDomain = "bpsc.bihar.gov.in",
                sourceUrl = "https://bpsc.bihar.gov.in/",
                extraSources = listOf(
                    GroundedWebSource("BSSC Bihar", "https://bssc.bihar.gov.in/", "bssc.bihar.gov.in", true),
                    GroundedWebSource("CSBC Bihar Police", "https://csbc.bihar.gov.in/", "csbc.bihar.gov.in", true),
                    GroundedWebSource("BTSC Bihar", "https://btsc.bihar.gov.in/", "btsc.bihar.gov.in", true),
                    GroundedWebSource("Udyami Yojana", "https://udyami.bihar.gov.in/", "udyami.bihar.gov.in", true)
                ),
                isUrgent = false
            )
        )
    }
}
