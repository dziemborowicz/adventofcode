class PuzzleY2026D10 : Puzzle {

  private lateinit var grids: List<Grid<Char>>

  override fun parse(input: String) {
    grids = input.splitByBlank().map { it.parseDenseCharGrid() }
  }

  override fun solve1(): Long {
    return grids.productOf { grid ->
      val distances = grid.mapToDistanceFromNearest('@')
      grid.indices.filter { grid[it] == 'S' }.sumOf { distances[it] }
    }
  }

  override fun solve2(): Long {
    return grids.productOf { grid ->
      val distances = grid.mapToDistanceFromNearest('S')
      val starts = grid.indices.filter { grid[it] == '@' }
      val visited = hashSetOf<List<Index>>()
      val queue = priorityQueueOf(
        starts to 0L,
        comparator = compareBy { (indices, distance) ->
          indices.maxOf { distances[it] } + distance
        },
      )
      while (queue.isNotEmpty()) {
        val (indices, distance) = queue.poll()
        if (indices.all { grid[it] == 'S' }) return@productOf distance
        if (visited.add(indices.toList())) {
          for (dir in Index.DIRECTIONS) {
            val nextIndices = indices.map { if (grid[it + dir] != '#') it + dir else it }
            queue += nextIndices to (distance + 1L)
          }
        }
      }
      fail()
    }
  }

  private fun Grid<Char>.mapToDistanceFromNearest(ch: Char): Grid<Long> {
    val result = this.map { -1L }
    val queue = indices.filter { this[it] == ch }.map { it to 0L }.toDeque()
    while (queue.isNotEmpty()) {
      val (index, distance) = queue.removeFirst()
      if (result[index] != -1L) continue
      if (this[index] == '#') continue
      result[index] = distance
      queue += index.neighborsIn(this).map { it to (distance + 1L) }
    }
    return result
  }

  companion object {
    val testInput1 = """
      ###################
      #@#...#@....#@....#
      #.#.#.#.###.#.#####
      #...#.#.#.#.#.#...#
      #.#####.#.#.#.#.#.#
      #....S#...#S#...#S#
      ###################
      
      #########################
      #@..#.#@....#@..#.#@....#
      #.###.#.#####.#.#.#####.#
      #.....#.#...#.#.#.#.#...#
      #####.#.#.###.###.#.#.###
      #....S#....S#....S#....S#
      #########################
      
      #########################
      #@..#...#@....#.#@......#
      #.#.#.#.#.#####.#.#.#####
      #.#...#.#.#.....#.#.....#
      #.#######.#.###.#.#####.#
      #...#...#.#...#.#.#...#.#
      #.#.#.###.###.#.#.###.#.#
      #.#....S#.....#S#...#..S#
      #########################
      """.trimIndent()
    val testAnswer1 = 48384

    val testInput2 = testInput1
    val testAnswer2 = 21 * 16 * 34
  }
}
