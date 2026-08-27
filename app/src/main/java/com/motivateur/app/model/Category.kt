package com.motivateur.app.model

/**
 * Les 5 catégories/niches de citations disponibles dans l'application.
 * "key" correspond à la valeur stockée en base et dans le JSON des citations.
 */
enum class Category(val key: String) {
    DEVELOPMENT("development"),
    SELF_ESTEEM("self_esteem"),
    STOICISM("stoicism"),
    LIFE_LESSONS("life_lessons"),
    BIBLICAL_WISDOM("biblical_wisdom");

    companion object {
        fun fromKey(key: String): Category =
            values().firstOrNull { it.key == key } ?: DEVELOPMENT
    }
}
