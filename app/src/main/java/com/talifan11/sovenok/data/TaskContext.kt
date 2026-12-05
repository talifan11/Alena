package com.talifan11.sovenok.data

data class TaskContext(
    val id: String,
    val title: String,
    val subject: String,
    val prompt: String,
    val grade: Int,
    val hint: String? = null
)
