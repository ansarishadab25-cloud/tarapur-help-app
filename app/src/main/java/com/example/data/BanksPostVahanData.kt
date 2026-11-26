package com.example.data

enum class BanksPostVahanFilter(val label: String) {
    ALL("All"),
    BANKS_POST("Banks & Post"),
    SCHEMES_CSP("Schemes & CSP"),
    SCHOLARSHIP("Scholarship"),
    VAHAN("Vahan Detail")
}

data class TarapurBankBranch(
    val id: String,
    val bankName: String,
    val ifscOrCodeLabel: String,
    val ifscOrCodeValue: String,
    val address: String,
    val mapsQuery: String,
    val helplineNumber: String? = null,
    val helplineDisplay: String? = null,
    val isPostOffice: Boolean = false
)

data class BankSchemeGuideItem(
    val id: String,
    val titleHindi: String,
    val badge: String,
    val summary: String
)

data class HubPortalCard(
    val id: String,
    val titleHindi: String,
    val subtitle: String,
    val badge: String,
    val domain: String,
    val url: String
)

object BanksPostVahanData {

    const val RBI_OMBUDSMAN_URL = "https://cms.rbi.org.in"
    const val RBI_HELPLINE = "14448"

    // 1. Tarapur Munger Banks & Post Office Directory (8 Verified Local Branches)
    val TARAPUR_BANKS_AND_POST: List<TarapurBankBranch> = listOf(
        TarapurBankBranch(
            id = "uco_bank",
            bankName = "UCO Bank — Tarapur",
            ifscOrCodeLabel = "IFSC",
            ifscOrCodeValue = "UCBA0000482",
            address = "Sultanganj–Belhar Rd, Tarapur, Munger, Bihar 813221",
            mapsQuery = "UCO Bank Sultanganj Belhar Road Tarapur Munger Bihar 813221"
        ),
        TarapurBankBranch(
            id = "axis_bank",
            bankName = "Axis Bank — Tarapur",
            ifscOrCodeLabel = "IFSC",
            ifscOrCodeValue = "UTIB0006637",
            address = "Near UCO Bank, In Front of Ulta Mahadev, Tarapur 813221",
            mapsQuery = "Axis Bank Near UCO Bank Ulta Mahadev Tarapur Munger Bihar 813221",
            helplineNumber = "18004030",
            helplineDisplay = "1800 4030"
        ),
        TarapurBankBranch(
            id = "sbi_bank",
            bankName = "State Bank of India (SBI) — Tarapur",
            ifscOrCodeLabel = "IFSC",
            ifscOrCodeValue = "SBIN0012531",
            address = "College Rd, Tarapur, Munger, Bihar 813221",
            mapsQuery = "State Bank of India College Road Tarapur Munger Bihar 813221"
        ),
        TarapurBankBranch(
            id = "canara_bank",
            bankName = "Canara Bank — Tarapur",
            ifscOrCodeLabel = "IFSC",
            ifscOrCodeValue = "CNRB0006093",
            address = "Main Market, Tarapur, Munger, Bihar 813221",
            mapsQuery = "Canara Bank Main Market Tarapur Munger Bihar 813221"
        ),
        TarapurBankBranch(
            id = "boi_bank",
            bankName = "Bank of India (BOI) — Tarapur",
            ifscOrCodeLabel = "IFSC",
            ifscOrCodeValue = "BKID0005837",
            address = "Shri Arjun Market, Main Rd, Tarapur, Munger 813221",
            mapsQuery = "Bank of India Shri Arjun Market Main Road Tarapur Munger Bihar 813221"
        ),
        TarapurBankBranch(
            id = "hdfc_bank",
            bankName = "HDFC Bank — Tarapur",
            ifscOrCodeLabel = "IFSC",
            ifscOrCodeValue = "HDFC0006053",
            address = "Shankar Complex, Main Rd, Tarapur, Munger 813221",
            mapsQuery = "HDFC Bank Shankar Complex Main Road Tarapur Munger Bihar 813221",
            helplineNumber = "18001601",
            helplineDisplay = "1800 1601"
        ),
        TarapurBankBranch(
            id = "bob_bank",
            bankName = "Bank of Baroda — Tarapur",
            ifscOrCodeLabel = "IFSC",
            ifscOrCodeValue = "BARB0TARMUN",
            address = "PO Tehsil Tarapur, Munger, Bihar 813221",
            mapsQuery = "Bank of Baroda Tehsil Tarapur Munger Bihar 813221"
        ),
        TarapurBankBranch(
            id = "india_post_tarapur",
            bankName = "India Post — Tarapur S.O.",
            ifscOrCodeLabel = "PIN / Office",
            ifscOrCodeValue = "Tarapur S.O. 813221",
            address = "Sub Post Office, Tarapur, District Munger, Bihar - 813221",
            mapsQuery = "Tarapur Sub Post Office 813221 Munger Bihar",
            isPostOffice = true
        )
    )

    // 2. Bank / Post Schemes & CSP Guide
    val BANK_POST_SCHEMES: List<BankSchemeGuideItem> = listOf(
        BankSchemeGuideItem(
            id = "jan_dhan",
            titleHindi = "प्रधानमंत्री जन धन योजना (PMJDY)",
            badge = "Zero Balance Account",
            summary = "बिना न्यूनतम बैलेंस के बचत खाता, RuPay डेबिट कार्ड, ₹2 लाख दुर्घटना बीमा एवं सरकारी DBT सब्सिडी सीधे खाते में।"
        ),
        BankSchemeGuideItem(
            id = "pm_bima",
            titleHindi = "PM सुरक्षा बीमा (PMSBY) व जीवन ज्योति बीमा (PMJJBY)",
            badge = "₹20 / ₹436 वार्षिक",
            summary = "PMSBY (₹20/वर्ष) में ₹2 लाख दुर्घटना सुरक्षा तथा PMJJBY (₹436/वर्ष, आयु 18–50) में ₹2 लाख जीवन बीमा सुरक्षा।"
        ),
        BankSchemeGuideItem(
            id = "atal_pension",
            titleHindi = "अटल पेंशन योजना (Atal Pension Yojana — APY)",
            badge = "₹1,000–₹5,000 पेंशन",
            summary = "18–40 वर्ष के नागरिकों के लिए 60 वर्ष की आयु के बाद गारंटीड मासिक पेंशन योजना — अपने बैंक या पोस्ट ऑफिस से जुड़ें।"
        ),
        BankSchemeGuideItem(
            id = "sukanya_samriddhi",
            titleHindi = "सुकन्या समृद्धि योजना (SSY — बेटी बचाओ बचत)",
            badge = "India Post / Bank",
            summary = "10 वर्ष से कम आयु की बालिका के उच्च शिक्षा व विवाह हेतु उच्च ब्याज दर वाली टैक्स-फ्री सरकारी बचत योजना (Tarapur S.O. 813221 एवं बैंकों में उपलब्ध)।"
        ),
        BankSchemeGuideItem(
            id = "kcc",
            titleHindi = "किसान क्रेडिट कार्ड (Kisan Credit Card — KCC)",
            badge = "कृषि ऋण सहायता",
            summary = "फसल, बीज, खाद व कृषि कार्यों हेतु कम ब्याज दर पर किसान ऋण — भूमि रसीद (LPC), आधार व पासबुक के साथ नजदीकी बैंक शाखा में आवेदन करें।"
        )
    )

    val CSP_GUIDE_POINTS: List<String> = listOf(
        "ग्राहक सेवा केंद्र (CSP / BC Point) पर आधार बायोमेट्रिक (AEPS) से नकद निकासी, जमा, बैलेंस चेक व मिनी स्टेटमेंट की सुविधा मिलती है।",
        "जन धन खाता, PMSBY/PMJJBY बीमा नामांकन, ई-केवाईसी व आधार-बैंक लिंक फॉर्म जमा करने में स्थानीय CSP सहायक होते हैं।",
        "सुरक्षा नियम: हर लेन-देन के बाद प्रिंटेड रसीद या SMS जरूर जांचें। फिंगरप्रिंट केवल एक बार ही लगाएं और OTP/UPI PIN कभी किसी को न बताएं।"
    )

    // 3. Scholarship (Matric, Inter & Graduation)
    val SCHOLARSHIP_PORTALS: List<HubPortalCard> = listOf(
        HubPortalCard(
            id = "hub_medhasoft",
            titleHindi = "MedhaSoft — 10वीं / 12वीं / स्नातक प्रोत्साहन व DBT",
            subtitle = "मैट्रिक (10th), इंटर (12th) कन्या उत्थान, स्नातक ₹50,000 प्रोत्साहन एवं साइकिल/पोशाक/छात्रवृत्ति DBT स्टेटस।",
            badge = "Matric / Inter / Graduation",
            domain = "medhasoft.bihar.gov.in",
            url = "https://medhasoft.bihar.gov.in/"
        ),
        HubPortalCard(
            id = "hub_pmsonline",
            titleHindi = "Bihar Post Matric Scholarship (PMS Online)",
            subtitle = "SC / ST / BC / EBC छात्रों के लिए इंटर, स्नातक (Graduation), ITI, पॉलिटेक्निक व तकनीकी छात्रवृत्ति पोर्टल।",
            badge = "Post Matric DBT",
            domain = "pmsonline.bihar.gov.in",
            url = "https://pmsonline.bihar.gov.in/"
        )
    )

    // 4. Vahan Detail (Parivahan Sewa)
    val VAHAN_PARIVAHAN_PORTALS: List<HubPortalCard> = listOf(
        HubPortalCard(
            id = "vahan_rc_tax_fitness",
            titleHindi = "Check Vehicle RC / Tax / Fitness (Vahan Sewa)",
            subtitle = "वाहन पंजीकरण (RC), रोड टैक्स, फिटनेस सर्टिफिकेट, परमिट, हाइपोथिकेशन व ऑनलाइन वाहन सेवाएँ।",
            badge = "RC • Tax • Fitness",
            domain = "vahan.parivahan.gov.in",
            url = "https://vahan.parivahan.gov.in/vahanservice/vahan/"
        ),
        HubPortalCard(
            id = "parivahan_vehicle_dl",
            titleHindi = "Know Vehicle & Driving License (DL) Details",
            subtitle = "गाड़ी मालिक का विवरण, बीमा/PUC वैधता तथा ड्राइविंग लाइसेंस (DL) की आधिकारिक जानकारी जांचें।",
            badge = "Vehicle & DL",
            domain = "parivahan.gov.in",
            url = "https://parivahan.gov.in/en/content/license-registration-details-page"
        ),
        HubPortalCard(
            id = "parivahan_echallan",
            titleHindi = "e-Challan Status & Online Payment",
            subtitle = "ट्रैफिक e-Challan की स्थिति जांचें, चालान रसीद डाउनलोड करें और सुरक्षित ऑनलाइन भुगतान करें।",
            badge = "e-Challan",
            domain = "staging.parivahan.gov.in",
            url = "https://staging.parivahan.gov.in/echallan/index/challan-status"
        ),
        HubPortalCard(
            id = "mparivahan_portal",
            titleHindi = "mParivahan (Virtual RC & Virtual DL)",
            subtitle = "डिजिटल वर्चुअल RC और ड्राइविंग लाइसेंस डाउनलोड एवं सत्यापन हेतु भारत सरकार का mParivahan पोर्टल।",
            badge = "mParivahan",
            domain = "mparivahan.parivahan.gov.in",
            url = "https://mparivahan.parivahan.gov.in/"
        )
    )
}
