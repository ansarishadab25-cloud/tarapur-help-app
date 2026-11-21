package com.example.data.offline

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offline_contacts")
data class OfflineContactEntity(
    @PrimaryKey val id: String,
    val category: String, // CIVIC, LAND, BLOCK, ESCALATION, HELPLINE
    val title: String,
    val subtitle: String,
    val officeAddress: String,
    val officeHours: String,
    val phonesCsv: String,
    val email: String,
    val whatsappPhone: String,
    val notes: String,
    val isPinned: Boolean = false,
    val sortOrder: Int = 0,
    val savedAtMillis: Long = System.currentTimeMillis()
) {
    val phoneList: List<String>
        get() = phonesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "offline_glossary")
data class OfflineGlossaryEntity(
    @PrimaryKey val id: String,
    val hindiTitle: String,
    val englishSubtitle: String,
    val hindiMeaning: String,
    val isBookmarked: Boolean = false,
    val sortOrder: Int = 0,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "offline_land_steps")
data class OfflineLandStepEntity(
    @PrimaryKey val stepNumber: Int,
    val title: String,
    val description: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)
