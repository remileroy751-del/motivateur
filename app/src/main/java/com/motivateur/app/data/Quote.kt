package com.motivateur.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Représente une citation stockée en base.
 * language: "fr" ou "en"
 * category: correspond à Category.key
 * moment: correspond à QuoteMoment.key ("morning", "evening", "any")
 */
@Entity(tableName = "quotes")
data class Quote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val text: String,
    val author: String? = null,
    val category: String,
    val moment: String,
    val language: String,
    val isFavorite: Boolean = false,
    val isLiked: Boolean = false,
    val backgroundIndex: Int = 0
)
