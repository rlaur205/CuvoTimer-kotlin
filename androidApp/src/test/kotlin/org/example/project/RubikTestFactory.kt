package org.example.project

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.example.project.domain.ScrambleService
import org.example.project.platform.KeyValueStorage
import org.example.project.viewmodel.RubikViewModel
import kotlin.time.TestTimeSource

internal fun rubikDePrueba(storage: KeyValueStorage): RubikViewModel {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    return RubikViewModel(storage, ScrambleService(scope) { "R U" }, scope, TestTimeSource())
}
