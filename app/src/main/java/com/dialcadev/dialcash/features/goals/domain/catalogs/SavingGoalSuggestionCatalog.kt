
package com.dialcadev.dialcash.features.goals.domain.catalogs

import com.dialcadev.dialcash.core.models.IconType
import com.dialcadev.dialcash.features.goals.domain.models.SavingGoalSuggestion

object SavingGoalSuggestionCatalog {

    val suggestions = listOf(
        SavingGoalSuggestion(
            key = "home",
            name = "Vivienda",
            iconType = IconType.ASSET,
            iconValue = "home"
        ),
        SavingGoalSuggestion(
            key = "vehicle",
            name = "Vehículo",
            iconType = IconType.ASSET,
            iconValue = "vehicle"
        ),
        SavingGoalSuggestion(
            key = "travel",
            name = "Viajes",
            iconType = IconType.ASSET,
            iconValue = "travel"
        ),
        SavingGoalSuggestion(
            key = "emergency",
            name = "Emergencias",
            iconType = IconType.ASSET,
            iconValue = "emergency"
        ),
        SavingGoalSuggestion(
            key = "education",
            name = "Educación",
            iconType = IconType.ASSET,
            iconValue = "education"
        ),
        SavingGoalSuggestion(
            key = "technology",
            name = "Tecnología",
            iconType = IconType.ASSET,
            iconValue = "technology"
        ),
        SavingGoalSuggestion(
            key = "wedding",
            name = "Boda",
            iconType = IconType.ASSET,
            iconValue = "wedding"
        ),
        SavingGoalSuggestion(
            key = "retirement",
            name = "Jubilación",
            iconType = IconType.ASSET,
            iconValue = "retirement"
        ),
        SavingGoalSuggestion(
            key = "health",
            name = "Salud",
            iconType = IconType.ASSET,
            iconValue = "health"
        ),
        SavingGoalSuggestion(
            key = "business",
            name = "Emprendimiento",
            iconType = IconType.ASSET,
            iconValue = "business"
        ),
        SavingGoalSuggestion(
            key = "debt_free",
            name = "Liberarme de deudas",
            iconType = IconType.ASSET,
            iconValue = "debt_free"
        ),
        SavingGoalSuggestion(
            key = "target",
            name = "Meta general",
            iconType = IconType.ASSET,
            iconValue = "target"
        )
    )

    const val DEFAULT_SUGGESTION_KEY = "target"

    fun findByKey(key: String): SavingGoalSuggestion? {
        return suggestions.firstOrNull { it.key == key }
    }
}
