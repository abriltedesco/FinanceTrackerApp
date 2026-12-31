package com.financetracker.ui.inicio

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.financetracker.R
import com.financetracker.domain.GoalResult
import com.financetracker.domain.GoalStatus
import com.financetracker.ui.theme.FinanceColors

/** El avance de la meta del mes elegido, dentro de la tarjeta Ahorro. */
@Composable
fun MetaDelMes(
    goal: GoalResult,
    month: String,
    current: Boolean,
    amount: (Long) -> String,
    onDefine: () -> Unit,
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val small = MaterialTheme.typography.bodySmall
    when (goal) {
        GoalResult.None -> if (current) {
            TextButton(onClick = onDefine) { Text(stringResource(R.string.definir_meta)) }
        } else {
            // La meta nueva vale desde el mes actual: no se ofrece en meses anteriores.
            Text(stringResource(R.string.sin_meta_mes, month), color = muted, style = small)
        }
        GoalResult.Uncalculated ->
            Text(stringResource(R.string.meta_sin_calcular, month), color = muted, style = small)
        is GoalResult.Progress -> Column(Modifier.padding(vertical = 4.dp)) {
            val description = stringResource(R.string.meta_barra)
            LinearProgressIndicator(
                progress = { goal.fraction },
                modifier = Modifier.fillMaxWidth().height(8.dp).semantics { contentDescription = description },
                color = FinanceColors.saving,
                trackColor = FinanceColors.line,
                drawStopIndicator = {},
            )
            Text(
                stringResource(R.string.meta_mes, month, amount(goal.target)),
                Modifier.padding(top = 4.dp),
                color = muted,
                style = small,
            )
            Text(
                when (goal.status) {
                    GoalStatus.NO_CUMPLIDA -> stringResource(R.string.meta_no_cumplida, amount(goal.difference))
                    GoalStatus.CUMPLIDA -> stringResource(R.string.meta_cumplida)
                    GoalStatus.SUPERADA -> stringResource(R.string.meta_superada, amount(goal.difference))
                },
                style = small,
            )
        }
    }
}
