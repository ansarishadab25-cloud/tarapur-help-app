package com.example.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class CivicQuickLink(
    val id: String,
    val label: String,
    val url: String
)

data class CivicBodyInfo(
    val id: String,
    val name: String,
    val shortLabel: String,
    val hindiOfficerTitle: String,
    val hindiOfficeAddress: String,
    val officeAddress: String? = null,
    val officeHours: String? = null,
    val populationInfo: String? = null,
    val email: String,
    val helplineLabel: String,
    val helplinePhone: String,
    val whatsappPhone: String? = null,
    val portalUrl: String,
    val portalLabel: String,
    val trackUrl: String? = null,
    val quickLinks: List<CivicQuickLink> = emptyList()
)

data class CivicIssueTemplate(
    val id: String,
    val title: String,
    val shortHint: String,
    val hindiSubject: String,
    val defaultProblemHint: String
)

data class PortalLinkItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val url: String,
    val badge: String,
    val helplinePhone: String? = null,
    val helplineLabel: String? = null,
    val email: String? = null,
    val hindiOfficerTitle: String? = null,
    val hindiOfficeAddress: String? = null
)

data class SarkariOfficerInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val officeAddress: String,
    val email: String?,
    val routingEmail: String = email ?: "",
    val emailButtonLabel: String = "Email Shikayat",
    val phones: List<String> = emptyList(),
    val contactNote: String? = null,
    val workSummary: String,
    val complaintGuide: String,
    val portalUrl: String,
    val portalLabel: String,
    val secondaryPortalUrl: String? = null,
    val secondaryPortalLabel: String? = null,
    val hindiOfficerTitle: String,
    val hindiOfficeAddress: String,
    val defaultHindiSubject: String,
    val defaultProblemHint: String
)

data class ShikayatTarget(
    val departmentName: String,
    val officerDesignationHindi: String,
    val officeAddressHindi: String,
    val issueTitle: String,
    val hindiSubject: String,
    val defaultProblemDetails: String,
    val officerEmail: String,
    val portalUrl: String,
    val portalLabel: String,
    val prefilledHindiLetter: String? = null,
    val prefilledAiReason: String? = null
)

data class LandGlossaryTerm(
    val id: String,
    val hindiTitle: String,
    val englishSubtitle: String,
    val hindiMeaning: String
)

data class LandProcessStep(
    val stepNumber: Int,
    val title: String,
    val description: String
)

object SarkariSevaData {

    const val CITIZEN_DISCLAIMER =
        "Yeh ek Citizen Helper App hai (sarkari website nahi) jo official Bihar portals aur public officer emails se jodta hai."

    // --- TAB 1: NAGAR PANCHAYAT / NIGAM ---

    val TARAPUR_NAGAR_PANCHAYAT = CivicBodyInfo(
        id = "tarapur_np",
        name = "Tarapur Nagar Panchayat (17 Wards)",
        shortLabel = "Tarapur NP (17 Wards)",
        hindiOfficerTitle = "कार्यपालक पदाधिकारी (Executive Officer)",
        hindiOfficeAddress = "नगर पंचायत भवन, मुख्य मार्ग, तारापुर, मुंगेर, बिहार - 813221",
        officeAddress = "Nagar Panchayat Bhawan, Mukhya Marg, Tarapur, Munger, Bihar - 813221",
        officeHours = "Mon-Sat, 10:00 AM - 5:00 PM",
        populationInfo = "PIN 813221 • 17 Wards • Population 25,715",
        email = "contact@np-tarapur.org.in",
        helplineLabel = "Helpline (Call & WhatsApp): +91 9401674074",
        helplinePhone = "+919401674074",
        whatsappPhone = "919401674074",
        portalUrl = "https://www.tarapurnagarpanchayat.in/grievance",
        portalLabel = "File Grievance",
        trackUrl = "https://www.tarapurnagarpanchayat.in/grievance/track",
        quickLinks = listOf(
            CivicQuickLink(
                id = "property_tax",
                label = "Property / Holding Tax Search",
                url = "https://www.tarapurnagarpanchayat.in/property/search"
            ),
            CivicQuickLink(
                id = "ward_surveyor",
                label = "Know Your Ward Surveyor",
                url = "https://www.tarapurnagarpanchayat.in/collectors"
            ),
            CivicQuickLink(
                id = "file_grievance",
                label = "File Grievance",
                url = "https://www.tarapurnagarpanchayat.in/grievance"
            ),
            CivicQuickLink(
                id = "track_grievance",
                label = "Track Grievance",
                url = "https://www.tarapurnagarpanchayat.in/grievance/track"
            )
        )
    )

    val MUNGER_NAGAR_NIGAM = CivicBodyInfo(
        id = "munger_nn",
        name = "Munger Nagar Nigam",
        shortLabel = "Munger Nagar Nigam",
        hindiOfficerTitle = "नगर आयुक्त (Municipal Commissioner)",
        hindiOfficeAddress = "मुंगेर नगर निगम, मुंगेर, बिहार",
        officeAddress = "Munger Municipal Corporation Office, Munger, Bihar",
        officeHours = null,
        populationInfo = "Urban Local Body • Munger District",
        email = "munger.ulb.complaint@gmail.com",
        helplineLabel = "Phone: 06344-296058",
        helplinePhone = "06344296058",
        whatsappPhone = null,
        portalUrl = "https://mmc.bihar.gov.in/",
        portalLabel = "Official Portal",
        trackUrl = null,
        quickLinks = emptyList()
    )

    val NAGAR_CIVIC_ISSUES = listOf(
        CivicIssueTemplate(
            id = "water_supply",
            title = "Ghar me paani nahi aa raha hai",
            shortHint = "Nal-Jal / Pipeline supply band ya kam pressure",
            hindiSubject = "घर में पेयजल (नल-जल) आपूर्ति बाधित होने के संबंध में शिकायत",
            defaultProblemHint = "हमारे घर/मोहल्ले में पिछले कई दिनों से नल-जल / पेयजल की आपूर्ति नहीं हो रही है, जिससे परिवार को भारी परेशानी का सामना करना पड़ रहा है।"
        ),
        CivicIssueTemplate(
            id = "drain_gutter",
            title = "Naala / Gutter saaf nahi hua",
            shortHint = "Jaam naali, ganda paani road par beh raha hai",
            hindiSubject = "नाला एवं गटर की सफाई न होने के संबंध में शिकायत",
            defaultProblemHint = "हमारे क्षेत्र का नाला/गटर काफी समय से जाम है और सफाई नहीं हुई है, जिससे गंदा पानी सड़क पर फैल रहा है तथा बीमारी का खतरा बना हुआ है।"
        ),
        CivicIssueTemplate(
            id = "road_cleaning",
            title = "Road saaf nahi hua",
            shortHint = "Gali / mukhya sadak par jhadu aur safai nahi hui",
            hindiSubject = "सड़क एवं गली की नियमित सफाई न होने के संबंध में शिकायत",
            defaultProblemHint = "हमारे मोहल्ले की सड़क पर कई दिनों से नियमित झाड़ू और सफाई नहीं हुई है, जिससे चारों तरफ धूल और गंदगी जमा हो गई है।"
        ),
        CivicIssueTemplate(
            id = "garbage_pickup",
            title = "Kachra nahi uthaya gaya",
            shortHint = "Kachra gaadi nahi aa rahi / kude ka dher",
            hindiSubject = "कचरा उठाव न होने के संबंध में शिकायत",
            defaultProblemHint = "हमारे वार्ड/गली से कचरा उठाने वाली गाड़ी नियमित नहीं आ रही है और जगह-जगह कचरे का ढेर लगा हुआ है।"
        ),
        CivicIssueTemplate(
            id = "dark_road_no_light",
            title = "Road andhera hai / Street light nahi laga",
            shortHint = "Nayi street light lagwane ke liye aavedan",
            hindiSubject = "सड़क पर अंधेरा रहने एवं नई स्ट्रीट लाइट लगवाने के संबंध में आवेदन",
            defaultProblemHint = "हमारी गली/सड़क पर स्ट्रीट लाइट नहीं लगी होने के कारण शाम के बाद पूरा अंधेरा रहता है, जिससे राहगीरों और महिलाओं की सुरक्षा को खतरा है।"
        ),
        CivicIssueTemplate(
            id = "broken_street_light",
            title = "Street light kharab hai",
            shortHint = "Lagi hui LED street light band ya kharab hai",
            hindiSubject = "खराब स्ट्रीट लाइट की मरम्मत कराने के संबंध में शिकायत",
            defaultProblemHint = "हमारे क्षेत्र के खंभे पर लगी स्ट्रीट लाइट कई दिनों से खराब/बंद पड़ी है, कृपया इसकी शीघ्र मरम्मत करवाने की कृपा करें।"
        ),
        CivicIssueTemplate(
            id = "water_vending_machine",
            title = "Water Vending Machine kharab / paani thanda nahi ho raha",
            shortHint = "Public RO / Water ATM kharab ya cooling issue",
            hindiSubject = "वाटर वेंडिंग मशीन खराब होने / पानी ठंडा न होने के संबंध में शिकायत",
            defaultProblemHint = "सार्वजनिक स्थान पर लगी वाटर वेंडिंग मशीन (Water ATM) खराब पड़ी है / पानी ठंडा नहीं आ रहा है, जिससे आम नागरिकों और यात्रियों को कठिनाई हो रही है।"
        )
    )

    // --- TAB 2: JAMEEN (CO / RO / DCLR) ---

    val JAMEEN_PORTALS = listOf(
        PortalLinkItem(
            id = "bihar_bhumi",
            name = "Bihar Bhumi Portal",
            subtitle = "Online Mutation (Dakhil-Kharij), Parimarjan Plus, Lagan Rasid & LPC",
            url = "https://biharbhumi.bihar.gov.in/",
            badge = "Revenue & Land"
        ),
        PortalLinkItem(
            id = "bhu_abhilekh",
            name = "Bihar Bhu-Abhilekh",
            subtitle = "Digital Khatiyan, Cadastral Map (Naksha) & Certified Land Records",
            url = "https://bhuabhilekh.bihar.gov.in/bhu-lekh/",
            badge = "Khatiyan & Map"
        ),
        PortalLinkItem(
            id = "dlrs_survey",
            name = "DLRS Bihar Land Survey",
            subtitle = "Bihar Special Land Survey (Bhumi Sarvekshan), Prapatra-2 & Status",
            url = "https://dlrs.bihar.gov.in/services",
            badge = "Land Survey"
        ),
        PortalLinkItem(
            id = "bhu_naksha",
            name = "भू-नक्शा (Bhu-Naksha)",
            subtitle = "डिजिटल नक्शा व चौहद्दी — गांव का प्लॉट नक्शा और सीमा ऑनलाइन देखें",
            url = "https://bhunaksha.bihar.gov.in/",
            badge = "डिजिटल नक्शा व चौहद्दी"
        ),
        PortalLinkItem(
            id = "parimarjan_plus",
            name = "परिमार्जन प्लस (Parimarjan Plus)",
            subtitle = "जमाबंदी सुधार — नाम, खाता, खेसरा, रकबा व लगान त्रुटि का ऑनलाइन सुधार",
            url = "https://parimarjanplus.bihar.gov.in/",
            badge = "जमाबंदी सुधार"
        )
    )

    val LAND_GLOSSARY_TERMS = listOf(
        LandGlossaryTerm(
            id = "jamabandi",
            hindiTitle = "जमाबंदी",
            englishSubtitle = "Jamabandi / Register-II",
            hindiMeaning = "सरकारी खाते में दर्ज मुख्य रिकॉर्ड जो बताता है कि वर्तमान मालिक कौन है, खाता-खेसरा क्या है, और कितना लगान बकाया है।"
        ),
        LandGlossaryTerm(
            id = "mutation",
            hindiTitle = "दाखिल-खारिज",
            englishSubtitle = "Mutation",
            hindiMeaning = "जमीन खरीदने, दान या बंटवारे के बाद पुराने मालिक का नाम हटाकर नए मालिक का नाम जमाबंदी में चढ़ाने की प्रक्रिया।"
        ),
        LandGlossaryTerm(
            id = "parimarjan_plus",
            hindiTitle = "परिमार्जन प्लस",
            englishSubtitle = "Parimarjan Plus",
            hindiMeaning = "ऑनलाइन जमाबंदी में नाम, खाता, खेसरा, रकबा या लगान गलत होने या रिकॉर्ड न दिखने पर सुधार के लिए ऑनलाइन आवेदन।"
        ),
        LandGlossaryTerm(
            id = "registry",
            hindiTitle = "रजिस्ट्री",
            englishSubtitle = "Registry",
            hindiMeaning = "निबंधन कार्यालय में स्टाम्प शुल्क जमा कर जमीन की खरीद-बिक्री को कानूनी रूप से दर्ज कराना।"
        ),
        LandGlossaryTerm(
            id = "kewala",
            hindiTitle = "केवाला",
            englishSubtitle = "Kewala / Sale Deed",
            hindiMeaning = "रजिस्ट्री के बाद मिलने वाला पक्का कानूनी दस्तावेज (मालिकाना हक का मुख्य सबूत)।"
        ),
        LandGlossaryTerm(
            id = "affidavit",
            hindiTitle = "शपथ पत्र",
            englishSubtitle = "Affidavit",
            hindiMeaning = "नोटरी या कार्यपालक दंडाधिकारी से सत्यापित कानूनी घोषणा पत्र (परिमार्जन व वंशावली के लिए)।"
        )
    )

    val LAND_PROCESS_STEPS = listOf(
        LandProcessStep(
            stepNumber = 1,
            title = "कागज जांच",
            description = "Bihar Bhumi पर जमाबंदी और Bhu-Naksha पर नक्शा चेक करें"
        ),
        LandProcessStep(
            stepNumber = 2,
            title = "रजिस्ट्री व केवाला",
            description = "Sub-Registrar Office में रजिस्ट्री कराएं और केवाला लें"
        ),
        LandProcessStep(
            stepNumber = 3,
            title = "ऑनलाइन दाखिल-खारिज / म्यूटेशन",
            description = "CO Office तारापुर के लिए Bihar Bhumi पर आवेदन करें"
        ),
        LandProcessStep(
            stepNumber = 4,
            title = "ऑनलाइन भू-लगान रसीद",
            description = "म्यूटेशन मंजूर होने के बाद नई जमाबंदी पर रसीद काटें"
        )
    )

    val JAMEEN_OFFICERS = listOf(
        SarkariOfficerInfo(
            id = "co_ro_tarapur",
            title = "CO Tarapur (Circle Officer / RO)",
            subtitle = "Anchal Adhikari & Revenue Officer, Tarapur",
            officeAddress = "Block Office, Tarapur",
            email = "cotarapur4@gmail.com",
            phones = listOf("9031671394"),
            workSummary = "Dakhil-Kharij (Mutation), Jamabandi sudhar (Parimarjan Plus), online Lagan rasid, LPC (Land Possession Certificate), bhumi mapi (Amin), aur RTPS satyapan.",
            complaintGuide = "Pehle Bihar Bhumi portal ka Case/Application number note karein. Agar 35–75 din me karwai na ho to CO Tarapur ko seedha formal Hindi email bhejein ya Block Office, Tarapur me aavedan jama karein.",
            portalUrl = "https://biharbhumi.bihar.gov.in/",
            portalLabel = "Open Bihar Bhumi",
            hindiOfficerTitle = "अंचलाधिकारी / राजस्व अधिकारी (CO / RO)",
            hindiOfficeAddress = "अंचल कार्यालय (Block Office), तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "दाखिल-खारिज / जमाबंदी सुधार / राजस्व कार्य के संबंध में आवेदन एवं शिकायत",
            defaultProblemHint = "मेरा दाखिल-खारिज / परिमार्जन / लगान रसीद से संबंधित आवेदन अंचल कार्यालय तारापुर में लंबित है। कृपया जांच कर शीघ्र निष्पादन करने की कृपा करें।"
        ),
        SarkariOfficerInfo(
            id = "dclr_tarapur",
            title = "DCLR Tarapur",
            subtitle = "Deputy Collector Land Reforms, Tarapur Subdivision",
            officeAddress = "SDO Office, Tarapur, Munger",
            email = "dclrtrp@gmail.com",
            phones = listOf("9031671380", "8544412353"),
            workSummary = "CO ke aadesh ke khilaf Mutation Appeal, BLDR Act ke tahat jameen vivad sunwai, gair-majarua / rajaswa appeal aur anuchit mutation cancellation.",
            complaintGuide = "Agar CO/RO dwara Dakhil-Kharij reject kar diya gaya ho ya bhumi vivad ho, to aadesh ki copy aur kagazat ke saath DCLR Tarapur (SDO Office, Tarapur, Munger) ko appeal/email shikayat bhejein.",
            portalUrl = "https://biharbhumi.bihar.gov.in/",
            portalLabel = "Open Bihar Bhumi",
            hindiOfficerTitle = "भूमि सुधार उप समाहर्ता (DCLR)",
            hindiOfficeAddress = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "दाखिल-खारिज अपील / भूमि विवाद निवारण के संबंध में आवेदन",
            defaultProblemHint = "अंचल स्तर पर मेरे भूमि संबंधी आवेदन/दाखिल-खारिज का समुचित निष्पादन नहीं हुआ है। अतः आपसे विनम्र निवेदन है कि मामले की सुनवाई कर उचित न्याय प्रदान करें।"
        )
    )

    // --- TAB 3: BLOCK (RTPS / BDO / BPRO / BIRTH CERT) ---

    const val RTPS_PORTAL_URL = "https://serviceonline.bihar.gov.in/"
    const val LOK_SHIKAYAT_URL = "https://lokshikayat.bihar.gov.in/"
    const val SAHYOG_PORTAL_URL = "https://sahyog.bihar.gov.in/Sahyog/ComplaintRegistration.aspx"

    val RTPS_SERVICES = listOf(
        "Jati (Caste)",
        "Aay (Income)",
        "Niwas (Residence)",
        "NCL",
        "EWS",
        "Ration Card",
        "Character Certificate"
    )

    val BLOCK_OFFICERS = listOf(
        SarkariOfficerInfo(
            id = "bdo_tarapur",
            title = "BDO Tarapur",
            subtitle = "Block Development Officer, Tarapur Block",
            officeAddress = "Block Office, Tarapur",
            email = "bdo.tar-mg-bih@nic.in",
            phones = listOf("9031071641"),
            workSummary = "PM Awas Yojana, Vriddha/Vidhwa/Divyang Pension, MNREGA, Ration Card enquiry, RTPS praman patra, aur Delayed Birth/Death verification.",
            complaintGuide = "Yojana ya RTPS Application ID ke saath BDO Tarapur (bdo.tar-mg-bih@nic.in) ko formal Hindi email bhejein ya Block Office, Tarapur ke RTPS counter par sampark karein.",
            portalUrl = RTPS_PORTAL_URL,
            portalLabel = "Open Service Online (RTPS)",
            hindiOfficerTitle = "प्रखंड विकास पदाधिकारी (BDO)",
            hindiOfficeAddress = "प्रखंड कार्यालय (Block Office), तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "प्रखंड स्तरीय योजना / प्रमाण-पत्र कार्य के संबंध में शिकायत",
            defaultProblemHint = "मेरे प्रखंड स्तरीय आवेदन (पेंशन / आवास / प्रमाण-पत्र / राशन) पर अभी तक कार्यवाही नहीं हुई है। कृपया जांच कर शीघ्र समाधान करने की कृपा करें।"
        ),
        SarkariOfficerInfo(
            id = "bpro_tarapur",
            title = "BPRO Tarapur",
            subtitle = "Block Panchayati Raj Officer, Tarapur",
            officeAddress = "Block / Panchayat Samiti Office, Tarapur, Munger",
            email = null,
            routingEmail = "bdo.tar-mg-bih@nic.in",
            emailButtonLabel = "Email via BDO Tarapur",
            phones = emptyList(),
            contactNote = "Direct public phone/email is not listed on the district directory. Route complaints via BDO Tarapur email (bdo.tar-mg-bih@nic.in) or Bihar Lok Shikayat / Sahyog Portal.",
            workSummary = "Gram Panchayat vikas karya, 15th Finance / State Finance funds, Panchayat Sachiv nigrani, Nal-Jal (rural), solar street light aur Gram Sabha complaints.",
            complaintGuide = "Gram Panchayat ya Mukhiya/Panchayat Sachiv se judi shikayat BDO Tarapur email par mark karein (Through BDO to BPRO Tarapur) ya seedhe Bihar Lok Shikayat / Sahyog Portal par darj karein.",
            portalUrl = LOK_SHIKAYAT_URL,
            portalLabel = "Bihar Lok Shikayat",
            secondaryPortalUrl = SAHYOG_PORTAL_URL,
            secondaryPortalLabel = "Bihar Sahyog Portal",
            hindiOfficerTitle = "प्रखंड पंचायती राज पदाधिकारी (BPRO) द्वारा प्रखंड विकास पदाधिकारी (BDO)",
            hindiOfficeAddress = "प्रखंड / पंचायत समिति कार्यालय, तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "ग्राम पंचायत / पंचायती राज कार्य के संबंध में शिकायत (BPRO तारापुर)",
            defaultProblemHint = "हमारे ग्राम पंचायत क्षेत्र में पंचायती राज योजना / ग्राम सभा / पंचायत कार्य से संबंधित समस्या का समाधान नहीं हुआ है। कृपया जांच कर उचित कार्यवाही करने की कृपा करें।"
        )
    )

    // --- TAB 4: SDM / DM / LOK SHIKAYAT ---

    val ESCALATION_PORTALS = listOf(
        PortalLinkItem(
            id = "bihar_lok_shikayat",
            name = "Bihar Lok Shikayat (BPGR)",
            subtitle = "Legal right to time-bound public grievance redressal within 60 days",
            url = LOK_SHIKAYAT_URL,
            badge = "Toll-Free 1800-345-6284",
            helplinePhone = "18003456284",
            helplineLabel = "Call 1800-345-6284",
            email = "info-lokshikayat-bih@gov.in",
            hindiOfficerTitle = "लोक शिकायत निवारण कोषांग (Bihar Lok Shikayat)",
            hindiOfficeAddress = "बिहार लोक शिकायत निवारण अधिकार पोर्टल, पटना / मुंगेर"
        ),
        PortalLinkItem(
            id = "bihar_sahyog",
            name = "Bihar Sahyog Portal",
            subtitle = "CM Public Grievance & State Department Complaint Registration",
            url = SAHYOG_PORTAL_URL,
            badge = "Helpline 1100",
            helplinePhone = "1100",
            helplineLabel = "Call 1100"
        ),
        PortalLinkItem(
            id = "cpgrams",
            name = "CPGRAMS (Govt. of India)",
            subtitle = "सिर्फ मुख्य व बड़ी शिकायतों हेतु — Central Ministries, Bank, Post Office, Telecom & Railway (बाकी बिहार मामले Bihar Portals / Email पर)",
            url = "https://pgportal.gov.in/",
            badge = "Major / Central Only"
        )
    )

    val ESCALATION_OFFICERS = listOf(
        SarkariOfficerInfo(
            id = "sdm_tarapur",
            title = "SDM / SDO Tarapur",
            subtitle = "Sub-Divisional Magistrate / Sub-Divisional Officer, Tarapur",
            officeAddress = "SDO Office, Tarapur, Munger",
            email = "sdotrp@gmail.com",
            phones = listOf("9473191395", "256142"),
            workSummary = "Anumandal kanoon-vyavastha, PDS / Ration dealer shikayat, Delayed Birth/Death certificate aadesh (1+ saal), aur Block/Anchal vibhagon ki nigrani.",
            complaintGuide = "Jab Block ya Anchal star par samasya ka samadhan na ho, to purane aavedan sankhya ke saath SDM / SDO Tarapur (SDO Office, Tarapur, Munger) ko email shikayat bhejein.",
            portalUrl = LOK_SHIKAYAT_URL,
            portalLabel = "Open Lok Shikayat Portal",
            hindiOfficerTitle = "अनुमंडल पदाधिकारी (SDM / SDO)",
            hindiOfficeAddress = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "अनुमंडल स्तरीय जन-समस्या के त्वरित समाधान हेतु आवेदन",
            defaultProblemHint = "स्थानीय स्तर पर बार-बार सूचित करने के बावजूद हमारी समस्या का समाधान नहीं हुआ है। अतः आपसे विनम्र अनुरोध है कि संबंधित विभाग को आवश्यक निर्देश देने की कृपा करें।"
        ),
        SarkariOfficerInfo(
            id = "pgro_tarapur",
            title = "PGRO Tarapur",
            subtitle = "Sub-Divisional Public Grievance Redressal Officer, Tarapur (Munger NIC)",
            officeAddress = "Block HQ Tarapur, Munger, Bihar - 813221",
            email = "pgrotarapur01@gmail.com",
            phones = listOf("8544423685"),
            workSummary = "Bihar Lok Shikayat Nivaran Adhikar (BPGR) ke antargat samay-baddh (60 din) sunwai, notice jari karna aur vibhagiya jawabdehi tay karna.",
            complaintGuide = "Lok Shikayat portal par online register karein ya PGRO Tarapur (Block HQ Tarapur) ko email kar apni shikayat ki sunwai ki tarikh (hearing date) prapt karein.",
            portalUrl = LOK_SHIKAYAT_URL,
            portalLabel = "Open Lok Shikayat Portal",
            hindiOfficerTitle = "अनुमंडलीय लोक शिकायत निवारण पदाधिकारी (PGRO)",
            hindiOfficeAddress = "लोक शिकायत निवारण कार्यालय, प्रखंड मुख्यालय (Block HQ) तारापुर, मुंगेर, बिहार - 813221",
            defaultHindiSubject = "बिहार लोक शिकायत निवारण अधिकार के अंतर्गत परिवाद आवेदन",
            defaultProblemHint = "संबंधित सरकारी विभाग से अपेक्षित लोक सेवा / कार्य निर्धारित समय-सीमा में प्राप्त नहीं हो रहा है। कृपया परिवाद दर्ज कर समयबद्ध सुनवाई कराने की कृपा करें।"
        ),
        SarkariOfficerInfo(
            id = "pgro_munger",
            title = "PGRO Munger (District)",
            subtitle = "District Public Grievance Redressal Officer, Munger (Munger NIC)",
            officeAddress = "District Public Grievance Office, Collectorate, Munger, Bihar",
            email = "pgro.munger@gmail.com",
            phones = listOf("8544423682"),
            workSummary = "Zila-stariya Bihar Lok Shikayat Nivaran Adhikar (BPGR) sunwai, jila vibhagon ke viruddh parivad, aur samay-baddh nistaran.",
            complaintGuide = "Zila star ke vibhagon ya lambit mamlon ke liye PGRO Munger (pgro.munger@gmail.com) ko email bhejein ya Bihar Lok Shikayat portal par darj karein.",
            portalUrl = LOK_SHIKAYAT_URL,
            portalLabel = "Open Lok Shikayat Portal",
            hindiOfficerTitle = "जिला लोक शिकायत निवारण पदाधिकारी (District PGRO)",
            hindiOfficeAddress = "जिला लोक शिकायत निवारण कार्यालय, समाहरणालय मुंगेर, बिहार",
            defaultHindiSubject = "जिला स्तरीय लोक शिकायत निवारण अधिकार के अंतर्गत परिवाद आवेदन",
            defaultProblemHint = "संबंधित विभाग द्वारा मेरी समस्या का समाधान निर्धारित समय-सीमा में नहीं किया गया है। कृपया जिला लोक शिकायत निवारण कार्यालय में परिवाद दर्ज कर उचित कार्यवाही करें।"
        ),
        SarkariOfficerInfo(
            id = "dm_munger",
            title = "DM Munger",
            subtitle = "District Magistrate & Collector, Munger",
            officeAddress = "Collectorate Office, Munger, Bihar",
            email = "dm-munger.bih@nic.in",
            phones = emptyList(),
            workSummary = "Zila star par sabhi vibhagon ka niyantran, gambhir jan-shikayatein, aapatkalin sahayata, aur anumandal star se lambit mamlon par uchch-stariya karwai.",
            complaintGuide = "Gambhir ya zila-stariya mamlo me pichhle aavedan/reference ke saath DM Munger ko formal Hindi email bhejein aur Bihar Lok Shikayat par bhi darj karein.",
            portalUrl = LOK_SHIKAYAT_URL,
            portalLabel = "Open Lok Shikayat Portal",
            hindiOfficerTitle = "जिला पदाधिकारी (District Magistrate)",
            hindiOfficeAddress = "समाहरणालय मुंगेर, बिहार",
            defaultHindiSubject = "जिला स्तरीय जन-शिकायत के निवारण हेतु विनम्र आवेदन",
            defaultProblemHint = "तारापुर अनुमंडल अंतर्गत हमारी समस्या का निराकरण स्थानीय स्तर पर नहीं हो पाया है। आपसे सादर अनुरोध है कि इस विषय पर संज्ञान लेकर शीघ्र कार्यवाही करने की कृपा करें।"
        )
    )

    fun buildCivicIssueTarget(body: CivicBodyInfo, issue: CivicIssueTemplate): ShikayatTarget {
        return ShikayatTarget(
            departmentName = body.name,
            officerDesignationHindi = body.hindiOfficerTitle,
            officeAddressHindi = body.hindiOfficeAddress,
            issueTitle = issue.title,
            hindiSubject = issue.hindiSubject,
            defaultProblemDetails = issue.defaultProblemHint,
            officerEmail = body.email,
            portalUrl = body.portalUrl,
            portalLabel = body.portalLabel
        )
    }

    fun buildOfficerTarget(officer: SarkariOfficerInfo): ShikayatTarget {
        return ShikayatTarget(
            departmentName = officer.title,
            officerDesignationHindi = officer.hindiOfficerTitle,
            officeAddressHindi = officer.hindiOfficeAddress,
            issueTitle = "${officer.title} - Shikayat",
            hindiSubject = officer.defaultHindiSubject,
            defaultProblemDetails = officer.defaultProblemHint,
            officerEmail = officer.routingEmail,
            portalUrl = officer.portalUrl,
            portalLabel = officer.portalLabel
        )
    }

    fun buildLokShikayatEmailTarget(portal: PortalLinkItem): ShikayatTarget {
        return ShikayatTarget(
            departmentName = portal.name,
            officerDesignationHindi = portal.hindiOfficerTitle ?: "लोक शिकायत निवारण पदाधिकारी",
            officeAddressHindi = portal.hindiOfficeAddress ?: "बिहार लोक शिकायत निवारण कोषांग, बिहार",
            issueTitle = "Bihar Lok Shikayat Online Complaint",
            hindiSubject = "लोक शिकायत निवारण अधिकार के अंतर्गत ऑनलाइन शिकायत",
            defaultProblemDetails = "संबंधित विभाग में मेरी समस्या का समाधान निर्धारित समय में नहीं हो रहा है। कृपया मेरी शिकायत दर्ज कर आवश्यक कार्यवाही करें।",
            officerEmail = portal.email ?: "info-lokshikayat-bih@gov.in",
            portalUrl = portal.url,
            portalLabel = "Open Lok Shikayat Portal"
        )
    }

    fun buildVoiceAiSmartTarget(): ShikayatTarget {
        return ShikayatTarget(
            departmentName = TARAPUR_NAGAR_PANCHAYAT.name,
            officerDesignationHindi = TARAPUR_NAGAR_PANCHAYAT.hindiOfficerTitle,
            officeAddressHindi = TARAPUR_NAGAR_PANCHAYAT.hindiOfficeAddress,
            issueTitle = "Bolkar Shikayat (Voice + AI Smart Detection)",
            hindiSubject = "जन-समस्या के त्वरित समाधान हेतु शिकायत आवेदन",
            defaultProblemDetails = "",
            officerEmail = TARAPUR_NAGAR_PANCHAYAT.email,
            portalUrl = TARAPUR_NAGAR_PANCHAYAT.portalUrl,
            portalLabel = TARAPUR_NAGAR_PANCHAYAT.portalLabel
        )
    }

    fun todayFormatted(): String {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    }

    fun generateFormalHindiLetter(
        target: ShikayatTarget,
        applicantName: String,
        mobile: String,
        wardOrVillage: String,
        problemDetails: String
    ): String {
        val safeName = applicantName.trim().ifBlank { "[आपका नाम]" }
        val safeMobile = mobile.trim().ifBlank { "[मोबाइल नंबर]" }
        val safeWard = wardOrVillage.trim().ifBlank { "[वार्ड / ग्राम / मोहल्ला]" }
        val safeDetails = problemDetails.trim().ifBlank { target.defaultProblemDetails }
        val today = todayFormatted()

        return buildString {
            appendLine("सेवा में,")
            appendLine("${target.officerDesignationHindi},")
            appendLine("${target.officeAddressHindi}।")
            appendLine()
            appendLine("दिनांक: $today")
            appendLine()
            appendLine("विषय: ${target.hindiSubject}।")
            appendLine()
            appendLine("महाशय,")
            appendLine()
            appendLine("सविनय निवेदन है कि मैं $safeName, निवासी - $safeWard (तारापुर, मुंगेर, बिहार - 813221) का/की स्थायी नागरिक हूँ। मैं आपका ध्यान निम्न गंभीर समस्या की ओर आकृष्ट करना चाहता/चाहती हूँ:")
            appendLine()
            appendLine(safeDetails)
            appendLine()
            appendLine("अतः आपसे विनम्र अनुरोध है कि उपरोक्त समस्या की जांच कर शीघ्र उचित कार्यवाही एवं समाधान करने की कृपा करें। इसके लिए मैं सदैव आपका आभारी रहूँगा/रहूँगी।")
            appendLine()
            appendLine("भवदीय / भवदीया,")
            appendLine("नाम: $safeName")
            appendLine("वार्ड / ग्राम: $safeWard")
            appendLine("मोबाइल नं.: $safeMobile")
            append("स्थान: तारापुर, मुंगेर, बिहार (813221)")
        }
    }
}
