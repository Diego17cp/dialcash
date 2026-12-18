package com.dialcadev.dialcash.core.ui.icons.catalog

import androidx.annotation.DrawableRes
import com.dialcadev.dialcash.R

object IconAssetCatalog {
    private val assets: Map<String, Int> = mapOf(
        // ExpenseCategories
        "expense_category.food" to R.drawable.ic_food_fill,
        "expense_category.groceries" to R.drawable.ic_shopping_cart_fill,
        "expense_category.transport" to R.drawable.ic_car_fill,
        "expense_category.fuel" to R.drawable.ic_gas_station_fill,
        "expense_category.home" to R.drawable.ic_home_4_fill,
        "expense_category.utilities" to R.drawable.ic_flash_fill,
        "expense_category.health" to R.drawable.ic_first_aid_kit_fill,
        "expense_category.education" to R.drawable.ic_mortarboard_fill,
        "expense_category.shopping" to R.drawable.ic_shopping_bag_fill,
        "expense_category.entertainment" to R.drawable.ic_game_fill,
        "expense_category.subscriptions" to R.drawable.ic_calendar_time_add_fill,
        "expense_category.travel" to R.drawable.ic_airplane_fill,
        "expense_category.pets" to R.drawable.ic_paw_fill,
        "expense_category.clothing" to R.drawable.ic_t_shirt_fill,
        "expense_category.personal_care" to R.drawable.ic_lotus_fill,
        "expense_category.sports" to R.drawable.ic_basketball_fill,
        "expense_category.technology" to R.drawable.ic_device_fill,
        "expense_category.gifts" to R.drawable.ic_gift_fill,
        "expense_category.finance" to R.drawable.ic_bank_fill,
        "expense_category.insurance" to R.drawable.ic_shield_fill,
        "expense_category.maintenance" to R.drawable.ic_tool_fill,
        "expense_category.other" to R.drawable.ic_more_hor_fill,
        // IncomeSources
        "income_source.salary" to R.drawable.ic_briefcase_fill,
        "income_source.freelance" to R.drawable.ic_laptop_fill,
        "income_source.business" to R.drawable.ic_store_fill,
        "income_source.investment" to R.drawable.ic_trending_up_fill,
        "income_source.gift" to R.drawable.ic_gift_fill,
        "income_source.bonus" to R.drawable.ic_award_fill,
        "income_source.rental" to R.drawable.ic_home_4_fill,
        "income_source.other" to R.drawable.ic_more_hor_fill,
        // SavingGoals
        "saving_goal.home" to R.drawable.ic_home_3_fill,
        "saving_goal.vehicle" to R.drawable.ic_car_fill,
        "saving_goal.travel" to R.drawable.ic_airplane_fill,
        "saving_goal.emergency" to R.drawable.ic_alarm_fill,
        "saving_goal.education" to R.drawable.ic_mortarboard_fill,
        "saving_goal.technology" to R.drawable.ic_device_fill,
        "saving_goal.wedding" to R.drawable.ic_heart_fill,
        "saving_goal.retirement" to R.drawable.ic_sun_fill,
        "saving_goal.health" to R.drawable.ic_heartbeat_fill,
        "saving_goal.business" to R.drawable.ic_rocket_fill,
        "saving_goal.debt_free" to R.drawable.ic_scissors_fill,
        "saving_goal.target" to R.drawable.ic_target_fill,
    )
    @DrawableRes
    fun getDrawable(key: String): Int? = assets[key]
    fun contains(key: String): Boolean = assets.containsKey(key)
}