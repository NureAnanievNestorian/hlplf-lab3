package com.nestorian87.hlplf_lab3.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Comment(
    val id: Int,
    val articleId: Int,
    val authorId: Int,
    val authorName: String,
    val text: String,
    val createdAt: String
)