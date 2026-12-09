package metropolia.myapplication.camera

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import metropolia.myapplication.CubeViewModel
import metropolia.myapplication.colorPicker.ColorpickerPrototype
import metropolia.myapplication.data.Cube
import metropolia.myapplication.data.CubeColor
import metropolia.myapplication.data.Cubelet
import metropolia.myapplication.data.Face
import metropolia.myapplication.data.local.rememberQubeDatabase
import metropolia.myapplication.renderingCube.CubeRendering
import metropolia.myapplication.renderingCube.Vector3i
import metropolia.myapplication.ui.QubeButton
import metropolia.myapplication.ui.QubeButtonStyle
import metropolia.myapplication.ui.QubeScreenTitle
import metropolia.myapplication.solver.validateCube

@Composable
fun CameraScreen(
    viewModel: CubeViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToSolver: () -> Unit
) {

    var capturedSides by remember { mutableStateOf<List<List<CubeColor>>>(emptyList()) }

    var cubeValid by remember { mutableStateOf(false) }

    // Camera screen content
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // collect from StateFlow
        val cube by viewModel.cubeState.collectAsState()

        LaunchedEffect(capturedSides) {
            if (capturedSides.size == 6) {
                viewModel.updateCubeState(cubeFromSides(capturedSides))
                try {
                    validateCube(viewModel.getCubeState())
                    cubeValid = true
                } catch (e: Exception) {
                    cubeValid = false
                }
            }
        }

        if (capturedSides.size == 6) {
            CubeRendering(
                cube = cube,
                onCubeChange = {
                    viewModel.updateCubeState(it)

                    try {
                        validateCube(viewModel.getCubeState())
                        cubeValid = true
                    } catch (e: Exception) {
                        cubeValid = false
                    }
                },
                modifier = Modifier.weight(1f)
            )
        } else {
            QubeScreenTitle("Camera")
            CubeSideCollecting(
                Modifier.weight(1f),
                onAllSidesCaptured = { sides ->
                    capturedSides = sides
                }
            )
        }

        if (capturedSides.size == 6) {
            QubeButton("Solve", {
                onNavigateToSolver()
            }, style = QubeButtonStyle.Text,
                enabled = cubeValid
            )
        }

        QubeButton("Back", {
            capturedSides = emptyList()
            onNavigateBack()
        }, style = QubeButtonStyle.Text)
    }
}

fun cubeFromSides(sideColors: List<List<CubeColor>>): Cube {

    val byPosition: MutableMap<Vector3i, MutableMap<Face, CubeColor>> = mutableMapOf()

    fun putSticker(position: Vector3i, face: Face, color: CubeColor) {
        val stickers = byPosition.getOrPut(position) { mutableMapOf() }

        val existingColor = stickers[face]
        if (existingColor == null) {
            // Existing position, new face -> add sticker
            stickers[face] = color
        } else if (existingColor != color) {
            // Same position+face but different color: conflict in input
            error("Conflicting color at $position on $face: $existingColor vs $color")
        }
        // else same value already present -> no-op
    }

    // the whole top / white side first
    // then the "middle slice" of green, red, blue, orange
    // then the whole yellow side

    // green is "the front"
    // blue and orange are rotated 90 degreed counterclockwise

    for (i in sideColors.indices) {
        for (j in sideColors[i].indices) {
            var currentPosition: Vector3i
            var currentFace: Face
            when (i) {
                0 -> {
                    // white face
                    currentPosition = Vector3i(0, 1, 0)
                    currentFace = Face.TOP

                    currentPosition.x = j / 3 - 1
                    currentPosition.z = (j % 3) - 1

                    putSticker(currentPosition, currentFace, sideColors[i][j])
                }
                1 -> {
                    //green face
                    currentPosition = Vector3i(0, 0, 1 )
                    currentFace = Face.FRONT

                    currentPosition.x = (j / 3) - 1
                    currentPosition.y = 1 - (j % 3)
                    putSticker(currentPosition, currentFace, sideColors[i][j])
                }
                2 -> {
                    // red face
                    currentPosition = Vector3i(1, 0, 0)
                    currentFace = Face.RIGHT

                    currentPosition.z = 1 - (j / 3)
                    currentPosition.y = 1 - (j % 3)

                    putSticker(currentPosition, currentFace, sideColors[i][j])
                }
                3 -> {
                    // yellow face
                    currentPosition = Vector3i(0, -1, 0)
                    currentFace = Face.BOTTOM

                    currentPosition.x = 1 - (j % 3)
                    currentPosition.z = 1 - (j / 3)

                    putSticker(currentPosition, currentFace, sideColors[i][j])
                }
                4 -> {
                    // blue face
                    currentPosition = Vector3i(0, 0, -1)
                    currentFace = Face.BACK

                    currentPosition.x = 1 - (j % 3)
                    currentPosition.y = -1 + (j / 3)

                    putSticker(currentPosition, currentFace, sideColors[i][j])
                }
                5 -> {
                    // orange
                    currentPosition = Vector3i(-1, 0, 0)
                    currentFace = Face.LEFT

                    currentPosition.z = (j % 3) - 1
                    currentPosition.y = (j / 3) - 1

                    putSticker(currentPosition, currentFace, sideColors[i][j])
                }
            }
        }
    }

    val cubelets: List<Cubelet> = byPosition.map { (position, stickers) ->
        Cubelet(position, stickers)
    }

    val newCube: Cube = Cube(
        cubelets = cubelets
    )
    return newCube
}



@Composable
expect fun CameraView(
    captureRequested: Boolean,
    onCaptureHandled: () -> Unit,
    onPhotoCaptured: (ImageBitmap) -> Unit
)

@Composable
expect fun CameraPermissionGate(content: @Composable () -> Unit)