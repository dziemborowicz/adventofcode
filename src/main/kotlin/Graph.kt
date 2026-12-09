fun <T> Grid<T>.connectedSubgraph(
  start: Index,
  includeDiagonals: Boolean = false,
  predicate: (Index, T) -> Boolean = { _, _ -> true },
  areConnected: (Index, T, Index, T) -> Boolean = { _, a, _, b -> a == b },
): Set<Index> {
  val visited = hashSetOf<Index>()
  if (start in visited) return emptySet()
  if (!predicate(start, this[start])) {
    visited += start
    return emptySet()
  }

  val subgraph = hashSetOf<Index>()
  val queue = dequeOf<Index>()

  queue += start
  visited += start
  subgraph += start

  while (queue.isNotEmpty()) {
    val curr = queue.removeFirst()
    val currValue = this[curr]

    val neighbors = if (includeDiagonals) {
      curr.neighborsWithDiagonalsIn(this)
    } else {
      curr.neighborsIn(this)
    }

    for (next in neighbors) {
      if (next in subgraph) continue
      val nextValue = this[next]

      if (predicate(next, nextValue) && areConnected(curr, currValue, next, nextValue)) {
        visited += next
        subgraph += next
        queue += next
      }
    }
  }

  return subgraph
}

fun <T> Grid<T>.connectedSubgraphPoints(
  start: Point,
  includeDiagonals: Boolean = false,
  predicate: (Index, T) -> Boolean = { _, _ -> true },
  areConnected: (Index, T, Index, T) -> Boolean = { _, a, _, b -> a == b },
): Set<Point> = connectedSubgraph(
  start.toIndexIn(this), includeDiagonals, predicate, areConnected
).mapTo(hashSetOf()) { it.toPointIn(this) }

fun <T> Grid<T>.connectedSubgraphs(
  includeDiagonals: Boolean = false,
  predicate: (Index, T) -> Boolean = { _, _ -> true },
  areConnected: (Index, T, Index, T) -> Boolean = { _, a, _, b -> a == b },
): List<Set<Index>> {
  val subgraphs = mutableListOf<Set<Index>>()
  val visited = hashSetOf<Index>()
  for (start in indices) {
    if (start in visited) continue
    if (!predicate(start, this[start])) {
      visited += start
      continue
    }

    val subgraph = hashSetOf<Index>()
    val queue = dequeOf<Index>()

    queue += start
    visited += start
    subgraph += start

    while (queue.isNotEmpty()) {
      val curr = queue.removeFirst()
      val currValue = this[curr]

      val neighbors = if (includeDiagonals) {
        curr.neighborsWithDiagonalsIn(this)
      } else {
        curr.neighborsIn(this)
      }

      for (next in neighbors) {
        if (next in subgraph) continue
        val nextValue = this[next]

        if (predicate(next, nextValue) && areConnected(curr, currValue, next, nextValue)) {
          visited += next
          subgraph += next
          queue += next
        }
      }
    }

    if (subgraph.isNotEmpty()) {
      subgraphs += subgraph
    }
  }
  return subgraphs
}

fun <T> Grid<T>.connectedSubgraphsPoints(
  includeDiagonals: Boolean = false,
  predicate: (Index, T) -> Boolean = { _, _ -> true },
  areConnected: (Index, T, Index, T) -> Boolean = { _, a, _, b -> a == b },
): List<Set<Point>> = connectedSubgraphs(
  includeDiagonals, predicate, areConnected
).map { it.mapTo(hashSetOf()) { it.toPointIn(this) } }
