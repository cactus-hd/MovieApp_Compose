package com.amir.movieapp.utils

import android.content.Context
import android.content.SharedPreferences
import com.amir.movieapp.models.Data
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object FavoriteManager {
    private const val PREF_NAME = "movie_favorites_pref"
    private const val KEY_FAVORITES = "favorite_movies"
    private val gson = Gson()

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getFavorites(context: Context): List<Data> {
        val json = getPrefs(context).getString(KEY_FAVORITES, null) ?: return emptyList()
        val type = object : TypeToken<List<Data>>() {}.type
        return try {
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun isFavorite(context: Context, movieId: Int): Boolean {
        return getFavorites(context).any { it.id == movieId }
    }

    fun toggleFavorite(context: Context, movie: Data): Boolean {
        val currentList = getFavorites(context).toMutableList()
        val existingIndex = currentList.indexOfFirst { it.id == movie.id }
        val isNowFavorite = if (existingIndex >= 0) {
            currentList.removeAt(existingIndex)
            false
        } else {
            currentList.add(movie)
            true
        }
        val json = gson.toJson(currentList)
        getPrefs(context).edit().putString(KEY_FAVORITES, json).apply()
        return isNowFavorite
    }
}
