package com.treemonitoring.data.dummy

import com.treemonitoring.data.model.HealthStatus
import com.treemonitoring.data.model.Tree

object DummyTrees {
    val list: List<Tree> = listOf(
        Tree("TR001", "Swietenia mahagoni", "Mahogany", 45.2, 18.5, 12.3, HealthStatus.HEALTHY, "PL001", -6.2088, 106.8456, null, "2026-07-15", "2024-01-10"),
        Tree("TR002", "Tectona grandis", "Teak", 38.7, 22.1, 10.8, HealthStatus.HEALTHY, "PL001", -6.2090, 106.8458, null, "2026-07-14", "2024-01-10"),
        Tree("TR003", "Artocarpus heterophyllus", "Jackfruit", 52.1, 15.3, 14.5, HealthStatus.MILD_CONCERN, "PL001", -6.2092, 106.8460, null, "2026-07-13", "2024-02-15"),
        Tree("TR004", "Durio zibethinus", "Durian", 60.3, 25.7, 16.2, HealthStatus.HEALTHY, "PL002", -6.2145, 106.8502, null, "2026-07-12", "2024-03-01"),
        Tree("TR005", "Mangifera indica", "Mango", 33.8, 12.4, 9.1, HealthStatus.MODERATE_CONCERN, "PL002", -6.2147, 106.8504, null, "2026-07-11", "2024-03-01"),
        Tree("TR006", "Ficus benjamina", "Weeping Fig", 28.5, 10.2, 8.7, HealthStatus.HEALTHY, "PL002", -6.2149, 106.8506, null, "2026-07-10", "2024-03-15"),
        Tree("TR007", "Pterocarpus indicus", "Angsana", 55.9, 20.8, 13.4, HealthStatus.SEVERE_CONCERN, "PL003", -6.2201, 106.8548, null, "2026-07-09", "2024-04-01"),
        Tree("TR008", "Samanea saman", "Rain Tree", 72.4, 28.3, 22.1, HealthStatus.HEALTHY, "PL003", -6.2203, 106.8550, null, "2026-07-08", "2024-04-01"),
        Tree("TR009", "Cocos nucifera", "Coconut Palm", 25.1, 18.9, 6.5, HealthStatus.MILD_CONCERN, "PL003", -6.2205, 106.8552, null, "2026-07-07", "2024-05-10"),
        Tree("TR010", "Alstonia scholaris", "Pulai", 41.6, 16.7, 11.3, HealthStatus.CRITICAL, "PL001", -6.2086, 106.8454, null, "2026-07-06", "2024-06-20")
    )
    fun getById(id: String): Tree? = list.find { it.id == id }
    fun getByPlotId(plotId: String): List<Tree> = list.filter { it.plotId == plotId }
}
