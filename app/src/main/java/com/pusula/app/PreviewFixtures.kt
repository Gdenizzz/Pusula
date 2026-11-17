package com.pusula.app

import com.pusula.app.data.*
import java.time.LocalDate

/** Design-only samples. Never used as a network fallback or persisted in real accounts. */
internal object PreviewFixtures {
    val camps = listOf(
        Campsite("Örnek Orman Kampı", "Kocaeli", "Orman içinde bir kamp alanı.", "WC · Duş · İçme suyu", "https://www.openstreetmap.org", "", "Orman", "Yalnızca tasarım önizlemesi", "preview/forest", 40.63, 30.13),
        Campsite("Örnek Deniz Kampı", "Antalya", "Deniz kıyısında bir kamp alanı.", "WC · Duş · Elektrik", "https://www.openstreetmap.org", "", "Deniz", "Yalnızca tasarım önizlemesi", "preview/sea", 36.70, 30.57)
    )
    val weather = CampWeather(CurrentCampWeather(12.4, 10.1, 0.2, 16.3, 2, true, 1794556800),
        (0..2).map { CampWeatherDay(LocalDate.of(2026, 11, 13).plusDays(it.toLong()), if (it == 1) 61 else 2, 5.0 + it, 14.0 + it, 25 + it * 20, 18.0) })
    val orders = listOf(
        Order("preview-order-1", "preview-customer", "Örnek Müşteri", "pending", listOf(OrderLine("preview-mat", "Kamp Matı", 1, 64900)), 64900, 1794480000000),
        Order("preview-order-2", "preview-customer", "Örnek Müşteri", "approved", listOf(OrderLine("preview-tent", "Kamp Çadırı", 1, 349900)), 349900, 1794470000000)
    )
}
