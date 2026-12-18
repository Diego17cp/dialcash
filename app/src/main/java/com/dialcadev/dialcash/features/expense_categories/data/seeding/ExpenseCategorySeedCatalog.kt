
package com.dialcadev.dialcash.features.expense_categories.data.seeding

import com.dialcadev.dialcash.core.models.IconType

object ExpenseCategorySeedCatalog {

    val categories = listOf(
        ExpenseCategorySeed(
            key = "food",
            name = "Alimentación",
            iconType = IconType.ASSET,
            iconValue = "food"
        ),
        ExpenseCategorySeed(
            key = "groceries",
            name = "Supermercado",
            iconType = IconType.ASSET,
            iconValue = "groceries"
        ),
        ExpenseCategorySeed(
            key = "transport",
            name = "Transporte",
            iconType = IconType.ASSET,
            iconValue = "transport"
        ),
        ExpenseCategorySeed(
            key = "fuel",
            name = "Combustible",
            iconType = IconType.ASSET,
            iconValue = "fuel"
        ),
        ExpenseCategorySeed(
            key = "home",
            name = "Hogar",
            iconType = IconType.ASSET,
            iconValue = "home"
        ),
        ExpenseCategorySeed(
            key = "utilities",
            name = "Servicios",
            iconType = IconType.ASSET,
            iconValue = "utilities"
        ),
        ExpenseCategorySeed(
            key = "health",
            name = "Salud",
            iconType = IconType.ASSET,
            iconValue = "health"
        ),
        ExpenseCategorySeed(
            key = "education",
            name = "Educación",
            iconType = IconType.ASSET,
            iconValue = "education"
        ),
        ExpenseCategorySeed(
            key = "shopping",
            name = "Compras",
            iconType = IconType.ASSET,
            iconValue = "shopping"
        ),
        ExpenseCategorySeed(
            key = "entertainment",
            name = "Entretenimiento",
            iconType = IconType.ASSET,
            iconValue = "entertainment"
        ),
        ExpenseCategorySeed(
            key = "subscriptions",
            name = "Suscripciones",
            iconType = IconType.ASSET,
            iconValue = "subscriptions"
        ),
        ExpenseCategorySeed(
            key = "travel",
            name = "Viajes",
            iconType = IconType.ASSET,
            iconValue = "travel"
        ),
        ExpenseCategorySeed(
            key = "pets",
            name = "Mascotas",
            iconType = IconType.ASSET,
            iconValue = "pets"
        ),
        ExpenseCategorySeed(
            key = "clothing",
            name = "Ropa",
            iconType = IconType.ASSET,
            iconValue = "clothing"
        ),
        ExpenseCategorySeed(
            key = "personal_care",
            name = "Cuidado personal",
            iconType = IconType.ASSET,
            iconValue = "personal_care"
        ),
        ExpenseCategorySeed(
            key = "sports",
            name = "Deportes",
            iconType = IconType.ASSET,
            iconValue = "sports"
        ),
        ExpenseCategorySeed(
            key = "technology",
            name = "Tecnología",
            iconType = IconType.ASSET,
            iconValue = "technology"
        ),
        ExpenseCategorySeed(
            key = "gifts",
            name = "Regalos",
            iconType = IconType.ASSET,
            iconValue = "gifts"
        ),
        ExpenseCategorySeed(
            key = "finance",
            name = "Finanzas",
            iconType = IconType.ASSET,
            iconValue = "finance"
        ),
        ExpenseCategorySeed(
            key = "insurance",
            name = "Seguros",
            iconType = IconType.ASSET,
            iconValue = "insurance"
        ),
        ExpenseCategorySeed(
            key = "maintenance",
            name = "Mantenimiento",
            iconType = IconType.ASSET,
            iconValue = "maintenance"
        ),
        ExpenseCategorySeed(
            key = "other",
            name = "Otros",
            iconType = IconType.ASSET,
            iconValue = "other"
        )
    )

    const val DEFAULT_CATEGORY_KEY = "other"
}
