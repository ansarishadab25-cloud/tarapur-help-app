package com.example.data

data class RtpsQuickAction(
    val id: String,
    val label: String,
    val url: String = SarkariSevaData.RTPS_PORTAL_URL
)

data class RtpsServiceItem(
    val name: String,
    val keywords: String = "",
    val badge: String? = null
)

data class RtpsDepartmentDirectoryItem(
    val id: String,
    val departmentName: String,
    val shortHindiTag: String,
    val searchKeywords: String,
    val services: List<RtpsServiceItem>,
    val portalUrl: String = SarkariSevaData.RTPS_PORTAL_URL
)

object RtpsDirectoryData {

    const val PORTAL_URL = SarkariSevaData.RTPS_PORTAL_URL

    const val CITIZEN_TIP_HEADING = "महत्वपूर्ण सूचना"

    val CITIZEN_TIPS = listOf(
        "आवेदकों को RTPS Counter / कार्यालय जाने की जरूरत नहीं है — घर बैठे ऑनलाइन आवेदन करें (MeriPehchaan NSSO लॉगिन से)।",
        "प्रमाण पत्र सीधे SMS डाउनलोड लिंक, ईमेल, DigiLocker, या पोर्टल के \"Download Certificate\" से मिल जाता है।"
    )

    val QUICK_ACTIONS = listOf(
        RtpsQuickAction(
            id = "register_login",
            label = "Register Yourself / Login"
        ),
        RtpsQuickAction(
            id = "track_status",
            label = "Track Application Status"
        ),
        RtpsQuickAction(
            id = "download_certificate",
            label = "Download Certificate"
        ),
        RtpsQuickAction(
            id = "know_eligibility",
            label = "Know Your Eligibility"
        ),
        RtpsQuickAction(
            id = "rtps_appeal",
            label = "RTPS Appeal"
        )
    )

    val DEPARTMENTS = listOf(
        RtpsDepartmentDirectoryItem(
            id = "general_admin",
            departmentName = "General Administration Department",
            shortHindiTag = "सामान्य प्रशासन • जाति / आय / निवास / NCL / EWS",
            searchKeywords = "general administration gad jati jaati caste aay income niwas residential domicile ncl non creamy layer ews asset praman patra certificate",
            services = listOf(
                RtpsServiceItem(
                    name = "Residential Certificate",
                    keywords = "niwas awasiya domicile residence address praman patra"
                ),
                RtpsServiceItem(
                    name = "Caste Certificate",
                    keywords = "jati jaati caste category sc st obc ebc praman patra"
                ),
                RtpsServiceItem(
                    name = "Income Certificate",
                    keywords = "aay aaye income salary praman patra"
                ),
                RtpsServiceItem(
                    name = "Non Creamy Layer (Govt. of Bihar)",
                    keywords = "ncl non creamy layer bihar state obc bc ebc"
                ),
                RtpsServiceItem(
                    name = "Non Creamy Layer (Govt. of India)",
                    keywords = "ncl non creamy layer central india govt obc"
                ),
                RtpsServiceItem(
                    name = "Income & Asset Certificate (EWS)",
                    keywords = "ews income asset economically weaker section aay sampatti"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "planning_dev",
            departmentName = "Planning & Development Department (Birth & Death)",
            shortHindiTag = "योजना एवं विकास • जन्म / मृत्यु प्रमाण पत्र",
            searchKeywords = "planning development birth death janm janam mrityu crs counter certificate",
            services = listOf(
                RtpsServiceItem(
                    name = "Issuance of Birth Certificate (RTPS Counter)",
                    keywords = "birth janm janam certificate rtps counter baby child"
                ),
                RtpsServiceItem(
                    name = "Issuance of Death Certificate (RTPS Counter)",
                    keywords = "death mrityu certificate rtps counter"
                ),
                RtpsServiceItem(
                    name = "Online Application for Birth/Death Certificate (CRS)",
                    keywords = "online birth death janm mrityu crs civil registration system"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "home_dept",
            departmentName = "Home Department",
            shortHindiTag = "गृह विभाग • आचरण प्रमाण पत्र",
            searchKeywords = "home department character acharan police verification certificate",
            services = listOf(
                RtpsServiceItem(
                    name = "Issuance of Character Certificate (आचरण प्रमाण पत्र)",
                    keywords = "character acharan police verification conduct certificate आचरण प्रमाण पत्र"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "food_consumer",
            departmentName = "Food & Consumer Protection Department",
            shortHindiTag = "खाद्य एवं उपभोक्ता संरक्षण • राशन कार्ड",
            searchKeywords = "food consumer protection ration rashan card pds khadya dealer",
            services = listOf(
                RtpsServiceItem(
                    name = "Application for Ration Card",
                    keywords = "ration rashan card new member pds khadya"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "energy_bijli",
            departmentName = "Energy Department (Bijli)",
            shortHindiTag = "ऊर्जा विभाग • नया बिजली कनेक्शन (SBPDCL / NBPDCL)",
            searchKeywords = "energy bijli electricity power meter connection light sbpdcl nbpdcl tarapur munger south north bihar",
            services = listOf(
                RtpsServiceItem(
                    name = "Application for New Electricity Connection — South Bihar Power Distribution Company Ltd. (SBPDCL — for Tarapur/Munger)",
                    keywords = "bijli electricity new connection meter sbpdcl south bihar tarapur munger",
                    badge = "Tarapur / Munger"
                ),
                RtpsServiceItem(
                    name = "Application for New Electricity Connection — North Bihar Power Distribution Company Ltd. (NBPDCL)",
                    keywords = "bijli electricity new connection meter nbpdcl north bihar"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "health_dept",
            departmentName = "Health Department",
            shortHindiTag = "स्वास्थ्य विभाग • आयुष्मान भारत कार्ड",
            searchKeywords = "health swasthya ayushman bharat pmjay hospital golden card medical treatment",
            services = listOf(
                RtpsServiceItem(
                    name = "Ayushman Bharat Pradhan Mantri Jan Arogya Yojana",
                    keywords = "ayushman bharat pmjay golden card health hospital free treatment swasthya"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "revenue_land",
            departmentName = "Revenue & Land Reforms",
            shortHindiTag = "राजस्व एवं भूमि सुधार • म्यूटेशन / जमाबंदी / LPC / लगान",
            searchKeywords = "revenue land reforms jameen zameen bhumi mutation dakhil kharij jamabandi lpc lagan rasid parimarjan",
            services = listOf(
                RtpsServiceItem(
                    name = "Online Mutation & Status",
                    keywords = "mutation dakhil kharij jameen land status"
                ),
                RtpsServiceItem(
                    name = "Online Jamabandi View & Print",
                    keywords = "jamabandi register 2 view print jameen land khata khesra"
                ),
                RtpsServiceItem(
                    name = "LPC Application & Status",
                    keywords = "lpc land possession certificate bhumi swami status"
                ),
                RtpsServiceItem(
                    name = "Online Lagan Payment",
                    keywords = "lagan bhu lagan tax rasid receipt payment"
                ),
                RtpsServiceItem(
                    name = "Parimarjan (Jamabandi Correction)",
                    keywords = "parimarjan correction sudhar jamabandi error"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "prohibition_registration",
            departmentName = "Prohibition, Excise & Registration Department",
            shortHindiTag = "निबंधन एवं उत्पाद • विवाह / रजिस्ट्री / MVR / सोसाइटी",
            searchKeywords = "prohibition excise registration marriage shadi vivah registry land flat slot epayment mvr encumbrance loan debt society firm",
            services = listOf(
                RtpsServiceItem(
                    name = "Marriage Registration",
                    keywords = "marriage shadi vivah certificate registration husband wife"
                ),
                RtpsServiceItem(
                    name = "Booking/Cancel Slot for Land/Flat Registration",
                    keywords = "slot booking cancel land flat registry jameen nibandhan"
                ),
                RtpsServiceItem(
                    name = "E-Payment for Registration",
                    keywords = "epayment e-payment stamp duty registration fee"
                ),
                RtpsServiceItem(
                    name = "Minimum Value Register (MVR)",
                    keywords = "mvr minimum value register land circle rate price"
                ),
                RtpsServiceItem(
                    name = "Loan Encumbrance & Debt Obligation Certificate",
                    keywords = "loan encumbrance debt obligation non encumbrance ec certificate"
                ),
                RtpsServiceItem(
                    name = "Society/Firm Registration",
                    keywords = "society firm ngo trust club registration"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "transport_parivahan",
            departmentName = "Transport Department (Parivahan)",
            shortHindiTag = "परिवहन विभाग • DL / LL / RC / Fitness / Challan / PUC",
            searchKeywords = "transport parivahan driving license dl learner license ll mock test renewal duplicate address photo extract idp rc fitness registration surrender permit puc echallan challan noc vehicle bike car",
            services = listOf(
                RtpsServiceItem(
                    name = "Learner License (LL)",
                    keywords = "learner license ll learning driving bike car"
                ),
                RtpsServiceItem(
                    name = "LL Test & Mock Test",
                    keywords = "ll test mock test learner driving exam"
                ),
                RtpsServiceItem(
                    name = "Driving License (DL)",
                    keywords = "driving license dl new driving licence"
                ),
                RtpsServiceItem(
                    name = "DL Renewal / Duplicate / Address or Photo Change / Extract / Replacement / IDP",
                    keywords = "dl renewal duplicate address photo change extract replacement idp international driving permit"
                ),
                RtpsServiceItem(
                    name = "Duplicate RC",
                    keywords = "duplicate rc registration certificate vehicle smart card"
                ),
                RtpsServiceItem(
                    name = "Fitness Certificate",
                    keywords = "fitness certificate commercial vehicle gadi"
                ),
                RtpsServiceItem(
                    name = "Registration Renewal",
                    keywords = "rc registration renewal 15 years vehicle"
                ),
                RtpsServiceItem(
                    name = "RC Surrender/Cancellation",
                    keywords = "rc surrender cancellation scrap vehicle"
                ),
                RtpsServiceItem(
                    name = "Online Permit",
                    keywords = "permit national state auto tempo bus truck"
                ),
                RtpsServiceItem(
                    name = "P.U.C.",
                    keywords = "puc pollution under control certificate emission"
                ),
                RtpsServiceItem(
                    name = "E-Challan",
                    keywords = "echallan e-challan traffic fine challan payment"
                ),
                RtpsServiceItem(
                    name = "CC/NOC",
                    keywords = "cc noc clearance certificate vehicle transfer"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "labour_migrant",
            departmentName = "Labour Resources & Migrant Workers Welfare Department",
            shortHindiTag = "श्रम संसाधन • लेबर कार्ड / प्रवासी श्रमिक योजना",
            searchKeywords = "labour labor resources migrant workers welfare shramik majdoor mazdoor pravasi accident compensation construction labour card return verify",
            services = listOf(
                RtpsServiceItem(
                    name = "Bihar State Non-Resident Labour Accident Compensation Scheme",
                    keywords = "non resident migrant pravasi labour accident compensation scheme"
                ),
                RtpsServiceItem(
                    name = "Bihar Building & Other Construction Workers Welfare Scheme (Labour Card)",
                    keywords = "building construction worker welfare labour card majdoor shramik bocw"
                ),
                RtpsServiceItem(
                    name = "Single Integrated Return Filing",
                    keywords = "single integrated return filing shop establishment employer"
                ),
                RtpsServiceItem(
                    name = "Verify Certificates (before 25/04/2017)",
                    keywords = "verify old labour certificate 25/04/2017"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "agriculture_weights",
            departmentName = "Agriculture / Weights & Measures (Maap-Taul)",
            shortHindiTag = "कृषि / माप-तौल • तराजू-बांट सत्यापन एवं लाइसेंस",
            searchKeywords = "agriculture krishi weights measures maap taul map taul taraju kanta stamping verification manufacturer dealer repairer licence package commodities",
            services = listOf(
                RtpsServiceItem(
                    name = "Verification & Stamping of Weights & Measures Instruments",
                    keywords = "verification stamping weights measures maap taul taraju kanta electronic scale"
                ),
                RtpsServiceItem(
                    name = "Manufacturer/Dealer/Repairer Licence & Renewal",
                    keywords = "manufacturer dealer repairer licence license renewal maap taul"
                ),
                RtpsServiceItem(
                    name = "Package Commodities Registration",
                    keywords = "package commodities packer importer registration maap taul"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "tourism_dept",
            departmentName = "Tourism Department",
            shortHindiTag = "पर्यटन विभाग • होटल एवं टूर ऑपरेटर मान्यता",
            searchKeywords = "tourism paryatan hotel recognition renewal tour operator travel agent",
            services = listOf(
                RtpsServiceItem(
                    name = "Recognition & Renewal of Hotel",
                    keywords = "hotel recognition renewal hospitality lodge resort"
                ),
                RtpsServiceItem(
                    name = "Tour Operators / Travel Agents",
                    keywords = "tour operators travel agents tourism agency"
                )
            )
        ),
        RtpsDepartmentDirectoryItem(
            id = "environment_forest",
            departmentName = "Environment, Forest & Climate Change Department",
            shortHindiTag = "पर्यावरण, वन एवं जलवायु परिवर्तन • वन दूरी प्रमाण पत्र",
            searchKeywords = "environment forest climate change van jungle paryavaran non forest land distance certificate noc",
            services = listOf(
                RtpsServiceItem(
                    name = "Non Forest Land / Distance from Forest Area Certificate",
                    keywords = "non forest land distance from forest area certificate van noc"
                )
            )
        )
    )

    data class FilteredDepartmentMatch(
        val department: RtpsDepartmentDirectoryItem,
        val matchedServices: List<RtpsServiceItem>,
        val isFiltered: Boolean
    )

    fun filterDepartments(query: String): List<FilteredDepartmentMatch> {
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) {
            return DEPARTMENTS.map {
                FilteredDepartmentMatch(
                    department = it,
                    matchedServices = it.services,
                    isFiltered = false
                )
            }
        }

        return DEPARTMENTS.mapNotNull { dept ->
            val deptHaystack = "${dept.departmentName} ${dept.shortHindiTag} ${dept.searchKeywords}".lowercase()
            val matchingServices = dept.services.filter { service ->
                val combined = "$deptHaystack ${service.name} ${service.keywords}".lowercase()
                tokens.all { token -> combined.contains(token) }
            }
            val deptMatchesDirectly = tokens.all { token -> deptHaystack.contains(token) }

            when {
                matchingServices.isNotEmpty() -> {
                    val isServiceSpecific = matchingServices.size < dept.services.size
                    FilteredDepartmentMatch(
                        department = dept,
                        matchedServices = if (isServiceSpecific) matchingServices else dept.services,
                        isFiltered = true
                    )
                }
                deptMatchesDirectly -> {
                    FilteredDepartmentMatch(
                        department = dept,
                        matchedServices = dept.services,
                        isFiltered = true
                    )
                }
                else -> null
            }
        }
    }
}
