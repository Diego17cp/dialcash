package com.dialcadev.dialcash.features.transactions.presentation.ui.components

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import com.dialcadev.dialcash.R
import com.dialcadev.dialcash.core.utils.extensions.toReadableDate
import com.dialcadev.dialcash.databinding.RecycleTransactionItemBinding
import com.dialcadev.dialcash.features.accounts.domain.models.Account
import com.dialcadev.dialcash.features.incomegroups.domain.models.IncomeGroup
import com.dialcadev.dialcash.features.transactions.domain.dtos.TransactionWithDetails
import com.dialcadev.dialcash.features.transactions.domain.models.Transaction
import com.dialcadev.dialcash.features.transactions.domain.models.TransactionType
import com.google.android.material.bottomsheet.BottomSheetDialog
import java.util.Calendar

fun Context.showTransactionDetailsBottomSheet(
    transaction: TransactionWithDetails,
    currencySymbol: String,
    accounts: List<Account>,
    incomeGroups: List<IncomeGroup>,
    onUpdate: (Transaction) -> Unit,
    onDelete: (Transaction) -> Unit,
    onValidateBalance: (Int, String, Int, Double, Int?, Int?, (Boolean, String?) -> Unit) -> Unit,
) {
    val dialog = BottomSheetDialog(this)
    val binding = RecycleTransactionItemBinding.inflate(LayoutInflater.from(this))

    var selectedAccount: Account? = null
    var selectedAccountTo: Account? = null
    var selectedIncomeGroup: IncomeGroup? = null
    var selectedDateInMillis: Long = transaction.date
    val transactionType = TransactionType.entries.firstOrNull() {
        it.code == transaction.type
    } ?: return

    fun showDatePicker() {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = selectedDateInMillis
        }
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                selectedDateInMillis = calendar.timeInMillis
                binding.tvTransactionDate.text = selectedDateInMillis.toReadableDate()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun validateForm(): Boolean {
        binding.apply {
            val amountText = etTransactionAmount.text.toString().trim()
            val descriptionText = etTransactionDescription.text.toString().trim()
            val accountText = actvAccountName.text.toString().trim()
            var isValid = true

            if (amountText.isEmpty()) {
                tilTransactionAmount.error = getString(R.string.amount_required)
                isValid = false
            } else if (amountText.toDoubleOrNull() == null || amountText.toDouble() <= 0) {
                tilTransactionAmount.error = root.context.getString(R.string.enter_valid_amount)
                isValid = false
            } else tilTransactionAmount.error = null

            if (descriptionText.isEmpty()) {
                tilTransactionDescription.error =
                    root.context.getString(R.string.description_cannot_be_empty)
                isValid = false
            } else tilTransactionDescription.error = null

            if (accountText.isEmpty() || accounts.none { it.name == accountText }) {
                tilAccountName.error = root.context.getString(R.string.select_valid_acc)
                isValid = false
            } else tilAccountName.error = null

            if (transaction.type == "transfer") {
                val toAccountText = actvAccountToName.text.toString().trim()
                if (toAccountText.isEmpty() || accounts.none { it.name == toAccountText }) {
                    tilAccountToName.error = root.context.getString(R.string.select_valid_acc)
                    isValid = false
                } else if ((selectedAccount != null && selectedAccountTo != null) && (selectedAccount!!.id == selectedAccountTo!!.id)) {
                    tilAccountToName.error =
                        root.context.getString(R.string.cannot_transfer_same_acc)
                    isValid = false
                } else tilAccountToName.error = null
            }
            if (transaction.type == "expense") {
                val groupText = actvIncomeGroupName.text.toString().trim()
                if (groupText.isNotEmpty() && incomeGroups.none { it.name == groupText }) {
                    tilIncomeGroupName.error =
                        root.context.getString(R.string.select_valid_income_group)
                    isValid = false
                } else tilIncomeGroupName.error = null
            }

            if (isValid && (transaction.type == "expense" || transaction.type == "transfer")) {
                val amount = amountText.toDouble()
                val accountId = accounts.find { it.name == accountText }?.id ?: return false
                val accountToId = if (transaction.type == "transfer") {
                    val toAccountText = actvAccountToName.text.toString().trim()
                    accounts.find { it.name == toAccountText }?.id
                } else null
                val incomeGroupId = if (transaction.type == "expense") {
                    val groupText = actvIncomeGroupName.text.toString().trim()
                    if (groupText.isNotEmpty()) incomeGroups.find { it.name == groupText }?.id else null
                } else null

                btnSave.isEnabled = false
                onValidateBalance(
                    transaction.id,
                    transaction.type,
                    accountId,
                    amount,
                    accountToId,
                    incomeGroupId
                ) { valid, msg ->
                    if (valid) {
                        tilAccountName.error = null
                        tilIncomeGroupName.error = null
                        tilAccountToName.error = null
                        btnSave.isEnabled = true
                    } else {
                        when (transaction.type) {
                            "expense" -> {
                                if (msg?.contains("account", ignoreCase = true) == true) {
                                    tilAccountName.error = msg
                                } else {
                                    tilIncomeGroupName.error = msg
                                }
                            }
                            "transfer" -> tilAccountName.error = msg
                        }
                        btnSave.isEnabled = false
                    }
                }
            } else {
                btnSave.isEnabled = isValid
            }
            return isValid
        }
    }

    fun resetView() {
        binding.apply {
            selectedDateInMillis = transaction.date
            tvTransactionDate.text = selectedDateInMillis.toReadableDate()
            tvTransactionDate.setOnClickListener(null)

            tvTransactionAmount.visibility = View.VISIBLE
            tilTransactionAmount.visibility = View.GONE
            tvTransactionDescription.visibility = View.VISIBLE
            tilTransactionDescription.visibility = View.GONE
            fromAccountCard.visibility = View.VISIBLE
            tilAccountName.visibility = View.GONE

            if (transaction.type == "transfer" && transaction.accountToName != null) {
                toAccountCard.visibility = View.VISIBLE
                tilAccountToName.visibility = View.GONE
            }

            if (transaction.type == "expense") {
                if (transaction.incomeGroupName != null) {
                    layoutIncomeGroup.visibility = View.VISIBLE
                    incomeGroupCard.visibility = View.VISIBLE
                } else {
                    layoutIncomeGroup.visibility = View.GONE
                }
                tilIncomeGroupName.visibility = View.GONE
            }

            actionsRow.visibility = View.VISIBLE
            editFooter.visibility = View.GONE
            deleteConfirmFooter.visibility = View.GONE
        }
    }
    binding.apply {
        val bgDrawable = when (transaction.type) {
            "income" -> R.drawable.bg_transaction_income
            "expense" -> R.drawable.bg_transaction_expense
            else -> R.drawable.bg_transaction_transfer
        }
        val iconRes = when (transaction.type) {
            "income" -> R.drawable.ic_income
            "expense" -> R.drawable.ic_expense
            else -> R.drawable.ic_transfer_outline
        }
        val color = when (transaction.type) {
            "income" -> R.color.positive_amount
            "transfer" -> R.color.colorPrimary
            else -> R.color.negative_amount
        }
        val amountText = if (transaction.type == "income") "+$currencySymbol ${transaction.amount}"
        else "-$currencySymbol ${transaction.amount}"

        containerLayout.setBackgroundResource(bgDrawable)
        ivTransactionType.setImageResource(iconRes)
        ivTransactionType.setColorFilter(getColor(color))
        tvTransactionAmount.text = amountText
        tvTransactionAmount.setTextColor(getColor(color))
        etTransactionAmount.setText(transaction.amount.toString())
        tilTransactionAmount.prefixText = "$currencySymbol "
        tvTransactionDescription.text = transaction.description
        etTransactionDescription.setText(transaction.description)
        tvAccountName.text = transaction.accountName

        if (transaction.type == "transfer" && transaction.accountToName != null) {
            layoutTransferTo.visibility = View.VISIBLE
        }
        tvAccountToName.text = transaction.accountToName ?: "N/A"

        if (transaction.type == "expense" && transaction.incomeGroupName != null) {
            layoutIncomeGroup.visibility = View.VISIBLE
        }
        tvIncomeGroupName.text = transaction.incomeGroupName ?: "N/A"

        tvTransactionDate.text = selectedDateInMillis.toReadableDate()
    }
    binding.apply {
        val accountNames = accounts.map { it.name }
        val accountAdapter = ArrayAdapter(
            this@showTransactionDetailsBottomSheet,
            android.R.layout.simple_dropdown_item_1line,
            accountNames
        )
        actvAccountName.setAdapter(accountAdapter)
        actvAccountToName.setAdapter(accountAdapter)
        actvAccountName.setText(transaction.accountName, false)
        actvAccountToName.setText(transaction.accountToName ?: "", false)

        val incomeGroupNames = incomeGroups.map { it.name }
        val incomeGroupAdapter = ArrayAdapter(
            this@showTransactionDetailsBottomSheet,
            android.R.layout.simple_dropdown_item_1line,
            incomeGroupNames
        )
        actvIncomeGroupName.setAdapter(incomeGroupAdapter)
        actvIncomeGroupName.setText(transaction.incomeGroupName ?: "", false)
    }
    binding.apply {
        etTransactionAmount.addTextChangedListener { validateForm() }
        etTransactionDescription.addTextChangedListener { validateForm() }
        actvAccountName.setOnItemClickListener { _, _, position, _ ->
            val selectedName = actvAccountName.adapter.getItem(position) as String
            selectedAccount = accounts.find { it.name == selectedName }
            validateForm()
        }
        actvAccountToName.setOnItemClickListener { _, _, position, _ ->
            val selectedName = actvAccountToName.adapter.getItem(position) as String
            selectedAccountTo = accounts.find { it.name == selectedName }
            validateForm()
        }
        actvIncomeGroupName.setOnItemClickListener { _, _, position, _ ->
            val selectedName = actvIncomeGroupName.adapter.getItem(position) as String
            selectedIncomeGroup = incomeGroups.find { it.name == selectedName }
            validateForm()
        }

        validateForm()
    }
    binding.apply {
        btnEdit.setOnClickListener {
            tvTransactionAmount.visibility = View.GONE
            tilTransactionAmount.visibility = View.VISIBLE
            tvTransactionDescription.visibility = View.GONE
            tilTransactionDescription.visibility = View.VISIBLE
            fromAccountCard.visibility = View.GONE
            tilAccountName.visibility = View.VISIBLE

            tvTransactionDate.setOnClickListener { showDatePicker() }

            if (transaction.type == "transfer" && transaction.accountToName != null) {
                toAccountCard.visibility = View.GONE
                tilAccountToName.visibility = View.VISIBLE
            }

            if (transaction.type == "expense") {
                layoutIncomeGroup.visibility = View.VISIBLE
                incomeGroupCard.visibility = View.GONE
                tilIncomeGroupName.visibility = View.VISIBLE
            }
            actionsRow.visibility = View.GONE
            editFooter.visibility = View.VISIBLE
        }

        btnCancel.setOnClickListener {
            if (actionsRow.isGone && editFooter.isVisible) resetView()
            else dialog.dismiss()
        }

        btnDelete.setOnClickListener {
            actionsRow.visibility = View.GONE
            deleteConfirmFooter.visibility = View.VISIBLE
        }

        btnCancelDelete.setOnClickListener {
            if (deleteConfirmFooter.isVisible && actionsRow.isGone) resetView()
            else dialog.dismiss()
        }

        btnConfirmDelete.setOnClickListener {
            val txId = transaction.id ?: run { dialog.dismiss(); return@setOnClickListener }
            val accountId = accounts.find { it.name == transaction.accountName }?.id
                ?: run { dialog.dismiss(); return@setOnClickListener }
            val accountToId =
                if (transaction.type == "transfer" && transaction.accountToName != null) {
                    accounts.find { it.name == transaction.accountToName }?.id
                } else null
            val incomeGroupId =
                if (transaction.type == "expense") {
                    val groupText = actvIncomeGroupName.text.toString().trim()
                    if (groupText.isNotEmpty()) incomeGroups.find { it.name == groupText }?.id else null
                } else null

            onDelete(
                Transaction(
                    id = txId,
                    amount = transaction.amount,
                    type = transactionType,
                    date = selectedDateInMillis,
                    description = transaction.description ?: "",
                    accountId = accountId,
                    transferAccountId = accountToId,
                    relatedIncomeId = incomeGroupId
                )
            )
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            if (!validateForm()) return@setOnClickListener

            val newAmount = etTransactionAmount.text.toString().trim().toDouble()
            val newDescription = etTransactionDescription.text.toString().trim()
            val selectedAccountName = actvAccountName.text.toString().trim()
            val newAccountId =
                accounts.find { it.name == selectedAccountName }?.id ?: return@setOnClickListener

            val newAccountToId = if (transaction.type == "transfer") {
                val selectedToAccountName = actvAccountToName.text.toString().trim()
                accounts.find { it.name == selectedToAccountName }?.id
            } else null

            val newIncomeGroupId = if (transaction.type == "expense") {
                val selectedGroupName = actvIncomeGroupName.text.toString().trim()
                if (selectedGroupName.isNotEmpty()) incomeGroups.find { it.name == selectedGroupName }?.id else null
            } else null

            val updatedTx = Transaction(
                id = transaction.id,
                amount = newAmount,
                type = transactionType,
                date = selectedDateInMillis,
                description = newDescription,
                accountId = newAccountId,
                transferAccountId = newAccountToId,
                relatedIncomeId = newIncomeGroupId
            )

            if (transaction.type == "income") {
                onUpdate(updatedTx)
                resetView()
                dialog.dismiss()
                return@setOnClickListener
            }

            btnSave.isEnabled = false
            onValidateBalance(
                transaction.id,
                transaction.type,
                newAccountId,
                newAmount,
                newAccountToId,
                newIncomeGroupId
            ) { valid, _ ->
                if (valid) {
                    onUpdate(updatedTx)
                    resetView()
                    dialog.dismiss()
                }
            }
        }
    }
    dialog.setContentView(binding.root)
    dialog.show()
}