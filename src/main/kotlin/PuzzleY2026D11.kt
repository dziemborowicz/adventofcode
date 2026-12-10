import java.math.BigInteger

class PuzzleY2026D11 : Puzzle {

  private sealed interface Condition

  private data class AccLessThan(val num: Long) : Condition
  private data class AccGreaterThan(val num: Long) : Condition
  private data object True : Condition

  private sealed interface Instruction {
    val condition: Condition
  }

  private data class AddAcc(val num: Long, override val condition: Condition) : Instruction
  private data class SubtractAcc(val num: Long, override val condition: Condition) : Instruction

  private lateinit var instructions: List<Instruction>

  override fun parse(input: String) {
    instructions = input.lines().map { line ->
      val nums = line.extractLongs()

      val condition = when {
        '<' in line -> AccLessThan(nums.second())
        '>' in line -> AccGreaterThan(nums.second())
        else -> True
      }

      when {
        '+' in line -> AddAcc(nums.first(), condition)
        '-' in line -> SubtractAcc(nums.first(), condition)
        else -> fail()
      }
    }
  }

  override fun solve1(): Long {
    var acc = 2026L
    for (instruction in instructions) {
      acc = instruction(acc)
    }
    return acc
  }

  override fun solve2(): BigInteger {
    var acc = LongRangeSet(2026)
    for (instruction in instructions.reversed()) {
      acc = instruction.undo(acc)
    }
    return acc.count()
  }

  private operator fun Condition.invoke(acc: Long): Boolean {
    return when (this) {
      is AccLessThan -> acc < num
      is AccGreaterThan -> acc > num
      is True -> true
    }
  }

  private fun satisfying(condition: Condition): LongRange {
    return when (condition) {
      is AccLessThan -> Long.MIN_VALUE..(condition.num - 1L)
      is AccGreaterThan -> (condition.num + 1L)..Long.MAX_VALUE
      is True -> Long.MIN_VALUE..Long.MAX_VALUE
    }
  }

  private fun notSatisfying(condition: Condition): LongRange {
    return when (condition) {
      is AccLessThan -> condition.num..Long.MAX_VALUE
      is AccGreaterThan -> Long.MIN_VALUE..condition.num
      is True -> LongRange.EMPTY
    }
  }

  private operator fun Instruction.invoke(acc: Long): Long {
    if (!condition(acc)) return acc
    return when (this) {
      is AddAcc -> num + acc
      is SubtractAcc -> num - acc
    }
  }

  private fun Instruction.undo(acc: LongRangeSet): LongRangeSet {
    return (notSatisfying(condition) intersect acc) + (satisfying(condition) intersect when (this) {
      is AddAcc -> {
        acc.ranges().map { range ->
          val first = minOf(range.first - num, range.last - num)
          val last = maxOf(range.first - num, range.last - num)
          first..last
        }
      }

      is SubtractAcc -> {
        acc.ranges().map { range ->
          val first = minOf(num - range.last, num - range.first)
          val last = maxOf(num - range.last, num - range.first)
          first..last
        }
      }
    })
  }

  companion object {
    val testInput1 = """
      acc = acc + 48 if acc < 460
      acc = 1538 - acc
      acc = 2109 - acc if acc > 1055
      acc = acc + 513
      acc = acc + -8 if acc > 1554
      acc = 3937 - acc
      acc = 4773 - acc if acc > 2385
      acc = acc + 1 if acc > 2380
      acc = 4765 - acc if acc < 2382
      acc = acc + -1 if acc < 2384
      acc = 4769 - acc if acc < 2385
      acc = acc + -359
      """.trimIndent()
    val testAnswer1 = 3545

    val testInput2 = testInput1
    val testAnswer2 = 40
  }
}
