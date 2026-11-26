package com.example.data

enum class TarapurMapCategory(
    val id: String,
    val label: String,
    val hindiLabel: String
) {
    ALL("all", "All (16)", "सभी"),
    HOSPITAL("hospital", "Hospital", "अस्पताल"),
    POLICE("police", "Police / SDPO", "थाना / पुलिस"),
    BLOCK_GOV("block_gov", "Block / SDO / CO", "प्रखंड / अनुमंडल"),
    NAGAR_PANCHAYAT("nagar_panchayat", "Nagar Panchayat", "नगर पंचायत"),
    BANKS_POST("banks_post", "Banks & Post", "बैंक व डाकघर"),
    CSC_SEVA("csc_seva", "CSC / Seva", "वसुधा / CSC")
}

data class TarapurMapLandmark(
    val id: String,
    val nameHindi: String,
    val nameEnglish: String,
    val category: TarapurMapCategory,
    val address: String,
    val phone: String,
    val phoneLabel: String,
    val timings: String,
    val latitude: Double,
    val longitude: Double,
    val mapQuery: String,
    val highlights: String
)

object TarapurMapServicesData {

    const val TARAPUR_CENTER_LAT = 25.1068
    const val TARAPUR_CENTER_LNG = 86.6538

    val LANDMARKS: List<TarapurMapLandmark> = listOf(
        // 1. Hospital
        TarapurMapLandmark(
            id = "anumandal_hospital",
            nameHindi = "तारापुर अनुमंडल अस्पताल",
            nameEnglish = "Tarapur Anumandal Hospital (SDH)",
            category = TarapurMapCategory.HOSPITAL,
            address = "Hospital Road, Near Shahid Chowk, Tarapur, Munger, Bihar – 813221",
            phone = "102",
            phoneLabel = "Ambulance 102 / Health 104",
            timings = "24×7 Emergency & Maternity • OPD 9:00 AM – 2:00 PM",
            latitude = 25.1072,
            longitude = 86.6526,
            mapQuery = "Sub Divisional Hospital Tarapur Munger Bihar 813221",
            highlights = "24x7 Emergency, Free Medicine Counter, Pathology & 102 Ambulance Point"
        ),
        // 2. Police Station & SDPO
        TarapurMapLandmark(
            id = "tarapur_police_sdpo",
            nameHindi = "तारापुर थाना एवं SDPO कार्यालय",
            nameEnglish = "Tarapur Police Station & SDPO Office",
            category = TarapurMapCategory.POLICE,
            address = "Thana Road, Main Market, Tarapur, Munger, Bihar – 813221",
            phone = "112",
            phoneLabel = "Dial 112 (24×7 Police)",
            timings = "24×7 Police Control & Public Helpdesk",
            latitude = 25.1060,
            longitude = 86.6546,
            mapQuery = "Tarapur Police Station Munger Bihar 813221",
            highlights = "FIR / Sanha Helpdesk, Women Safety 181, Cyber Desk 1930 & SDPO Sub-Division"
        ),
        // 3. Block / CO / BDO Office
        TarapurMapLandmark(
            id = "tarapur_block_co_bdo",
            nameHindi = "प्रखंड एवं अंचल कार्यालय (BDO / CO)",
            nameEnglish = "Tarapur Block, CO & BDO Office Complex",
            category = TarapurMapCategory.BLOCK_GOV,
            address = "Block Campus, Sultanganj–Tarapur Road, Tarapur, Munger – 813221",
            phone = "9031071641",
            phoneLabel = "BDO 9031071641 (CO 9031671394)",
            timings = "Mon–Sat • 10:00 AM – 5:00 PM",
            latitude = 25.1053,
            longitude = 86.6563,
            mapQuery = "Tarapur Block Office Munger Bihar 813221",
            highlights = "RTPS Counter (Jati/Aay/Niwas), Mutation (Dakhil-Kharij), PM Awas & Pension"
        ),
        // 4. SDO / SDM / DCLR Office
        TarapurMapLandmark(
            id = "tarapur_sdo_dclr",
            nameHindi = "अनुमंडल कार्यालय (SDO / SDM / DCLR)",
            nameEnglish = "SDO / SDM & DCLR Office Tarapur",
            category = TarapurMapCategory.BLOCK_GOV,
            address = "Sub-Division Office Campus, Tarapur, Munger, Bihar – 813221",
            phone = "9473191395",
            phoneLabel = "SDO Office 9473191395",
            timings = "Mon–Sat • 10:00 AM – 5:00 PM",
            latitude = 25.1046,
            longitude = 86.6556,
            mapQuery = "SDO Office Tarapur Munger Bihar 813221",
            highlights = "SDO Court Affidavit, DCLR Land Appeal, Ration Escalation & Lok Shikayat PGRO"
        ),
        // 5. Nagar Panchayat Office (Ward 01–17)
        TarapurMapLandmark(
            id = "tarapur_nagar_panchayat",
            nameHindi = "तारापुर नगर पंचायत कार्यालय (वार्ड 01–17)",
            nameEnglish = "Tarapur Nagar Panchayat Office",
            category = TarapurMapCategory.NAGAR_PANCHAYAT,
            address = "Nagar Panchayat Bhawan, Mukhya Marg, Tarapur, Munger – 813221",
            phone = "+919401674074",
            phoneLabel = "Helpline +91 9401674074",
            timings = "Mon–Sat • 10:00 AM – 5:00 PM",
            latitude = 25.1066,
            longitude = 86.6518,
            mapQuery = "Nagar Panchayat Tarapur Munger Bihar 813221",
            highlights = "17 Wards Civic Office — Holding Tax, Street Light, Drainage, Birth/Death Reg."
        ),
        // 6. UCO Bank Tarapur
        TarapurMapLandmark(
            id = "bank_uco_tarapur",
            nameHindi = "यूको बैंक (UCO Bank) तारापुर",
            nameEnglish = "UCO Bank, Tarapur Branch",
            category = TarapurMapCategory.BANKS_POST,
            address = "Tarapur Chowk, Main Road, Tarapur, Munger – 813221",
            phone = "18001030123",
            phoneLabel = "UCO Toll-Free 1800-103-0123",
            timings = "Mon–Sat (2nd/4th Sat Closed) • 10:00 AM – 4:00 PM",
            latitude = 25.1069,
            longitude = 86.6534,
            mapQuery = "UCO Bank Tarapur Munger Bihar 813221",
            highlights = "Lead Bank Branch • DBT / Scholarship Seeded Accounts, KCC & ATM"
        ),
        // 7. SBI Tarapur
        TarapurMapLandmark(
            id = "bank_sbi_tarapur",
            nameHindi = "भारतीय स्टेट बैंक (SBI) तारापुर",
            nameEnglish = "State Bank of India (SBI), Tarapur",
            category = TarapurMapCategory.BANKS_POST,
            address = "Main Road, Tarapur Bazar, Munger, Bihar – 813221",
            phone = "18001234",
            phoneLabel = "SBI Helpline 1800-1234",
            timings = "Mon–Sat (2nd/4th Sat Closed) • 10:00 AM – 4:00 PM",
            latitude = 25.1076,
            longitude = 86.6537,
            mapQuery = "State Bank of India Tarapur Munger Bihar 813221",
            highlights = "SBI Branch, Cash Deposit Machine (CDM), ATM & Pension Life Certificate"
        ),
        // 8. Axis Bank Tarapur
        TarapurMapLandmark(
            id = "bank_axis_tarapur",
            nameHindi = "एक्सिस बैंक (Axis Bank) तारापुर",
            nameEnglish = "Axis Bank, Tarapur Branch",
            category = TarapurMapCategory.BANKS_POST,
            address = "SH-22 Main Road, Near Bus Stand, Tarapur, Munger – 813221",
            phone = "18604195555",
            phoneLabel = "Axis Support 1860-419-5555",
            timings = "Mon–Sat (2nd/4th Sat Closed) • 9:30 AM – 3:30 PM",
            latitude = 25.1084,
            longitude = 86.6544,
            mapQuery = "Axis Bank Tarapur Munger Bihar 813221",
            highlights = "Full-Service Branch, 24×7 ATM, Business & Savings Accounts"
        ),
        // 9. Canara Bank Tarapur
        TarapurMapLandmark(
            id = "bank_canara_tarapur",
            nameHindi = "केनरा बैंक (Canara Bank) तारापुर",
            nameEnglish = "Canara Bank, Tarapur Branch",
            category = TarapurMapCategory.BANKS_POST,
            address = "Sultanganj Road, Tarapur Bazar, Munger – 813221",
            phone = "18001030018",
            phoneLabel = "Canara Toll-Free 1800-103-0018",
            timings = "Mon–Sat (2nd/4th Sat Closed) • 10:00 AM – 4:00 PM",
            latitude = 25.1080,
            longitude = 86.6530,
            mapQuery = "Canara Bank Tarapur Munger Bihar 813221",
            highlights = "Aadhaar Seeding, Mudra Loan, Student Account & ATM"
        ),
        // 10. Bank of India (BOI) Tarapur
        TarapurMapLandmark(
            id = "bank_boi_tarapur",
            nameHindi = "बैंक ऑफ इंडिया (BOI) तारापुर",
            nameEnglish = "Bank of India (BOI), Tarapur",
            category = TarapurMapCategory.BANKS_POST,
            address = "Main Market Road, Tarapur, Munger, Bihar – 813221",
            phone = "18001031906",
            phoneLabel = "BOI Toll-Free 1800-103-1906",
            timings = "Mon–Sat (2nd/4th Sat Closed) • 10:00 AM – 4:00 PM",
            latitude = 25.1063,
            longitude = 86.6524,
            mapQuery = "Bank of India Tarapur Munger Bihar 813221",
            highlights = "DBT NPCI Linking, Kisan Credit Card & General Banking"
        ),
        // 11. HDFC Bank Tarapur
        TarapurMapLandmark(
            id = "bank_hdfc_tarapur",
            nameHindi = "एचडीएफसी बैंक (HDFC Bank) तारापुर",
            nameEnglish = "HDFC Bank, Tarapur Branch",
            category = TarapurMapCategory.BANKS_POST,
            address = "Near Shahid Chowk, Main Road, Tarapur, Munger – 813221",
            phone = "18001600",
            phoneLabel = "HDFC Helpline 1800-1600",
            timings = "Mon–Sat (2nd/4th Sat Closed) • 9:30 AM – 3:30 PM",
            latitude = 25.1074,
            longitude = 86.6549,
            mapQuery = "HDFC Bank Tarapur Munger Bihar 813221",
            highlights = "Digital Banking, Gold/Agri Loan & 24×7 ATM Counter"
        ),
        // 12. Bank of Baroda Tarapur
        TarapurMapLandmark(
            id = "bank_bob_tarapur",
            nameHindi = "बैंक ऑफ बड़ौदा (BOB) तारापुर",
            nameEnglish = "Bank of Baroda, Tarapur Branch",
            category = TarapurMapCategory.BANKS_POST,
            address = "Deoghar–Sultanganj Main Road, Tarapur, Munger – 813221",
            phone = "18005700",
            phoneLabel = "BOB Toll-Free 1800-5700",
            timings = "Mon–Sat (2nd/4th Sat Closed) • 10:00 AM – 4:00 PM",
            latitude = 25.1082,
            longitude = 86.6539,
            mapQuery = "Bank of Baroda Tarapur Munger Bihar 813221",
            highlights = "PMJDY, Passbook Update, Aadhaar Seva & ATM"
        ),
        // 13. India Post Tarapur S.O. 813221
        TarapurMapLandmark(
            id = "india_post_tarapur",
            nameHindi = "भारतीय डाकघर — तारापुर S.O. (813221)",
            nameEnglish = "India Post — Tarapur Sub Post Office (813221)",
            category = TarapurMapCategory.BANKS_POST,
            address = "Post Office Road, Near Tarapur Chowk, Munger, Bihar – 813221",
            phone = "18002666868",
            phoneLabel = "India Post 1800-266-6868",
            timings = "Mon–Sat • 9:00 AM – 4:00 PM",
            latitude = 25.1065,
            longitude = 86.6540,
            mapQuery = "Tarapur Post Office 813221 Munger Bihar",
            highlights = "Speed Post, IPPB Banking, Aadhaar Mobile Update, Sukanya Samriddhi & PLI"
        ),
        // 14. CSC / Vasudha Kendra Block Gate
        TarapurMapLandmark(
            id = "csc_block_gate",
            nameHindi = "वसुधा केंद्र / CSC — प्रखंड गेट तारापुर",
            nameEnglish = "CSC / Vasudha Kendra — Tarapur Block Gate",
            category = TarapurMapCategory.CSC_SEVA,
            address = "Opposite Block / RTPS Main Gate, Tarapur, Munger – 813221",
            phone = "14599",
            phoneLabel = "CSC Helpline 14599",
            timings = "Mon–Sat • 9:00 AM – 7:00 PM",
            latitude = 25.1056,
            longitude = 86.6559,
            mapQuery = "CSC Vasudha Kendra Block Gate Tarapur Munger 813221",
            highlights = "RTPS Online Apply, Bihar Bhumi Lagan/Parimarjan, Ayushman Card & PAN Print"
        ),
        // 15. Grahak Seva Kendra Shahid Chowk
        TarapurMapLandmark(
            id = "csp_shahid_chowk",
            nameHindi = "ग्राहक सेवा केंद्र (CSP) — शहीद चौक तारापुर",
            nameEnglish = "Grahak Seva Kendra (CSP) — Shahid Chowk",
            category = TarapurMapCategory.CSC_SEVA,
            address = "Shahid Chowk Market Complex, Tarapur, Munger – 813221",
            phone = "14599",
            phoneLabel = "Digital Seva 14599",
            timings = "Daily • 8:30 AM – 8:00 PM",
            latitude = 25.1071,
            longitude = 86.6542,
            mapQuery = "Shahid Chowk Tarapur Munger Bihar 813221",
            highlights = "AEPS Cash Withdrawal, Electricity Bill, Ration e-KYC, Scholarship Form Fill"
        ),
        // 16. CSC Digital Seva Kendra Gazipur / Mohanpur Road
        TarapurMapLandmark(
            id = "csc_gazipur_road",
            nameHindi = "डिजिटल सेवा व आधार केंद्र — गाजीपुर रोड",
            nameEnglish = "CSC & Digital Seva Kendra — Gazipur / Ward 07",
            category = TarapurMapCategory.CSC_SEVA,
            address = "Gazipur–Mohanpur Road, Ward 07, Tarapur, Munger – 813221",
            phone = "14599",
            phoneLabel = "CSC Support 14599",
            timings = "Mon–Sat • 9:00 AM – 7:00 PM",
            latitude = 25.1088,
            longitude = 86.6522,
            mapQuery = "Gazipur Road Tarapur Munger Bihar 813221",
            highlights = "PM-KISAN e-KYC, Passport Appointment, Voter ID & A4 Print/Scan Center"
        )
    )
}
