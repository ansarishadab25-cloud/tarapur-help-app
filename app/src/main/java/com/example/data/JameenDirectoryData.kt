package com.example.data

data class OfficialLandPortalTile(
    val id: String,
    val hindiTitle: String,
    val englishSubtitle: String,
    val url: String,
    val badge: String
)

data class BiharBhumiServiceItem(
    val title: String,
    val keywords: String,
    val url: String = JameenDirectoryData.BIHAR_BHUMI_URL,
    val isNew: Boolean = false,
    val directPortalLabel: String? = null
)

data class BiharBhumiCategory(
    val id: String,
    val hindiTitle: String,
    val subtitle: String,
    val searchKeywords: String,
    val services: List<BiharBhumiServiceItem>,
    val portalUrl: String = JameenDirectoryData.BIHAR_BHUMI_URL
)

data class HindiGuideStep(
    val number: Int,
    val title: String,
    val detail: String
)

object JameenDirectoryData {

    const val BIHAR_BHUMI_URL = "https://biharbhumi.bihar.gov.in/Biharbhumi/"
    const val BHU_ABHILEKH_URL = "https://bhuabhilekh.bihar.gov.in/bhu-lekh/"
    const val BHU_ABHILEKH_DASHBOARD_URL = "https://bhuabhilekh.bihar.gov.in/bhu-lekh/dashboard"
    const val APNA_KHATA_ROR_URL = "https://land.bihar.gov.in/Ror2025/RoR.aspx"
    const val BHU_NAKSHA_URL = "https://bhunaksha.bihar.gov.in/"
    const val BHU_LAGAN_URL = "https://bhulagan.bihar.gov.in/"
    const val DLRS_SURVEY_URL = "https://dlrs.bihar.gov.in/services"
    const val PARIMARJAN_PLUS_URL = "https://parimarjanplus.bihar.gov.in/"

    // 1. Top Quick-Launch Official Land Portals Grid (6 .gov.in portals)
    val OFFICIAL_LAND_PORTALS = listOf(
        OfficialLandPortalTile(
            id = "bihar_bhumi",
            hindiTitle = "बिहार भूमि",
            englishSubtitle = "Bihar Bhumi",
            url = BIHAR_BHUMI_URL,
            badge = "मुख्य पोर्टल"
        ),
        OfficialLandPortalTile(
            id = "bhu_abhilekh",
            hindiTitle = "भू-अभिलेख",
            englishSubtitle = "Bhu-Abhilekh",
            url = BHU_ABHILEKH_URL,
            badge = "सत्यापित प्रति"
        ),
        OfficialLandPortalTile(
            id = "apna_khata_ror",
            hindiTitle = "अपना खाता",
            englishSubtitle = "RoR 2025",
            url = APNA_KHATA_ROR_URL,
            badge = "खतियान देखें"
        ),
        OfficialLandPortalTile(
            id = "bhu_naksha",
            hindiTitle = "भू-नक्शा",
            englishSubtitle = "Bhu-Naksha",
            url = BHU_NAKSHA_URL,
            badge = "डिजिटल नक्शा"
        ),
        OfficialLandPortalTile(
            id = "bhu_lagan",
            hindiTitle = "भू-लगान",
            englishSubtitle = "Online Receipt",
            url = BHU_LAGAN_URL,
            badge = "लगान रसीद"
        ),
        OfficialLandPortalTile(
            id = "dlrs_survey",
            hindiTitle = "DLRS बिहार भूमि सर्वेक्षण",
            englishSubtitle = "Bihar Land Survey",
            url = DLRS_SURVEY_URL,
            badge = "भूमि सर्वे"
        )
    )

    // 2. Bihar Bhumi Complete Directory (4 Expandable Hindi Categories)
    val BIHAR_BHUMI_CATEGORIES = listOf(
        BiharBhumiCategory(
            id = "dakhil_kharij",
            hindiTitle = "दाखिल-खारिज (Mutation)",
            subtitle = "ऑनलाइन आवेदन, स्थिति, CO वापस आवेदन, आपत्ति व त्रुटि जांच",
            searchKeywords = "dakhil kharij mutation दाखिल खारिज म्यूटेशन aavedan status co return object aapatti truti nibandhan sarkari bhumi",
            services = listOf(
                BiharBhumiServiceItem(
                    title = "ऑनलाइन दाखिल ख़ारिज आवेदन",
                    keywords = "online dakhil kharij mutation apply aavedan म्यूटेशन दाखिल खारिज"
                ),
                BiharBhumiServiceItem(
                    title = "दाखिल-खारिज आवेदन की स्थिति देखें",
                    keywords = "mutation status sthiti check dakhil kharij स्थिति म्यूटेशन"
                ),
                BiharBhumiServiceItem(
                    title = "CO द्वारा वापस किया गया आवेदन",
                    keywords = "co dwara wapas returned application revert दाखिल खारिज"
                ),
                BiharBhumiServiceItem(
                    title = "त्रुटि जांच",
                    keywords = "truti janch error check defect correction त्रुटि जांच"
                ),
                BiharBhumiServiceItem(
                    title = "दाखिल-खारिज वाद पर आपत्ति",
                    keywords = "objection aapatti mutation case vaad आपत्ति दाखिल खारिज"
                ),
                BiharBhumiServiceItem(
                    title = "निबन्धन के साथ प्रपत्र",
                    keywords = "nibandhan registration form prapatra suomoto registry निबन्धन"
                ),
                BiharBhumiServiceItem(
                    title = "सरकारी भूमि का दाखिल ख़ारिज",
                    keywords = "sarkari bhumi government land mutation सरकारी भूमि"
                )
            )
        ),
        BiharBhumiCategory(
            id = "jamabandi_lagan_lpc",
            hindiTitle = "जमाबंदी, लगान, LPC व परिमार्जन",
            subtitle = "22 भाषाओं में जमाबंदी, भू-लगान रसीद, परिमार्जन प्लस, LPC व SMS अलर्ट",
            searchKeywords = "jamabandi panji 22 languages lagan rasid receipt bhulagan parimarjan plus lpc aadhaar mobile seeding sms alert जमाबंदी लगान परिमार्जन",
            services = listOf(
                BiharBhumiServiceItem(
                    title = "जमाबंदी पंजी देखें (व सभी 22 भाषाओं में)",
                    keywords = "jamabandi panji register 2 22 languages bhasha जमाबंदी पंजी"
                ),
                BiharBhumiServiceItem(
                    title = "भू-लगान (ऑनलाइन लगान भुगतान व रसीद)",
                    keywords = "bhu lagan tax payment rasid receipt भू-लगान लगान रसीद",
                    url = BHU_LAGAN_URL,
                    directPortalLabel = "bhulagan.bihar.gov.in"
                ),
                BiharBhumiServiceItem(
                    title = "परिमार्जन प्लस (आवेदन व स्थिति / CO द्वारा वापस)",
                    keywords = "parimarjan plus correction sudhar status co wapas परिमार्जन प्लस",
                    url = PARIMARJAN_PLUS_URL,
                    directPortalLabel = "parimarjanplus.bihar.gov.in"
                ),
                BiharBhumiServiceItem(
                    title = "ऑनलाइन LPC आवेदन व स्थिति",
                    keywords = "lpc land possession certificate online apply status एलपीसी"
                ),
                BiharBhumiServiceItem(
                    title = "आधार/मोबाइल सीडिंग स्थिति",
                    keywords = "aadhaar mobile seeding link status आधार मोबाइल सीडिंग"
                ),
                BiharBhumiServiceItem(
                    title = "SMS अलर्ट सेवा",
                    keywords = "sms alert seva notification jamabandi एसएमएस अलर्ट"
                )
            )
        ),
        BiharBhumiCategory(
            id = "naksha_emapi_kaithi",
            hindiTitle = "नक्शा, ई-मापी, कैथी अनुवाद व सर्वे",
            subtitle = "भू-मानचित्र, भू-अभिलेख, ऑनलाइन मापी, डोरस्टेप मैप, कैथी अनुवाद व DLRS",
            searchKeywords = "naksha manchitra bhuabhilekh e-mapi emapi mapi amin doorstep map delivery kaithi translation anuvad dlrs survey नक्शा ई-मापी कैथी सर्वे",
            services = listOf(
                BiharBhumiServiceItem(
                    title = "भू-मानचित्र (डिजिटल नक्शा व चौहद्दी)",
                    keywords = "bhu naksha manchitra map chauhaddi plot भू-नक्शा नक्शा मानचित्र",
                    url = BHU_NAKSHA_URL,
                    directPortalLabel = "bhunaksha.bihar.gov.in"
                ),
                BiharBhumiServiceItem(
                    title = "भू-अभिलेख (खतियान व स्कैन रिकॉर्ड)",
                    keywords = "bhu abhilekh khatiyan certified copy scan record भू-अभिलेख",
                    url = BHU_ABHILEKH_URL,
                    directPortalLabel = "bhuabhilekh.bihar.gov.in"
                ),
                BiharBhumiServiceItem(
                    title = "ई-मापी (ऑनलाइन जमीन मापी)",
                    keywords = "e-mapi emapi online jameen mapi measurement amin ई-मापी मापी"
                ),
                BiharBhumiServiceItem(
                    title = "राजस्व मानचित्रों की दरवाजे तक वितरण सेवा",
                    keywords = "doorstep delivery revenue map naksha home delivery मानचित्र वितरण"
                ),
                BiharBhumiServiceItem(
                    title = "कैथी दस्तावेज़ अनुवाद सेवा",
                    keywords = "kaithi script document translation anuvad purana khatiyan कैथी अनुवाद",
                    isNew = true
                ),
                BiharBhumiServiceItem(
                    title = "DLRS बिहार भूमि सर्वेक्षण",
                    keywords = "dlrs bihar special land survey bhumi sarvekshan prapatra सर्वे",
                    url = DLRS_SURVEY_URL,
                    directPortalLabel = "dlrs.bihar.gov.in"
                )
            )
        ),
        BiharBhumiCategory(
            id = "nyayalaya_abhiyan",
            hindiTitle = "न्यायालय, शिकायत व विशेष अभियान",
            subtitle = "CO कोर्ट कॉज लिस्ट, RCMS, भूमि न्यायाधिकरण, महा-अभियान व प्रशिक्षण",
            searchKeywords = "court nyayalaya cause list co rcms tribunal shikayat aam suchna rajaswa maha abhiyan land acquisition bhumi adhigrahan video training न्यायालय शिकायत अभियान",
            services = listOf(
                BiharBhumiServiceItem(
                    title = "कॉज लिस्ट — अंचलाधिकारी न्यायालय",
                    keywords = "cause list anchaladhikari co court hearing date कॉज लिस्ट न्यायालय",
                    isNew = true
                ),
                BiharBhumiServiceItem(
                    title = "राजस्व न्यायालय प्रबंधन प्रणाली (RCMS)",
                    keywords = "rcms revenue court management system case order dclr राजस्व न्यायालय"
                ),
                BiharBhumiServiceItem(
                    title = "बिहार भूमि न्यायाधिकरण",
                    keywords = "bihar land tribunal bhumi nyayadhikaran blt न्यायाधिकरण"
                ),
                BiharBhumiServiceItem(
                    title = "जन शिकायत पोर्टल व आम सूचना",
                    keywords = "jan shikayat public grievance notice aam suchna जन शिकायत"
                ),
                BiharBhumiServiceItem(
                    title = "राजस्व महा-अभियान आवेदन स्थिति",
                    keywords = "rajaswa maha abhiyan special campaign application status महा-अभियान",
                    isNew = true
                ),
                BiharBhumiServiceItem(
                    title = "भूमि अधिग्रहण ऑनलाइन रिपोर्टिंग पोर्टल",
                    keywords = "land acquisition bhumi adhigrahan online reporting compensation अधिग्रहण",
                    isNew = true
                ),
                BiharBhumiServiceItem(
                    title = "वीडियो प्रशिक्षण व सहायता",
                    keywords = "video training help tutorial sahayata guide प्रशिक्षण सहायता"
                )
            )
        )
    )

    // 3. बिहार भू-अभिलेख — सत्यापित प्रति Services & 4-Step Guide
    val BHU_ABHILEKH_SERVICES = listOf(
        "खतियान / पुराने स्कैन रिकॉर्ड फ्री देखें",
        "डिजिटल हस्ताक्षरित सत्यापित प्रति (QR Code) व म्यूटेशन वाद प्रति डाउनलोड करें",
        "Track Document / Map / Raised Request Status"
    )

    val BHU_ABHILEKH_STEPS = listOf(
        HindiGuideStep(
            number = 1,
            title = "Public Login",
            detail = "bhuabhilekh.bihar.gov.in खोलें और \"Public Login\" चुनें।"
        ),
        HindiGuideStep(
            number = 2,
            title = "मोबाइल OTP",
            detail = "अपना मोबाइल नंबर डालें और OTP से सुरक्षित लॉगिन करें।"
        ),
        HindiGuideStep(
            number = 3,
            title = "जिला, अंचल, मौजा व खाता/खेसरा Search",
            detail = "जिला: Munger (मुंगेर), अंचल: Tarapur (तारापुर), अपना मौजा और खाता/खेसरा सर्च करें।"
        ),
        HindiGuideStep(
            number = 4,
            title = "View या Apply for Download Copy",
            detail = "रिकॉर्ड फ्री देखें या QR Code वाली डिजिटल सत्यापित प्रति (Download Copy) के लिए आवेदन करें।"
        )
    )

    // 4. अपना खाता देखें — अधिकार अभिलेख / RoR 2025 4-Step Hindi Guide
    val APNA_KHATA_STEPS = listOf(
        HindiGuideStep(
            number = 1,
            title = "जिला (मुंगेर) व अंचल (तारापुर) चुनें",
            detail = "बिहार के नक्शे से जिला 'मुंगेर' और फिर अंचल 'तारापुर' पर क्लिक करें।"
        ),
        HindiGuideStep(
            number = 2,
            title = "मौजा चुनें",
            detail = "अपने गांव / मौजा का नाम सूची या हिंदी अक्षर से चुनें।"
        ),
        HindiGuideStep(
            number = 3,
            title = "खाता / खेसरा / नाम सर्च करें",
            detail = "खाता संख्या, खेसरा संख्या, खाताधारी का नाम या 'समस्त खाते' चुनकर सर्च करें।"
        ),
        HindiGuideStep(
            number = 4,
            title = "\"अधिकार अभिलेख देखें\" से खतियान देखें व प्रिंट करें",
            detail = "अपने नाम के सामने \"अधिकार अभिलेख देखें\" पर टैप कर पूरा खतियान देखें व प्रिंट करें।"
        )
    )

    data class FilteredBhumiCategory(
        val category: BiharBhumiCategory,
        val matchedServices: List<BiharBhumiServiceItem>,
        val isFiltered: Boolean
    )

    fun filterBiharBhumiCategories(query: String): List<FilteredBhumiCategory> {
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) {
            return BIHAR_BHUMI_CATEGORIES.map {
                FilteredBhumiCategory(
                    category = it,
                    matchedServices = it.services,
                    isFiltered = false
                )
            }
        }

        return BIHAR_BHUMI_CATEGORIES.mapNotNull { cat ->
            val catHaystack = "${cat.hindiTitle} ${cat.subtitle} ${cat.searchKeywords}".lowercase()
            val matchingServices = cat.services.filter { service ->
                val combined = "$catHaystack ${service.title} ${service.keywords}".lowercase()
                tokens.all { token -> combined.contains(token) }
            }
            val catMatchesDirectly = tokens.all { token -> catHaystack.contains(token) }

            when {
                matchingServices.isNotEmpty() -> {
                    val isServiceSpecific = matchingServices.size < cat.services.size
                    FilteredBhumiCategory(
                        category = cat,
                        matchedServices = if (isServiceSpecific) matchingServices else cat.services,
                        isFiltered = true
                    )
                }
                catMatchesDirectly -> {
                    FilteredBhumiCategory(
                        category = cat,
                        matchedServices = cat.services,
                        isFiltered = true
                    )
                }
                else -> null
            }
        }
    }
}
