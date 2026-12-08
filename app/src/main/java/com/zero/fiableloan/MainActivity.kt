package com.zero.fiableloan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zero.fiableloan.data.datasource.InMemoryLoanDataSource
import com.zero.fiableloan.data.repository.LoanRepositoryImpl
import com.zero.fiableloan.domain.usecase.CalculateReliabilityUseCase
import com.zero.fiableloan.domain.usecase.CreateLoanUseCase
import com.zero.fiableloan.domain.usecase.GetLoansUseCase
import com.zero.fiableloan.domain.usecase.MarkLoanReturnedUseCase
import com.zero.fiableloan.ui.screens.loans.LoansScreen
import com.zero.fiableloan.ui.screens.loans.LoansViewModel
import com.zero.fiableloan.ui.theme.FiableLoanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FiableLoanTheme {
                val factory = remember {
                    val dataSource = InMemoryLoanDataSource()
                    val repository = LoanRepositoryImpl(dataSource = dataSource)
                    LoansViewModel.factory(
                        getLoansUseCase = GetLoansUseCase(repository),
                        createLoanUseCase = CreateLoanUseCase(repository),
                        markLoanReturnedUseCase = MarkLoanReturnedUseCase(repository),
                        calculateReliabilityUseCase = CalculateReliabilityUseCase()
                    )
                }

                val viewModel: LoansViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsState()

                LoansScreen(
                    uiState = uiState,
                    onSelectFilter = viewModel::onFilterSelected,
                    onTogglePersonFilter = viewModel::onTogglePersonFilter,
                    onOpenCreateDialog = viewModel::onOpenCreateDialog,
                    onDismissCreateDialog = viewModel::onDismissCreateDialog,
                    onCreateLoan = viewModel::onCreateLoan,
                    onOpenCloseDialog = viewModel::onOpenCloseDialog,
                    onDismissCloseDialog = viewModel::onDismissCloseDialog,
                    onConfirmCloseLoan = viewModel::onConfirmCloseLoan,
                    onConsumeFeedback = viewModel::onConsumeFeedback
                )
            }
        }
    }
}