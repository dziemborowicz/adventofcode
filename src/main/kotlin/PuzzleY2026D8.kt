import kotlin.math.ceil
import kotlin.math.sqrt

class PuzzleY2026D8 : Puzzle {

  private lateinit var seed: String
  private var start: Long = -1L
  private var length: Long = -1L

  override fun parse(input: String) {
    val numbers = input.extractLongs()
    seed = input.split(' ', '\n').second()
    start = numbers.first() - 1
    length = numbers.second()
  }

  override fun solve1(): String = solve(start, length)

  override fun solve2(): String = solve(start + 100000000000000, length)

  private fun solve(start: Long, length: Long): String =
    (start..<start + length).map { passwordAt(it) }.joinToString("")

  private tailrec fun passwordAt(i: Long): Char {
    if (i in seed.indices) return seed[i.toInt()]
    val step = ceil((-1.0 + sqrt(1.0 + 8.0 * (i - seed.length + 1.0))) / 2.0).toLong()
    return passwordAt(step * (step + 3) / 2 - i + seed.length - 2)
  }

  companion object {
    val testInput1 = """
      Seed: abcde
      Password start: 60
      Password length: 8
      """.trimIndent()
    val testAnswer1 = "dceacbed"

    val testInput2 = testInput1
    val testAnswer2 = "edebcaac"
  }
}
