package com.treemonitoring.data.model

data class HealthRecord(
    val id: String, val treeId: String, val condition: String,
    val diseaseSymptoms: List<String>, val pestInfestation: List<String>,
    val notes: String, val assessedBy: String, val date: String
)
