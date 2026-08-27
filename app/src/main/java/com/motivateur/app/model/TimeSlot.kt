package com.motivateur.app.model

/**
 * Les 3 moments de la journée où une citation peut être déclenchée.
 * requestCode est utilisé pour identifier de façon unique chaque alarme.
 */
enum class TimeSlot(val key: String, val requestCode: Int) {
    MORNING("morning", 1001),
    MIDDAY("midday", 1002),
    EVENING("evening", 1003)
}

/**
 * "moment" d'une citation dans le JSON : certaines citations conviennent mieux
 * le matin (énergisantes), d'autres le soir (apaisantes, sommeil), le reste est "any".
 */
enum class QuoteMoment(val key: String) {
    MORNING("morning"),
    EVENING("evening"),
    ANY("any");

    companion object {
        fun fromKey(key: String): QuoteMoment =
            values().firstOrNull { it.key == key } ?: ANY
    }
}
