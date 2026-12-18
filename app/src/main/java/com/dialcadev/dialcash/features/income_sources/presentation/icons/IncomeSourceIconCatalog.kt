package com.dialcadev.dialcash.features.income_sources.presentation.icons

import com.dialcadev.dialcash.core.ui.icons.model.IconCatalog
import com.dialcadev.dialcash.core.ui.icons.model.IconOption

object IncomeSourceIconCatalog : IconCatalog {

    override val defaultKey = "other"

    override val options = listOf(
        IconOption("salary", "Salario"),
        IconOption("freelance", "Freelance"),
        IconOption("business", "Negocio"),
        IconOption("investment", "Inversiones"),
        IconOption("gift", "Regalos"),
        IconOption("bonus", "Bonificaciones"),
        IconOption("rental", "Alquileres"),
        IconOption("refund", "Reembolsos"),
        IconOption("other", "Otros ingresos")
    )
}