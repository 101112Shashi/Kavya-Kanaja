package com.mindmatrix.kavyakanaja.model

data class Poem(
    val id: Int,
    val title: String,
    val text: String,
    val poet: String,
    val bhavartha: String,
    val audioFile: String? = null,
    val wordMeanings: Map<String, String> = emptyMap()
)

data class Poet(
    val id: Int,
    val name: String,
    val biography: String,
    val famousWorks: List<String>,
    val photoUrl: String? = null
)

data class PoemCollection(
    val poems: List<Poem>,
    val poets: List<Poet>
)
