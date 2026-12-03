package metropolia.myapplication.camera

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import metropolia.myapplication.data.CubeColor
import metropolia.myapplication.ui.QubeButton
import kotlin.math.max


@Composable
fun CubeSideCollecting(
    modifier: Modifier,
    onAllSidesCaptured: (List<List<CubeColor>>) -> Unit
) {

    //sides of the cube
    // in order: white, green, red, yellow, blue, orange

    // each side contains a list of the colors on that side
    // in the configuration:
    // 147
    // 258
    // 369
    val sides by remember { mutableStateOf(mutableListOf<List<CubeColor>>()) }

    var captureRequested by remember { mutableStateOf(false) }

    var sideColors by remember {
        mutableStateOf(getNextViewFinderColor(1))
    }

    var currentSide: Int by remember { mutableStateOf(1) }

    val scope = rememberCoroutineScope()

    var isWaiting by remember { mutableStateOf(false) }

        Column(modifier = modifier) {

            Box(
                modifier = Modifier
                    .weight(1f)
            ) {
                CameraPermissionGate {
                    CameraView(
                        captureRequested = captureRequested,
                        onCaptureHandled = { captureRequested = false },
                        onPhotoCaptured = { image ->
                            sideColors = matchToCubeColors(getSideColors(image))

                            sides.add(sideColors)

                            isWaiting = true

                            scope.launch {
                                delay(1000.milliseconds) // Wait for 1 second before proceeding to the next side

                                if (sides.size == 6) {
                                    onAllSidesCaptured(sides.toList())
                                } else {
                                    currentSide++
                                    isWaiting = false
                                    sideColors = getNextViewFinderColor(currentSide)
                                }
                            }
                        }
                    )
                }
                CubePhotoInstructions(side = currentSide)
                DrawCubeViewFinder(colors = sideColors)
            }
            QubeButton(
                label = "Take Photo",
                onClick = { captureRequested = true },
                enabled = !captureRequested && !isWaiting
            )
        }
}

@Composable
fun BoxScope.CubePhotoInstructions(side: Int) {
    Text(
        text =
        buildAnnotatedString {
            append("Take a photo of the ")
            when (side) {
            1 -> withStyle(SpanStyle(color = CubeColor.WHITE.color)) {
                append("white")
                }
            2 -> withStyle(SpanStyle(color = CubeColor.GREEN.color)) {
                append("green")
                }
            3 -> withStyle(SpanStyle(color = CubeColor.RED.color)) {
                append("red")
                }
            4 -> withStyle(SpanStyle(color = CubeColor.YELLOW.color)) {
                append("yellow")
                }
            5 -> withStyle(SpanStyle(color = CubeColor.BLUE.color)) {
                append("blue")
                }
            6 -> withStyle(SpanStyle(color = CubeColor.ORANGE.color)) {
                append("orange")
                }
        }

        append(" face \n with the ")

        when (side) {
            1 -> withStyle(SpanStyle(color = CubeColor.BLUE.color)) {
                append("blue")
            }
            2 -> withStyle(SpanStyle(color = CubeColor.WHITE.color)) {
                append("white")
            }
            3 -> withStyle(SpanStyle(color = CubeColor.WHITE.color)) {
                append("white")
            }
            4 -> withStyle(SpanStyle(color = CubeColor.RED.color)) {
                append("red")
            }
            5 -> withStyle(SpanStyle(color = CubeColor.RED.color)) {
                append("red")
            }
            6 -> withStyle(SpanStyle(color = CubeColor.BLUE.color)) {
                append("blue")
            }
        }

        append(" face on top")
    },
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 80.dp),
        fontSize = 20.sp
    )
}

fun getNextViewFinderColor(face: Int): List<CubeColor> {
    return when (face) {
        1 -> listOf(CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.WHITE, CubeColor.TRANSPARENT)
        2 -> listOf(CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.GREEN, CubeColor.TRANSPARENT)
        3 -> listOf(CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.RED, CubeColor.TRANSPARENT)
        4 -> listOf(CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.YELLOW, CubeColor.TRANSPARENT)
        5 -> listOf(CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.BLUE, CubeColor.TRANSPARENT)
        6 -> listOf(CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.TRANSPARENT, CubeColor.ORANGE, CubeColor.TRANSPARENT)
        else -> emptyList()
    }
}

fun matchToCubeColors(colors: List<Color>): List<CubeColor> {
    val nonUiColors = CubeColor.entries.filter { it != CubeColor.TRANSPARENT }
    val nonWhiteNonUiColors = nonUiColors.filter { it != CubeColor.WHITE }

    return colors.map { sampledColor ->
        val red = sampledColor.red
        val green = sampledColor.green
        val blue = sampledColor.blue

        val brightestChannel = maxOf(red, green, blue)
        val darkestChannel = minOf(red, green, blue)
        val averageBrightness = (red + green + blue) / 3f
        val channelRange = brightestChannel - darkestChannel
        val colorSaturation = if (brightestChannel > 0f) channelRange / brightestChannel else 0f

        val looksWhite = averageBrightness >= 0.55f && colorSaturation <= 0.30f
        if (looksWhite) {
            CubeColor.WHITE
        } else {
            val hue = when {
                channelRange == 0f -> 0f
                brightestChannel == red -> 60f * (((green - blue) / channelRange) % 6f)
                brightestChannel == green -> 60f * (((blue - red) / channelRange) + 2f)
                else -> 60f * (((red - green) / channelRange) + 4f)
            }.let { if (it < 0f) it + 360f else it }

            // Saturated, non-white warm colors
            when {
                colorSaturation < 0.20f -> CubeColor.WHITE
                hue in 35f..70f -> CubeColor.YELLOW
                hue in 12f..35f -> CubeColor.ORANGE
                hue >= 315f || hue < 12f -> CubeColor.RED
                hue in 75f..165f -> CubeColor.GREEN
                hue in 165f..270f -> CubeColor.BLUE
                else -> CubeColor.RED
            }
        }
    }
}