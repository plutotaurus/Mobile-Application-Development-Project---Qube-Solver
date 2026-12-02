package metropolia.myapplication.solveanimation

import androidx.compose.ui.graphics.Color
import metropolia.myapplication.data.Cube
import metropolia.myapplication.data.CubeColor
import metropolia.myapplication.data.Face
import metropolia.myapplication.renderingCube.Vector3i

// Each photo is column-major. Its up direction follows CubePhotoInstructions.
internal fun cubeFromCapturedSides(sides: List<List<Color>>): Cube {
    require(sides.size == 6 && sides.all { it.size == 9 })
    val layout = listOf(
        Face.BOTTOM to Face.BACK, Face.FRONT to Face.BOTTOM, Face.LEFT to Face.BOTTOM,
        Face.TOP to Face.LEFT, Face.BACK to Face.LEFT, Face.RIGHT to Face.BACK,
    )
    val colors = CubeColor.entries.associateBy { it.color }
    val template = Cube.solved()
    return template.copy(cubelets = template.cubelets.map { piece ->
        piece.copy(stickers = piece.stickers.mapValues { (face, _) ->
            val index = layout.indexOfFirst { it.first == face }
            val up = layout[index].second.normal()
            val n = face.normal()
            val right = Vector3i(up.y * n.z - up.z * n.y, up.z * n.x - up.x * n.z, up.x * n.y - up.y * n.x)
            val column = 1 + piece.position.dot(right)
            val row = 1 - piece.position.dot(up)
            colors.getValue(sides[index][column * 3 + row])
        })
    })
}

private fun Vector3i.dot(other: Vector3i) = x * other.x + y * other.y + z * other.z

private fun Face.normal() = Vector3i(
    if (axis == 0) sign else 0,
    if (axis == 1) sign else 0,
    if (axis == 2) sign else 0,
)
