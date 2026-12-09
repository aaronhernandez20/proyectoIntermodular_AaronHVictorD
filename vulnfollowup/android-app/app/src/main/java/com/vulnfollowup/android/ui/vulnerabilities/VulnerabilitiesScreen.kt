package com.vulnfollowup.android.ui.vulnerabilities

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vulnfollowup.android.R
import com.vulnfollowup.android.data.VulnerabilitySummary
import com.vulnfollowup.android.ui.SEVERITIES
import com.vulnfollowup.android.ui.STATUSES
import com.vulnfollowup.android.ui.UiState
import com.vulnfollowup.android.ui.components.ChipFilter
import com.vulnfollowup.android.ui.components.EmptyBox
import com.vulnfollowup.android.ui.components.ErrorBox
import com.vulnfollowup.android.ui.components.LoadingBox
import com.vulnfollowup.android.ui.components.Pill
import com.vulnfollowup.android.ui.components.ScoreBox
import com.vulnfollowup.android.ui.severityColor
import com.vulnfollowup.android.ui.severityLabel
import com.vulnfollowup.android.ui.statusColor
import com.vulnfollowup.android.ui.statusLabel

// Pantalla M4 del wireframe: lista de vulnerabilidades (GET /api/vulnerabilities),
// con buscador por código o título y filtros de severidad y estado.
@Composable
fun VulnerabilitiesScreen(viewModel: VulnerabilitiesViewModel = viewModel()) {
    val filters by viewModel.filters.collectAsState()
    val state by viewModel.state.collectAsState()
    val focus = LocalFocusManager.current

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = filters.query,
            onValueChange = viewModel::onQuery,
            label = { Text(stringResource(R.string.search_vulns)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus(); viewModel.load() }),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        ChipFilter(SEVERITIES, filters.severity, { stringResource(severityLabel(it)) }, viewModel::onSeverity)
        Spacer(Modifier.height(4.dp))
        ChipFilter(STATUSES, filters.status, { stringResource(statusLabel(it)) }, viewModel::onStatus)
        Spacer(Modifier.height(8.dp))

        when (val s = state) {
            UiState.Loading -> LoadingBox()
            is UiState.Error -> ErrorBox(s.message, viewModel::load)
            is UiState.Success -> {
                if (s.data.content.isEmpty()) {
                    EmptyBox(stringResource(R.string.empty_vulns))
                } else {
                    Text(if (s.data.totalElements == 1L) stringResource(R.string.result_one) else stringResource(R.string.results, s.data.totalElements), style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(s.data.content, key = { it.id }) { VulnerabilityCard(it) }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun VulnerabilityCard(v: VulnerabilitySummary) {
    val severity = stringResource(severityLabel(v.severity))
    Card(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            ScoreBox(v.cvssScore, severityColor(v.severity), stringResource(R.string.cvss_description, v.cvssScore, severity))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(v.code, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(v.title, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (v.assets.isNotEmpty()) {
                    Text(v.assets.joinToString { it.name }, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Pill(severity, severityColor(v.severity))
                    Pill(stringResource(statusLabel(v.status)), statusColor(v.status), filled = false)
                }
            }
        }
    }
}
