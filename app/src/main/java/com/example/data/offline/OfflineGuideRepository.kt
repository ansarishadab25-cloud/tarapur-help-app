package com.example.data.offline

import com.example.data.SarkariSevaData
import kotlinx.coroutines.flow.Flow

/**
 * Repository abstracting local Room SQLite storage for Tarapur essential contacts,
 * emergency helplines, Hindi land glossary, and 4-step land guide so users can
 * access critical information reliably with zero or unstable internet.
 */
class OfflineGuideRepository(
    private val dao: OfflineGuideDao
) {
    val contacts: Flow<List<OfflineContactEntity>> = dao.observeAllContacts()
    val glossaryTerms: Flow<List<OfflineGlossaryEntity>> = dao.observeAllGlossaryTerms()
    val landSteps: Flow<List<OfflineLandStepEntity>> = dao.observeAllLandSteps()
    val lastSavedTimestamp: Flow<Long?> = dao.observeLastSavedTimestamp()

    suspend fun ensureSeededIfEmpty() {
        val contactCount = dao.getContactCount()
        val glossaryCount = dao.getGlossaryCount()
        if (contactCount == 0 || glossaryCount == 0) {
            saveOrRefreshAllLocalData()
        }
    }

    suspend fun saveOrRefreshAllLocalData(): Long {
        val now = System.currentTimeMillis()
        val pinnedIds = dao.getPinnedContactIds().toSet()
        val bookmarkedIds = dao.getBookmarkedGlossaryIds().toSet()

        val contactsToSave = buildSeedContacts(now, pinnedIds)
        val glossaryToSave = buildSeedGlossary(now, bookmarkedIds)
        val stepsToSave = buildSeedLandSteps(now)

        dao.insertContacts(contactsToSave)
        dao.insertGlossaryTerms(glossaryToSave)
        dao.insertLandSteps(stepsToSave)
        return now
    }

    suspend fun togglePinContact(contactId: String, currentlyPinned: Boolean) {
        dao.updateContactPinned(contactId, !currentlyPinned)
    }

    suspend fun toggleBookmarkGlossary(termId: String, currentlyBookmarked: Boolean) {
        dao.updateGlossaryBookmarked(termId, !currentlyBookmarked)
    }

    private fun buildSeedContacts(
        savedAt: Long,
        pinnedIds: Set<String>
    ): List<OfflineContactEntity> {
        val list = mutableListOf<OfflineContactEntity>()
        var order = 0

        // 1. Civic Bodies
        val tarapurNp = SarkariSevaData.TARAPUR_NAGAR_PANCHAYAT
        list += OfflineContactEntity(
            id = tarapurNp.id,
            category = CATEGORY_CIVIC,
            title = tarapurNp.name,
            subtitle = tarapurNp.populationInfo ?: "Tarapur Urban Local Body • 813221",
            officeAddress = tarapurNp.officeAddress ?: "",
            officeHours = tarapurNp.officeHours ?: "Mon-Sat, 10:00 AM - 5:00 PM",
            phonesCsv = tarapurNp.helplinePhone,
            email = tarapurNp.email,
            whatsappPhone = tarapurNp.whatsappPhone ?: "",
            notes = "Water supply (Nal-Jal), drain/naala cleaning, garbage pickup, street light, water ATM & holding tax.",
            isPinned = tarapurNp.id in pinnedIds,
            sortOrder = order++,
            savedAtMillis = savedAt
        )

        val mungerNn = SarkariSevaData.MUNGER_NAGAR_NIGAM
        list += OfflineContactEntity(
            id = mungerNn.id,
            category = CATEGORY_CIVIC,
            title = mungerNn.name,
            subtitle = mungerNn.populationInfo ?: "Urban Local Body • Munger",
            officeAddress = mungerNn.officeAddress ?: "",
            officeHours = "Mon-Sat, 10:00 AM - 5:00 PM",
            phonesCsv = mungerNn.helplinePhone,
            email = mungerNn.email,
            whatsappPhone = "",
            notes = "Munger city civic grievances: water, drainage, sanitation, and street lighting.",
            isPinned = mungerNn.id in pinnedIds,
            sortOrder = order++,
            savedAtMillis = savedAt
        )

        // 2. Land / Revenue Officers (CO / RO, DCLR)
        SarkariSevaData.JAMEEN_OFFICERS.forEach { officer ->
            list += OfflineContactEntity(
                id = officer.id,
                category = CATEGORY_LAND,
                title = officer.title,
                subtitle = officer.subtitle,
                officeAddress = officer.officeAddress,
                officeHours = "Mon-Sat, 10:00 AM - 5:00 PM",
                phonesCsv = officer.phones.joinToString(","),
                email = officer.email ?: officer.routingEmail,
                whatsappPhone = "",
                notes = officer.workSummary,
                isPinned = officer.id in pinnedIds,
                sortOrder = order++,
                savedAtMillis = savedAt
            )
        }

        // 3. Block Officers (BDO, BPRO)
        SarkariSevaData.BLOCK_OFFICERS.forEach { officer ->
            list += OfflineContactEntity(
                id = officer.id,
                category = CATEGORY_BLOCK,
                title = officer.title,
                subtitle = officer.subtitle,
                officeAddress = officer.officeAddress,
                officeHours = "Mon-Sat, 10:00 AM - 5:00 PM",
                phonesCsv = officer.phones.joinToString(","),
                email = officer.email ?: officer.routingEmail,
                whatsappPhone = "",
                notes = officer.contactNote ?: officer.workSummary,
                isPinned = officer.id in pinnedIds,
                sortOrder = order++,
                savedAtMillis = savedAt
            )
        }

        // 4. SDM / PGRO / DM Escalation Officers
        SarkariSevaData.ESCALATION_OFFICERS.forEach { officer ->
            list += OfflineContactEntity(
                id = officer.id,
                category = CATEGORY_ESCALATION,
                title = officer.title,
                subtitle = officer.subtitle,
                officeAddress = officer.officeAddress,
                officeHours = "Mon-Sat, 10:00 AM - 5:00 PM",
                phonesCsv = officer.phones.joinToString(","),
                email = officer.email ?: officer.routingEmail,
                whatsappPhone = "",
                notes = officer.workSummary,
                isPinned = officer.id in pinnedIds,
                sortOrder = order++,
                savedAtMillis = savedAt
            )
        }

        // 5. Critical Toll-Free & Emergency Helplines (work via voice call with zero mobile data)
        list += OfflineContactEntity(
            id = "helpline_bpgr",
            category = CATEGORY_HELPLINE,
            title = "Bihar Lok Shikayat (BPGR) Helpline",
            subtitle = "Toll-Free Public Grievance Redressal",
            officeAddress = "Bihar Public Grievance Redressal Portal",
            officeHours = "Working Days, 9:30 AM - 6:00 PM",
            phonesCsv = "18003456284",
            email = "info-lokshikayat-bih@gov.in",
            whatsappPhone = "",
            notes = "Time-bound (60 days) legal right to grievance redressal across Bihar government departments.",
            isPinned = "helpline_bpgr" in pinnedIds,
            sortOrder = order++,
            savedAtMillis = savedAt
        )

        list += OfflineContactEntity(
            id = "helpline_sahyog",
            category = CATEGORY_HELPLINE,
            title = "Bihar Sahyog / CM Helpline",
            subtitle = "State Citizen Assistance Helpline",
            officeAddress = "Bihar State Citizen Call Center",
            officeHours = "24x7 Assistance",
            phonesCsv = "1100",
            email = "",
            whatsappPhone = "",
            notes = "Direct helpline for Bihar state schemes, ration, pension, and department grievance guidance.",
            isPinned = "helpline_sahyog" in pinnedIds,
            sortOrder = order++,
            savedAtMillis = savedAt
        )

        list += OfflineContactEntity(
            id = "helpline_emergency_112",
            category = CATEGORY_HELPLINE,
            title = "Emergency Police / Fire / Ambulance",
            subtitle = "Dial 112 (Bihar Police ERSS) • 108 Ambulance • 101 Fire",
            officeAddress = "Tarapur Police Station & Sub-Divisional Hospital, Munger",
            officeHours = "24x7 Emergency",
            phonesCsv = "112,108,101",
            email = "",
            whatsappPhone = "",
            notes = "Works even without internet or balance. Dial 112 for police/urgent safety, 108 for ambulance, 101 for fire.",
            isPinned = "helpline_emergency_112" in pinnedIds,
            sortOrder = order,
            savedAtMillis = savedAt
        )

        return list
    }

    private fun buildSeedGlossary(
        savedAt: Long,
        bookmarkedIds: Set<String>
    ): List<OfflineGlossaryEntity> {
        return SarkariSevaData.LAND_GLOSSARY_TERMS.mapIndexed { idx, term ->
            OfflineGlossaryEntity(
                id = term.id,
                hindiTitle = term.hindiTitle,
                englishSubtitle = term.englishSubtitle,
                hindiMeaning = term.hindiMeaning,
                isBookmarked = term.id in bookmarkedIds,
                sortOrder = idx,
                savedAtMillis = savedAt
            )
        }
    }

    private fun buildSeedLandSteps(savedAt: Long): List<OfflineLandStepEntity> {
        return SarkariSevaData.LAND_PROCESS_STEPS.map { step ->
            OfflineLandStepEntity(
                stepNumber = step.stepNumber,
                title = step.title,
                description = step.description,
                savedAtMillis = savedAt
            )
        }
    }

    companion object {
        const val CATEGORY_CIVIC = "CIVIC"
        const val CATEGORY_LAND = "LAND"
        const val CATEGORY_BLOCK = "BLOCK"
        const val CATEGORY_ESCALATION = "ESCALATION"
        const val CATEGORY_HELPLINE = "HELPLINE"
    }
}
