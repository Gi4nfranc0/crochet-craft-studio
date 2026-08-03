package com.example.data

import kotlinx.coroutines.flow.Flow

class CrochetRepository(private val dao: CrochetDao) {
    val allProjects: Flow<List<CrochetProjectEntity>> = dao.getAllProjects()

    suspend fun getProjectById(id: Long): CrochetProjectEntity? = dao.getProjectById(id)

    suspend fun getSectionsForProject(projectId: Long): List<PatternSectionEntity> = dao.getSectionsForProject(projectId)

    suspend fun getRoundsForSection(sectionId: Long): List<PatternRoundEntity> = dao.getRoundsForSection(sectionId)

    suspend fun getAllRoundsForProject(projectId: Long): List<PatternRoundEntity> = dao.getAllRoundsForProject(projectId)

    suspend fun createProject(
        title: String,
        sourceFileName: String,
        sourceFileUri: String = "",
        themeName: String,
        materials: List<String>,
        sectionsMap: Map<String, List<Pair<String, String>>> // sectionKey -> list of (instructionText, stitchCode)
    ): Long {
        val materialsJson = materials.joinToString(",")
        val projectId = dao.insertProject(
            CrochetProjectEntity(
                title = title,
                sourceFileName = sourceFileName,
                sourceFileUri = sourceFileUri,
                activeSectionKey = sectionsMap.keys.firstOrNull() ?: "general",
                savedStitchCount = 0,
                themeName = themeName,
                materialsJson = materialsJson
            )
        )

        var orderIndex = 0
        for ((secKey, rounds) in sectionsMap) {
            val secId = dao.insertSection(
                PatternSectionEntity(
                    projectId = projectId,
                    sectionKey = secKey,
                    sectionTitle = secKey.replaceFirstChar { it.uppercase() },
                    orderIndex = orderIndex++
                )
            )

            var roundNum = 1
            for ((text, code) in rounds) {
                dao.insertRound(
                    PatternRoundEntity(
                        sectionId = secId,
                        roundNumber = roundNum++,
                        instructionText = text,
                        stitchCode = code,
                        isCompleted = false,
                        isHighlighted = false
                    )
                )
            }
        }
        return projectId
    }

    suspend fun updateProgress(projectId: Long, count: Int, activeSectionKey: String) {
        dao.updateProjectProgress(projectId, count, activeSectionKey)
    }

    suspend fun updateTheme(projectId: Long, themeName: String) {
        dao.updateProjectTheme(projectId, themeName)
    }

    suspend fun updateMaterials(projectId: Long, materials: List<String>) {
        dao.updateProjectMaterials(projectId, materials.joinToString(","))
    }

    suspend fun updateCheckedMaterials(projectId: Long, checkedJson: String) {
        dao.updateCheckedMaterials(projectId, checkedJson)
    }

    suspend fun updateProjectStatus(projectId: Long, status: String) {
        dao.updateProjectStatus(projectId, status)
    }

    suspend fun updateRoundState(roundId: Long, isCompleted: Boolean, isHighlighted: Boolean) {
        dao.updateRoundState(roundId, isCompleted, isHighlighted)
    }

    suspend fun touchProjectLastOpened(projectId: Long) {
        dao.updateProjectLastOpened(projectId)
    }

    suspend fun deleteProject(projectId: Long) {
        dao.deleteProjectById(projectId)
    }
}
