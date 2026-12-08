package com.zero.fiableloan.ui.screens.loans

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.zero.fiableloan.domain.model.Loan
import com.zero.fiableloan.domain.model.LoanStatus
import com.zero.fiableloan.domain.model.LoanType
import com.zero.fiableloan.domain.model.PersonReliability

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoansScreen(
    uiState: LoansUiState,
    onSelectFilter: (LoanFilter) -> Unit,
    onTogglePersonFilter: (String) -> Unit,
    onOpenCreateDialog: () -> Unit,
    onDismissCreateDialog: () -> Unit,
    onCreateLoan: (title: String, personName: String, type: LoanType, daysUntilDue: Int) -> Unit,
    onOpenCloseDialog: (Loan) -> Unit,
    onDismissCloseDialog: () -> Unit,
    onConfirmCloseLoan: (loanId: String, isDamaged: Boolean, conditionNotes: String) -> Unit,
    onConsumeFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onConsumeFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("FiableLoan") }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onOpenCreateDialog) {
                Text("+")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.reliabilitiesByPerson.isNotEmpty()) {
                Text(
                    text = "Fiabilidad por persona (toca para filtrar)",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = uiState.reliabilitiesByPerson.values.toList(),
                        key = { it.personName }
                    ) { reliability ->
                        val selected = uiState.selectedPersonForReliability
                            ?.equals(reliability.personName, ignoreCase = true) == true
                        ReliabilityChip(
                            reliability = reliability,
                            selected = selected,
                            onClick = { onTogglePersonFilter(reliability.personName) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LoanFilter.entries.forEach { filter ->
                    val label = when (filter) {
                        LoanFilter.ALL -> "Todos"
                        LoanFilter.ACTIVE -> "Activos"
                        LoanFilter.CLOSED -> "Cerrados"
                    }
                    FilterChip(
                        selected = uiState.selectedFilter == filter,
                        onClick = { onSelectFilter(filter) },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.filteredLoans.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No hay préstamos para este filtro",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = uiState.filteredLoans,
                        key = { it.id }
                    ) { loan ->
                        LoanItemCard(
                            loan = loan,
                            onCloseClick = { onOpenCloseDialog(loan) }
                        )
                    }
                }
            }
        }

        if (uiState.showCreateDialog) {
            CreateLoanDialog(
                errorMessage = uiState.errorMessage,
                isSubmitting = uiState.isSubmitting,
                onDismiss = onDismissCreateDialog,
                onConfirm = onCreateLoan
            )
        }

        uiState.loanToClose?.let { targetLoan ->
            CloseLoanDialog(
                loan = targetLoan,
                errorMessage = uiState.errorMessage,
                isSubmitting = uiState.isSubmitting,
                onDismiss = onDismissCloseDialog,
                onConfirm = { isDamaged, notes ->
                    onConfirmCloseLoan(targetLoan.id, isDamaged, notes)
                }
            )
        }
    }
}

@Composable
private fun ReliabilityChip(
    reliability: PersonReliability,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text("${reliability.personName}: ${reliability.score}/100")
        }
    )
}

@Composable
private fun LoanItemCard(
    loan: Loan,
    onCloseClick: () -> Unit
) {
    val typeLabel = if (loan.type == LoanType.LENT) "Prestado por mí" else "Me prestaron"
    val overdue = loan.isOverdue()
    val statusLabel = when {
        overdue -> "VENCIDO"
        loan.status == LoanStatus.ACTIVE -> "ACTIVO"
        loan.status == LoanStatus.RETURNED_ON_TIME -> "A TIEMPO"
        loan.status == LoanStatus.RETURNED_LATE -> "TARDE"
        else -> "CON DAÑOS"
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = loan.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Persona: ${loan.personName} • $typeLabel",
                style = MaterialTheme.typography.bodyMedium
            )

            if (loan.returnConditionNotes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Nota: ${loan.returnConditionNotes}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (loan.status == LoanStatus.ACTIVE) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onCloseClick,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Registrar devolución")
                }
            }
        }
    }
}

@Composable
private fun CreateLoanDialog(
    errorMessage: String?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (title: String, personName: String, type: LoanType, daysUntilDue: Int) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var personName by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(LoanType.LENT) }
    var daysUntilDue by remember { mutableIntStateOf(7) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo préstamo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Ítem (ej. Cable HDMI)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text("Persona") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = type == LoanType.LENT,
                        onClick = { type = LoanType.LENT }
                    )
                    Text("Yo presté")
                    RadioButton(
                        selected = type == LoanType.BORROWED,
                        onClick = { type = LoanType.BORROWED }
                    )
                    Text("Me prestaron")
                }
                OutlinedTextField(
                    value = daysUntilDue.toString(),
                    onValueChange = { raw ->
                        raw.toIntOrNull()?.let { daysUntilDue = it.coerceIn(1, 365) }
                    },
                    label = { Text("Días de plazo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = { onConfirm(title, personName, type, daysUntilDue) }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun CloseLoanDialog(
    loan: Loan,
    errorMessage: String?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (isDamaged: Boolean, conditionNotes: String) -> Unit
) {
    var isDamaged by remember { mutableStateOf(false) }
    var conditionNotes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cerrar: ${loan.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Checklist de devolución para ${loan.personName}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = isDamaged,
                        onCheckedChange = { isDamaged = it }
                    )
                    Text("Devuelto con daños o incompleto")
                }
                OutlinedTextField(
                    value = conditionNotes,
                    onValueChange = { conditionNotes = it },
                    label = { Text("Notas de estado al devolver") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = { onConfirm(isDamaged, conditionNotes) }
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}