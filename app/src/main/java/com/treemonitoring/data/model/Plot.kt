package com.treemonitoring.data.model

data class Plot(
    val id: String, val name: String, val description: String,
    val areaHa: Double, val treeCount: Int,
    val centerLatitude: Double, val centerLongitude: Double, val createdAt: String
)
