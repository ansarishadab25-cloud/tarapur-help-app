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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Context.tarapurSarkariUpdatesDataStore by preferencesDataStore(
    name = "tarapur_strict_sarkari_updates_cache"
)

enum class SarkariUpdateTopic(
    val id: String,
    val label: String,
    val hindiLabel: String
) {
    ALL("all", "All Updates", "सभी अपडेट्स"),
    TARAPUR_NEWS("tarapur_news", "Tarapur & Munger", "तारापुर व मुंगेर नोटिस"),
    YOJANA("yojana", "Sarkari Yojana", "सरकारी योजनाएं"),
    PENSION_RATION("pension_ration", "Ration & Pension", "राशन व पेंशन"),
    KISAN_AWAS("kisan_awas", "Kisan & PM Awas", "किसान व आवास"),
    LAND_RTPS("land_rtps", "Land & RTPS", "जमीन व RTPS");

    companion object {
        fun fromId(raw: String?): SarkariUpdateTopic {
            val cleaned = raw?.trim()?.lowercase(Locale.ROOT).orEmpty()
            return entries.firstOrNull {
                it != ALL && (it.id.equals(cleaned, ignoreCase = true) || it.name.equals(cleaned, ignoreCase = true))
            } ?: when {
                "tarapur" in cleaned || "munger" in cleaned || "news" in cleaned || "notice" in cleaned || "dm" in cleaned -> TARAPUR_NEWS
                "ration" in cleaned || "epds" in cleaned || "pension" in cleaned || "sspmis" in cleaned -> PENSION_RATION
                "kisan" in cleaned || "agri" in cleaned || "dbt" in cleaned || "awas" in cleaned || "pmay" in cleaned -> KISAN_AWAS
                "land" in cleaned || "bhumi" in cleaned || "rtps" in cleaned || "survey" in cleaned || "dlrs" in cleaned -> LAND_RTPS
                else -> YOJANA
            }
        }
    }
}

data class StrictGovPortalMeta(
    val domain: String,
    val label: String,
    val hindiPurpose: String,
    val url: String,
    val topic: SarkariUpdateTopic
)

data class TarapurSarkariUpdateItem(
    val id: String,
    val topic: SarkariUpdateTopic,
    val titleHindi: String,
    val summaryHindi: String,
    val eligibilityOrAction: String,
    val statusBadge: String,
    val portalName: String,
    val portalDomain: String,
    val portalUrl: String,
    val extraGovSources: List<GroundedWebSource> = emptyList(),
    val isUrgent: Boolean = false
)

data class TarapurSarkariUpdatesBundle(
    val items: List<TarapurSarkariUpdateItem>,
    val fetchedAtMillis: Long,
    val usedLiveGoogleSearch: Boolean,
    val searchQueries: List<String> = emptyList()
) {
    fun isFresh(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (fetchedAtMillis <= 0L || items.isEmpty()) return false
        return (nowMillis - fetchedAtMillis) in 0L until TarapurSarkariUpdatesCacheStore.CACHE_TTL_MS
    }

    fun formattedLastUpdatedTime(): String {
        if (fetchedAtMillis <= 0L) return "Verified .gov.in / .nic.in"
        val nowCal = Calendar.getInstance()
        val fetchedCal = Calendar.getInstance().apply { timeInMillis = fetchedAtMillis }
        val sameDay = nowCal.get(Calendar.YEAR) == fetchedCal.get(Calendar.YEAR) &&
            nowCal.get(Calendar.DAY_OF_YEAR) == fetchedCal.get(Calendar.DAY_OF_YEAR)
        val pattern = if (sameDay) "hh:mm a" else "dd MMM, hh:mm a"
        val formatted = SimpleDateFormat(pattern, Locale.getDefault()).format(Date(fetchedAtMillis))
        return if (sameDay) "Today $formatted" else formatted
    }
}

object StrictTarapurGovCatalog {

    /**
     * Strictly verified `.gov.in` and `.nic.in` portals for Tarapur, Munger & Bihar.
     * Every single URL here is guaranteed to end in `.gov.in` or `.nic.in`.
     */
    val VERIFIED_GOV_NIC_PORTALS: List<StrictGovPortalMeta> = listOf(
        StrictGovPortalMeta(
            domain = "munger.nic.in",
            label = "Munger District NIC (Tarapur)",
            hindiPurpose = "मुंगेर जिला व तारापुर अनुमंडल आधिकारिक सूचनाएं व नोटिस",
            url = "https://munger.nic.in/notice_category/announcements/",
            topic = SarkariUpdateTopic.TARAPUR_NEWS
        ),
        StrictGovPortalMeta(
            domain = "state.bihar.gov.in",
            label = "Bihar Govt Official Portal",
            hindiPurpose = "बिहार सरकार की नई घोषणाएं, प्रेस विज्ञप्ति व सरकारी आदेश",
            url = "https://state.bihar.gov.in/",
            topic = SarkariUpdateTopic.TARAPUR_NEWS
        ),
        StrictGovPortalMeta(
            domain = "udyami.bihar.gov.in",
            label = "Mukhyamantri Udyami Yojana",
            hindiPurpose = "₹10 लाख तक स्वरोजगार ऋण एवं अनुदान योजना",
            url = "https://udyami.bihar.gov.in/",
            topic = SarkariUpdateTopic.YOJANA
        ),
        StrictGovPortalMeta(
            domain = "7nishchay-yuvaupmission.bihar.gov.in",
            label = "7 Nishchay Yuva Mission",
            hindiPurpose = "Student Credit Card, KYP व स्वयं सहायता भत्ता योजना",
            url = "https://www.7nishchay-yuvaupmission.bihar.gov.in/",
            topic = SarkariUpdateTopic.YOJANA
        ),
        StrictGovPortalMeta(
            domain = "pmsonline.bihar.gov.in",
            label = "Bihar Post Matric Scholarship",
            hindiPurpose = "BC / EBC / SC / ST छात्रवृत्ति आवेदन व स्टेटस",
            url = "https://pmsonline.bihar.gov.in/",
            topic = SarkariUpdateTopic.YOJANA
        ),
        StrictGovPortalMeta(
            domain = "epds.bihar.gov.in",
            label = "ePDS Bihar Ration Portal",
            hindiPurpose = "तारापुर राशन कार्ड सूची, नया आवेदन व डीलर जानकारी",
            url = "https://epds.bihar.gov.in/",
            topic = SarkariUpdateTopic.PENSION_RATION
        ),
        StrictGovPortalMeta(
            domain = "sspmis.bihar.gov.in",
            label = "SSPMIS Bihar Pension",
            hindiPurpose = "वृद्धावस्था, विधवा व दिव्यांग पेंशन भुगतान व e-KYC",
            url = "https://www.sspmis.bihar.gov.in/",
            topic = SarkariUpdateTopic.PENSION_RATION
        ),
        StrictGovPortalMeta(
            domain = "pmayg.nic.in",
            label = "PM Awas Yojana Gramin",
            hindiPurpose = "तारापुर प्रखंड प्रधानमंत्री आवास योजना लाभार्थी सूची व किस्त",
            url = "https://pmayg.nic.in/",
            topic = SarkariUpdateTopic.KISAN_AWAS
        ),
        StrictGovPortalMeta(
            domain = "dbtagriculture.bihar.gov.in",
            label = "DBT Agriculture Bihar",
            hindiPurpose = "किसान पंजीकरण, बीज/डीजल अनुदान व कृषि योजना लाभ",
            url = "https://dbtagriculture.bihar.gov.in/",
            topic = SarkariUpdateTopic.KISAN_AWAS
        ),
        StrictGovPortalMeta(
            domain = "biharbhumi.bihar.gov.in",
            label = "Bihar Bhumi Portal",
            hindiPurpose = "तारापुर अंचल दाखिल-खारिज, जमाबंदी, LPC व परिमार्जन",
            url = "https://biharbhumi.bihar.gov.in/",
            topic = SarkariUpdateTopic.LAND_RTPS
        ),
        StrictGovPortalMeta(
            domain = "dlrs.bihar.gov.in",
            label = "DLRS Bihar Land Survey",
            hindiPurpose = "बिहार विशेष भूमि सर्वेक्षण — तारापुर मौजा व शिविर अपडेट",
            url = "https://dlrs.bihar.gov.in/services",
            topic = SarkariUpdateTopic.LAND_RTPS
        ),
        StrictGovPortalMeta(
            domain = "serviceonline.bihar.gov.in",
            label = "RTPS Service Online Bihar",
            hindiPurpose = "जाति, आय, निवास, NCL, EWS व राशन ऑनलाइन प्रमाण-पत्र",
            url = "https://serviceonline.bihar.gov.in/",
            topic = SarkariUpdateTopic.LAND_RTPS
        ),
        StrictGovPortalMeta(
            domain = "lokshikayat.bihar.gov.in",
            label = "Bihar Lok Shikayat (PGRO)",
            hindiPurpose = "तारापुर अनुमंडलीय लोक शिकायत निवारण (60-दिवसीय गारंटी)",
            url = "https://lokshikayat.bihar.gov.in/",
            topic = SarkariUpdateTopic.TARAPUR_NEWS
        )
    )

    fun defaultPortalForTopic(topic: SarkariUpdateTopic): StrictGovPortalMeta {
        return when (topic) {
            SarkariUpdateTopic.ALL, SarkariUpdateTopic.TARAPUR_NEWS -> VERIFIED_GOV_NIC_PORTALS[0]
            SarkariUpdateTopic.YOJANA -> VERIFIED_GOV_NIC_PORTALS[2]
            SarkariUpdateTopic.PENSION_RATION -> VERIFIED_GOV_NIC_PORTALS[5]
            SarkariUpdateTopic.KISAN_AWAS -> VERIFIED_GOV_NIC_PORTALS[7]
            SarkariUpdateTopic.LAND_RTPS -> VERIFIED_GOV_NIC_PORTALS[9]
        }
    }

    fun matchStrictGovPortalByHint(hint: String, topic: SarkariUpdateTopic): StrictGovPortalMeta {
        val h = hint.lowercase(Locale.ROOT)
        return when {
            "munger.nic" in h || "dm munger" in h || "sdo tarapur" in h || "तारापुर" in h && "नोटिस" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "munger.nic.in" }
            "lokshikayat" in h || "pgro" in h || "लोक शिकायत" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "lokshikayat.bihar.gov.in" }
            "state.bihar.gov" in h || "कैबिनेट" in h || "बिहार सरकार" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "state.bihar.gov.in" }
            "udyami" in h || "उद्यमी" in h || "लघु उद्यमी" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "udyami.bihar.gov.in" }
            "7nishchay" in h || "student credit" in h || "kyp" in h || "निश्चय" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "7nishchay-yuvaupmission.bihar.gov.in" }
            "pmsonline" in h || "scholarship" in h || "छात्रवृत्ति" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "pmsonline.bihar.gov.in" }
            "epds" in h || "ration" in h || "राशन" in h || "pds" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "epds.bihar.gov.in" }
            "sspmis" in h || "pension" in h || "पेंशन" in h || "वृद्धा" in h || "विधवा" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "sspmis.bihar.gov.in" }
            "pmayg" in h || "awas" in h || "आवास" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "pmayg.nic.in" }
            "dbtagriculture" in h || "kisan" in h || "किसान" in h || "कृषि" in h || "डीजल" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "dbtagriculture.bihar.gov.in" }
            "dlrs" in h || "survey" in h || "सर्वे" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "dlrs.bihar.gov.in" }
            "serviceonline" in h || "rtps" in h || "जाति" in h || "आय" in h || "निवास" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "serviceonline.bihar.gov.in" }
            "biharbhumi" in h || "bhumi" in h || "जमीन" in h || "दाखिल" in h || "जमाबंदी" in h ->
                VERIFIED_GOV_NIC_PORTALS.first { it.domain == "biharbhumi.bihar.gov.in" }
            else -> defaultPortalForTopic(topic)
        }
    }

    fun curatedGovNicSourcesForQuery(query: String): List<GroundedWebSource> {
        val q = query.lowercase(Locale.ROOT)
        val matched = mutableListOf<GroundedWebSource>()
        fun addPortal(domain: String) {
            val portal = VERIFIED_GOV_NIC_PORTALS.firstOrNull { it.domain == domain } ?: return
            matched.add(
                GroundedWebSource(
                    title = portal.label,
                    url = portal.url,
                    domain = portal.domain,
                    isOfficialGovt = true
                )
            )
        }
        if (listOf("tarapur", "तारापुर", "munger", "मुंगेर", "dm", "sdo", "block", "notice", "नोटिस", "news").any { it in q }) {
            addPortal("munger.nic.in")
            addPortal("state.bihar.gov.in")
        }
        if (listOf("yojana", "योजना", "udyami", "उद्यमी", "loan", "scheme", "7 nishchay", "kyp", "credit").any { it in q }) {
            addPortal("udyami.bihar.gov.in")
            addPortal("7nishchay-yuvaupmission.bihar.gov.in")
        }
        if (listOf("awas", "आवास", "pmay", "ghar", "घर", "housing").any { it in q }) {
            addPortal("pmayg.nic.in")
            addPortal("munger.nic.in")
        }
        if (listOf("ration", "राशन", "pds", "epds", "dealer", "डीलर").any { it in q }) {
            addPortal("epds.bihar.gov.in")
            addPortal("serviceonline.bihar.gov.in")
        }
        if (listOf("pension", "पेंशन", "vridha", "वृद्धा", "widow", "विधवा", "divyang", "दिव्यांग", "sspmis").any { it in q }) {
            addPortal("sspmis.bihar.gov.in")
            addPortal("serviceonline.bihar.gov.in")
        }
        if (listOf("kisan", "किसान", "agri", "कृषि", "dbt", "seed", "diesel", "subsidy", "बीज").any { it in q }) {
            addPortal("dbtagriculture.bihar.gov.in")
        }
        if (listOf("jameen", "जमीन", "bhumi", "भूमि", "dakhil", "दाखिल", "jamabandi", "survey", "सर्वे", "rtps", "जाति", "आय", "निवास").any { it in q }) {
            addPortal("biharbhumi.bihar.gov.in")
            addPortal("dlrs.bihar.gov.in")
            addPortal("serviceonline.bihar.gov.in")
        }
        if (listOf("scholarship", "छात्रवृत्ति", "pms").any { it in q }) {
            addPortal("pmsonline.bihar.gov.in")
        }
        if (matched.isEmpty()) {
            addPortal("munger.nic.in")
            addPortal("state.bihar.gov.in")
            addPortal("udyami.bihar.gov.in")
            addPortal("serviceonline.bihar.gov.in")
        }
        return OfficialDomainValidator.filterStrictGovOrNicSources(matched)
    }
}

class TarapurSarkariUpdatesCacheStore(private val context: Context) {

    private val bundleJsonKey = stringPreferencesKey("tarapur_sarkari_updates_gov_nic_v1")

    suspend fun loadCachedBundle(): TarapurSarkariUpdatesBundle? {
        return runCatching {
            val prefs = context.applicationContext.tarapurSarkariUpdatesDataStore.data
                .catch { err ->
                    if (err is IOException) emit(emptyPreferences()) else throw err
                }
                .first()
            val raw = prefs[bundleJsonKey].orEmpty()
            if (raw.isBlank()) return null
            deserializeBundle(raw)
        }.getOrNull()
    }

    suspend fun saveBundle(bundle: TarapurSarkariUpdatesBundle) {
        runCatching {
            // Double-guard: persist ONLY items whose URLs pass strict .gov.in / .nic.in validation
            val sanitizedItems = bundle.items.mapNotNull { item ->
                if (!OfficialDomainValidator.isStrictGovOrNicUrl(item.portalUrl)) return@mapNotNull null
                item.copy(
                    portalDomain = OfficialDomainValidator.extractHost(item.portalUrl),
                    extraGovSources = OfficialDomainValidator.filterStrictGovOrNicSources(item.extraGovSources)
                )
            }
            if (sanitizedItems.isEmpty()) return
            val serialized = serializeBundle(bundle.copy(items = sanitizedItems))
            context.applicationContext.tarapurSarkariUpdatesDataStore.edit { prefs ->
                prefs[bundleJsonKey] = serialized
            }
        }
    }

    private fun serializeBundle(bundle: TarapurSarkariUpdatesBundle): String {
        val root = JSONObject()
        root.put("fetchedAtMillis", bundle.fetchedAtMillis)
        root.put("usedLiveGoogleSearch", bundle.usedLiveGoogleSearch)
        root.put("searchQueries", JSONArray(bundle.searchQueries))
        val arr = JSONArray()
        bundle.items.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("topic", item.topic.id)
                put("titleHindi", item.titleHindi)
                put("summaryHindi", item.summaryHindi)
                put("eligibilityOrAction", item.eligibilityOrAction)
                put("statusBadge", item.statusBadge)
                put("portalName", item.portalName)
                put("portalDomain", item.portalDomain)
                put("portalUrl", item.portalUrl)
                put("isUrgent", item.isUrgent)
                val extras = JSONArray()
                item.extraGovSources.forEach { src ->
                    extras.put(
                        JSONObject().apply {
                            put("title", src.title)
                            put("url", src.url)
                            put("domain", src.domain)
                            put("isOfficialGovt", true)
                        }
                    )
                }
                put("extraGovSources", extras)
            }
            arr.put(obj)
        }
        root.put("items", arr)
        return root.toString()
    }

    private fun deserializeBundle(raw: String): TarapurSarkariUpdatesBundle? {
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
                val url = obj.optString("portalUrl", "").trim()
                if (!OfficialDomainValidator.isStrictGovOrNicUrl(url)) continue
                val host = OfficialDomainValidator.extractHost(url)
                val extrasArr = obj.optJSONArray("extraGovSources")
                val extras = buildList {
                    if (extrasArr != null) {
                        for (j in 0 until extrasArr.length()) {
                            val s = extrasArr.optJSONObject(j) ?: continue
                            val sUrl = s.optString("url", "").trim()
                            if (!OfficialDomainValidator.isStrictGovOrNicUrl(sUrl)) continue
                            val sHost = OfficialDomainValidator.extractHost(sUrl)
                            add(
                                GroundedWebSource(
                                    title = s.optString("title", "").ifBlank { sHost },
                                    url = sUrl,
                                    domain = sHost,
                                    isOfficialGovt = true
                                )
                            )
                        }
                    }
                }
                add(
                    TarapurSarkariUpdateItem(
                        id = obj.optString("id", "sarkari_$i"),
                        topic = SarkariUpdateTopic.fromId(obj.optString("topic")),
                        titleHindi = obj.optString("titleHindi", ""),
                        summaryHindi = obj.optString("summaryHindi", ""),
                        eligibilityOrAction = obj.optString("eligibilityOrAction", ""),
                        statusBadge = obj.optString("statusBadge", "Official .gov.in"),
                        portalName = obj.optString("portalName", host),
                        portalDomain = host,
                        portalUrl = url,
                        extraGovSources = extras,
                        isUrgent = obj.optBoolean("isUrgent", false)
                    )
                )
            }
        }
        if (items.isEmpty()) return null
        return TarapurSarkariUpdatesBundle(
            items = items,
            fetchedAtMillis = fetchedAt,
            usedLiveGoogleSearch = usedSearch,
            searchQueries = queries
        )
    }

    companion object {
        const val CACHE_TTL_MS: Long = 6L * 60L * 60L * 1000L // 6 hours

        val DEFAULT_TARAPUR_GOV_NIC_ITEMS: List<TarapurSarkariUpdateItem> = listOf(
            TarapurSarkariUpdateItem(
                id = "tarapur_munger_nic_announcements",
                topic = SarkariUpdateTopic.TARAPUR_NEWS,
                titleHindi = "मुंगेर जिला व तारापुर अनुमंडल — आधिकारिक जिला सूचनाएं",
                summaryHindi = "मुंगेर DM, तारापुर SDO व प्रखंड स्तर के ताज़ा सरकारी आदेश, भर्ती शिविर, टेंडर व जनसुनवाई नोटिस सीधे munger.nic.in पर देखें।",
                eligibilityOrAction = "तारापुर निवासी सभी आधिकारिक जिला नोटिस व लोक शिकायत (PGRO) की पुष्टि सीधे .nic.in/.gov.in पोर्टल से करें।",
                statusBadge = "Munger NIC Official",
                portalName = "Munger District NIC",
                portalDomain = "munger.nic.in",
                portalUrl = "https://munger.nic.in/notice_category/announcements/",
                extraGovSources = listOf(
                    GroundedWebSource("Bihar Govt Portal", "https://state.bihar.gov.in/", "state.bihar.gov.in", true),
                    GroundedWebSource("Bihar Lok Shikayat", "https://lokshikayat.bihar.gov.in/", "lokshikayat.bihar.gov.in", true)
                ),
                isUrgent = false
            ),
            TarapurSarkariUpdateItem(
                id = "tarapur_udyami_7nishchay_yojana",
                topic = SarkariUpdateTopic.YOJANA,
                titleHindi = "मुख्यमंत्री उद्यमी योजना व 7 निश्चय युवा मिशन (बिहार योजना)",
                summaryHindi = "तारापुर के युवा व महिला उद्यमियों के लिए ₹10 लाख तक स्वरोजगार सहायता, बिहार लघु उद्यमी योजना, Student Credit Card व KYP प्रशिक्षण।",
                eligibilityOrAction = "पात्रता: बिहार का स्थायी निवासी (18–50 वर्ष) • जरूरी कागजात: आधार, निवास प्रमाण-पत्र (RTPS), बैंक खाता व मैट्रिक/इंटर मार्कशीट।",
                statusBadge = "Active Bihar Yojana",
                portalName = "Udyami Yojana Bihar",
                portalDomain = "udyami.bihar.gov.in",
                portalUrl = "https://udyami.bihar.gov.in/",
                extraGovSources = listOf(
                    GroundedWebSource("7 Nishchay Yuva Mission", "https://www.7nishchay-yuvaupmission.bihar.gov.in/", "7nishchay-yuvaupmission.bihar.gov.in", true),
                    GroundedWebSource("PMS Scholarship Bihar", "https://pmsonline.bihar.gov.in/", "pmsonline.bihar.gov.in", true)
                ),
                isUrgent = true
            ),
            TarapurSarkariUpdateItem(
                id = "tarapur_pmayg_kisan_dbt",
                topic = SarkariUpdateTopic.KISAN_AWAS,
                titleHindi = "PM आवास योजना ग्रामीण (तारापुर प्रखंड) व किसान DBT अनुदान",
                summaryHindi = "तारापुर प्रखंड की पंचायतों में PM Awas Gramin (PMAY-G) लाभार्थी सूची, किस्त भुगतान स्थिति व किसानों के लिए बीज/डीजल अनुदान अपडेट।",
                eligibilityOrAction = "तारापुर ब्लॉक कार्यालय / ग्राम पंचायत से आवास सर्वे सत्यापन और dbtagriculture.bihar.gov.in पर किसान पंजीकरण संख्या जांचें।",
                statusBadge = "PMAY-G & Kisan DBT",
                portalName = "PM Awas Yojana Gramin",
                portalDomain = "pmayg.nic.in",
                portalUrl = "https://pmayg.nic.in/",
                extraGovSources = listOf(
                    GroundedWebSource("DBT Agriculture Bihar", "https://dbtagriculture.bihar.gov.in/", "dbtagriculture.bihar.gov.in", true)
                ),
                isUrgent = false
            ),
            TarapurSarkariUpdateItem(
                id = "tarapur_epds_sspmis_ration_pension",
                topic = SarkariUpdateTopic.PENSION_RATION,
                titleHindi = "तारापुर राशन कार्ड (ePDS) व सामाजिक सुरक्षा पेंशन (SSPMIS)",
                summaryHindi = "नया राशन कार्ड, सदस्य जोड़ना/हटाना, e-KYC अपडेट और मुख्यमंत्री वृद्धजन, विधवा व दिव्यांग पेंशन का जीवन प्रमाण-पत्र व भुगतान स्टेटस।",
                eligibilityOrAction = "राशन e-KYC नजदीकी PDS डीलर के ePOS मशीन पर और पेंशन आधार सत्यापन तारापुर प्रखंड RTPS काउंटर या sspmis.bihar.gov.in पर करें।",
                statusBadge = "e-KYC & DBT Status",
                portalName = "ePDS Bihar",
                portalDomain = "epds.bihar.gov.in",
                portalUrl = "https://epds.bihar.gov.in/",
                extraGovSources = listOf(
                    GroundedWebSource("SSPMIS Bihar Pension", "https://www.sspmis.bihar.gov.in/", "sspmis.bihar.gov.in", true)
                ),
                isUrgent = true
            ),
            TarapurSarkariUpdateItem(
                id = "tarapur_bhumi_dlrs_rtps",
                topic = SarkariUpdateTopic.LAND_RTPS,
                titleHindi = "तारापुर अंचल बिहार भूमि, विशेष भूमि सर्वेक्षण व RTPS सेवाएं",
                summaryHindi = "तारापुर अंचल के दाखिल-खारिज (Mutation), परिमार्जन प्लस, ऑनलाइन लगान रसीद, DLRS विशेष भूमि सर्वेक्षण व जाति/आय/निवास प्रमाण-पत्र।",
                eligibilityOrAction = "CO कार्यालय तारापुर में लंबित मामलों की स्थिति और ऑनलाइन प्रमाण-पत्र डाउनलोड केवल .gov.in पोर्टल से करें।",
                statusBadge = "Tarapur Anchal & RTPS",
                portalName = "Bihar Bhumi Portal",
                portalDomain = "biharbhumi.bihar.gov.in",
                portalUrl = "https://biharbhumi.bihar.gov.in/",
                extraGovSources = listOf(
                    GroundedWebSource("DLRS Special Survey", "https://dlrs.bihar.gov.in/services", "dlrs.bihar.gov.in", true),
                    GroundedWebSource("RTPS Service Online", "https://serviceonline.bihar.gov.in/", "serviceonline.bihar.gov.in", true)
                ),
                isUrgent = false
            )
        )
    }
}
