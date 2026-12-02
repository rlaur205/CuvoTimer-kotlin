package org.example.project.ui.competencia

import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.BackHandler

@OptIn(ExperimentalComposeUiApi::class)
@Composable
actual fun CompetenciaBackHandler(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
}
