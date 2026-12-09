package metropolia.myapplication.algorithms

import metropolia.myapplication.data.normalizeMoveNotation

// Add one space-separated sequence per line. Earlier entries win ties.
private val majorTriggers = listOf(
    "R U R U'",
    "L' U' L' U",
    "R2 U' R' U",
    "L2 U L U'",
    "R U R' U",
    "R U R' U'",
    "R' F R F'",
    "R U R' u",
    "r U R' U'",
    "r' F R F'",
    "L' U' L U",
    "L F' L' F",
    "L' U' L U'",
    "l' U' L U'",
    "U' L' U L",
    "F R' F' R",
    "U R U' R2",
    "r U r' U2",
    "r U2 R' U2",
    "R2 U R' U",
    "r U2 r' U",
    "R' U' F'",
).map { normalizeMoveNotation(it).split(' ') }.sortedByDescending { it.size }

private val sideTurns = setOf("R", "R'", "r", "r'", "L", "L'", "l", "l'", "F", "F'", "B", "B'")
private val outerU = setOf("U", "U'")

// A wide half turn can lead into a U turn and a quarter turn on the same side.
private fun isWideHalfTurnTrigger(first: String, middle: String, last: String): Boolean =
    middle in outerU && when (first) {
        "r2" -> last == "r" || last == "r'"
        "l2" -> last == "l" || last == "l'"
        else -> false
    }

private fun triggerLengths(moves: List<String>): IntArray {
    val lengths = IntArray(moves.size)
    var i = 0
    // Reserve major triggers before looking for overlapping minor ones.
    while (i < moves.size) {
        val match = majorTriggers.firstOrNull { pattern ->
            i + pattern.size <= moves.size && pattern.indices.all { moves[i + it] == pattern[it] }
        }
        if (match != null) lengths[i] = match.size
        i += match?.size ?: 1
    }

    fun sideReturn(at: Int): Boolean {
        val side = moves[at]
        val middle = moves.getOrNull(at + 1)
        val last = moves.getOrNull(at + 2) ?: return false
        // The return turn can switch between the outer layer and a wide turn.
        return side in sideTurns && last in sideTurns && (middle in outerU || middle == "U2") &&
            side.first().equals(last.first(), ignoreCase = true) && side.endsWith("'") != last.endsWith("'")
    }

    i = 0
    while (i < moves.size) {
        var length = lengths[i]
        if (length == 0) {
            var available = 1
            while (available < 4 && i + available < moves.size && lengths[i + available] == 0) available++
            length = when {
                available >= 4 && moves[i] in outerU && sideReturn(i + 1) -> 4
                available >= 4 && sideReturn(i) && moves[i + 3] in outerU -> 4
                available >= 3 && isWideHalfTurnTrigger(moves[i], moves[i + 1], moves[i + 2]) -> 3
                available >= 3 && sideReturn(i) -> 3
                available >= 3 && moves[i] in outerU && moves[i + 1] in sideTurns && moves[i + 2] in outerU -> 3
                else -> 1
            }
        }
        lengths[i] = length
        i += length
    }
    return lengths
}

internal fun groupAlgorithmTriggers(sequence: String): String {
    val moves = normalizeMoveNotation(sequence).split(' ').toMutableList()
    var lengths = triggerLengths(moves)
    val splitBoundaries = mutableListOf<Int>()
    var i = 0
    while (i < moves.size) {
        val token = moves[i]
        // Keep U2 and wide u2 intact, even when expanding them would connect two triggers.
        if (token.length == 2 && token.endsWith('2') && token.first() in "RLDFBrldfbMESxyz") {
            val face = token.take(1)
            // Either direction gives the same half turn. Keep both quarters only if
            // one ends a trigger and the next begins another.
            for (quarter in listOf(face, "$face'")) {
                moves[i] = quarter
                moves.add(i + 1, quarter)
                val candidate = triggerLengths(moves)
                val boundary = i + 1
                if (candidate.joinsTriggers(boundary) && splitBoundaries.all { candidate.joinsTriggers(it) }) {
                    lengths = candidate
                    splitBoundaries += boundary
                    i++
                    break
                }
                moves.removeAt(i + 1)
                moves[i] = token
            }
        }
        i++
    }

    val groups = mutableListOf<String>()
    i = 0
    while (i < moves.size) {
        val length = lengths[i]
        groups += if (length == 1) moves[i] else moves.subList(i, i + length).joinToString(" ", "(", ")")
        i += length
    }
    return groups.joinToString(" ")
}

// Only group starts have a positive length. A preceding single move cannot form a bridge.
private fun IntArray.joinsTriggers(boundary: Int): Boolean =
    this[boundary] > 1 && this[boundary - 1] == 0
