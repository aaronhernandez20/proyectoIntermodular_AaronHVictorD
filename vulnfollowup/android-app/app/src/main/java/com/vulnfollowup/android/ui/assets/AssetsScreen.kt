package com.vulnfollowup.android.ui.assets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vulnfollowup.android.R
import com.vulnfollowup.android.data.AssetResponse
import com.vulnfollowup.android.ui.ASSET_TYPES
import com.vulnfollowup.android.ui.ENVIRONMENTS
import com.vulnfollowup.android.ui.UiState
import com.vulnfollowup.android.ui.assetTypeLabel
import com.vulnfollowup.android.ui.components.ChipFilter
import com.vulnfollowup.android.ui.components.EmptyBox
import com.vulnfollowup.android.ui.components.ErrorBox
import com.vulnfollowup.android.ui.components.LoadingBox
import com.vulnfollowup.android.ui.components.Pill
import com.vulnfollowup.android.ui.components.StatCard
import com.vulnfollowup.android.ui.environmentLabel
import com.vulnfollowup.android.ui.theme.Danger
import com.vulnfollowup.android.ui.theme.Medium
import com.vulnfollowup.android.ui.theme.Secondary
import com.vulnfollowup.android.ui.theme.Success

// Pantalla M3 del wireframe: activos (GET /api/assets) con totales y filtros.
@Composable
fun AssetsScreen(viewModel: AssetsViewModel = viewModel()) {
    val filters by viewModel.filters.collectAsState()
    val state by viewModel.state.collectAsState()

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(8.dp))
        ChipFilter(listOf("ACTIVE", "INACTIVE"), filters.status,
            { stringResource(if (it == "ACTIVE") R.string.asset_active else R.string.asset_inactive) }, viewModel::onStatus)
        Spacer(Modifier.height(4.dp))
        ChipFilter(ASSET_TYPES, filters.type, { stringResource(assetTypeLabel(it)) }, viewModel::onType)
        Spacer(Modifier.height(4.dp))
        ChipFilter(ENVIRONMENTS, filters.environment, { stringResource(environmentLabel(it)) }, viewModel::onEnvironment)
        Spacer(Modifier.height(8.dp))

        when (val s = state) {
            UiState.Loading -> LoadingBox()
            is UiState.Error -> ErrorBox(s.message, viewModel::load)
            is UiState.Success -> {
                val list = s.data
                if (list.isEmpty()) {
                    EmptyBox(stringResource(R.string.empty_assets))
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatCard(stringResource(R.string.kpi_assets), list.size.toString(), Modifier.weight(1f))
                                StatCard(stringResource(R.string.kpi_internet), list.count { it.exposure == "INTERNET" }.toString(),
                                    Modifier.weight(1f))
                                StatCard(stringResource(R.string.kpi_production), list.count { it.environment == "PRODUCTION" }.toString(),
                                    Modifier.weight(1f))
                            }
                        }
                        items(list, key = { it.id }) { AssetCard(it) }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssetCard(a: AssetResponse) {
    Card(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(a.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("${stringResource(assetTypeLabel(a.type))} · ${a.owner}", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            a.providerName?.let {
                Text(stringResource(R.string.asset_provider, it), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (a.exposure == "INTERNET") Pill(stringResource(R.string.exposure_internet), Danger)
                else Pill(stringResource(R.string.exposure_internal), Medium, filled = false)
                Pill(stringResource(environmentLabel(a.environment)), Secondary, filled = false)
                Pill(stringResource(if (a.status == "ACTIVE") R.string.asset_active else R.string.asset_inactive),
                    if (a.status == "ACTIVE") Success else Medium, filled = false)
            }
        }
    }
}
