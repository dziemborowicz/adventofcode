class Grid<T>(val numRows: Int, val numColumns: Int, init: (Index) -> T) {

  val height: Int = numRows
  val width: Int = numColumns
  val count: Int = numRows * numColumns

  val rowIndices: IntRange = 0..<numRows
  val columnIndices: IntRange = 0..<numColumns
  val indices: List<Index> by lazy(LazyThreadSafetyMode.NONE) {
    val innerIndices = List(numRows * numColumns) { Index(it / numColumns, it.mod(numColumns)) }

    object : List<Index> by innerIndices {
      override fun contains(element: Index): Boolean =
        element.row >= 0 && element.row < numRows && element.column >= 0 && element.column < numColumns

      override fun containsAll(elements: Collection<Index>): Boolean = elements.all { contains(it) }
    }
  }

  val xIndices: IntRange = 0..<numColumns
  val yIndices: IntRange = 0..<numRows
  val points: List<Point> by lazy(LazyThreadSafetyMode.NONE) {
    val innerPoints = indices.map { it.toPointIn(this) }

    object : List<Point> by innerPoints {
      override fun contains(element: Point): Boolean =
        element.row >= 0 && element.row < numRows && element.column >= 0 && element.column < numColumns

      override fun containsAll(elements: Collection<Point>): Boolean = elements.all { contains(it) }
    }
  }

  @PublishedApi internal val data = MutableList(numRows * numColumns) { init(indices[it]) }

  inline fun all(predicate: (T) -> Boolean): Boolean = data.all(predicate)

  inline fun allIndexed(predicate: (Index, T) -> Boolean): Boolean =
    indices.all { predicate(it, this[it]) }

  inline fun allPointed(predicate: (Point, T) -> Boolean): Boolean =
    points.all { predicate(it, this[it]) }

  inline fun any(predicate: (T) -> Boolean): Boolean = data.any(predicate)

  inline fun anyIndexed(predicate: (Index, T) -> Boolean): Boolean =
    indices.any { predicate(it, this[it]) }

  inline fun anyPointed(predicate: (Point, T) -> Boolean): Boolean =
    points.any { predicate(it, this[it]) }

  val centerIndex: Index
    get() = centerIndexOrNull ?: throw NoSuchElementException()

  val centerIndexOrNull: Index? = if (numRows and 1 == 1 && numColumns and 1 == 1) {
    Index(numRows / 2, numColumns / 2)
  } else {
    null
  }

  fun center(): T = this[centerIndex]

  fun centerOrNull(): T? = centerIndexOrNull?.let { this[it] }

  fun chunked(
    numRows: Int,
    numColumns: Int = numRows,
  ): Grid<Grid<T>> = chunked(numRows, numColumns) { it }

  inline fun <R> chunked(
    numRows: Int,
    numColumns: Int = numRows,
    crossinline transform: (Grid<T>) -> R,
  ): Grid<R> = windowed(numRows, numColumns, numRows, numColumns, partialWindows = true, transform)

  fun columns(): List<List<T>> =
    List(numColumns) { column -> List(numRows) { row -> get(row, column) } }

  fun column(column: Int): List<T> {
    if (column !in columnIndices) throw IndexOutOfBoundsException("column")
    return List(numRows) { row -> get(row, column) }
  }

  fun columnWrapped(column: Int): List<T> = column(column.mod(numColumns))

  operator fun contains(element: T): Boolean = element in data

  fun containsAll(elements: Iterable<T>): Boolean = elements.all { it in this }

  fun containsAny(elements: Iterable<T>): Boolean = elements.any { it in this }

  fun copy(): Grid<T> = toGrid()

  inline fun count(predicate: (T) -> Boolean): Int = data.count(predicate)

  inline fun countIndexed(predicate: (Index, T) -> Boolean): Int =
    indices.count { predicate(it, this[it]) }

  inline fun countPointed(predicate: (Point, T) -> Boolean): Int =
    points.count { predicate(it, this[it]) }

  fun allDiagonals(): List<List<T>> = allDiagonalsDown() + allDiagonalsUp()

  fun allDiagonalsDown(): List<List<T>> {
    val grid = this
    return buildList(numRows + numColumns - 1) {
      fun addFrom(row: Int, column: Int) {
        add(buildList(minOf(numRows - row, numColumns - column)) {
          var r = row
          var c = column
          while (r in grid.rowIndices && c in grid.columnIndices) {
            add(grid[r, c])
            r += 1
            c += 1
          }
        })
      }
      grid.rowIndices.reversed().forEach { addFrom(it, 0) }
      grid.columnIndices.drop(1).forEach { addFrom(0, it) }
    }
  }

  fun allDiagonalsUp(): List<List<T>> {
    val grid = this
    return buildList(numRows + numColumns - 1) {
      fun addFrom(row: Int, column: Int) {
        add(buildList(minOf(numRows - row, numColumns - column)) {
          var r = row
          var c = column
          while (r in grid.rowIndices && c in grid.columnIndices) {
            add(grid[r, c])
            r -= 1
            c += 1
          }
        })
      }
      grid.rowIndices.forEach { addFrom(it, 0) }
      grid.columnIndices.drop(1).forEach { addFrom(numRows - 1, it) }
    }
  }

  fun diagonals(): List<List<T>> = listOf(diagonalDown(), diagonalUp())

  fun diagonalDown(): List<T> {
    check(numRows == numColumns) { "Grid must be a square to have a diagonal." }
    return rowIndices.map { this[it, it] }
  }

  fun diagonalUp(): List<T> {
    check(numRows == numColumns) { "Grid must be a square to have a diagonal." }
    return rowIndices.map { this[numRows - 1 - it, it] }
  }

  override fun equals(other: Any?): Boolean {
    if (other !is Grid<*>) return false
    if (numRows != other.numRows) return false
    if (numColumns != other.numColumns) return false
    return data == other.data
  }

  inline fun first(predicate: (T) -> Boolean): T = data.first(predicate)

  inline fun firstIndexed(predicate: (Index, T) -> Boolean): T =
    this[indices.first { predicate(it, this[it]) }]

  inline fun firstPointed(predicate: (Point, T) -> Boolean): T =
    this[points.first { predicate(it, this[it]) }]

  inline fun forEach(action: (T) -> Unit) = data.forEach(action)

  inline fun forEachIndexed(action: (Index, T) -> Unit) = indices.forEach { action(it, get(it)) }

  inline fun forEachPointed(action: (Point, T) -> Unit) = points.forEach { action(it, get(it)) }

  inline fun forEachNeighbor(index: Index, action: (T) -> Unit) {
    if (index.row - 1 >= 0 && index.row - 1 < numRows && index.column >= 0 && index.column < numColumns) {
      action(this[index.up()])
    }
    if (index.row >= 0 && index.row < numRows && index.column + 1 >= 0 && index.column + 1 < numColumns) {
      action(this[index.right()])
    }
    if (index.row + 1 >= 0 && index.row + 1 < numRows && index.column >= 0 && index.column < numColumns) {
      action(this[index.down()])
    }
    if (index.row >= 0 && index.row < numRows && index.column - 1 >= 0 && index.column - 1 < numColumns) {
      action(this[index.left()])
    }
  }

  inline fun forEachNeighbor(point: Point, action: (T) -> Unit) {
    if (point.row - 1 >= 0 && point.row - 1 < numRows && point.column >= 0 && point.column < numColumns) {
      action(this[point.up()])
    }
    if (point.row >= 0 && point.row < numRows && point.column + 1 >= 0 && point.column + 1 < numColumns) {
      action(this[point.right()])
    }
    if (point.row + 1 >= 0 && point.row + 1 < numRows && point.column >= 0 && point.column < numColumns) {
      action(this[point.down()])
    }
    if (point.row >= 0 && point.row < numRows && point.column - 1 >= 0 && point.column - 1 < numColumns) {
      action(this[point.left()])
    }
  }

  inline fun forEachNeighborIndexed(index: Index, action: (Index, T) -> Unit) {
    if (index.row - 1 >= 0 && index.row - 1 < numRows && index.column >= 0 && index.column < numColumns) {
      val up = index.up()
      action(up, this[up])
    }
    if (index.row >= 0 && index.row < numRows && index.column + 1 >= 0 && index.column + 1 < numColumns) {
      val right = index.right()
      action(right, this[right])
    }
    if (index.row + 1 >= 0 && index.row + 1 < numRows && index.column >= 0 && index.column < numColumns) {
      val down = index.down()
      action(down, this[down])
    }
    if (index.row >= 0 && index.row < numRows && index.column - 1 >= 0 && index.column - 1 < numColumns) {
      val left = index.left()
      action(left, this[left])
    }
  }

  inline fun forEachNeighborPointed(point: Point, action: (Point, T) -> Unit) {
    if (point.row - 1 >= 0 && point.row - 1 < numRows && point.column >= 0 && point.column < numColumns) {
      val up = point.up()
      action(up, this[up])
    }
    if (point.row >= 0 && point.row < numRows && point.column + 1 >= 0 && point.column + 1 < numColumns) {
      val right = point.right()
      action(right, this[right])
    }
    if (point.row + 1 >= 0 && point.row + 1 < numRows && point.column >= 0 && point.column < numColumns) {
      val down = point.down()
      action(down, this[down])
    }
    if (point.row >= 0 && point.row < numRows && point.column - 1 >= 0 && point.column - 1 < numColumns) {
      val left = point.left()
      action(left, this[left])
    }
  }

  inline fun forEachNeighborWrapped(index: Index, action: (T) -> Unit) {
    action(this[index.up().wrappedIn(this)])
    action(this[index.right().wrappedIn(this)])
    action(this[index.down().wrappedIn(this)])
    action(this[index.left().wrappedIn(this)])
  }

  inline fun forEachNeighborWrapped(point: Point, action: (T) -> Unit) {
    action(this[point.up().wrappedIn(this)])
    action(this[point.right().wrappedIn(this)])
    action(this[point.down().wrappedIn(this)])
    action(this[point.left().wrappedIn(this)])
  }

  inline fun forEachNeighborWrappedIndexed(index: Index, action: (Index, T) -> Unit) {
    index.up().wrappedIn(this).let { action(it, this[it]) }
    index.right().wrappedIn(this).let { action(it, this[it]) }
    index.down().wrappedIn(this).let { action(it, this[it]) }
    index.left().wrappedIn(this).let { action(it, this[it]) }
  }

  inline fun forEachNeighborWrappedPointed(point: Point, action: (Point, T) -> Unit) {
    point.up().wrappedIn(this).let { action(it, this[it]) }
    point.right().wrappedIn(this).let { action(it, this[it]) }
    point.down().wrappedIn(this).let { action(it, this[it]) }
    point.left().wrappedIn(this).let { action(it, this[it]) }
  }

  inline fun forEachNeighborWithDiagonals(index: Index, action: (T) -> Unit) {
    if (index.row - 1 >= 0 && index.row - 1 < numRows && index.column >= 0 && index.column < numColumns) {
      action(this[index.up()])
    }
    if (index.row - 1 >= 0 && index.row - 1 < numRows && index.column + 1 >= 0 && index.column + 1 < numColumns) {
      action(this[index.upRight()])
    }
    if (index.row >= 0 && index.row < numRows && index.column + 1 >= 0 && index.column + 1 < numColumns) {
      action(this[index.right()])
    }
    if (index.row + 1 >= 0 && index.row + 1 < numRows && index.column + 1 >= 0 && index.column + 1 < numColumns) {
      action(this[index.downRight()])
    }
    if (index.row + 1 >= 0 && index.row + 1 < numRows && index.column >= 0 && index.column < numColumns) {
      action(this[index.down()])
    }
    if (index.row + 1 >= 0 && index.row + 1 < numRows && index.column - 1 >= 0 && index.column - 1 < numColumns) {
      action(this[index.downLeft()])
    }
    if (index.row >= 0 && index.row < numRows && index.column - 1 >= 0 && index.column - 1 < numColumns) {
      action(this[index.left()])
    }
    if (index.row - 1 >= 0 && index.row - 1 < numRows && index.column - 1 >= 0 && index.column - 1 < numColumns) {
      action(this[index.upLeft()])
    }
  }

  inline fun forEachNeighborWithDiagonals(point: Point, action: (T) -> Unit) {
    if (point.row - 1 >= 0 && point.row - 1 < numRows && point.column >= 0 && point.column < numColumns) {
      action(this[point.up()])
    }
    if (point.row - 1 >= 0 && point.row - 1 < numRows && point.column + 1 >= 0 && point.column + 1 < numColumns) {
      action(this[point.upRight()])
    }
    if (point.row >= 0 && point.row < numRows && point.column + 1 >= 0 && point.column + 1 < numColumns) {
      action(this[point.right()])
    }
    if (point.row + 1 >= 0 && point.row + 1 < numRows && point.column + 1 >= 0 && point.column + 1 < numColumns) {
      action(this[point.downRight()])
    }
    if (point.row + 1 >= 0 && point.row + 1 < numRows && point.column >= 0 && point.column < numColumns) {
      action(this[point.down()])
    }
    if (point.row + 1 >= 0 && point.row + 1 < numRows && point.column - 1 >= 0 && point.column - 1 < numColumns) {
      action(this[point.downLeft()])
    }
    if (point.row >= 0 && point.row < numRows && point.column - 1 >= 0 && point.column - 1 < numColumns) {
      action(this[point.left()])
    }
    if (point.row - 1 >= 0 && point.row - 1 < numRows && point.column - 1 >= 0 && point.column - 1 < numColumns) {
      action(this[point.upLeft()])
    }
  }

  inline fun forEachNeighborWithDiagonalsIndexed(index: Index, action: (Index, T) -> Unit) {
    if (index.row - 1 >= 0 && index.row - 1 < numRows && index.column >= 0 && index.column < numColumns) {
      val up = index.up()
      action(up, this[up])
    }
    if (index.row - 1 >= 0 && index.row - 1 < numRows && index.column + 1 >= 0 && index.column + 1 < numColumns) {
      val upRight = index.upRight()
      action(upRight, this[upRight])
    }
    if (index.row >= 0 && index.row < numRows && index.column + 1 >= 0 && index.column + 1 < numColumns) {
      val right = index.right()
      action(right, this[right])
    }
    if (index.row + 1 >= 0 && index.row + 1 < numRows && index.column + 1 >= 0 && index.column + 1 < numColumns) {
      val downRight = index.downRight()
      action(downRight, this[downRight])
    }
    if (index.row + 1 >= 0 && index.row + 1 < numRows && index.column >= 0 && index.column < numColumns) {
      val down = index.down()
      action(down, this[down])
    }
    if (index.row + 1 >= 0 && index.row + 1 < numRows && index.column - 1 >= 0 && index.column - 1 < numColumns) {
      val downLeft = index.downLeft()
      action(downLeft, this[downLeft])
    }
    if (index.row >= 0 && index.row < numRows && index.column - 1 >= 0 && index.column - 1 < numColumns) {
      val left = index.left()
      action(left, this[left])
    }
    if (index.row - 1 >= 0 && index.row - 1 < numRows && index.column - 1 >= 0 && index.column - 1 < numColumns) {
      val upLeft = index.upLeft()
      action(upLeft, this[upLeft])
    }
  }

  inline fun forEachNeighborWithDiagonalsPointed(point: Point, action: (Point, T) -> Unit) {
    if (point.row - 1 >= 0 && point.row - 1 < numRows && point.column >= 0 && point.column < numColumns) {
      val up = point.up()
      action(up, this[up])
    }
    if (point.row - 1 >= 0 && point.row - 1 < numRows && point.column + 1 >= 0 && point.column + 1 < numColumns) {
      val upRight = point.upRight()
      action(upRight, this[upRight])
    }
    if (point.row >= 0 && point.row < numRows && point.column + 1 >= 0 && point.column + 1 < numColumns) {
      val right = point.right()
      action(right, this[right])
    }
    if (point.row + 1 >= 0 && point.row + 1 < numRows && point.column + 1 >= 0 && point.column + 1 < numColumns) {
      val downRight = point.downRight()
      action(downRight, this[downRight])
    }
    if (point.row + 1 >= 0 && point.row + 1 < numRows && point.column >= 0 && point.column < numColumns) {
      val down = point.down()
      action(down, this[down])
    }
    if (point.row + 1 >= 0 && point.row + 1 < numRows && point.column - 1 >= 0 && point.column - 1 < numColumns) {
      val downLeft = point.downLeft()
      action(downLeft, this[downLeft])
    }
    if (point.row >= 0 && point.row < numRows && point.column - 1 >= 0 && point.column - 1 < numColumns) {
      val left = point.left()
      action(left, this[left])
    }
    if (point.row - 1 >= 0 && point.row - 1 < numRows && point.column - 1 >= 0 && point.column - 1 < numColumns) {
      val upLeft = point.upLeft()
      action(upLeft, this[upLeft])
    }
  }

  inline fun forEachNeighborWithDiagonalsWrapped(index: Index, action: (T) -> Unit) {
    action(this[index.up().wrappedIn(this)])
    action(this[index.upRight().wrappedIn(this)])
    action(this[index.right().wrappedIn(this)])
    action(this[index.downRight().wrappedIn(this)])
    action(this[index.down().wrappedIn(this)])
    action(this[index.downLeft().wrappedIn(this)])
    action(this[index.left().wrappedIn(this)])
    action(this[index.upLeft().wrappedIn(this)])
  }

  inline fun forEachNeighborWithDiagonalsWrapped(point: Point, action: (T) -> Unit) {
    action(this[point.up().wrappedIn(this)])
    action(this[point.upRight().wrappedIn(this)])
    action(this[point.right().wrappedIn(this)])
    action(this[point.downRight().wrappedIn(this)])
    action(this[point.down().wrappedIn(this)])
    action(this[point.downLeft().wrappedIn(this)])
    action(this[point.left().wrappedIn(this)])
    action(this[point.upLeft().wrappedIn(this)])
  }

  inline fun forEachNeighborWithDiagonalsWrappedIndexed(index: Index, action: (Index, T) -> Unit) {
    index.up().wrappedIn(this).let { action(it, this[it]) }
    index.upRight().wrappedIn(this).let { action(it, this[it]) }
    index.right().wrappedIn(this).let { action(it, this[it]) }
    index.downRight().wrappedIn(this).let { action(it, this[it]) }
    index.down().wrappedIn(this).let { action(it, this[it]) }
    index.downLeft().wrappedIn(this).let { action(it, this[it]) }
    index.left().wrappedIn(this).let { action(it, this[it]) }
    index.upLeft().wrappedIn(this).let { action(it, this[it]) }
  }

  inline fun forEachNeighborWithDiagonalsWrappedPointed(point: Point, action: (Point, T) -> Unit) {
    point.up().wrappedIn(this).let { action(it, this[it]) }
    point.upRight().wrappedIn(this).let { action(it, this[it]) }
    point.right().wrappedIn(this).let { action(it, this[it]) }
    point.downRight().wrappedIn(this).let { action(it, this[it]) }
    point.down().wrappedIn(this).let { action(it, this[it]) }
    point.downLeft().wrappedIn(this).let { action(it, this[it]) }
    point.left().wrappedIn(this).let { action(it, this[it]) }
    point.upLeft().wrappedIn(this).let { action(it, this[it]) }
  }

  fun flattenToList(): List<T> = toList()

  fun flipHorizontally() {
    for (row in rowIndices) {
      for (column in 0..(numColumns - 1) / 2) {
        val temp = this[row, column]
        this[row, column] = this[row, numColumns - 1 - column]
        this[row, numColumns - 1 - column] = temp
      }
    }
  }

  fun flippedHorizontally(): Grid<T> {
    return Grid(numRows, numColumns) { (row, column) ->
      this[row, numColumns - 1 - column]
    }
  }

  fun flipVertically() {
    for (row in 0..(numRows - 1) / 2) {
      for (column in columnIndices) {
        val temp = this[row, column]
        this[row, column] = this[numRows - 1 - row, column]
        this[numRows - 1 - row, column] = temp
      }
    }
  }

  fun flippedVertically(): Grid<T> {
    return Grid(numRows, numColumns) { (row, column) ->
      this[numRows - 1 - row, column]
    }
  }

  fun flips(): List<Grid<T>> = listOf(
    copy(),
    flippedHorizontally(),
    flippedVertically(),
    rotatedAround(),
  )

  fun flipsAndRotations(): List<Grid<T>> = listOf(
    copy(),
    rotatedClockwise(),
    rotatedCounterclockwise(),
    rotatedAround(),
    flippedHorizontally(),
    flippedVertically(),
    transposed(),
    rotatedAround().transposed(),
  )

  operator fun get(row: Int, column: Int): T {
    if (row !in rowIndices || column !in columnIndices) {
      throw IndexOutOfBoundsException("($row, $column) out of bounds (numRows=$numRows, numColumns=$numColumns")
    }
    return data[(row * numColumns) + column]
  }

  operator fun get(index: Index): T = get(index.row, index.column)

  operator fun get(point: Point): T = get(point.row, point.column)

  fun getOrNull(row: Int, column: Int): T? {
    return if (row in rowIndices && column in columnIndices) {
      get(row, column)
    } else {
      null
    }
  }

  fun getOrNull(index: Index): T? = getOrNull(index.row, index.column)

  fun getOrNull(point: Point): T? = getOrNull(point.row, point.column)

  fun getOrDefault(row: Int, column: Int, defaultValue: T): T =
    getOrElse(row, column) { defaultValue }

  fun getOrDefault(index: Index, defaultValue: T): T =
    getOrDefault(index.row, index.column, defaultValue)

  fun getOrDefault(point: Point, defaultValue: T): T =
    getOrDefault(point.row, point.column, defaultValue)

  inline fun getOrElse(row: Int, column: Int, defaultValue: (Index) -> T): T {
    return if (row in rowIndices && column in columnIndices) {
      get(row, column)
    } else {
      defaultValue(Index(row, column))
    }
  }

  inline fun getOrElse(index: Index, defaultValue: (Index) -> T): T =
    getOrElse(index.row, index.column, defaultValue)

  inline fun getOrElse(point: Point, defaultValue: (Point) -> T): T =
    getOrElse(point.row, point.column) { (row, column) -> defaultValue(Point(column, row)) }

  fun getWrapped(row: Int, column: Int): T = get(row.mod(numRows), column.mod(numColumns))

  fun getWrapped(index: Index): T = getWrapped(index.row, index.column)

  fun getWrapped(point: Point): T = getWrapped(point.row, point.column)

  fun grow(amount: Int, initialValue: T): Grid<T> = grow(amount) { initialValue }

  fun grow(amount: Int, init: (Index) -> T): Grid<T> = grow(amount, amount, init)

  fun grow(amountRows: Int, amountColumns: Int, initialValue: T): Grid<T> =
    grow(amountRows, amountColumns) { initialValue }

  fun grow(amountRows: Int, amountColumns: Int, init: (Index) -> T): Grid<T> =
    grow(amountRows, amountColumns, amountRows, amountColumns, init)

  fun grow(up: Int = 0, right: Int = 0, down: Int = 0, left: Int = 0, initialValue: T): Grid<T> =
    grow(up, right, down, left) { initialValue }

  fun grow(
    up: Int = 0,
    right: Int = 0,
    down: Int = 0,
    left: Int = 0,
    init: (Index) -> T,
  ): Grid<T> {
    return Grid(numRows + up + down, numColumns + left + right) { (row, column) ->
      val oldIndex = Index(row - up, column - left)
      if (oldIndex in indices) {
        this[oldIndex]
      } else {
        init(oldIndex)
      }
    }
  }

  override fun hashCode(): Int {
    var result = 1
    result = (result * 31) + numRows
    result = (result * 31) + numColumns
    result = (result * 31) + data.hashCode()
    return result
  }

  fun indexOf(element: T): Index = indexOfFirst { it == element }

  fun indexOfFirst(element: T): Index = indexOfFirst { it == element }

  inline fun indexOfFirst(predicate: (T) -> Boolean): Index = indices.first { predicate(this[it]) }

  fun indexOfFirstOrNull(element: T): Index? = indexOfFirstOrNull { it == element }

  inline fun indexOfFirstOrNull(predicate: (T) -> Boolean): Index? =
    indices.firstOrNull { predicate(this[it]) }

  fun lastIndexOf(element: T): Index = indexOfLast { it == element }

  fun indexOfLast(element: T): Index = indexOfLast { it == element }

  inline fun indexOfLast(predicate: (T) -> Boolean): Index = indices.last { predicate(this[it]) }

  fun indexOfLastOrNull(element: T): Index? = indexOfLastOrNull { it == element }

  inline fun indexOfLastOrNull(predicate: (T) -> Boolean): Index? =
    indices.lastOrNull { predicate(this[it]) }

  fun isEmpty(): Boolean = count == 0

  fun isNotEmpty(): Boolean = count != 0

  inline fun last(predicate: (T) -> Boolean): T = data.last(predicate)

  inline fun lastIndexed(predicate: (Index, T) -> Boolean): T =
    this[indices.last { predicate(it, this[it]) }]

  inline fun lastPointed(predicate: (Point, T) -> Boolean): T =
    this[points.last { predicate(it, this[it]) }]

  inline fun <R> map(crossinline transform: (T) -> R): Grid<R> =
    Grid(numRows, numColumns) { transform(this[it]) }

  inline fun <R> mapIndexed(crossinline transform: (Index, T) -> R): Grid<R> =
    Grid(numRows, numColumns) { transform(it, this[it]) }

  inline fun <R> mapPointed(crossinline transform: (Point, T) -> R): Grid<R> =
    Grid(numRows, numColumns) { transform(it.toPointIn(this), this[it]) }

  fun neighbors(index: Index): List<T> = index.neighborsIn(this).map { this[it] }

  fun neighbors(point: Point): List<T> = point.neighborsIn(this).map { this[it] }

  fun neighborsIndexed(index: Index): List<Pair<Index, T>> =
    index.neighborsIn(this).map { it to this[it] }

  fun neighborsPointed(point: Point): List<Pair<Point, T>> =
    point.neighborsIn(this).map { it to this[it] }

  fun neighborsWrapped(index: Index): List<T> =
    index.neighbors().map { it.wrappedIn(this) }.map { this[it] }

  fun neighborsWrapped(point: Point): List<T> =
    point.neighbors().map { it.wrappedIn(this) }.map { this[it] }

  fun neighborsWrappedIndexed(index: Index): List<Pair<Index, T>> =
    index.neighbors().map { it.wrappedIn(this) }.map { it to this[it] }

  fun neighborsWrappedPointed(point: Point): List<Pair<Point, T>> =
    point.neighbors().map { it.wrappedIn(this) }.map { it to this[it] }

  fun neighborsWithDiagonals(index: Index): List<T> =
    index.neighborsWithDiagonalsIn(this).map { this[it] }

  fun neighborsWithDiagonals(point: Point): List<T> =
    point.neighborsWithDiagonalsIn(this).map { this[it] }

  fun neighborsWithDiagonalsIndexed(index: Index): List<Pair<Index, T>> =
    index.neighborsWithDiagonalsIn(this).map { it to this[it] }

  fun neighborsWithDiagonalsPointed(point: Point): List<Pair<Point, T>> =
    point.neighborsWithDiagonalsIn(this).map { it to this[it] }

  fun neighborsWithDiagonalsWrapped(index: Index): List<T> =
    index.neighborsWithDiagonals().map { it.wrappedIn(this) }.map { this[it] }

  fun neighborsWithDiagonalsWrapped(point: Point): List<T> =
    point.neighborsWithDiagonals().map { it.wrappedIn(this) }.map { this[it] }

  fun neighborsWithDiagonalsWrappedIndexed(index: Index): List<Pair<Index, T>> =
    index.neighborsWithDiagonals().map { it.wrappedIn(this) }.map { it to this[it] }

  fun neighborsWithDiagonalsWrappedPointed(point: Point): List<Pair<Point, T>> =
    point.neighborsWithDiagonals().map { it.wrappedIn(this) }.map { it to this[it] }

  fun rows(): List<List<T>> =
    List(numRows) { row -> List(numColumns) { column -> get(row, column) } }

  fun row(row: Int): List<T> {
    if (row !in rowIndices) throw IndexOutOfBoundsException("row")
    return List(numColumns) { column -> get(row, column) }
  }

  fun rowWrapped(row: Int): List<T> = row(row.mod(numRows))

  operator fun set(row: Int, column: Int, value: T): T {
    if (row !in rowIndices || column !in columnIndices) {
      throw IndexOutOfBoundsException("($row, $column) out of bounds (numRows=$numRows, numColumns=$numColumns")
    }
    return value.also { data[(row * numColumns) + column] = value }
  }

  operator fun set(index: Index, value: T): T = set(index.row, index.column, value)

  operator fun set(point: Point, value: T): T = set(point.row, point.column, value)

  fun setWrapped(row: Int, column: Int, value: T): T =
    set(row.mod(numRows), column.mod(numColumns), value)

  fun setWrapped(index: Index, value: T): T = setWrapped(index.row, index.column, value)

  fun setWrapped(point: Point, value: T): T = setWrapped(point.row, point.column, value)

  inline fun single(predicate: (T) -> Boolean): T = data.single(predicate)

  inline fun singleIndexed(predicate: (Index, T) -> Boolean): T =
    this[indices.single { predicate(it, this[it]) }]

  inline fun singlePointed(predicate: (Point, T) -> Boolean): T =
    this[points.single { predicate(it, this[it]) }]

  fun shrink(amount: Int): Grid<T> = shrink(amount, amount)

  fun shrink(amountRows: Int, amountColumns: Int): Grid<T> =
    shrink(amountRows, amountColumns, amountRows, amountColumns)

  fun shrink(up: Int = 0, right: Int = 0, down: Int = 0, left: Int = 0): Grid<T> {
    return Grid(numRows - up - down, numColumns - left - right) { (row, column) ->
      this[row + up, column + left]
    }
  }

  fun swap(aRow: Int, aColumn: Int, bRow: Int, bColumn: Int) {
    this[aRow, aColumn] = this[bRow, bColumn].also { this[bRow, bColumn] = this[aRow, aColumn] }
  }

  fun swap(a: Index, b: Index) = swap(a.row, a.column, b.row, b.column)

  fun swap(a: Point, b: Point) = swap(a.row, a.column, b.row, b.column)

  fun rotateClockwise(times: Int = 1) {
    check(numRows == numColumns) { "Grid must be a square to rotate in-place." }
    when (times.mod(4)) {
      0 -> {}

      1 -> {
        transpose()
        flipHorizontally()
      }

      2 -> {
        flipVertically()
        flipHorizontally()
      }

      3 -> {
        flipHorizontally()
        transpose()
      }
    }
  }

  fun rotatedClockwise(times: Int = 1): Grid<T> {
    return when (times.mod(4)) {
      0 -> copy()

      1 -> Grid(numColumns, numRows) { (row, column) ->
        this[numRows - 1 - column, row]
      }

      2 -> Grid(numRows, numColumns) { (row, column) ->
        this[numRows - 1 - row, numColumns - 1 - column]
      }

      3 -> Grid(numColumns, numRows) { (row, column) ->
        this[column, numColumns - 1 - row]
      }

      else -> fail()
    }
  }

  fun rotateCounterclockwise(times: Int = 1) = rotateClockwise(-times)

  fun rotatedCounterclockwise(times: Int = 1) = rotatedClockwise(-times)

  fun rotateAround() = rotateClockwise(2)

  fun rotatedAround() = rotatedClockwise(2)

  fun rotations(): List<Grid<T>> = (0..3).map { rotatedClockwise(it) }

  fun rotationsAndFlips(): List<Grid<T>> = flipsAndRotations()

  fun subGrid(row: Int, column: Int, numRows: Int, numColumns: Int): Grid<T> {
    return Grid(
      if (numRows < 0) this.numRows else numRows,
      if (numColumns < 0) this.numColumns else numColumns,
    ) { index -> this[row + index.row, column + index.column] }
  }

  fun subGrid(index: Index, numRows: Int, numColumns: Int): Grid<T> =
    subGrid(index.row, index.column, numRows, numColumns)

  fun subGrid(index: Index, size: Index): Grid<T> =
    subGrid(index.row, index.column, size.row, size.column)

  fun subGrid(point: Point, width: Int, height: Int): Grid<T> =
    subGrid(point.row - height + 1, point.column, height, width)

  fun subGrid(point: Point, size: Point): Grid<T> =
    subGrid(point.row - height + 1, point.column, size.y, size.x)

  fun toGrid(): Grid<T> = Grid(numRows, numColumns) { this[it] }

  fun toList(): List<T> = data.toList()

  fun toMutableList(): List<T> = data.toMutableList()

  fun toSet(): Set<T> = data.toSet()

  fun toMutableSet(): Set<T> = data.toMutableSet()

  override fun toString(): String = data.joinToString(",\n", "[\n", "\n]") { "  $it" }

  fun transpose() {
    check(numRows == numColumns) { "Grid must be a square to transpose in-place." }
    for (row in rowIndices) {
      for (column in row + 1..<numColumns) {
        val temp = this[row, column]
        this[row, column] = this[column, row]
        this[column, row] = temp
      }
    }
  }

  fun transposed(): Grid<T> = Grid(numColumns, numRows) { (row, column) -> this[column, row] }

  fun values(): List<T> = toList()

  fun windowed(
    numRows: Int,
    numColumns: Int = numRows,
    rowStep: Int = 1,
    columnStep: Int = rowStep,
    partialWindows: Boolean = false,
  ): Grid<Grid<T>> = windowed(numRows, numColumns, rowStep, columnStep, partialWindows) { it }

  inline fun <R> windowed(
    numRows: Int,
    numColumns: Int = numRows,
    rowStep: Int = 1,
    columnStep: Int = rowStep,
    partialWindows: Boolean = false,
    crossinline transform: (Grid<T>) -> R,
  ): Grid<R> {
    require(numRows > 0) { "numRows must be strictly positive." }
    require(numColumns > 0) { "numColumns must be strictly positive." }
    require(rowStep > 0) { "rowStep must be strictly positive." }
    require(columnStep > 0) { "columnStep must be strictly positive." }
    return Grid(
      if (partialWindows) {
        (this.numRows + rowStep - 1) / rowStep
      } else {
        maxOf((this.numRows - numRows + rowStep) / rowStep, 0)
      },
      if (partialWindows) {
        (this.numColumns + columnStep - 1) / columnStep
      } else {
        maxOf((this.numColumns - numColumns + columnStep) / columnStep, 0)
      },
    ) { index ->
      val baseRow = index.row * rowStep
      val baseColumn = index.column * columnStep
      transform(
        Grid(
          minOf(numRows, this.numRows - baseRow),
          minOf(numColumns, this.numColumns - baseColumn),
        ) { this[baseRow + it.row, baseColumn + it.column] })
    }
  }

  fun withIndex(): List<Pair<Index, T>> = indices.map { it to this[it] }

  fun withPoint(): List<Pair<Point, T>> = points.map { it to this[it] }

  @PublishedApi internal val Point.row: Int
    get() = numRows - 1 - y

  @PublishedApi internal val Point.column: Int
    get() = x
}

fun <T> Grid(size: Index, init: (Index) -> T): Grid<T> = Grid(size.row, size.column, init)

inline fun <T> Grid(size: Point, crossinline init: (Point) -> T): Grid<T> =
  Grid(size.y, size.x) { (row, column) -> init(Point(column, size.y - 1 - row)) }

fun <T> Grid(numRows: Int, numColumns: Int, initialValue: T): Grid<T> =
  Grid(numRows, numColumns) { initialValue }

fun <T> Grid(size: Index, initialValue: T): Grid<T> = Grid(size.row, size.column, initialValue)

fun <T> Grid(size: Point, initialValue: T): Grid<T> = Grid(size.y, size.x, initialValue)

fun <T> Grid(numRows: Int, numColumns: Int, initialValues: Iterable<T>): Grid<T> {
  val list = if (initialValues is List<T>) initialValues else initialValues.toList()
  require(list.size == numRows * numColumns) { "Initial values has incorrect size." }
  return Grid(numRows, numColumns) { (row, column) -> list[(row * numColumns) + column] }
}

fun <T> Grid(size: Index, initialValues: Iterable<T>): Grid<T> =
  Grid(size.row, size.column, initialValues)

fun <T> Grid(size: Point, initialValues: Iterable<T>): Grid<T> = Grid(size.y, size.x, initialValues)

fun <T> Grid(data: List<List<T>>): Grid<T> {
  require(data.isNotEmpty()) { "Data must not be empty." }
  require(data.all { it.size == data.first().size }) { "Data must be rectangular." }
  return Grid(data.size, data.first().size) { (row, column) -> data[row][column] }
}

@JvmName("copyListOfGrid")
fun <T> List<Grid<T>>.copy(): List<Grid<T>> = map { it.toGrid() }

@JvmName("copyListOfListOfGrid")
fun <T> List<List<Grid<T>>>.copy(): List<List<Grid<T>>> = map { it.copy() }

fun <T> emptyGrid(): Grid<T> = Grid(0, 0) { throw AssertionError() }

fun <T> Grid<Grid<T>>.flattenToGrid(): Grid<T> {
  if (isEmpty()) return emptyGrid()

  val numSubRows = get(0, 0).numRows
  check(all { it.numRows == numSubRows })
  val numSubColumns = get(0, 0).numColumns
  check(all { it.numColumns == numSubColumns })

  return Grid(numRows * numSubRows, numColumns * numSubColumns) { (row, column) ->
    this[row / numSubRows, column / numSubColumns][row.mod(numSubRows), column.mod(numSubColumns)]
  }
}

fun Grid<Boolean>.render(on: Char = '█', off: Char = '·'): Unit = println(renderToString(on, off))

fun Grid<Boolean>.renderToString(on: Char = '█', off: Char = '·'): String =
  renderToString { if (it) on else off }

fun Grid<Char>.render(): Unit = println(renderToString())

fun Grid<Char>.renderToString(): String = renderToString { it }

inline fun <T> Grid<T>.render(renderer: (T) -> Char): Unit = println(renderToString(renderer))

inline fun <T> Grid<T>.renderToString(renderer: (T) -> Char): String {
  val grid = this
  return buildString {
    for (row in rowIndices) {
      for (column in columnIndices) {
        append(renderer(grid[row, column]))
      }
      if (row != rowIndices.last) {
        append('\n')
      }
    }
  }
}

fun Grid<Char>.splitByBlankColumns(): List<Grid<Char>> = splitByColumnsOf(' ')

fun <T> Grid<T>.splitByColumnsOf(element: T): List<Grid<T>> = splitByColumnsThat { it == element }

inline fun <T> Grid<T>.splitByColumnsThat(predicate: (T) -> Boolean): List<Grid<T>> {
  val grid = this

  val emptyColumns = listOf(-1) + grid.columns().mapIndexedNotNull { c, values ->
    if (values.all { predicate(it) }) {
      c
    } else {
      null
    }
  } + grid.numColumns

  return emptyColumns.windowed(2) { (a, b) ->
    grid.subGrid(row = 0, column = a + 1, numRows = grid.numRows, numColumns = b - a - 1)
  }
}

fun Grid<Char>.splitByBlankRows(): List<Grid<Char>> = splitByRowsOf(' ')

fun <T> Grid<T>.splitByRowsOf(element: T): List<Grid<T>> = splitByRowsThat { it == element }

inline fun <T> Grid<T>.splitByRowsThat(predicate: (T) -> Boolean): List<Grid<T>> {
  val grid = this

  val emptyRows = listOf(-1) + grid.rows().mapIndexedNotNull { r, values ->
    if (values.all { predicate(it) }) {
      r
    } else {
      null
    }
  } + grid.numRows

  return emptyRows.windowed(2) { (a, b) ->
    grid.subGrid(row = a + 1, column = 0, numRows = b - a - 1, numColumns = grid.numColumns)
  }
}

fun Grid<Char>.splitByBlankRowsAndColumns(): Grid<Grid<Char>> = splitByRowsAndColumnsOf(' ')

fun <T> Grid<T>.splitByRowsAndColumnsOf(element: T): Grid<Grid<T>> =
  splitByRowsAndColumnsThat { it == element }

inline fun <T> Grid<T>.splitByRowsAndColumnsThat(isBlank: (T) -> Boolean): Grid<Grid<T>> {
  val grid = this

  val emptyRows = listOf(-1) + grid.rows().mapIndexedNotNull { r, values ->
    if (values.all { isBlank(it) }) {
      r
    } else {
      null
    }
  } + grid.numRows

  val emptyColumns = listOf(-1) + grid.columns().mapIndexedNotNull { c, values ->
    if (values.all { isBlank(it) }) {
      c
    } else {
      null
    }
  } + grid.numColumns

  val subGridRows = emptyRows.windowed(2)
  val subGridColumns = emptyColumns.windowed(2)

  return Grid(subGridRows.size, subGridColumns.size) { index ->
    val (ra, rb) = subGridRows[index.row]
    val (ca, cb) = subGridColumns[index.column]
    grid.subGrid(row = ra + 1, column = ca + 1, numRows = rb - ra - 1, numColumns = cb - ca - 1)
  }
}
