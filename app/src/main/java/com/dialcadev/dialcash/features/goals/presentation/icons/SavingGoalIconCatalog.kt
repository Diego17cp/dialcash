package com.dialcadev.dialcash.features.goals.presentation.icons

import com.dialcadev.dialcash.core.ui.icons.model.IconCatalog
import com.dialcadev.dialcash.core.ui.icons.model.IconOption

object SavingGoalIconCatalog : IconCatalog {

    override val defaultKey = "target"

    override val options = listOf(
        IconOption("home", "Vivienda"),
        IconOption("vehicle", "Vehículo"),
        IconOption("travel", "Viajes"),
        IconOption("emergency", "Emergencias"),
        IconOption("education", "Educación"),
        IconOption("technology", "Tecnología"),
        IconOption("wedding", "Boda"),
        IconOption("retirement", "Jubilación"),
        IconOption("health", "Salud"),
        IconOption("business", "Emprendimiento"),
        IconOption("debt_free", "Liberarme de deudas"),
        IconOption("target", "Meta general")
    )
}