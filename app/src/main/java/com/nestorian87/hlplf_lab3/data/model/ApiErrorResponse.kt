package com.nestorian87.hlplf_lab3.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorResponse(
    val error: String
)