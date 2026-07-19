package com.treemonitoring.data.model

enum class HealthStatus { HEALTHY, MILD_CONCERN, MODERATE_CONCERN, SEVERE_CONCERN, CRITICAL }

data class Tree(
    val id: String, val species: String, val commonName: String,
    val dbhCm: Double, val heightM: Double, val canopyDiameterM: Double,
    val healthStatus: HealthStatus, val plotId: String,
    val latitude: Double, val longitude: Double,
    val imageUrl: String?, val lastAssessed: String, val createdAt: String
)
