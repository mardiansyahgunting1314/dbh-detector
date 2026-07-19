package com.treemonitoring.data.dummy

import com.treemonitoring.data.model.Plot

object DummyPlots {
    val list: List<Plot> = listOf(
        Plot("PL001", "Urban Forest Zone A", "Downtown reforestation area with mixed indigenous species.", 12.5, DummyTrees.getByPlotId("PL001").size, -6.2090, 106.8458, "2024-01-10"),
        Plot("PL002", "Riverside Conservation", "Riparian buffer zone along the Ciliwung river.", 8.3, DummyTrees.getByPlotId("PL002").size, -6.2147, 106.8504, "2024-03-01"),
        Plot("PL003", "Community Park Canopy", "Public park area with mature canopy trees.", 15.7, DummyTrees.getByPlotId("PL003").size, -6.2203, 106.8550, "2024-04-01")
    )
    fun getById(id: String): Plot? = list.find { it.id == id }
}
