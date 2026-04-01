package edu.gvsu.cis.dyslexia

import kotlinx.serialization.Serializable

@Serializable
data class Quote(
    val q: String,      // the quote
    val a: String,      // author
    val c: String,      // code (ignore if you want)
    val h: String? = null // optional HTML
)