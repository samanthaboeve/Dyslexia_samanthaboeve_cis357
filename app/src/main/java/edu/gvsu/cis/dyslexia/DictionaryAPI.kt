package edu.gvsu.cis.dyslexia

import kotlinx.serialization.Serializable

@Serializable
data class DictionaryResponse(
    val word: String,
    val meanings: List<Meaning>
)

@Serializable
data class Meaning(
    val partOfSpeech: String,
    val definitions: List<Definition>
)

@Serializable
data class Definition(
    val definition: String
)