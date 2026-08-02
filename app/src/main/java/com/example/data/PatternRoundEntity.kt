package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pattern_rounds",
    foreignKeys = [
        ForeignKey(
            entity = PatternSectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sectionId")]
)
data class PatternRoundEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sectionId: Long,
    val roundNumber: Int,
    val instructionText: String,
    val stitchCode: String = "",
    val isCompleted: Boolean = false,
    val isHighlighted: Boolean = false
)
