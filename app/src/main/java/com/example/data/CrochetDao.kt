package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class ProjectWithSectionsAndRounds(
    val project: CrochetProjectEntity,
    val sections: List<PatternSectionEntity>,
    val rounds: List<PatternRoundEntity>
)

@Dao
interface CrochetDao {
    @Query("SELECT * FROM crochet_projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<CrochetProjectEntity>>

    @Query("SELECT * FROM crochet_projects WHERE id = :id")
    suspend fun getProjectById(id: Long): CrochetProjectEntity?

    @Query("SELECT * FROM pattern_sections WHERE projectId = :projectId ORDER BY orderIndex ASC")
    suspend fun getSectionsForProject(projectId: Long): List<PatternSectionEntity>

    @Query("SELECT * FROM pattern_rounds WHERE sectionId = :sectionId ORDER BY roundNumber ASC")
    suspend fun getRoundsForSection(sectionId: Long): List<PatternRoundEntity>

    @Query("SELECT * FROM pattern_rounds WHERE sectionId IN (SELECT id FROM pattern_sections WHERE projectId = :projectId) ORDER BY roundNumber ASC")
    suspend fun getAllRoundsForProject(projectId: Long): List<PatternRoundEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: CrochetProjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSection(section: PatternSectionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRound(round: PatternRoundEntity): Long

    @Query("UPDATE crochet_projects SET savedStitchCount = :count, activeSectionKey = :activeSection, updatedAt = :timestamp WHERE id = :projectId")
    suspend fun updateProjectProgress(projectId: Long, count: Int, activeSection: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE crochet_projects SET themeName = :themeName WHERE id = :projectId")
    suspend fun updateProjectTheme(projectId: Long, themeName: String)

    @Query("UPDATE crochet_projects SET materialsJson = :materialsJson WHERE id = :projectId")
    suspend fun updateProjectMaterials(projectId: Long, materialsJson: String)

    @Query("UPDATE crochet_projects SET checkedMaterialsJson = :checkedJson WHERE id = :projectId")
    suspend fun updateCheckedMaterials(projectId: Long, checkedJson: String)

    @Query("UPDATE crochet_projects SET status = :status WHERE id = :projectId")
    suspend fun updateProjectStatus(projectId: Long, status: String)

    @Query("UPDATE pattern_rounds SET isCompleted = :isCompleted, isHighlighted = :isHighlighted WHERE id = :roundId")
    suspend fun updateRoundState(roundId: Long, isCompleted: Boolean, isHighlighted: Boolean)

    @Query("UPDATE crochet_projects SET updatedAt = :timestamp WHERE id = :projectId")
    suspend fun updateProjectLastOpened(projectId: Long, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM crochet_projects WHERE id = :id")
    suspend fun deleteProjectById(id: Long)
}
