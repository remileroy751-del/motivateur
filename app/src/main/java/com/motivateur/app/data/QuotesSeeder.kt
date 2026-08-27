package com.motivateur.app.data

import android.content.Context
import org.json.JSONArray

/**
 * Charge les citations depuis assets/quotes_fr.json et assets/quotes_en.json
 * et les insère dans Room si la base est vide.
 */
object QuotesSeeder {

    suspend fun seedIfNeeded(context: Context) {
        val dao = AppDatabase.getInstance(context).quoteDao()
        if (dao.count() > 0) return

        val allQuotes = mutableListOf<Quote>()
        allQuotes.addAll(loadFromAsset(context, "quotes_fr.json", "fr"))
        allQuotes.addAll(loadFromAsset(context, "quotes_en.json", "en"))

        dao.insertAll(allQuotes)
    }

    private fun loadFromAsset(context: Context, fileName: String, language: String): List<Quote> {
        val jsonText = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val array = JSONArray(jsonText)
        val result = mutableListOf<Quote>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            result.add(
                Quote(
                    text = obj.getString("text"),
                    author = if (obj.has("author") && !obj.isNull("author")) obj.getString("author") else null,
                    category = obj.getString("category"),
                    moment = obj.optString("moment", "any"),
                    language = language,
                    backgroundIndex = obj.optInt("bg", i % 6)
                )
            )
        }
        return result
    }
}
