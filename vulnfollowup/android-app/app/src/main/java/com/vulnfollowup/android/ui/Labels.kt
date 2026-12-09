package com.vulnfollowup.android.ui

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.vulnfollowup.android.R
import com.vulnfollowup.android.ui.theme.SevCritical
import com.vulnfollowup.android.ui.theme.SevHigh
import com.vulnfollowup.android.ui.theme.SevLow
import com.vulnfollowup.android.ui.theme.SevMedium
import com.vulnfollowup.android.ui.theme.SevNone
import com.vulnfollowup.android.ui.theme.StatusClosed
import com.vulnfollowup.android.ui.theme.StatusOpen
import com.vulnfollowup.android.ui.theme.StatusPending
import com.vulnfollowup.android.ui.theme.StatusResolved

// Traducción de los valores de la API (en inglés y mayúsculas) a texto y color,
// con los mismos nombres y colores que la web.

val SEVERITIES = listOf("CRITICAL", "HIGH", "MEDIUM", "LOW", "NONE")
val STATUSES = listOf("OPEN", "PENDING_REMEDIATION", "RESOLVED", "CLOSED")
val ASSET_TYPES = listOf("API", "SERVER", "DATABASE", "WEB_APP", "MOBILE_APP", "NETWORK", "OTHER")
val ENVIRONMENTS = listOf("PRODUCTION", "STAGING", "TEST", "DEVELOPMENT")

@StringRes
fun severityLabel(value: String): Int = when (value) {
    "CRITICAL" -> R.string.sev_critical
    "HIGH" -> R.string.sev_high
    "MEDIUM" -> R.string.sev_medium
    "LOW" -> R.string.sev_low
    else -> R.string.sev_none
}

fun severityColor(value: String): Color = when (value) {
    "CRITICAL" -> SevCritical
    "HIGH" -> SevHigh
    "MEDIUM" -> SevMedium
    "LOW" -> SevLow
    else -> SevNone
}

@StringRes
fun statusLabel(value: String): Int = when (value) {
    "OPEN" -> R.string.status_open
    "PENDING_REMEDIATION" -> R.string.status_pending
    "RESOLVED" -> R.string.status_resolved
    else -> R.string.status_closed
}

fun statusColor(value: String): Color = when (value) {
    "OPEN" -> StatusOpen
    "PENDING_REMEDIATION" -> StatusPending
    "RESOLVED" -> StatusResolved
    else -> StatusClosed
}

@StringRes
fun assetTypeLabel(value: String): Int = when (value) {
    "API" -> R.string.type_api
    "SERVER" -> R.string.type_server
    "DATABASE" -> R.string.type_database
    "WEB_APP" -> R.string.type_web_app
    "MOBILE_APP" -> R.string.type_mobile_app
    "NETWORK" -> R.string.type_network
    else -> R.string.type_other
}

@StringRes
fun environmentLabel(value: String): Int = when (value) {
    "PRODUCTION" -> R.string.env_production
    "STAGING" -> R.string.env_staging
    "TEST" -> R.string.env_test
    else -> R.string.env_development
}

@StringRes
fun roleLabel(value: String): Int = when (value) {
    "ADMIN" -> R.string.role_admin
    "ANALYST" -> R.string.role_analyst
    else -> R.string.role_viewer
}
