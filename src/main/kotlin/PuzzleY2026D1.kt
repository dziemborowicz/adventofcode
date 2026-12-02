class PuzzleY2026D1 : Puzzle {

  private lateinit var ids: List<Int>

  override fun parse(input: String) {
    ids = input.extractInts().toCounter().counts().sortedBy { it.count }.map { it.element }
  }

  override fun solve1(): Int = ids.takeLast(3).product()

  override fun solve2(): Int = ids.take(3).product()

  companion object {
    val testInput1 = """
      57
      57
      55
      57
      76
      78
      57
      45
      43
      78
      43
      76
      43
      78
      57
      45
      57
      76
      43
      43
      76
      """.trimIndent()
    val testAnswer1 = 186276

    val testInput2 = testInput1
    val testAnswer2 = 193050
  }
}
