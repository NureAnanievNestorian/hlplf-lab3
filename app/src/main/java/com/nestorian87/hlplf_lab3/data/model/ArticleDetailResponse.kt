package com.nestorian87.hlplf_lab3.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ArticleDetailResponse(
    val id: Int,
    val title: String,
    val content: String,
    val categoryId: Int,
    val categoryName: String,
    val authorId: Int,
    val authorName: String,
    val createdAt: String,
    val comments: List<Comment> = emptyList()
)