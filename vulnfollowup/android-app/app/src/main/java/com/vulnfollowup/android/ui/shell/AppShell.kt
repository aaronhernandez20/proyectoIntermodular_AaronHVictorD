package com.vulnfollowup.android.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vulnfollowup.android.R
import com.vulnfollowup.android.data.Repository
import com.vulnfollowup.android.data.Session
import com.vulnfollowup.android.ui.assets.AssetsScreen
import com.vulnfollowup.android.ui.dashboard.DashboardScreen
import com.vulnfollowup.android.ui.roleLabel
import com.vulnfollowup.android.ui.theme.Navy
import com.vulnfollowup.android.ui.vulnerabilities.VulnerabilitiesScreen
import kotlinx.coroutines.launch

// Secciones de la app móvil (las mismas que la web, en el orden del wireframe M2).
// Proveedores TIC e Importar JSON se gestionan desde la web.
enum class Section(val titleRes: Int) {
    DASHBOARD(R.string.menu_dashboard),
    VULNERABILITIES(R.string.menu_vulnerabilities),
    ASSETS(R.string.menu_assets),
}

// Pantalla M2 del wireframe: menú lateral + barra superior que envuelve cada sección.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppShell(session: Session, repository: Repository = Repository()) {
    var section by rememberSaveable { mutableStateOf(Section.DASHBOARD) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(Modifier.fillMaxSize().padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(32.dp).background(Navy, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                            Text("V", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(stringResource(R.string.menu_section), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Section.entries.forEach { item ->
                        NavigationDrawerItem(
                            label = { Text(stringResource(item.titleRes)) },
                            selected = item == section,
                            onClick = {
                                section = item
                                scope.launch { drawerState.close() }
                            },
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    HorizontalDivider()
                    Spacer(Modifier.height(12.dp))
                    UserFooter(session)
                    TextButton(onClick = { repository.logout() }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.logout), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(section.titleRes)) },
                    navigationIcon = {
                        val menuDescription = stringResource(R.string.open_menu)
                        TextButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.semantics { contentDescription = menuDescription },
                        ) {
                            Text("☰", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                    },
                )
            },
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                when (section) {
                    Section.DASHBOARD -> DashboardScreen()
                    Section.VULNERABILITIES -> VulnerabilitiesScreen()
                    Section.ASSETS -> AssetsScreen()
                }
            }
        }
    }
}

@Composable
private fun UserFooter(session: Session) {
    val initials = session.fullName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
            Text(initials, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(session.fullName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(stringResource(roleLabel(session.mainRole)), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
