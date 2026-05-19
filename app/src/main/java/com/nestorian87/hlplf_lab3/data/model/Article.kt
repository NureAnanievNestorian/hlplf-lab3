package com.nestorian87.hlplf_lab3.data.model

import kotlinx.serialization.Serializable

@Serializable
data class Article(
    val id: Int,
    val title: String,
    val content: String,
    val categoryId: Int,
    val categoryName: String,
    val authorId: Int,
    val authorName: String,
    val createdAt: String
)