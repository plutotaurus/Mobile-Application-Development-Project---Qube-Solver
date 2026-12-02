package metropolia.myapplication.renderingCube

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import metropolia.myapplication.data.Cube
import metropolia.myapplication.data.Face
import metropolia.myapplication.ui.QubeButton
import metropolia.myapplication.ui.QubeButtonStyle

class CubeEditorState(initialCube: Cube) {
    private val current = mutableStateOf(initialCube)

    fun getCubeState(): Cube = current.value

    fun setCubeState(cube: Cube) {
        current.value = cube
    }
}

@Composable
fun CubeRendering(
    cube: Cube,
    onCubeChange: (Cube) -> Unit,
    modifier: Modifier = Modifier
) {

    val selectedPosition = remember {
        mutableStateOf<Vector3i?>(null)
    }

    val selectedFace = remember {
        mutableStateOf<Face?>(null)
    }

    val showColorMenu = remember {
        mutableStateOf(false)
    }

    val yawState = remember {
        mutableFloatStateOf(0.65f)
    }

    val pitchState = remember {
        mutableFloatStateOf(0.5708f)
    }

    val camera = Camera(
        yaw = yawState.floatValue,
        pitch = pitchState.floatValue
    )

    MaterialTheme {

        Surface(
            modifier = modifier.fillMaxSize(),
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .pointerInput(
                            yawState.floatValue,
                            pitchState.floatValue,
                            cube
                        ) {
                            detectTapGestures { tapOffset ->

                                val faces = renderCube(
                                    cube,
                                    Camera(
                                        yaw = yawState.floatValue,
                                        pitch = pitchState.floatValue
                                    ),
                                    size.width.toFloat(),
                                    size.height.toFloat()
                                )

                                val clickedFace = faces
                                    .asReversed()
                                    .firstOrNull { face ->
                                        isPointInsidePolygon(
                                            tapOffset,
                                            face.points
                                        )
                                    }

                                clickedFace?.let { face ->

                                    selectedPosition.value = face.position
                                    selectedFace.value = face.face

                                    showColorMenu.value = true
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDrag = { change, dragAmount ->
                                    change.consume()

                                    yawState.floatValue += dragAmount.x * 0.01f

                                    pitchState.floatValue = (
                                            pitchState.floatValue + dragAmount.y * 0.01f
                                            ).coerceIn(-1.5f, 1.5f)
                                }
                            )
                        }
                ) {

                    val faces = renderCube(
                        cube,
                        camera,
                        size.width,
                        size.height
                    )
                    for ((points, _, _, color) in faces) {

                        val path = Path().apply {

                            moveTo(
                                points[0].x,
                                points[0].y
                            )

                            for (i in 1 until points.size) {
                                lineTo(
                                    points[i].x,
                                    points[i].y
                                )
                            }

                            close()
                        }

                        drawPath(
                            path = path,
                            color = color.color
                        )

                        drawPath(
                            path = path,
                            color = Color.Black,
                            style = Stroke(width = 2f)
                        )
                    }
                }

                CubeColorMenu(
                    visible = showColorMenu.value,
                    onColorSelected = { color ->
                        val position = selectedPosition.value
                        val face = selectedFace.value
                        if (position != null && face != null) {
                            onCubeChange(cube.withStickerColor(position, face, color))
                        }
                        showColorMenu.value = false
                    }
                )

                QubeButton(
                    label = "Reset cube",
                    style = QubeButtonStyle.Outlined,
                    onClick = {
                        onCubeChange(Cube.solved())
                        showColorMenu.value = false
                        yawState.floatValue = 0.65f
                        pitchState.floatValue = 0.5708f
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
