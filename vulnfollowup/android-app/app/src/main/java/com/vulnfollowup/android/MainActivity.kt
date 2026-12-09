package com.vulnfollowup.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.vulnfollowup.android.data.SessionManager
import com.vulnfollowup.android.ui.login.LoginScreen
import com.vulnfollowup.android.ui.shell.AppShell
import com.vulnfollowup.android.ui.theme.VulnFollowUpTheme

// Punto de entrada. Sin sesión se muestra el login; con sesión, el menú y las secciones.
// Si el token caduca (401), SessionManager borra la sesión y se vuelve al login solo.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VulnFollowUpTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    val session by SessionManager.session.collectAsState()
                    val current = session
                    if (current == null) LoginScreen() else AppShell(current)
                }
            }
        }
    }
}
