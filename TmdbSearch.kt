package com.cinevault.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object TmdbSearch {
    suspend fun search(query: String): List<SearchMovie> {
        if (BuildConfig.TMDB_API_KEY.isBlank()) {
            throw IllegalStateException("Add your TMDB API key in gradle.properties to enable online search.")
        }
        val encoded = URLEncoder.encode(query, "UTF-8")
        val endpoint = "https://api.themoviedb.org/3/search/multi?api_key=${BuildConfig.TMDB_API_KEY}&query=$encoded&include_adult=false"
        return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
            }
            try {
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                val results = JSONObject(body).getJSONArray("results")
                buildList {
                    for (i in 0 until results.length()) {
                        val item = results.getJSONObject(i)
                        val type = item.optString("media_type")
                        if (type != "movie" && type != "tv") continue
                        val title = item.optString(if (type == "movie") "title" else "name")
                        val date = item.optString(if (type == "movie") "release_date" else "first_air_date")
                        add(SearchMovie(
                            id = item.optInt("id"),
                            title = title,
                            mediaType = if (type == "movie") "Movie" else "Series",
                            year = date.take(4),
                            overview = item.optString("overview"),
                            posterPath = item.optString("poster_path").takeIf { it.isNotBlank() && it != "null" }
                        ))
                    }
                }
            } finally { connection.disconnect() }
        }
    }
}
