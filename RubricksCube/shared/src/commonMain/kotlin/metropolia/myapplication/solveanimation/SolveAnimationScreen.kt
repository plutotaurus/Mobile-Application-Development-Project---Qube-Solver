package metropolia.myapplication.solveanimation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import metropolia.myapplication.CubeViewModel
import metropolia.myapplication.data.Cube
import metropolia.myapplication.data.SequenceMove
import metropolia.myapplication.data.local.rememberQubeDatabase
import metropolia.myapplication.data.parseMoveSequence
import metropolia.myapplication.renderingCube.Camera
import metropolia.myapplication.renderingCube.animaton.AnimatedCubeCanvas
import metropolia.myapplication.renderingCube.animaton.CubeRotation
import metropolia.myapplication.solver.solveCfop

@Composable
internal fun SolveAnimationScreen(viewModel: CubeViewModel, onBack: () -> Unit) {

    val confirmed by viewModel.cubeState.collectAsState()
    val db = rememberQubeDatabase()
    key(confirmed) {
        val result by produceState<Result<String>?>(null, db) {
            value = try {
                Result.success(db.solveCfop(confirmed))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onBack) { Text("Back") }
            Text("Solve animation", style = MaterialTheme.typography.headlineSmall)
            val solution = result?.getOrNull()
            if (solution != null) {
                SolvePlayback(confirmed, solution)
            } else {
                CubeFrame(confirmed, null, 0f)
                if (result == null) {
                    LinearProgressIndicator()
                    Text("Finding a CFOP solution…")
                } else {
                    Text("Couldn’t solve this cube. Check the captured colours and face orientations.")
                }
            }
        }
    }
}

@Composable
private fun CubeFrame(cube: Cube, turn: SequenceMove?, fraction: Float) {
    val move = when (turn) {
        is SequenceMove.FaceTurn -> turn.move
        is SequenceMove.CubeTurn -> turn.direction.faceTurn
        null -> null
    }
    AnimatedCubeCanvas(cube, Camera(yaw = -0.65f, pitch = 0.5708f), move,
        (move?.angle ?: 0f) * fraction, turn is SequenceMove.CubeTurn, Modifier.fillMaxWidth().height(240.dp))
}

@Composable
private fun SolvePlayback(initial: Cube, solution: String) {
    val moves = remember(solution) {
        if (solution.isBlank()) emptyList() else requireNotNull(parseMoveSequence(solution))
    }
    var cube by remember { mutableStateOf(initial) }
    var index by remember { mutableIntStateOf(0) }
    var fraction by remember { mutableFloatStateOf(0f) }
    var playing by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (playing && index < moves.size) {
            val now = withFrameNanos { it }
            val turn = moves[index]
            val duration = if (turn is SequenceMove.FaceTurn && kotlin.math.abs(turn.move.angle) == 180f) 1600 else 1400
            fraction += (now - last).coerceAtMost(100_000_000L) / 1_000_000f * speed / duration
            last = now
            if (fraction >= 1f) {
                cube = when (turn) {
                    is SequenceMove.FaceTurn -> CubeRotation.applyMove(cube, turn.move)
                    is SequenceMove.CubeTurn -> CubeRotation.applyWholeCubeTurn(cube, turn.direction.faceTurn)
                }
                index++
                fraction = 0f
            }
        }
        playing = false
    }

    CubeFrame(cube, moves.getOrNull(index), fraction)
    if (moves.isEmpty()) {
        Text("This cube is already solved.")
        return
    }
    val tokens = remember(solution) { solution.split(' ') }
    Text(if (index == moves.size) "Solved" else "Move ${index + 1} of ${moves.size} · ${tokens[index]}")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { playing = !playing }, enabled = index < moves.size) {
            Text(if (playing) "Pause" else "Play")
        }
        OutlinedButton(onClick = {
            playing = false
            cube = initial
            index = 0
            fraction = 0f
        }) { Text("Restart") }
    }
    Text("Speed: ${speed}×")
    Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.5f..2f, steps = 2)
    Text(solution)
}
