package metropolia.myapplication.renderingCube.animaton

import androidx.compose.runtime.Composable
import androidx.compose.foundation.Canvas
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.StrokeCap
import metropolia.myapplication.data.Cube
import metropolia.myapplication.renderingCube.Camera
import metropolia.myapplication.renderingCube.renderCube
import metropolia.myapplication.data.Move

@Composable
internal fun AnimatedCubeCanvas(
    cube: Cube,
    camera: Camera,
    move: Move?,
    angle: Float,
    wholeCube: Boolean,
    modifier: Modifier,
) {
    Canvas(modifier) {
        val faces = renderCube(
            cube,
            camera,
            size.width,
            size.height,
            move,
            angle,
            wholeCube,
        )

        for (face in faces) {
            val points = face.points
            val color = face.color
            val path = Path().apply {
                moveTo(points[0].x, points[0].y)

                for (i in 1 until points.size) {
                    lineTo(points[i].x, points[i].y)
                }

                close()
            }

            drawPath(path, color.color)

            drawPath(
                path,
                Color.Black,
                style = Stroke(width = 2f)
            )
            val ink = if (color.color.luminance() > 0.18f) Color.Black else Color.White
            face.arrow.zipWithNext { a, b ->
                drawLine(ink, a, b, 2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}
