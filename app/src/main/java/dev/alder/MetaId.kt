package dev.alder

private val imdbPattern = Regex("tt\\d{7,10}")

/** The id to ask add-ons for: a TMDB-keyed entry uses the IMDb id its [videoId] carries. */
internal fun metadataId(id: String, videoId: String?): String =
    if (id.startsWith("tmdb:")) imdbPattern.find(videoId.orEmpty())?.value ?: id else id
