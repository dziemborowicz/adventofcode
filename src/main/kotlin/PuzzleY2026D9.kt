@file:OptIn(ExperimentalStdlibApi::class)

class PuzzleY2026D9 : Puzzle {

  private val charToDirections = mapOf(
    '#' to setOf(),
    '.' to setOf(Index.UP, Index.DOWN, Index.LEFT, Index.RIGHT),
    '|' to setOf(Index.UP, Index.DOWN),
    '-' to setOf(Index.LEFT, Index.RIGHT),
    'F' to setOf(Index.DOWN, Index.RIGHT),
    '7' to setOf(Index.DOWN, Index.LEFT),
    'L' to setOf(Index.UP, Index.RIGHT),
    'J' to setOf(Index.UP, Index.LEFT),
  )

  private val directionsToChar = charToDirections.entries.associate { (k, v) -> v to k }

  private lateinit var grid: Grid<Char>
  private var numObstructions: Int = 0

  override fun parse(input: String) {
    grid = input.parseDenseCharGrid()
    numObstructions = grid.count { it == '#' }
  }

  override fun solve1(): Long = grid.withDefiniteConnections().cost()

  override fun solve2(): Long {
    val grid = grid.withDefiniteConnections()
    do {
      var changed = false
      val subgraphs = grid.connectedSubgraphs(predicate = { _, ch -> ch == '.' })
      for (subgraph in subgraphs) {
        val solutions = grid.possibleSolutionsFor(subgraph)
        for (index in subgraph) {
          if (solutions.allEqualBy { it.getValue(index) }) {
            grid[index] = solutions.first().getValue(index)
            changed = true
          }
        }
      }
    } while (changed)
    return grid.cost()
  }

  private fun Grid<Char>.findAnyCycle(starts: Iterable<Index>): List<Index>? {
    val visited = hashSetOf<Index>()
    outer@ for (start in starts) {
      if (!visited.add(start)) continue
      val cycle = mutableSetOf(start)
      var prev: Index? = null
      var curr = start
      while (true) {
        val next = neighborsDefinitelyConnectedTo(curr).firstOrNull { it != prev }
        if (next == null) continue@outer
        visited.add(next)
        if (!cycle.add(next)) return cycle.toList()
        prev = curr
        curr = next
      }
    }
    return null
  }

  private fun Grid<Char>.hasShortCycle(starts: Iterable<Index>): Boolean {
    val cycle = findAnyCycle(starts) ?: return false
    return cycle.size < (grid.numRows * grid.numColumns) - numObstructions
  }

  private fun Grid<Char>.connect(index: Index, neighbors: List<Index>) {
    val directions = neighbors.map { it - index }.toSet()
    this[index] = directionsToChar.getValue(directions)
  }

  private fun Grid<Char>.neighborsDefinitelyConnectedTo(index: Index): List<Index> {
    return index.neighborsIn(this).filter { neighborIndex ->
      this[neighborIndex] != '.' && (index - neighborIndex) in charToDirections.getValue(this[neighborIndex])
    }
  }

  private fun Grid<Char>.neighborsPossiblyConnectedTo(index: Index): List<Index> {
    val definiteNeighbors = neighborsDefinitelyConnectedTo(index)
    return if (definiteNeighbors.size == 2) {
      definiteNeighbors
    } else {
      index.neighborsIn(this).filter { neighborIndex ->
        (index - neighborIndex) in charToDirections.getValue(this[neighborIndex])
      }
    }
  }

  private fun Grid<Char>.withDefiniteConnections(): Grid<Char> {
    val grid = copy()
    do {
      var changed = false
      for (index in grid.indices) {
        if (grid[index] == '.') {
          val possibleNeighbors = grid.neighborsPossiblyConnectedTo(index)
          if (possibleNeighbors.size == 2) {
            grid.connect(index, possibleNeighbors)
            changed = true
          }
        }
      }
    } while (changed)
    return grid
  }

  private fun Grid<Char>.possibleSolutionsFor(subgraph: Set<Index>): List<Map<Index, Char>> {
    val grid = this
    val solutions = mutableListOf<Map<Index, Char>>()
    val solution = mutableMapOf<Index, Char>()
    fun findPossibleSolutions() {
      val index = subgraph.firstOrNull {
        grid[it] == '.' && grid.neighborsDefinitelyConnectedTo(it).isNotEmpty()
      } ?: return
      val definiteNeighbors = neighborsDefinitelyConnectedTo(index)
      val possibleNeighbors = neighborsPossiblyConnectedTo(index)
      for (neighbors in possibleNeighbors.combinations(2)) {
        if (definiteNeighbors.any { it !in neighbors }) continue
        val prev = grid[index]
        try {
          grid.connect(index, neighbors)
          solution[index] = grid[index]
          if (solution.size == subgraph.size) {
            if (!grid.hasShortCycle(subgraph)) {
              solutions += solution.toMap()
            }
          } else {
            findPossibleSolutions()
          }
        } finally {
          grid[index] = prev
          solution.remove(index)
        }
      }
    }
    findPossibleSolutions()
    return solutions
  }

  private fun Grid<Char>.cost(): Long {
    return withIndex().sumOf { (index, ch) ->
      val baseCost = when (ch) {
        '|' -> 2L
        '-' -> 3L
        'F' -> 5L
        '7' -> 7L
        'L' -> 11L
        'J' -> 13L
        else -> 0L
      }
      baseCost * (1L + index.row + 1000L * index.column)
    }
  }

  companion object {
    val testInput1_1 = """
      F-7
      |#|
      L-J
      """.trimIndent()
    val testAnswer1_1 = 50104

    val testInput1_2 = """
      ..........
      .|.F..|...
      ..|....-..
      ...L.F-..J
      L...#...-.
      .....-...|
      ..7#L..|..
      |.........
      ..||..-.-.
      ..........
      """.trimIndent()
    val testAnswer1_2 = 1853455

    val testInput2_1 = """
      F.7#..
      ......
      F...F.
      L..7..
      ......
      ...#..
      """.trimIndent()
    val testAnswer2_1 = 662985

    val testInput2_2 = testInput1_2
    val testAnswer2_2 = 2663193
  }
}
