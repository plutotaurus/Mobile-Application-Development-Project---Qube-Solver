package metropolia.myapplication

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import metropolia.myapplication.solveanimation.showSolvePreview
import metropolia.myapplication.solveanimation.SolveAnimationScreen
import metropolia.myapplication.solveanimation.cubeFromCapturedSides
import metropolia.myapplication.camera.CameraScreen
import metropolia.myapplication.data.Cube
import metropolia.myapplication.profile.ProfileScreen
import org.jetbrains.compose.resources.StringResource
import rubrickscube.shared.generated.resources.Res
import rubrickscube.shared.generated.resources.algorithms
import rubrickscube.shared.generated.resources.badges
import rubrickscube.shared.generated.resources.camera
import rubrickscube.shared.generated.resources.main_menu
import rubrickscube.shared.generated.resources.profile
import rubrickscube.shared.generated.resources.racing
import rubrickscube.shared.generated.resources.timer
import rubrickscube.shared.generated.resources.color_picker

enum class AppScreen(val title: StringResource) {
    MainMenu(title = Res.string.main_menu),
    Camera(title = Res.string.camera),
    Racing(title = Res.string.racing),
    Timer(title = Res.string.timer),
    Algorithms(title = Res.string.algorithms),
    Profile(title = Res.string.profile),
    Badges(title = Res.string.badges),
    ColorPicker(title = Res.string.color_picker)
}



@Composable
@Preview
fun QubeApp(
    navcontroller: NavHostController = rememberNavController(),
    viewModel: CubeViewModel = viewModel { CubeViewModel() }
) {
    var isLoggedIn by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("Guest") }

    NavHost(
        navController = navcontroller,
        startDestination = AppScreen.MainMenu.name
    ) {
        composable(AppScreen.MainMenu.name
        ) {
            MainMenuScreen(
                onNavigateToCamera = { navcontroller.navigate(AppScreen.Camera.name) },
                onNavigateToAlgorithms = { navcontroller.navigate(AppScreen.Algorithms.name) },
                onNavigateToTimer = { navcontroller.navigate(AppScreen.Timer.name) },
                onNavigateToRacing = { navcontroller.navigate(AppScreen.Racing.name) },
                onNavigateToProfile = { navcontroller.navigate(AppScreen.Profile.name) },
                username = username,
                onPreviewSolve = if (showSolvePreview()) ({
                    viewModel.updateCubeState(Cube.solved().applyMoves("R U F2 D2 L2 B2 R' F2 D2 L2 B"))
                    navcontroller.navigate("SolveAnimation")
                }) else null,
            )
        }
        composable(AppScreen.Camera.name) {
            CameraScreen(
                viewModel = viewModel,
                onNavigateBack = { navcontroller.popBackStack() },
                onSidesCaptured = {navcontroller.navigate(AppScreen.ColorPicker.name, )},
                onNavigateToSolver = { navcontroller.navigate("SolveAnimation") }
            )
        }
        composable("SolveAnimation") {
            SolveAnimationScreen(viewModel, onBack = { navcontroller.popBackStack() })
        }
        composable(AppScreen.Algorithms.name){
            AlgorithmsScreen(
                profile = if (isLoggedIn) "user:$username" else "guest",
                onNavigateBack = {navcontroller.popBackStack()}
            )
        }
        composable(AppScreen.Timer.name){
            TimerScreen (
                onNavigateBack = {navcontroller.popBackStack()}
            )
        }
        composable(AppScreen.Profile.name){
            ProfileScreen(
                onNavigateBack = { navcontroller.popBackStack() },
                onNavigateToBadges = { navcontroller.navigate(AppScreen.Badges.name) },
                isLoggedIn = isLoggedIn,
                username = username,
                onLogin = { newName ->
                    isLoggedIn = true
                    username = newName
                },
                onLogout = {
                    isLoggedIn = false
                    username = "Guest"
                }
            )
        }
        composable(AppScreen.Badges.name) {
            BadgesScreen(
                onNavigateBack = { navcontroller.popBackStack() }
            )
        }
        composable(AppScreen.Racing.name){
            RacingScreen(
                onNavigateBack = {navcontroller.popBackStack()}
            )
        }
    }

}

class CubeViewModel: ViewModel() {
    private val _cubeState = MutableStateFlow(Cube.solved())

    val cubeState = _cubeState.asStateFlow()

    fun updateCubeState(newState: Cube) {
        _cubeState.value = newState
    }

    fun getCubeState(): Cube {
        return _cubeState.value
    }
}