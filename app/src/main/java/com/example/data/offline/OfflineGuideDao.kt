package com.example.data.offline

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface OfflineGuideDao {

    @Query("SELECT * FROM offline_contacts ORDER BY isPinned DESC, sortOrder ASC")
    fun observeAllContacts(): Flow<List<OfflineContactEntity>>

    @Query("SELECT * FROM offline_glossary ORDER BY isBookmarked DESC, sortOrder ASC")
    fun observeAllGlossaryTerms(): Flow<List<OfflineGlossaryEntity>>

    @Query("SELECT * FROM offline_land_steps ORDER BY stepNumber ASC")
    fun observeAllLandSteps(): Flow<List<OfflineLandStepEntity>>

    @Query("SELECT MAX(savedAtMillis) FROM offline_contacts")
    fun observeLastSavedTimestamp(): Flow<Long?>

    @Query("SELECT COUNT(*) FROM offline_contacts")
    suspend fun getContactCount(): Int

    @Query("SELECT COUNT(*) FROM offline_glossary")
    suspend fun getGlossaryCount(): Int

    @Query("SELECT id FROM offline_contacts WHERE isPinned = 1")
    suspend fun getPinnedContactIds(): List<String>

    @Query("SELECT id FROM offline_glossary WHERE isBookmarked = 1")
    suspend fun getBookmarkedGlossaryIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<OfflineContactEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGlossaryTerms(terms: List<OfflineGlossaryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLandSteps(steps: List<OfflineLandStepEntity>)

    @Query("UPDATE offline_contacts SET isPinned = :pinned WHERE id = :contactId")
    suspend fun updateContactPinned(contactId: String, pinned: Boolean)

    @Query("UPDATE offline_glossary SET isBookmarked = :bookmarked WHERE id = :termId")
    suspend fun updateGlossaryBookmarked(termId: String, bookmarked: Boolean)
}
