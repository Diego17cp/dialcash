
package com.dialcadev.dialcash.features.income_sources.domain.catalogs

import com.dialcadev.dialcash.core.models.IconType
import com.dialcadev.dialcash.features.income_sources.domain.models.IncomeSourceTemplate

object IncomeSourceTemplateCatalog {

    val templates = listOf(
        IncomeSourceTemplate(
            key = "salary",
            name = "Salario",
            iconType = IconType.ASSET,
            iconValue = "salary"
        ),
        IncomeSourceTemplate(
            key = "freelance",
            name = "Freelance",
            iconType = IconType.ASSET,
            iconValue = "freelance"
        ),
        IncomeSourceTemplate(
            key = "business",
            name = "Negocio",
            iconType = IconType.ASSET,
            iconValue = "business"
        ),
        IncomeSourceTemplate(
            key = "investment",
            name = "Inversiones",
            iconType = IconType.ASSET,
            iconValue = "investment"
        ),
        IncomeSourceTemplate(
            key = "gift",
            name = "Regalos",
            iconType = IconType.ASSET,
            iconValue = "gift"
        ),
        IncomeSourceTemplate(
            key = "bonus",
            name = "Bonificaciones",
            iconType = IconType.ASSET,
            iconValue = "bonus"
        ),
        IncomeSourceTemplate(
            key = "rental",
            name = "Alquileres",
            iconType = IconType.ASSET,
            iconValue = "rental"
        ),
        IncomeSourceTemplate(
            key = "refund",
            name = "Reembolsos",
            iconType = IconType.ASSET,
            iconValue = "refund"
        ),
        IncomeSourceTemplate(
            key = "other",
            name = "Otros ingresos",
            iconType = IconType.ASSET,
            iconValue = "other"
        )
    )

    const val DEFAULT_TEMPLATE_KEY = "other"

    fun findByKey(key: String): IncomeSourceTemplate? {
        return templates.firstOrNull { it.key == key }
    }
}
