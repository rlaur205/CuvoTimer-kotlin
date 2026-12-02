package org.example.project.ui.competencia

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
actual fun CompetenciaBackHandler(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
}
