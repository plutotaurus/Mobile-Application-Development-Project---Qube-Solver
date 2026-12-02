package metropolia.myapplication.camera

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Color

fun getAverageColor(bitmap: ImageBitmap): Color {
    val pixels = IntArray(bitmap.width * bitmap.height)
    bitmap.readPixels(
        buffer = pixels,
        startX = 0,
        startY = 0,
        width = bitmap.width,
        height = bitmap.height
    )

    val width = bitmap.width
    val height = bitmap.height
    var redSum = 0L
    var greenSum = 0L
    var blueSum = 0L
    var pixelCount = 0L

    for (x in 0 until width step 4) {
        for (y in 0 until height step 4) {
            val pixelColor = pixels[y * width + x]
            redSum += ((pixelColor ushr 16) and 0xFF).toLong()
            greenSum += ((pixelColor ushr 8) and 0xFF).toLong()
            blueSum += (pixelColor and 0xFF).toLong()
            pixelCount++
        }
    }

    val avgRed = (redSum / pixelCount).toInt()
    val avgGreen = (greenSum / pixelCount).toInt()
    val avgBlue = (blueSum / pixelCount).toInt()

    return Color(avgRed, avgGreen, avgBlue)
}

fun getSideColors(bitmap: ImageBitmap): List<Color> {

    val pixels = IntArray(bitmap.width * bitmap.height)

    //left to right top to bottom

    val colorsList = mutableListOf<Color>()

    bitmap.readPixels(
        buffer = pixels,
        startX = 0,
        startY = 0,
        width = bitmap.width,
        height = bitmap.height
    )

    val width = bitmap.width
    val height = bitmap.height


    val mapSize = minOf(bitmap.width, bitmap.height)
    val gridWidth = (mapSize * 0.80f).toInt()
    val gridHeight = (mapSize * 0.80f).toInt()
    val gridLeft = (bitmap.width - gridWidth) / 2
    val gridTop = (bitmap.height - gridHeight) / 2


    //puts the colors in the lists
    // 147
    // 258
    // 369

    val cubeletWidth = gridWidth / 3
    val cubeletHeight = gridHeight / 3
    val horizontalBuffer = (cubeletWidth * 0.20f).toInt()
    val verticalBuffer = (cubeletHeight * 0.20f).toInt()

    for (xCubelet in 0..2) {
        for (yCubelet in 0..2) {
            var pixelCount = 0L
            var redSum = 0L
            var greenSum = 0L
            var blueSum = 0L

            val cellLeft = xCubelet * cubeletWidth + gridLeft
            val cellTop = yCubelet * cubeletHeight + gridTop

            val sampleLeft = cellLeft + horizontalBuffer
            val sampleTop = cellTop + verticalBuffer
            val sampleRight = cellLeft + cubeletWidth - horizontalBuffer
            val sampleBottom = cellTop + cubeletHeight - verticalBuffer

            for (x in sampleLeft until sampleRight step 4) {
                for (y in sampleTop until sampleBottom step 4) {
                    val pixelColor = pixels[y * width + x]
                    redSum += ((pixelColor ushr 16) and 0xFF).toLong()
                    greenSum += ((pixelColor ushr 8) and 0xFF).toLong()
                    blueSum += (pixelColor and 0xFF).toLong()
                    pixelCount++
                }
            }

            if (pixelCount > 0) {
                colorsList.add(
                    Color(
                        (redSum / pixelCount).toInt(),
                        (greenSum / pixelCount).toInt(),
                        (blueSum / pixelCount).toInt()
                    )
                )
            }
        }
    }

    return colorsList

}