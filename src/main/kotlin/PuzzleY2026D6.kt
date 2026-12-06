import kotlin.math.absoluteValue

class PuzzleY2026D6 : Puzzle {

  private lateinit var grid: Grid<Int>
  private lateinit var translation: Index

  private val isTestInput: Boolean
    get() = grid.numRows == 3

  override fun parse(input: String) {
    // Parse input.
    val graph = buildMap<Int, Set<Int>> {
      input.lines().forEach { line ->
        val nums = line.extractInts()
        val a = nums.first()
        for (b in nums.drop(1)) {
          compute(a) { _, neighbors -> (neighbors ?: emptySet()) + b }
          compute(b) { _, neighbors -> (neighbors ?: emptySet()) + a }
        }
      }
    }
    val size = sqrt(graph.size)
    val corners = graph.filter { (_, neighbors) -> neighbors.size == 2 }.keys

    // Arrange grid.
    grid = Grid(size, size) { -1 }
    val candidates = Grid(size, size) { graph.keys.toMutableSet() }
    val queue = dequeOf<Index>()

    fun place(index: Index, value: Int) {
      grid[index] = value
      candidates[index].retainAll(graph.getValue(value))
      candidates.forEachNeighbor(index) { it.remove(value) }
      queue += index.neighborsIn(grid)
      queue += index.neighborsIn(grid).flatMap { it.neighborsIn(grid) }
    }

    place(0 rc 0, corners.first())
    place(0 rc 1, candidates[0, 0].first())
    while (queue.isNotEmpty()) {
      val index = queue.removeFirst()
      if (grid[index] != -1) continue
      candidates.neighbors(index).filter { it.isNotEmpty() }.intersect().singleOrNull()?.let {
        place(index, it)
      }
    }

    // Flip and rotate grid.
    val index1Target = if (isTestInput) (11 rc 20) else (47 rc 30)
    val index2Target = if (isTestInput) (10 rc 22) else (29 rc 59)

    fun delta(): Index = grid.indexOf(1) - grid.indexOf(2)
    fun deltaTarget(): Index = index1Target - index2Target

    if (delta().row.absoluteValue != deltaTarget().row.absoluteValue) grid.transpose()
    if (delta().row == -deltaTarget().row) grid.flipVertically()
    if (delta().column == -deltaTarget().column) grid.flipHorizontally()

    translation = index1Target - grid.indexOf(1)
  }

  override fun solve1(): Int = grid.center()

  override fun solve2(): String {
    val target = if (isTestInput) 7 else 2026
    val result = grid.indexOf(target) + translation
    return "${result.row},${result.column}"
  }

  companion object {
    val testInput1 = """
      7-8
      6-9,8
      1-4,6
      5-7,6,2
      9-2,4
      3-1
      8-3
      """.trimIndent()
    val testAnswer1 = 6

    val testInput2 = testInput1
    val testAnswer2 = "12,22"
  }
}
