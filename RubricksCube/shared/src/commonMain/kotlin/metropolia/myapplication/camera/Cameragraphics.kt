package metropolia.myapplication.camera

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import metropolia.myapplication.data.CubeColor

@Composable
fun DrawCubeViewFinder(
    colors: List<CubeColor>
) {

    Box(
        modifier = androidx.compose.ui.Modifier
            .fillMaxSize()
    ) {
        Canvas(
            modifier = androidx.compose.ui.Modifier
                .fillMaxSize()
        ) {

            val previewSize = minOf(size.width, size.height)
            val gridWidth = (previewSize * 0.80f)
            val gridHeight = (previewSize * 0.80f)
            val gridLeft = (size.width - gridWidth) / 2f
            val gridTop = (size.height - gridHeight) / 2f

            val linewidth = 3.dp.toPx()

            drawRect(
                color = androidx.compose.ui.graphics.Color.Black,
                topLeft = Offset(gridLeft, gridTop),
                size = Size(gridWidth, gridHeight),
                style = Stroke(width = linewidth)
            )

            // draw cube face lines

            repeat(3) { i ->
                drawLine(
                    color = androidx.compose.ui.graphics.Color.Black,
                    start = Offset(
                        x = gridLeft,
                        y =  gridTop + i * gridHeight / 3
                    ),
                    end = Offset(
                        x = gridLeft + gridWidth,
                        y =  gridTop + i * gridHeight / 3
                    ),
                    strokeWidth = linewidth
                )
                drawLine(
                    color = androidx.compose.ui.graphics.Color.Black,
                    start = Offset(
                        x = gridLeft + i * gridWidth / 3,
                        y = gridTop
                    ),
                    end = Offset(
                        x = gridLeft + i * gridWidth / 3,
                        y = gridTop + gridHeight
                    ),
                    strokeWidth = linewidth
                )
            }

            // draw cubelet side colors

            for (x in 0..2) {
                for (y in 0..2) {
                    val colorIndex = y + (x * 3)
                    if (colorIndex < colors.size) {
                        val cubeletColor = colors[colorIndex]
                        drawRect(
                            color = cubeletColor.color,
                            topLeft = Offset(
                                x = gridWidth / 3 * x + linewidth + gridLeft,
                                y = gridHeight / 3 * y + linewidth + gridTop
                            ),
                            size = Size(
                                width = gridWidth / 3 - linewidth * 2,
                                height = gridHeight / 3 - linewidth * 2
                            )
                        )
                    }
                }
            }

        }
    }
}