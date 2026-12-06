class PuzzleY2026D5 : Puzzle {

  private lateinit var buttons: List<(Long) -> Long>

  override fun parse(input: String) {
    buttons = input.split(' ').map { button ->
      val nums = button.extractLongs()
      when {
        button == "[bksp]" -> { n -> n / 10 }
        button == "[oct]" -> { n -> n.toString(radix = 8).toLong(radix = 10) }
        button[1] == '/' -> { n -> n / nums.single() }
        button[1] == '*' -> { n -> n * nums.single() }
        button.contains("->") -> { n -> n.replace(nums.first(), nums.second()) }
        else -> { n -> (n * 10) + nums.single() }
      }
    }
  }

  override fun solve1(): Long {
    return buttons.permutationsWithReplacement(0..3).mapTo(HashSet()) { sequence ->
      sequence.fold(0L) { acc, button -> button(acc) }
    }.sum()
  }

  override fun solve2(): Long {
    val reachable = HashSet<Long>()
    fun recurse(n: Long) {
      if (n > 9999 || !reachable.add(n)) return
      buttons.forEach { button -> recurse(button(n)) }
    }
    recurse(0L)
    return reachable.sum()
  }

  private fun Long.replace(a: Long, b: Long): Long =
    toString().replace(a.toString(), b.toString()).toLong()

  companion object {
    val testInput1 = "[9] [*9] [/2] [1->9] [oct] [bksp]"
    val testAnswer1 = 4268

    val testInput2 = testInput1
    val testAnswer2 = 35332647
  }
}
