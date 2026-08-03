package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "crochet_projects")
data class CrochetProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sourceFileName: String,
    val sourceFileUri: String = "", // Added to allow opening original file
    val activeSectionKey: String = "general",
    val savedStitchCount: Int = 0,
    val themeName: String = "PINK",
    val materialsJson: String = "", // comma separated or serialized list
    val checkedMaterialsJson: String = "", // indexes or names of checked materials
    val status: String = "IN_PROGRESS", // "IN_PROGRESS", "PAUSED", "COMPLETED", "ARCHIVED"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
