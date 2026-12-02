package metropolia.myapplication.solveanimation

import kotlin.native.Platform
import kotlin.experimental.ExperimentalNativeApi
import androidx.compose.runtime.Composable

@OptIn(ExperimentalNativeApi::class)
@Composable
internal actual fun showSolvePreview(): Boolean = Platform.isDebugBinary
