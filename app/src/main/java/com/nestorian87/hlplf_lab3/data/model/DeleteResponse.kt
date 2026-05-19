package com.nestorian87.hlplf_lab3.data.model

import kotlinx.serialization.Serializable

@Serializable
data class DeleteResponse(
    val success: Boolean
)