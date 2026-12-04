class PuzzleY2026D4 : Puzzle {

  private lateinit var barcodes: List<String>

  override fun parse(input: String) {
    barcodes = input.lines()
  }

  override fun solve1(): Int = barcodes.sumOf { solve(it) }

  override fun solve2(): Int = solve(barcodes.joinToString(""))

  private fun solve(barcode: String): Int {
    return (1..barcode.length).first { length ->
      val instructions = MutableList(length) { '?' }
      for ((i, ch) in barcode.withIndex()) {
        if (ch == '?') continue
        if (instructions[i % length] == ch) continue
        if (instructions[i % length] != '?') return@first false
        instructions[i % length] = ch
      }
      true
    }
  }

  companion object {
    val testInput1 = """
      rgbrgbrgbr
      ?rv
      o??v???y
      ??bg?v??
      ??b?????
      ???
      """.trimIndent()
    val testAnswer1 = 16

    val testInput2 = """
      rro??
      ?g
      ?g???
      ??r?????
      ??g?
      ??
      yy?v?o
      ???v
      b?g??
      ?y??v?or
      ????r?o
      ??
      ?????
      ?r??v?r
      """.trimIndent()
    val testAnswer2 = 16
  }
}
