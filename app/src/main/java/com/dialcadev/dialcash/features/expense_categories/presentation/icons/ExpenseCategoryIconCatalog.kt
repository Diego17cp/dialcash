package com.dialcadev.dialcash.features.expense_categories.presentation.icons

import com.dialcadev.dialcash.core.ui.icons.model.IconCatalog
import com.dialcadev.dialcash.core.ui.icons.model.IconOption

object ExpenseCategoryIconCatalog : IconCatalog {

    override val defaultKey = "other"

    override val options = listOf(
        IconOption("food", "Alimentación"),
        IconOption("groceries", "Supermercado"),
        IconOption("transport", "Transporte"),
        IconOption("fuel", "Combustible"),
        IconOption("home", "Hogar"),
        IconOption("utilities", "Servicios"),
        IconOption("health", "Salud"),
        IconOption("education", "Educación"),
        IconOption("shopping", "Compras"),
        IconOption("entertainment", "Entretenimiento"),
        IconOption("subscriptions", "Suscripciones"),
        IconOption("travel", "Viajes"),
        IconOption("pets", "Mascotas"),
        IconOption("clothing", "Ropa"),
        IconOption("personal_care", "Cuidado personal"),
        IconOption("sports", "Deportes"),
        IconOption("technology", "Tecnología"),
        IconOption("gifts", "Regalos"),
        IconOption("finance", "Finanzas"),
        IconOption("insurance", "Seguros"),
        IconOption("maintenance", "Mantenimiento"),
        IconOption("other", "Otros")
    )
}