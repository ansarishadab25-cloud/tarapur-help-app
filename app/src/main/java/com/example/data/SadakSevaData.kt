package com.example.data

data class SadakPortalAction(
    val id: String,
    val label: String,
    val url: String,
    val isPrimary: Boolean = false
)

data class SadakHelplineAction(
    val id: String,
    val label: String,
    val dialNumber: String
)

data class SadakRoadCategory(
    val id: String,
    val badge: String,
    val titleHindi: String,
    val titleEnglish: String,
    val description: String,
    val portals: List<SadakPortalAction>,
    val helplines: List<SadakHelplineAction>,
    val officerEmail: String?,
    val officerEmailLabel: String?,
    val formSubTypeIndex: Int
)

object SadakSevaData {

    val ROAD_CATEGORIES: List<SadakRoadCategory> = listOf(
        SadakRoadCategory(
            id = "national_highway",
            badge = "NH • NHAI 24x7",
            titleHindi = "1. राष्ट्रीय राजमार्ग (National Highway — NH)",
            titleEnglish = "NHAI • Rajmargyatra Complaint • 1033 Helpline • CPGRAMS",
            description = "राष्ट्रीय राजमार्ग (NH) पर गड्ढे, टोल, दुर्घटना सहायता, स्ट्रीट लाइट या रखरखाव से जुड़ी शिकायतों हेतु 24x7 NHAI सेवा व Rajmargyatra पोर्टल।",
            portals = listOf(
                SadakPortalAction(
                    id = "nhai_rajmargyatra",
                    label = "Rajmargyatra Complaint",
                    url = "https://rajmargyatra.nhai.gov.in/complaint-login-page",
                    isPrimary = true
                ),
                SadakPortalAction(
                    id = "nhai_official",
                    label = "NHAI Official Portal",
                    url = "https://nhai.gov.in/"
                ),
                SadakPortalAction(
                    id = "nhai_cpgrams",
                    label = "CPGRAMS Central Portal",
                    url = "https://pgportal.gov.in/"
                )
            ),
            helplines = listOf(
                SadakHelplineAction(
                    id = "nhai_1033",
                    label = "24x7 Helpline 1033",
                    dialNumber = "1033"
                )
            ),
            officerEmail = null,
            officerEmailLabel = null,
            formSubTypeIndex = 0
        ),
        SadakRoadCategory(
            id = "state_highway_zila",
            badge = "SH & Zila Sadak • RCD Bihar",
            titleHindi = "2. राज्य राजमार्ग एवं जिला सड़क (SH & Zila Sadak)",
            titleEnglish = "Road Construction Dept Bihar • PMIS • Lok Shikayat • Bihar Sahyog",
            description = "तारापुर–सुल्तानगंज, तारापुर–खड़गपुर एवं मुंगेर जिला मुख्य सड़कों की मरम्मत, पुलिया व पथ निर्माण विभाग (RCD Bihar) की शिकायतें।",
            portals = listOf(
                SadakPortalAction(
                    id = "rcd_bihar",
                    label = "Road Construction Dept Bihar",
                    url = "https://state.bihar.gov.in/rcd/",
                    isPrimary = true
                ),
                SadakPortalAction(
                    id = "rcd_pmis",
                    label = "PMIS (RCD Online)",
                    url = "http://rcdonline.bihar.gov.in/"
                ),
                SadakPortalAction(
                    id = "rcd_lok_shikayat",
                    label = "Bihar Lok Shikayat",
                    url = "https://lokshikayat.bihar.gov.in/"
                ),
                SadakPortalAction(
                    id = "rcd_bihar_sahyog",
                    label = "Bihar Sahyog Complaint",
                    url = "https://sahyog.bihar.gov.in/Sahyog/ComplaintRegistration.aspx"
                )
            ),
            helplines = listOf(
                SadakHelplineAction(
                    id = "lok_shikayat_1800",
                    label = "Lok Shikayat 1800-345-6284",
                    dialNumber = "18003456284"
                ),
                SadakHelplineAction(
                    id = "bihar_sahyog_1100",
                    label = "Bihar Sahyog 1100",
                    dialNumber = "1100"
                )
            ),
            officerEmail = "secyrcd-bih@nic.in",
            officerEmailLabel = "Secretary RCD: secyrcd-bih@nic.in",
            formSubTypeIndex = 1
        ),
        SadakRoadCategory(
            id = "gramin_sadak_pmgsy",
            badge = "PMGSY / MMGSY • RWD Bihar",
            titleHindi = "3. ग्रामीण सड़क (Gramin Sadak — PMGSY / MMGSY)",
            titleEnglish = "Rural Works Dept Bihar • OMMAS PMGSY • Meri Sadak App",
            description = "तारापुर प्रखंड के गांवों को जोड़ने वाली प्रधानमंत्री / मुख्यमंत्री ग्राम सड़क योजना (PMGSY / MMGSY) की जर्जर सड़कों की शिकायत व स्टेटस।",
            portals = listOf(
                SadakPortalAction(
                    id = "rwd_bihar",
                    label = "Rural Works Dept Bihar",
                    url = "https://state.bihar.gov.in/rwdbihar/",
                    isPrimary = true
                ),
                SadakPortalAction(
                    id = "ommas_pmgsy",
                    label = "OMMAS PMGSY Portal",
                    url = "https://pmgsy.dord.gov.in/"
                ),
                SadakPortalAction(
                    id = "meri_sadak_app",
                    label = "Meri Sadak App (Play Store)",
                    url = "https://play.google.com/store/apps/details?id=com.cdac.pmgsy.citizen"
                )
            ),
            helplines = listOf(
                SadakHelplineAction(
                    id = "rwd_bhagalpur_ce3",
                    label = "Bhagalpur Zone CE-3: 9296792561",
                    dialNumber = "9296792561"
                )
            ),
            officerEmail = null,
            officerEmailLabel = null,
            formSubTypeIndex = 2
        ),
        SadakRoadCategory(
            id = "gaon_ward_gali_nali",
            badge = "Tarapur Ward 1–17 & Gram Panchayat",
            titleHindi = "4. गांव / वार्ड के अंदर की सड़क (गली-नाली)",
            titleEnglish = "Tarapur Nagar Panchayat (Ward 1–17) & Gram Panchayat / BDO Tarapur",
            description = "नगर पंचायत तारापुर (वार्ड 01 से 17) और ग्रामीण पंचायतों की अंदरूनी PCC सड़क, ढक्कन टूटे नाले, जलजमाव एवं गली-नाली निर्माण व मरम्मत।",
            portals = listOf(
                SadakPortalAction(
                    id = "tarapur_np_grievance",
                    label = "Tarapur Nagar Panchayat Grievance",
                    url = "https://www.tarapurnagarpanchayat.in/grievance",
                    isPrimary = true
                )
            ),
            helplines = listOf(
                SadakHelplineAction(
                    id = "tarapur_np_call",
                    label = "Nagar Panchayat +91 9401674074",
                    dialNumber = "+919401674074"
                ),
                SadakHelplineAction(
                    id = "bdo_tarapur_call",
                    label = "BDO Tarapur 9031071641",
                    dialNumber = "9031071641"
                )
            ),
            officerEmail = "bdo.tar-mg-bih@nic.in",
            officerEmailLabel = "BDO Tarapur: bdo.tar-mg-bih@nic.in",
            formSubTypeIndex = 3
        )
    )

    fun buildShikayatTarget(category: SadakRoadCategory): ShikayatTarget {
        return when (category.id) {
            "state_highway_zila" -> ShikayatTarget(
                departmentName = "Road Construction Dept Bihar (SH & Zila Sadak)",
                officerDesignationHindi = "सचिव, पथ निर्माण विभाग (RCD Bihar) / कार्यपालक अभियंता, मुंगेर",
                officeAddressHindi = "पथ निर्माण विभाग, बिहार सरकार / पथ प्रमंडल मुंगेर",
                issueTitle = "State Highway / Zila Sadak मरम्मत शिकायत",
                hindiSubject = "तारापुर क्षेत्र की राज्य राजमार्ग / जिला सड़क (SH/Zila Sadak) की शीघ्र मरम्मत के संबंध में",
                defaultProblemDetails = "तारापुर–मुंगेर क्षेत्र की मुख्य जिला / राज्य सड़क पर बड़े गड्ढे व जलजमाव के कारण आवागमन बाधित है। कृपया शीघ्र स्थल जांच कर मरम्मत कार्य करवाया जाए।",
                officerEmail = "secyrcd-bih@nic.in",
                portalUrl = "https://lokshikayat.bihar.gov.in/",
                portalLabel = "Bihar Lok Shikayat"
            )
            "gaon_ward_gali_nali" -> ShikayatTarget(
                departmentName = "Tarapur Nagar Panchayat / BDO Tarapur (Gali-Nali)",
                officerDesignationHindi = "कार्यपालक पदाधिकारी (नगर पंचायत तारापुर) / प्रखंड विकास पदाधिकारी (BDO)",
                officeAddressHindi = "तारापुर, जिला - मुंगेर, बिहार - 813221",
                issueTitle = "गली-नाली व वार्ड सड़क शिकायत (तारापुर)",
                hindiSubject = "तारापुर वार्ड / ग्राम पंचायत की अंदरूनी गली-नाली सड़क मरम्मत एवं जल निकासी के संबंध में",
                defaultProblemDetails = "हमारे वार्ड / गांव की अंदरूनी गली की PCC सड़क व नाली क्षतिग्रस्त होने से जलजमाव और आवागमन की समस्या है। कृपया शीघ्र मरम्मत करवाएं।",
                officerEmail = "bdo.tar-mg-bih@nic.in",
                portalUrl = "https://www.tarapurnagarpanchayat.in/grievance",
                portalLabel = "Tarapur NP Grievance"
            )
            "gramin_sadak_pmgsy" -> ShikayatTarget(
                departmentName = "Rural Works Dept Bihar (PMGSY / MMGSY)",
                officerDesignationHindi = "मुख्य अभियंता-3 (भागलपुर प्रक्षेत्र) / कार्यपालक अभियंता, ग्रामीण कार्य विभाग",
                officeAddressHindi = "ग्रामीण कार्य विभाग, कार्य प्रमंडल तारापुर-मुंगेर, बिहार",
                issueTitle = "Gramin Sadak (PMGSY / MMGSY) शिकायत",
                hindiSubject = "तारापुर प्रखंड की ग्रामीण सड़क (PMGSY / MMGSY) की मरम्मत के संबंध में",
                defaultProblemDetails = "तारापुर प्रखंड के गांव को जोड़ने वाली ग्रामीण सड़क टूट गई है। कृपया ग्रामीण कार्य विभाग द्वारा शीघ्र मरम्मत कराई जाए।",
                officerEmail = "bdo.tar-mg-bih@nic.in",
                portalUrl = "https://state.bihar.gov.in/rwdbihar/",
                portalLabel = "RWD Bihar Portal"
            )
            else -> ShikayatTarget(
                departmentName = "NHAI / National Highway Complaint (1033)",
                officerDesignationHindi = "परियोजना निदेशक, राष्ट्रीय राजमार्ग प्राधिकरण (NHAI)",
                officeAddressHindi = "NHAI क्षेत्रीय कार्यालय, बिहार",
                issueTitle = "National Highway (NH) सड़क शिकायत",
                hindiSubject = "राष्ट्रीय राजमार्ग (NH) की मरम्मत व सुरक्षा व्यवस्था के संबंध में",
                defaultProblemDetails = "राष्ट्रीय राजमार्ग पर गड्ढों व खराब सड़क के कारण वाहन चालकों को परेशानी हो रही है। कृपया शीघ्र मरम्मत करवाएं।",
                officerEmail = "sdotrp@gmail.com",
                portalUrl = "https://rajmargyatra.nhai.gov.in/complaint-login-page",
                portalLabel = "Rajmargyatra Complaint"
            )
        }
    }
}
