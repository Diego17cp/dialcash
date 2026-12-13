package com.dialcadev.dialcash.features.transactions.presentation.ui.components

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dialcadev.dialcash.R
import com.dialcadev.dialcash.core.ui.components.GlassAlertDialog
import com.dialcadev.dialcash.core.ui.components.GlassBottomSheet
import com.dialcadev.dialcash.core.ui.components.GlassIconButton
import com.dialcadev.dialcash.core.utils.extensions.toCurrencyFormat
import com.dialcadev.dialcash.core.utils.extensions.toReadableDate
import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.incomegroups.domain.models.IncomeGroup
import com.dialcadev.dialcash.features.transactions.domain.dtos.TransactionWithDetails
import com.dialcadev.dialcash.features.transactions.domain.models.Transaction
import com.dialcadev.dialcash.features.transactions.domain.models.TransactionType
import dev.chrisbanes.haze.HazeState
import java.util.Calendar

private enum class SheetMode {
    VIEW, EDIT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailsGlassBottomSheet(
    transaction: TransactionWithDetails,
    currencySymbol: String,
    accounts: List<Account>,
    incomeGroups: List<IncomeGroup>,
    hazeState: HazeState? = null,
    onDismissRequest: () -> Unit,
    onUpdate: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit,
    onValidateBalance: ((Int, String, Int, Double, Int?, Int?, (Boolean, String?) -> Unit) -> Unit)? = null
) {
    val context = LocalContext.current
    val isDark = isSystemInDarkTheme()

    val errEnterValidAmount = stringResource(id = R.string.enter_valid_amount)
    val errDescCannotBeEmpty = stringResource(id = R.string.description_cannot_be_empty)
    val errSelectValidAcc = stringResource(id = R.string.select_valid_acc)
    val errCannotTransferSame = stringResource(id = R.string.cannot_transfer_same_acc)
    val errSelectValidGroup = stringResource(id = R.string.select_valid_income_group)

    var currentMode by remember { mutableStateOf(SheetMode.VIEW) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var editAmountText by remember { mutableStateOf(transaction.amount.toString()) }
    var editDescriptionText by remember { mutableStateOf(transaction.description ?: "") }
    var editDateInMillis by remember { mutableLongStateOf(transaction.date) }
    var selectedAccountName by remember { mutableStateOf(transaction.accountName ?: "") }
    var selectedAccountToName by remember { mutableStateOf(transaction.accountToName ?: "") }
    var selectedIncomeGroupName by remember { mutableStateOf(transaction.incomeGroupName ?: "") }

    var amountError by remember { mutableStateOf<String?>(null) }
    var descriptionError by remember { mutableStateOf<String?>(null) }
    var accountError by remember { mutableStateOf<String?>(null) }
    var accountToError by remember { mutableStateOf<String?>(null) }
    var incomeGroupError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val primaryColor = colorResource(id = R.color.colorPrimary)
    val textPrimary = colorResource(id = R.color.text_primary)
    val textSecondary = colorResource(id = R.color.text_secondary)

    val typeColor = when (transaction.type) {
        "income" -> Color(0xFF26E6A4)
        "expense" -> Color(0xFFFF4D6D)
        else -> Color(0xFF00B4D8)
    }

    val typeIconRes = when (transaction.type) {
        "income" -> R.drawable.ic_income
        "expense" -> R.drawable.ic_expense
        else -> R.drawable.ic_transfer_outline
    }

    val transactionType = TransactionType.entries.firstOrNull() {
        it.code == transaction.type
    } ?: return

    val customTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = primaryColor,
        unfocusedBorderColor = if (isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(
            alpha = 0.15f
        ),
        focusedLabelColor = primaryColor,
        unfocusedLabelColor = textSecondary,
        focusedTextColor = textPrimary,
        unfocusedTextColor = textPrimary,
        focusedPrefixColor = primaryColor,
        unfocusedPrefixColor = textSecondary
    )

    fun showDatePicker() {
        val calendar = Calendar.getInstance().apply { timeInMillis = editDateInMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                editDateInMillis = calendar.timeInMillis
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun validateAndSave() {
        val amountVal = editAmountText.trim().toDoubleOrNull()
        var valid = true

        if (amountVal == null || amountVal <= 0) {
            amountError = errEnterValidAmount
            valid = false
        } else amountError = null

        if (editDescriptionText.trim().isEmpty()) {
            descriptionError = errDescCannotBeEmpty
            valid = false
        } else descriptionError = null

        val accountId = accounts.find { it.name == selectedAccountName }?.id
        if (accountId == null) {
            accountError = errSelectValidAcc
            valid = false
        } else accountError = null

        var accountToId: Int? = null
        if (transaction.type == "transfer") {
            accountToId = accounts.find { it.name == selectedAccountToName }?.id
            when {
                accountToId == null -> {
                    accountToError = errSelectValidAcc
                    valid = false
                }

                accountToId == accountId -> {
                    accountToError = errCannotTransferSame
                    valid = false
                }

                else -> accountToError = null
            }
        }

        var incomeGroupId: Int? = null
        if (transaction.type == "expense") {
            if (selectedIncomeGroupName.isNotBlank()) {
                incomeGroupId = incomeGroups.find { it.name == selectedIncomeGroupName }?.id
                if (incomeGroupId == null) {
                    incomeGroupError = errSelectValidGroup
                    valid = false
                } else incomeGroupError = null
            } else incomeGroupError = null
        }

        if (!valid) return

        val updatedTx = Transaction(
            id = transaction.id,
            amount = amountVal!!,
            type = transactionType,
            date = editDateInMillis,
            description = editDescriptionText.trim(),
            accountId = accountId!!,
            transferAccountId = accountToId,
            relatedIncomeId = incomeGroupId
        )

        if (transaction.type == "income" || onValidateBalance == null) {
            onUpdate(updatedTx)
            onDismissRequest()
            return
        }

        isSaving = true
        onValidateBalance.invoke(
            transaction.id ?: 0,
            transaction.type,
            accountId,
            amountVal,
            accountToId,
            incomeGroupId
        ) { isValidBalance, msg ->
            isSaving = false
            if (isValidBalance) {
                onUpdate(updatedTx)
                onDismissRequest()
            } else {
                if (msg?.contains("account", ignoreCase = true) == true) {
                    accountError = msg
                } else {
                    incomeGroupError = msg
                }
            }
        }
    }

    if (showDeleteDialog) {
        GlassAlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = stringResource(id = R.string.confirm_delete),
            message = stringResource(id = R.string.confirm_delete_txt),
            confirmText = stringResource(id = R.string.confirm_delete),
            confirmButtonColor = Color(0xFFFF4D6D),
            dismissText = stringResource(id = R.string.cancel),
            onConfirm = {
                val txId = transaction.id
                if (txId != null) {
                    val accountId = accounts.find { it.name == transaction.accountName }?.id ?: 0
                    val accountToId =
                        if (transaction.type == "transfer") accounts.find { it.name == transaction.accountToName }?.id else null
                    val incomeGroupId =
                        if (transaction.type == "expense") incomeGroups.find { it.name == transaction.incomeGroupName }?.id else null

                    onDelete(
                        Transaction(
                            id = txId,
                            amount = transaction.amount,
                            type = transactionType,
                            date = transaction.date,
                            description = transaction.description ?: "",
                            accountId = accountId,
                            transferAccountId = accountToId,
                            relatedIncomeId = incomeGroupId
                        )
                    )
                    onDismissRequest()
                }
            }
        )
    }

    GlassBottomSheet(
        onDismissRequest = onDismissRequest,
        hazeState = hazeState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(typeColor.copy(alpha = 0.15f))
                        .border(
                            width = 1.dp,
                            color = typeColor.copy(alpha = 0.30f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = typeIconRes),
                        contentDescription = null,
                        tint = typeColor,
                        modifier = Modifier.size(30.dp)
                    )
                }

                if (currentMode == SheetMode.VIEW) {
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassIconButton(
                            size = 40.dp,
                            iconRes = R.drawable.ic_delete,
                            contentDescription = stringResource(id = R.string.delete),
                            iconTint = Color(0xFFFF4D6D),
                            hazeState = hazeState,
                            standalone = true,
                            onClick = { showDeleteDialog = true }
                        )

                        GlassIconButton(
                            size = 40.dp,
                            iconRes = R.drawable.ic_pen_filled,
                            contentDescription = stringResource(id = R.string.edit),
                            iconTint = primaryColor,
                            hazeState = hazeState,
                            standalone = true,
                            onClick = { currentMode = SheetMode.EDIT }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (currentMode) {
                SheetMode.VIEW -> {
                    val prefix = if (transaction.type == "income") "+" else "-"
                    Text(
                        text = "$prefix$currencySymbol ${transaction.amount.toCurrencyFormat()}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = typeColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = transaction.description ?: stringResource(id = R.string.description),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = textPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_calendar),
                            contentDescription = null,
                            tint = textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = transaction.date.toReadableDate(),
                            fontSize = 13.sp,
                            color = textSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(
                        color = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(
                            alpha = 0.08f
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    InfoCardTile(
                        iconRes = R.drawable.ic_accounts_filled,
                        label = stringResource(id = R.string.hint_account),
                        value = transaction.accountName ?: "N/A"
                    )

                    if (transaction.type == "transfer") {
                        Spacer(modifier = Modifier.height(10.dp))
                        InfoCardTile(
                            iconRes = R.drawable.ic_bank,
                            label = stringResource(id = R.string.transferred_to),
                            value = transaction.accountToName ?: "N/A"
                        )
                    }

                    if (transaction.type == "expense" && !transaction.incomeGroupName.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        InfoCardTile(
                            iconRes = R.drawable.ic_income_item,
                            label = stringResource(id = R.string.income_group),
                            value = transaction.incomeGroupName
                        )
                    }
                }

                SheetMode.EDIT -> {
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = editAmountText,
                        onValueChange = { editAmountText = it },
                        label = { Text(stringResource(id = R.string.til_amount)) },
                        prefix = { Text("$currencySymbol ") },
                        isError = amountError != null,
                        supportingText = amountError?.let {
                            {
                                Text(
                                    it,
                                    color = Color(0xFFFF4D6D)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        colors = customTextFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = editDescriptionText,
                        onValueChange = { editDescriptionText = it },
                        label = { Text(stringResource(id = R.string.description)) },
                        isError = descriptionError != null,
                        supportingText = descriptionError?.let {
                            {
                                Text(
                                    it,
                                    color = Color(0xFFFF4D6D)
                                )
                            }
                        },
                        singleLine = true,
                        colors = customTextFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isDark) Color.White.copy(alpha = 0.06f) else Color.Black.copy(
                                    alpha = 0.04f
                                )
                            )
                            .border(
                                width = 1.dp,
                                color = if (isDark) Color.White.copy(alpha = 0.15f) else Color.Black.copy(
                                    alpha = 0.15f
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { showDatePicker() }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_calendar),
                                contentDescription = null,
                                tint = primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(id = R.string.hint_date_optional),
                                    fontSize = 11.sp,
                                    color = textSecondary
                                )
                                Text(
                                    text = editDateInMillis.toReadableDate(),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = textPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ExposedDropdownSelector(
                        label = stringResource(id = R.string.hint_account),
                        selectedValue = selectedAccountName,
                        options = accounts.map { it.name },
                        error = accountError,
                        textFieldColors = customTextFieldColors,
                        onSelected = { selectedAccountName = it }
                    )

                    if (transaction.type == "transfer") {
                        Spacer(modifier = Modifier.height(10.dp))
                        ExposedDropdownSelector(
                            label = stringResource(id = R.string.transferred_to),
                            selectedValue = selectedAccountToName,
                            options = accounts.map { it.name },
                            error = accountToError,
                            textFieldColors = customTextFieldColors,
                            onSelected = { selectedAccountToName = it }
                        )
                    }

                    if (transaction.type == "expense") {
                        Spacer(modifier = Modifier.height(10.dp))
                        ExposedDropdownSelector(
                            label = stringResource(id = R.string.income_group),
                            selectedValue = selectedIncomeGroupName,
                            options = incomeGroups.map { it.name },
                            error = incomeGroupError,
                            textFieldColors = customTextFieldColors,
                            onSelected = { selectedIncomeGroupName = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { currentMode = SheetMode.VIEW },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = textPrimary),
                            border = BorderStroke(
                                1.dp,
                                if (isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(
                                    alpha = 0.15f
                                )
                            )
                        ) {
                            Text(text = stringResource(id = R.string.cancel))
                        }

                        Button(
                            onClick = { validateAndSave() },
                            enabled = !isSaving,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryColor
                            )
                        ) {
                            Text(text = stringResource(id = R.string.save))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoCardTile(
    iconRes: Int,
    label: String,
    value: String
) {
    val isDark = isSystemInDarkTheme()
    val primaryColor = colorResource(id = R.color.colorPrimary)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isDark) Color.White.copy(alpha = 0.05f) else Color.Black.copy(alpha = 0.03f)
            )
            .border(
                width = 0.5.dp,
                color = if (isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.08f),
                shape = RoundedCornerShape(18.dp)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = primaryColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = colorResource(id = R.color.text_secondary)
                )
                Text(
                    text = value,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorResource(id = R.color.text_primary)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExposedDropdownSelector(
    label: String,
    selectedValue: String,
    options: List<String>,
    error: String?,
    textFieldColors: androidx.compose.material3.TextFieldColors,
    onSelected: (String) -> Unit
) {
    val isDark = isSystemInDarkTheme()
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            isError = error != null,
            supportingText = error?.let { { Text(it, color = Color(0xFFFF4D6D)) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = textFieldColors,
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(
                if (isDark) Color(0xFF1E1E28) else colorResource(id = R.color.surface)
            )
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            color = colorResource(id = R.color.text_primary)
                        )
                    },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
