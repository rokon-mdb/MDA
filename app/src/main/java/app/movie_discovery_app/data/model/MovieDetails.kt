package app.movie_discovery_app.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MovieDetails(
    val adult: Boolean? = false,
    val backdrop_path: String? = "",
    val belongs_to_collection: BelongsToCollection? = null,
    val budget: Int? = 0,
    val genres: List<Genre>? = emptyList(),
    val homepage: String? = "",
    val id: Int? = 0,
    val imdb_id: String? = "",
    val origin_country: List<String>? = emptyList(),
    val original_language: String? = "",
    val original_title: String? = "",
    val overview: String? = "",
    val popularity: Double? = 0.0,
    val poster_path: String? = "",
    val production_companies: List<ProductionCompany>? = emptyList(),
    val production_countries: List<ProductionCountry>? = emptyList(),
    val release_date: String? = "",
    val revenue: Int? = 0,
    val runtime: Int? = 0,
    val spoken_languages: List<SpokenLanguage>? = emptyList(),
    val status: String? = "",
    val tagline: String? = "",
    val title: String? = "",
    val video: Boolean? = false,
    val vote_average: Double? = 0.0,
    val vote_count: Int? = 0
){

    @JsonClass(generateAdapter = true)
    data class BelongsToCollection(
        val backdrop_path: String? = "",
        val id: Int? = 0,
        val name: String? = "",
        val poster_path: String? = ""
    )

    @JsonClass(generateAdapter = true)
    data class Genre(
        val id: Int? = 0,
        val name: String? = ""
    )

    @JsonClass(generateAdapter = true)
    data class ProductionCompany(
        val id: Int? = 0,
        val logo_path: String? = "",
        val name: String? = "",
        val origin_country: String? = ""
    )

    @JsonClass(generateAdapter = true)
    data class ProductionCountry(
        val iso_3166_1: String? = "",
        val name: String? = ""
    )

    @JsonClass(generateAdapter = true)
    data class SpokenLanguage(
        val english_name: String? = "",
        val iso_639_1: String? = "",
        val name: String? = ""
    )
}