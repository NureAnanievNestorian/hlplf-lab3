package com.nestorian87.hlplf_lab3.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ArticleRequest(
    val title: String,
    val content: String,
    val categoryId: Int
)