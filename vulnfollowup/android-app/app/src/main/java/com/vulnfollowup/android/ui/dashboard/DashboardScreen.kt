package com.vulnfollowup.android.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vulnfollowup.android.R
import com.vulnfollowup.android.data.DashboardSummary
import com.vulnfollowup.android.ui.SEVERITIES
import com.vulnfollowup.android.ui.STATUSES
import com.vulnfollowup.android.ui.UiState
import com.vulnfollowup.android.ui.components.ErrorBox
import com.vulnfollowup.android.ui.components.LoadingBox
import com.vulnfollowup.android.ui.components.StatCard
import com.vulnfollowup.android.ui.severityColor
import com.vulnfollowup.android.ui.severityLabel
import com.vulnfollowup.android.ui.statusColor
import com.vulnfollowup.android.ui.statusLabel
import com.vulnfollowup.android.ui.theme.Danger

// Pantalla M5 del wireframe: Panel de control con GET /api/dashboard/summary
// (las mismas cifras que el panel de la web).
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = viewModel()) {
    val state by viewModel.state.collectAsState()
    when (val s = state) {
        UiState.Loading -> LoadingBox()
        is UiState.Error -> ErrorBox(s.message, viewModel::load)
        is UiState.Success -> DashboardContent(s.data)
    }
}

@Composable
private fun DashboardContent(d: DashboardSummary) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(stringResource(R.string.kpi_total), d.total.toString(), Modifier.weight(1f))
            StatCard(stringResource(R.string.kpi_pending), d.pending.toString(), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(stringResource(R.string.kpi_critical), (d.bySeverity["CRITICAL"] ?: 0L).toString(), Modifier.weight(1f),
                valueColor = Danger)
            StatCard(stringResource(R.string.kpi_overdue), d.overdue.toString(), Modifier.weight(1f),
                valueColor = if (d.overdue > 0) Danger else MaterialTheme.colorScheme.onSurface)
        }
        BarCard(
            title = stringResource(R.string.by_severity),
            rows = SEVERITIES.map { Triple(stringResource(severityLabel(it)), d.bySeverity[it] ?: 0L, severityColor(it)) },
        )
        BarCard(
            title = stringResource(R.string.by_status),
            rows = STATUSES.map { Triple(stringResource(statusLabel(it)), d.byStatus[it] ?: 0L, statusColor(it)) },
        )
    }
}

// Gráfico de barras horizontal hecho con Compose (sin librerías de gráficos).
// Cada barra lleva su número escrito, así no depende solo del color.
@Composable
private fun BarCard(title: String, rows: List<Triple<String, Long, Color>>) {
    val max = (rows.maxOfOrNull { it.second } ?: 0L).coerceAtLeast(1L)
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            rows.forEach { (label, value, color) ->
                Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                    Text(label, Modifier.width(110.dp), style = MaterialTheme.typography.bodyMedium)
                    Box(Modifier.weight(1f).height(14.dp)) {
                        Box(
                            Modifier
                                .fillMaxWidth(value.toFloat() / max)
                                .fillMaxHeight()
                                .background(color, RoundedCornerShape(4.dp)),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(value.toString(), Modifier.width(28.dp), style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
