package com.example.data

data class IdServiceActionLink(
    val id: String,
    val label: String,
    val url: String,
    val isPrimary: Boolean = false
)

data class IdServiceHelpline(
    val id: String,
    val label: String,
    val dialNumber: String
)

data class IdPanPassportServiceItem(
    val id: String,
    val titleHindi: String,
    val titleEnglish: String,
    val badge: String,
    val description: String,
    val portalLinks: List<IdServiceActionLink>,
    val grievanceUrl: String?,
    val grievanceLabel: String,
    val helplines: List<IdServiceHelpline>,
    val keyTips: List<String>
)

object IdPanPassportData {
    const val CPGRAMS_URL = "https://pgportal.gov.in/"

    val SERVICES: List<IdPanPassportServiceItem> = listOf(
        IdPanPassportServiceItem(
            id = "voter_id",
            titleHindi = "मतदाता पहचान पत्र (Voter ID)",
            titleEnglish = "Election Commission of India (ECI) — Form 6 / Form 8",
            badge = "ECI Official",
            description = "नया वोटर कार्ड बनवाएं (Form 6), नाम/पता सुधार या ट्रांसफर करें (Form 8), e-EPIC डाउनलोड करें और वोटर लिस्ट में नाम खोजें।",
            portalLinks = listOf(
                IdServiceActionLink(
                    id = "voter_portal",
                    label = "Voter Portal (Form 6 / 8)",
                    url = "https://voters.eci.gov.in/",
                    isPrimary = true
                ),
                IdServiceActionLink(
                    id = "voter_search",
                    label = "Name Search (Voter List)",
                    url = "https://electoralsearch.eci.gov.in"
                )
            ),
            grievanceUrl = "https://www.eci.gov.in/ngsp",
            grievanceLabel = "ECI Grievance (NGSP)",
            helplines = listOf(
                IdServiceHelpline(
                    id = "voter_1950",
                    label = "Helpline 1950",
                    dialNumber = "1950"
                )
            ),
            keyTips = listOf(
                "18 वर्ष पूर्ण होने पर Form 6 से नया नाम जुड़वाएं",
                "नाम, फोटो, पता सुधार या तारापुर शिफ्टिंग के लिए Form 8 भरें",
                "आवश्यक दस्तावेज: पासपोर्ट फोटो, आयु प्रमाण पत्र व निवास प्रमाण (Aadhaar / Bijli Bill)"
            )
        ),
        IdPanPassportServiceItem(
            id = "aadhaar_card",
            titleHindi = "आधार कार्ड सेवा (Aadhaar — UIDAI)",
            titleEnglish = "UIDAI Official Portal • Download, PVC, Update & Grievance",
            badge = "UIDAI Official",
            description = "e-Aadhaar डाउनलोड, पता अपडेट, PVC आधार कार्ड ऑर्डर, आधार-बैंक सीडिंग स्टेटस व लॉक/अनलॉक सेवाएँ।",
            portalLinks = listOf(
                IdServiceActionLink(
                    id = "uidai_portal",
                    label = "UIDAI Official Portal",
                    url = "https://uidai.gov.in/en",
                    isPrimary = true
                )
            ),
            grievanceUrl = "https://uidai.gov.in/en/grievance-feedback",
            grievanceLabel = "UIDAI Grievance",
            helplines = listOf(
                IdServiceHelpline(
                    id = "uidai_1947",
                    label = "Helpline 1947",
                    dialNumber = "1947"
                ),
                IdServiceHelpline(
                    id = "uidai_patna",
                    label = "Patna Office 0612-2545678",
                    dialNumber = "06122545678"
                )
            ),
            keyTips = listOf(
                "मोबाइल नंबर लिंक या बायोमेट्रिक अपडेट के लिए नजदीकी आधार सेवा केंद्र / बैंक / पोस्ट ऑफिस जाएं",
                "शिकायत के लिए EID/SRN नंबर साथ रखें या पटना क्षेत्रीय कार्यालय से संपर्क करें"
            )
        ),
        IdPanPassportServiceItem(
            id = "pan_card",
            titleHindi = "पैन कार्ड सेवा (PAN Card — Free e-PAN / UTIITSL)",
            titleEnglish = "Income Tax Free Instant e-PAN & Physical / Correction",
            badge = "Income Tax / UTIITSL",
            description = "आधार OTP से 10 मिनट में बिल्कुल फ्री Instant e-PAN पाएं, या फिजिकल PAN कार्ड / नाम-जन्मतिथि सुधार के लिए UTIITSL पोर्टल खोलें।",
            portalLinks = listOf(
                IdServiceActionLink(
                    id = "pan_instant_epan",
                    label = "Free Instant e-PAN",
                    url = "https://www.incometax.gov.in/iec/foportal/help/all-topics/e-filing-services/instant-e-pan",
                    isPrimary = true
                ),
                IdServiceActionLink(
                    id = "pan_utiitsl",
                    label = "Physical / Correction (UTIITSL)",
                    url = "https://www.pan.utiitsl.com/"
                )
            ),
            grievanceUrl = "https://www.incometax.gov.in/iec/foportal/help/all-topics/e-filing-services/submit-grievance",
            grievanceLabel = "Income Tax Grievance",
            helplines = listOf(
                IdServiceHelpline(
                    id = "pan_helpline",
                    label = "Helpline 1800 103 0025",
                    dialNumber = "18001030025"
                )
            ),
            keyTips = listOf(
                "Free Instant e-PAN के लिए आधार से मोबाइल नंबर लिंक होना आवश्यक है",
                "सिग्नेचर वाला PVC PAN कार्ड या नाम/पिता के नाम में सुधार के लिए UTIITSL से आवेदन करें"
            )
        ),
        IdPanPassportServiceItem(
            id = "passport_seva",
            titleHindi = "पासपोर्ट सेवा (Passport Seva — MEA)",
            titleEnglish = "Fresh / Re-issue Passport, Police Verification & Appointment",
            badge = "Govt of India",
            description = "नया पासपोर्ट (Fresh), नवीनीकरण (Re-issue), तत्काल आवेदन, अपॉइंटमेंट बुकिंग और पुलिस वेरिफिकेशन स्टेटस।",
            portalLinks = listOf(
                IdServiceActionLink(
                    id = "passport_apply",
                    label = "Apply for Passport",
                    url = "https://www.passportindia.gov.in/psp/Apply",
                    isPrimary = true
                )
            ),
            grievanceUrl = "https://www.passportindia.gov.in/psp/Grievances",
            grievanceLabel = "Passport Grievance",
            helplines = listOf(
                IdServiceHelpline(
                    id = "passport_1800",
                    label = "Helpline 1800-258-1800",
                    dialNumber = "18002581800"
                )
            ),
            keyTips = listOf(
                "तारापुर / मुंगेर आवेदकों के लिए नजदीकी POPSK (मुंगेर / भागलपुर / पटना RPO) से अपॉइंटमेंट चुनें",
                "दस्तावेज: Aadhaar, PAN / Voter ID, 10वीं मार्कशीट (ECNR के लिए) और जन्म प्रमाण"
            )
        )
    )

    fun buildHelpGrievanceTarget(service: IdPanPassportServiceItem): ShikayatTarget {
        return when (service.id) {
            "voter_id" -> ShikayatTarget(
                departmentName = "ERO / SDM Tarapur (Voter ID Help)",
                officerDesignationHindi = "निर्वाचक निबंधन पदाधिकारी (ERO / SDM)",
                officeAddressHindi = "अनुमंडल कार्यालय (SDO Office), तारापुर, मुंगेर, बिहार - 813221",
                issueTitle = "Voter ID (Form 6 / Form 8 / EPIC) सहायता",
                hindiSubject = "मतदाता पहचान पत्र (Voter ID — Form 6/8) सुधार / नाम जोड़ने के संबंध में",
                defaultProblemDetails = "मेरा मतदाता पहचान पत्र (Voter ID) आवेदन / सुधार (Form 6 / Form 8) तारापुर विधानसभा क्षेत्र में लंबित है या वोटर लिस्ट में विवरण त्रुटिपूर्ण है। कृपया शीघ्र सत्यापन एवं निवारण किया जाए।",
                officerEmail = "sdotrp@gmail.com",
                portalUrl = service.grievanceUrl ?: "https://www.eci.gov.in/ngsp",
                portalLabel = service.grievanceLabel
            )
            "aadhaar_card" -> ShikayatTarget(
                departmentName = "SDM / Block Aadhaar Seva Kendra Tarapur",
                officerDesignationHindi = "अनुमंडल पदाधिकारी / प्रखंड विकास पदाधिकारी (SDM / BDO)",
                officeAddressHindi = "प्रखंड एवं अनुमंडल परिसर, तारापुर, मुंगेर, बिहार - 813221",
                issueTitle = "Aadhaar Card (UIDAI) अपडेट / शिकायत सहायता",
                hindiSubject = "आधार कार्ड अपडेट / पंजीकरण एवं तारापुर आधार सेवा केंद्र सहायता के संबंध में",
                defaultProblemDetails = "मेरे आधार कार्ड में नाम/पता/मोबाइल नंबर अपडेट या बायोमेट्रिक सुधार में कठिनाई आ रही है (EID/SRN उपलब्ध है)। कृपया आवश्यक मार्गदर्शन व सहायता प्रदान करें।",
                officerEmail = "sdotrp@gmail.com",
                portalUrl = service.grievanceUrl ?: "https://uidai.gov.in/en/grievance-feedback",
                portalLabel = service.grievanceLabel
            )
            "pan_card" -> ShikayatTarget(
                departmentName = "PGRO Tarapur / Income Tax PAN Help",
                officerDesignationHindi = "अनुमंडलीय लोक शिकायत निवारण पदाधिकारी (PGRO)",
                officeAddressHindi = "लोक शिकायत निवारण कार्यालय, प्रखंड मुख्यालय तारापुर, मुंगेर, बिहार - 813221",
                issueTitle = "PAN Card (e-PAN / UTIITSL) सुधार सहायता",
                hindiSubject = "पैन कार्ड (Instant e-PAN / Correction) एवं आधार-पैन लिंक समस्या के संबंध में",
                defaultProblemDetails = "मेरे PAN कार्ड (e-PAN / UTIITSL Correction) आवेदन या आधार-PAN विवरण मिलान में समस्या आ रही है। कृपया समाधान हेतु उचित मार्गदर्शन एवं निवारण करें।",
                officerEmail = "pgrotarapur01@gmail.com",
                portalUrl = service.grievanceUrl ?: CPGRAMS_URL,
                portalLabel = service.grievanceLabel
            )
            else -> ShikayatTarget(
                departmentName = "SDPO Tarapur (Passport Police Verification)",
                officerDesignationHindi = "अनुमंडल पुलिस पदाधिकारी (SDPO) / थानाध्यक्ष",
                officeAddressHindi = "अनुमंडल पुलिस कार्यालय, तारापुर, मुंगेर, बिहार - 813221",
                issueTitle = "Passport Police Verification / Grievance Help",
                hindiSubject = "पासपोर्ट आवेदन एवं पुलिस सत्यापन (Police Verification) के शीघ्र निष्पादन के संबंध में",
                defaultProblemDetails = "मेरा पासपोर्ट आवेदन (File Number उपलब्ध) के अंतर्गत तारापुर थाना क्षेत्र में पुलिस सत्यापन (Police Verification) लंबित है। कृपया शीघ्र सत्यापन रिपोर्ट भेजने की कृपा करें।",
                officerEmail = "sdpo.tarapur-mgr@gov.in",
                portalUrl = service.grievanceUrl ?: "https://www.passportindia.gov.in/psp/Grievances",
                portalLabel = service.grievanceLabel
            )
        }
    }
}
