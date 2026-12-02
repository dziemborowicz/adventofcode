class PuzzleY2026D2 : Puzzle {

  private val waypoints = "oygbvr"

  private lateinit var program: List<Char>

  override fun parse(input: String) {
    program = listOf('r') + input.toList()
  }

  override fun solve1(): Int = solve(program)

  override fun solve2(): Int = solve(program.sortedByDescending { waypoints.indexOf(it) })

  private fun solve(program: List<Char>): Int {
    return program.zipWithNext().sumOf { (a, b) ->
      (waypoints.indexOf(b) - waypoints.indexOf(a) - 1).mod(waypoints.length) + 1
    }
  }

  companion object {
    val testInput1_1 = "obbvb"
    val testAnswer1_1 = 16

    val testInput1_2 = "roygbv"
    val testAnswer1_2 = 11

    val testInput1_3 = "vbgyor"
    val testAnswer1_3 = 30

    val testInput1_4 = "vvvvvv"
    val testAnswer1_4 = 35

    val testInput2_1 = "rybryb"
    val testAnswer2_1 = 32

    val testInput2_2 = "vrvbvg"
    val testAnswer2_2 = 33

    val testInput2_3 = "groovyyoyo"
    val testAnswer2_3 = 55

    val testInput2_4 = "roygbvroygbvroygbv"
    val testAnswer2_4 = 103
  }
}
