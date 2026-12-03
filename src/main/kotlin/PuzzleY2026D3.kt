class PuzzleY2026D3 : Puzzle {

  private lateinit var trees: Set<Index>

  override fun parse(input: String) {
    val forest = input.parseDenseCharGrid()
    trees = forest.indices.filter { forest[it] == '#' }.toSet()
  }

  override fun solve1(): Int = solve(aligned = true)

  override fun solve2(): Int = solve(aligned = false)

  private fun solve(aligned: Boolean): Int {
    return trees.combinations(2)
      .filter { (a, b) -> !aligned || a.row == b.row || a.column == b.column }
      .sumOf { (a, b) ->
        val dist = a - b
        when {
          a - dist.rotateClockwise() !in trees -> 0
          b + dist.rotateCounterclockwise() !in trees -> 0
          else -> 1
        }
      } / 2
  }

  companion object {
    val testInput1_1 = """
      #...#
      .....
      .....
      .....
      #...#
      """.trimIndent()
    val testAnswer1_1 = 1

    val testInput1_2 = """
      .#..#
      .....
      .....
      .#..#
      .....
      """.trimIndent()
    val testAnswer1_2 = 1

    val testInput1_3 = """
      .....
      .....
      .##..
      .##..
      .....
      """.trimIndent()
    val testAnswer1_3 = 1

    val testInput1_4 = """
      #.###
      .##.#
      ##.##
      .#.#.
      .##.#
      """.trimIndent()
    val testAnswer1_4 = 1

    val testInput1_5 = """
      #..#
      .##.
      .##.
      #..#
      """.trimIndent()
    val testAnswer1_5 = 2

    val testInput1_6 = """
      #...#
      .....
      ..#.#
      .....
      #.#.#
      """.trimIndent()
    val testAnswer1_6 = 2

    val testInput1_7 = """
      #...#..
      .......
      ..#...#
      .......
      #...#..
      .......
      ..#...#
      """.trimIndent()
    val testAnswer1_7 = 2

    val testInput1_8 = """
      .##..
      .##.#
      .....
      #.##.
      ..##.
      """.trimIndent()
    val testAnswer1_8 = 2

    val testInput1_9 = """
      #.#.#
      .....
      #.#.#
      .....
      #.#.#
      """.trimIndent()
    val testAnswer1_9 = 5

    val testInput1_10 = """
      #####
      #####
      #####
      #####
      #####
      """.trimIndent()
    val testAnswer1_10 = 30

    val testInput2_1 = """
      #...#
      .....
      .....
      .....
      #...#
      """.trimIndent()
    val testAnswer2_1 = 1

    val testInput2_2 = """
      .#...
      ....#
      .....
      #....
      ...#.
      """.trimIndent()
    val testAnswer2_2 = 1

    val testInput2_3 = """
      ..#..
      .....
      #...#
      .....
      ..#..
      """.trimIndent()
    val testAnswer2_3 = 1

    val testInput2_4 = """
      ....#..
      .......
      #......
      .......
      ......#
      .......
      ..#....
      """.trimIndent()
    val testAnswer2_4 = 1

    val testInput2_5 = """
      #..#..#
      .......
      .......
      #..#..#
      .......
      .......
      #..#..#
      """.trimIndent()
    val testAnswer2_5 = 6

    val testInput2_6 = """
      ..#....
      ....#..
      .#....#
      ...#...
      #....#.
      ..#....
      ....#..
      """.trimIndent()
    val testAnswer2_6 = 6

    val testInput2_7 = """
      #.###
      .##.#
      ##.##
      .#.#.
      .##.#
      """.trimIndent()
    val testAnswer2_7 = 5

    val testInput2_8 = """
      #######
      #######
      #######
      #######
      #######
      #######
      #######
      """.trimIndent()
    val testAnswer2_8 = 196
  }
}
