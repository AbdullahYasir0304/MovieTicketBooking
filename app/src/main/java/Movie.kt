package com.zsquare.movieticketbooking

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Movie(
    var title: String? = null,
    var genre: String? = null,
    var posterUrl: String? = null,
    var rating: Double? = null,
    var description: String? = null,
    var category: String? = null,

    // ⭐ NEW FIELDS (IMPORTANT)
    var cast: List<String>? = null,     // <- array of strings
    var review: String? = null,         // <- single review text
    var trailerUrl: String? = null      // <- youtube url or video url
) : Parcelable
