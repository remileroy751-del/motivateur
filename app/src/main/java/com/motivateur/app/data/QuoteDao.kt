package com.motivateur.app.data

import androidx.room.*

@Dao
interface QuoteDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(quotes: List<Quote>)

    @Query("SELECT COUNT(*) FROM quotes")
    suspend fun count(): Int

    /**
     * Choisit une citation aléatoire correspondant à la catégorie, la langue,
     * et au moment demandé (ou "any" en secours).
     */
    @Query(
        """
        SELECT * FROM quotes 
        WHERE category = :category 
        AND language = :language 
        AND (moment = :moment OR moment = 'any')
        ORDER BY RANDOM() LIMIT 1
        """
    )
    suspend fun getRandomQuote(category: String, language: String, moment: String): Quote?

    @Query("SELECT * FROM quotes WHERE isFavorite = 1 AND language = :language ORDER BY id DESC")
    suspend fun getFavorites(language: String): List<Quote>

    @Query("SELECT * FROM quotes WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Quote?

    @Update
    suspend fun update(quote: Quote)

    @Query("UPDATE quotes SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE quotes SET isLiked = :liked WHERE id = :id")
    suspend fun setLiked(id: Long, liked: Boolean)
}
