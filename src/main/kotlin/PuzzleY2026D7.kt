import com.microsoft.z3.Context
import com.microsoft.z3.RatNum
import com.microsoft.z3.Status

class PuzzleY2026D7 : Puzzle {

  private lateinit var input: String

  override fun parse(input: String) {
    this.input = input
  }

  override fun solve1(): String = solve("SHOVEL")

  override fun solve2(): String = solve("X")

  private fun solve(target: String): String {
    val x = solve(target, dimension = 0)
    val y = solve(target, dimension = 1)
    return "$x,$y"
  }

  private fun solve(target: String, dimension: Int): Long {
    Context().use { ctx ->
      val opt = ctx.mkSolver()

      val vars = input.extractRegexes("[A-Z]+").associateWith { ctx.mkRealConst(it) }

      input.lines().forEach { line ->
        val ids = line.extractRegexes("[A-Z]+")
        val nums = line.extractInts()

        when {
          "at" in line -> {
            opt.add(
              ctx.mkEq(
                vars.getValue(ids[0]),
                ctx.mkReal(nums[dimension]),
              )
            )
          }

          "between" in line -> {
            opt.add(
              ctx.mkEq(
                vars.getValue(ids[0]),
                ctx.mkDiv(
                  ctx.mkAdd(vars.getValue(ids[1]), vars.getValue(ids[2])),
                  ctx.mkReal(2),
                ),
              )
            )
          }

          else -> {
            opt.add(
              ctx.mkEq(
                vars.getValue(ids[0]),
                ctx.mkAdd(vars.getValue(ids[1]), ctx.mkReal(nums[dimension])),
              )
            )
          }
        }
      }

      check(opt.check() == Status.SATISFIABLE)

      val result = opt.model.eval(vars.getValue(target), false) as RatNum
      return result.toDecimalString(0).toLong()
    }
  }

  companion object {
    val testInput1 = """
      A is at 10606,13707
      B is +17,-161 from A
      C is -91,+60 from D
      E is at 10379,13888
      G is +0,-0 from H
      SHOVEL is between F and C
      F is at 9960,13817
      D is between E and B
      """.trimIndent()
    val testAnswer1 = "10185,13797"
  }
}
