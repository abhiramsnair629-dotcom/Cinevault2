package com.cinevault.app

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "library")
data class Movie(
    @PrimaryKey val id: Int,
    val title: String,
    val mediaType: String,
    val year: String,
    val overview: String,
    val posterPath: String?,
    val watched: Boolean = false
)

data class SearchMovie(
    val id: Int,
    val title: String,
    val mediaType: String,
    val year: String,
    val overview: String,
    val posterPath: String?
)
