class IntRangeSet : MutableSet<Int> {

  private val ranges = sortedSetOf<IntRange>(compareBy({ it.first }, { it.last }))

  override val size: Int
    get() {
      val count = count()
      if (count > Int.MAX_VALUE) throw ArithmeticException("Overflow")
      return count.toInt()
    }

  fun copy(): IntRangeSet = IntRangeSet(this)

  fun count(): Long = ranges.sumOf { it.count }

  override fun contains(element: Int): Boolean = containsAll(element..element)

  override fun containsAll(elements: Collection<Int>): Boolean = elements.all { contains(it) }

  fun containsAll(elements: IntRange): Boolean {
    if (elements.isEmpty()) return true
    val candidate = ranges.floor(elements.first..Int.MAX_VALUE) ?: return false
    return candidate.containsAll(elements)
  }

  fun containsAll(elements: Iterable<Int>): Boolean = elements.all { contains(it) }

  @JvmName("containsAllIntRangeIterable")
  fun containsAll(elements: Iterable<IntRange>): Boolean = elements.all { containsAll(it) }

  fun containsAll(elements: IntRangeSet): Boolean = containsAll(elements.ranges)

  fun containsAny(elements: Collection<Int>): Boolean = elements.any { contains(it) }

  fun containsAny(elements: IntRange): Boolean {
    if (elements.isEmpty() || ranges.isEmpty()) return false
    val candidate = ranges.floor(elements.last..Int.MAX_VALUE) ?: return false
    return candidate.containsAny(elements)
  }

  fun containsAny(elements: Iterable<Int>): Boolean = elements.any { contains(it) }

  @JvmName("containsAnyIntRangeIterable")
  fun containsAny(elements: Iterable<IntRange>): Boolean = elements.any { containsAny(it) }

  fun containsAny(elements: IntRangeSet): Boolean = containsAny(elements.ranges)

  override fun isEmpty(): Boolean = ranges.isEmpty()

  override fun iterator(): MutableIterator<Int> {
    val sequence = sequence { ranges.forEach { yieldAll(it) } }.iterator()
    return object : MutableIterator<Int> {
      override fun hasNext(): Boolean = sequence.hasNext()
      override fun next(): Int = sequence.next()
      override fun remove() = throw UnsupportedOperationException()
    }
  }

  fun ranges(): List<IntRange> = ranges.toList()

  override fun add(element: Int): Boolean = addAll(element..element)

  override fun addAll(elements: Collection<Int>): Boolean = elements.map { add(it) }.any { it }

  fun addAll(elements: IntRange): Boolean {
    if (elements.isEmpty()) return false

    val startBound = if (elements.first > Int.MIN_VALUE) elements.first - 1 else Int.MIN_VALUE
    val endBound = if (elements.last < Int.MAX_VALUE) elements.last + 1 else Int.MAX_VALUE

    val fromRange = ranges.floor(startBound..Int.MAX_VALUE)?.takeIf { it.contains(startBound) }
      ?: startBound..Int.MIN_VALUE
    val toRange = endBound..Int.MAX_VALUE

    val overlappingRanges =
      ranges.subSet(fromRange, /* fromInclusive= */ true, toRange, /* toInclusive= */ true)

    if (overlappingRanges.isEmpty()) {
      ranges.add(elements)
      return true
    }

    if (overlappingRanges.singleOrNull()?.containsAll(elements) == true) {
      return false
    }

    val newFirst = minOf(elements.first, overlappingRanges.first().first)
    val newLast = maxOf(elements.last, overlappingRanges.last().last)
    overlappingRanges.clear()
    ranges.add(newFirst..newLast)
    return true
  }

  fun addAll(elements: Iterable<Int>): Boolean = elements.map { add(it) }.any { it }

  @JvmName("addAllIntRangeIterable")
  fun addAll(elements: Iterable<IntRange>): Boolean = elements.map { addAll(it) }.any { it }

  fun addAll(elements: IntRangeSet): Boolean = addAll(elements.ranges())

  override fun clear(): Unit = ranges.clear()

  override fun remove(element: Int): Boolean = removeAll(element..element)

  override fun removeAll(elements: Collection<Int>): Boolean =
    elements.map { remove(it) }.any { it }

  fun removeAll(elements: IntRange): Boolean {
    if (elements.isEmpty() || ranges.isEmpty()) return false

    val fromRange =
      ranges.floor(elements.first..Int.MAX_VALUE)?.takeIf { it.contains(elements.first) }
        ?: (elements.first..Int.MIN_VALUE)
    val toRange = elements.last..Int.MAX_VALUE

    val overlappingRanges =
      ranges.subSet(fromRange, /* fromInclusive= */ true, toRange, /* toInclusive= */ true)

    if (overlappingRanges.isEmpty()) {
      return false
    }

    val first = overlappingRanges.first()
    val last = overlappingRanges.last()

    val leftRemainder =
      if (first.first < elements.first) first.first..(elements.first - 1) else null
    val rightRemainder = if (last.last > elements.last) (elements.last + 1)..last.last else null

    overlappingRanges.clear()
    if (leftRemainder != null) ranges.add(leftRemainder)
    if (rightRemainder != null) ranges.add(rightRemainder)
    return true
  }

  fun removeAll(elements: Iterable<Int>): Boolean = elements.map { remove(it) }.any { it }

  @JvmName("removeAllIntRangeIterable")
  fun removeAll(elements: Iterable<IntRange>): Boolean = elements.map { removeAll(it) }.any { it }

  fun removeAll(elements: IntRangeSet): Boolean = elements.ranges().map { removeAll(it) }.any { it }

  fun retain(element: Int): Boolean = retainAll(IntRangeSet(element))

  override fun retainAll(elements: Collection<Int>): Boolean = retainAll(IntRangeSet(elements))

  fun retainAll(elements: IntRange): Boolean = retainAll(IntRangeSet(elements))

  fun retainAll(elements: Iterable<Int>): Boolean = retainAll(IntRangeSet(elements))

  @JvmName("retainAllIntRangeIterable")
  fun retainAll(elements: Iterable<IntRange>): Boolean = retainAll(IntRangeSet(elements))

  fun retainAll(elements: IntRangeSet): Boolean {
    if (this === elements || ranges.isEmpty()) return false

    if (elements.isEmpty()) {
      ranges.clear()
      return true
    }

    val retainedRanges = mutableListOf<IntRange>()

    val it1 = ranges.iterator()
    val it2 = elements.ranges.iterator()

    var range1 = it1.next()
    var range2 = it2.next()

    while (true) {
      val start = maxOf(range1.first, range2.first)
      val end = minOf(range1.last, range2.last)
      if (start <= end) {
        retainedRanges.add(start..end)
      }

      if (range1.last < range2.last) {
        if (!it1.hasNext()) break
        range1 = it1.next()
      } else if (range2.last < range1.last) {
        if (!it2.hasNext()) break
        range2 = it2.next()
      } else {
        if (!it1.hasNext() || !it2.hasNext()) break
        range1 = it1.next()
        range2 = it2.next()
      }
    }

    val modified =
      retainedRanges.size != ranges.size || retainedRanges.asSequence().zip(ranges.asSequence())
        .any { (new, old) -> new != old }

    if (!modified) return false

    ranges.clear()
    ranges.addAll(retainedRanges)
    return true
  }

  fun invert() {
    if (ranges.isEmpty()) {
      ranges.add(Int.MIN_VALUE..Int.MAX_VALUE)
      return
    }

    val invertedRanges = ArrayList<IntRange>(ranges.size + 1)
    var currentStart = Int.MIN_VALUE
    for (range in ranges) {
      if (range.first > currentStart) {
        invertedRanges.add(currentStart..<range.first)
      }

      if (range.last == Int.MAX_VALUE) {
        currentStart = Int.MAX_VALUE
        break
      }

      currentStart = range.last + 1
    }

    if (currentStart < Int.MAX_VALUE || ranges.last().last != Int.MAX_VALUE) {
      invertedRanges.add(currentStart..Int.MAX_VALUE)
    }

    ranges.clear()
    ranges.addAll(invertedRanges)
  }

  fun inverted(): IntRangeSet = IntRangeSet(this).also { it.invert() }

  infix fun intersect(other: Int): IntRangeSet = IntRangeSet(this).also { it.retain(other) }

  infix fun intersect(other: Collection<Int>): IntRangeSet =
    IntRangeSet(this).also { it.retainAll(other) }

  infix fun intersect(other: IntRange): IntRangeSet = IntRangeSet(this).also { it.retainAll(other) }

  infix fun intersect(other: Iterable<Int>): IntRangeSet =
    IntRangeSet(this).also { it.retainAll(other) }

  @JvmName("intersectIntRangeIterable")
  infix fun intersect(other: Iterable<IntRange>): IntRangeSet =
    IntRangeSet(this).also { it.retainAll(other) }

  infix fun intersect(other: IntRangeSet): IntRangeSet =
    IntRangeSet(this).also { it.retainAll(other) }

  fun max(): Int = ranges.last().last

  fun maxOrNull(): Int? = ranges.lastOrNull()?.last

  fun min(): Int = ranges.first().first

  fun minOrNull(): Int? = ranges.firstOrNull()?.first

  operator fun minusAssign(other: Int) {
    remove(other)
  }

  operator fun minusAssign(other: Collection<Int>) {
    removeAll(other)
  }

  operator fun minusAssign(other: IntRange) {
    removeAll(other)
  }

  operator fun minusAssign(other: Iterable<Int>) {
    removeAll(other)
  }

  @JvmName("minusAssignIntRangeIterable")
  operator fun minusAssign(other: Iterable<IntRange>) {
    removeAll(other)
  }

  operator fun minusAssign(other: IntRangeSet) {
    removeAll(other)
  }

  operator fun minus(other: Int): IntRangeSet = IntRangeSet(this).also { it.remove(other) }

  operator fun minus(other: Collection<Int>): IntRangeSet =
    IntRangeSet(this).also { it.removeAll(other) }

  operator fun minus(other: IntRange): IntRangeSet = IntRangeSet(this).also { it.removeAll(other) }

  operator fun minus(other: Iterable<Int>): IntRangeSet =
    IntRangeSet(this).also { it.removeAll(other) }

  @JvmName("minusIntRangeIterable")
  operator fun minus(other: Iterable<IntRange>): IntRangeSet =
    IntRangeSet(this).also { it.removeAll(other) }

  operator fun minus(other: IntRangeSet): IntRangeSet =
    IntRangeSet(this).also { it.removeAll(other) }

  operator fun plusAssign(other: Int) {
    add(other)
  }

  operator fun plusAssign(other: Collection<Int>) {
    addAll(other)
  }

  operator fun plusAssign(other: IntRange) {
    addAll(other)
  }

  operator fun plusAssign(other: Iterable<Int>) {
    addAll(other)
  }

  @JvmName("plusAssignIntRangeIterable")
  operator fun plusAssign(other: Iterable<IntRange>) {
    addAll(other)
  }

  operator fun plusAssign(other: IntRangeSet) {
    addAll(other)
  }

  operator fun plus(other: Int): IntRangeSet = IntRangeSet(this).also { it.add(other) }

  operator fun plus(other: Collection<Int>): IntRangeSet =
    IntRangeSet(this).also { it.addAll(other) }

  operator fun plus(other: IntRange): IntRangeSet = IntRangeSet(this).also { it.addAll(other) }

  operator fun plus(other: Iterable<Int>): IntRangeSet = IntRangeSet(this).also { it.addAll(other) }

  @JvmName("plusIntRangeIterable")
  operator fun plus(other: Iterable<IntRange>): IntRangeSet =
    IntRangeSet(this).also { it.addAll(other) }

  operator fun plus(other: IntRangeSet): IntRangeSet = IntRangeSet(this).also { it.addAll(other) }

  infix fun subtract(other: Int): IntRangeSet = this - other

  infix fun subtract(other: Collection<Int>): IntRangeSet = this - other

  infix fun subtract(other: IntRange): IntRangeSet = this - other

  infix fun subtract(other: Iterable<Int>): IntRangeSet = this - other

  @JvmName("subtractIntRangeIterable")
  infix fun subtract(other: Iterable<IntRange>): IntRangeSet = this - other

  infix fun subtract(other: IntRangeSet): IntRangeSet = this - other

  infix fun union(other: Int): IntRangeSet = IntRangeSet(this).also { it.add(other) }

  infix fun union(other: Collection<Int>): IntRangeSet = IntRangeSet(this).also { it.addAll(other) }

  infix fun union(other: IntRange): IntRangeSet = IntRangeSet(this).also { it.addAll(other) }

  infix fun union(other: Iterable<Int>): IntRangeSet = IntRangeSet(this).also { it.addAll(other) }

  @JvmName("unionIntRangeIterable")
  infix fun union(other: Iterable<IntRange>): IntRangeSet =
    IntRangeSet(this).also { it.addAll(other) }

  @JvmName("unionIntRangeSetIterable")
  infix fun union(other: Iterable<IntRangeSet>): IntRangeSet =
    IntRangeSet(this).also { set -> other.forEach { set.addAll(it) } }

  infix fun union(other: IntRangeSet): IntRangeSet = IntRangeSet(this).also { it.addAll(other) }

  override fun equals(other: Any?): Boolean {
    if (other !is IntRangeSet) return false
    return ranges == other.ranges
  }

  override fun hashCode(): Int = ranges.hashCode()

  override fun toString(): String = ranges.toString()
}

fun IntRangeSet(element: Int): IntRangeSet = IntRangeSet().also { it.add(element) }

fun IntRangeSet(elements: Collection<Int>): IntRangeSet = IntRangeSet().also { it.addAll(elements) }

fun IntRangeSet(elements: IntRange): IntRangeSet = IntRangeSet().also { it.addAll(elements) }

fun IntRangeSet(elements: Iterable<Int>): IntRangeSet = IntRangeSet().also { it.addAll(elements) }

@JvmName("IntRangeSetOfIntRangeIterable")
fun IntRangeSet(elements: Iterable<IntRange>): IntRangeSet =
  IntRangeSet().also { it.addAll(elements) }

@JvmName("IntRangeSetOfIntRangeSetIterable")
fun IntRangeSet(elements: Iterable<IntRangeSet>): IntRangeSet =
  IntRangeSet().also { set -> elements.forEach { set.addAll(it) } }

fun IntRangeSet(elements: IntRangeSet): IntRangeSet = IntRangeSet().also { it.addAll(elements) }

fun Int.toIntRangeSet(): IntRangeSet = IntRangeSet().also { it.add(this) }

fun Collection<Int>.toIntRangeSet(): IntRangeSet = IntRangeSet().also { it.addAll(this) }

fun IntRange.toIntRangeSet(): IntRangeSet = IntRangeSet().also { it.addAll(this) }

fun Iterable<Int>.toIntRangeSet(): IntRangeSet = IntRangeSet().also { it.addAll(this) }

@JvmName("IntRangeIterableToIntRangeSet")
fun Iterable<IntRange>.toIntRangeSet(): IntRangeSet = IntRangeSet().also { it.addAll(this) }

fun IntRangeSet.toIntRangeSet(): IntRangeSet = IntRangeSet().also { it.addAll(this) }

infix fun IntRange.intersect(other: Int): IntRangeSet = IntRangeSet(this).also { it.retain(other) }

infix fun IntRange.intersect(other: Collection<Int>): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

infix fun IntRange.intersect(other: Iterable<Int>): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

@JvmName("IntRangeIntersectWithIntRangeIterable")
infix fun IntRange.intersect(other: Iterable<IntRange>): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

infix fun IntRange.intersect(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

infix fun Int.intersect(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

infix fun Collection<Int>.intersect(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

infix fun Iterable<Int>.intersect(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

@JvmName("IntRangeIterableIntersectWithIntRange")
infix fun Iterable<IntRange>.intersect(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

infix fun Int.intersect(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

infix fun Collection<Int>.intersect(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

infix fun Iterable<Int>.intersect(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

@JvmName("IntRangeIterableIntersectWithIntRangeSet")
infix fun Iterable<IntRange>.intersect(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.retainAll(other) }

infix fun IntRange.subtract(other: Int): IntRangeSet = IntRangeSet(this).also { it.remove(other) }

infix fun IntRange.subtract(other: Collection<Int>): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

infix fun IntRange.subtract(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

infix fun IntRange.subtract(other: Iterable<Int>): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

@JvmName("IntRangeSubtractIntRangeIterable")
infix fun IntRange.subtract(other: Iterable<IntRange>): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

infix fun IntRange.subtract(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

infix fun Int.subtract(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

infix fun Collection<Int>.subtract(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

infix fun Iterable<Int>.subtract(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

@JvmName("IntRangeIterableSubtractIntRange")
infix fun Iterable<IntRange>.subtract(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

infix fun Int.subtract(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

infix fun Collection<Int>.subtract(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

infix fun Iterable<Int>.subtract(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

@JvmName("IntRangeIterableSubtractIntRangeSet")
infix fun Iterable<IntRange>.subtract(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.removeAll(other) }

infix fun IntRange.union(other: Int): IntRangeSet = IntRangeSet(this).also { it.add(other) }

infix fun IntRange.union(other: Collection<Int>): IntRangeSet =
  IntRangeSet(this).also { it.addAll(other) }

infix fun IntRange.union(other: IntRange): IntRangeSet = IntRangeSet(this).also { it.addAll(other) }

infix fun IntRange.union(other: Iterable<Int>): IntRangeSet =
  IntRangeSet(this).also { it.addAll(other) }

@JvmName("IntRangeUnionWithIntRangeIterable")
infix fun IntRange.union(other: Iterable<IntRange>): IntRangeSet =
  IntRangeSet(this).also { it.addAll(other) }

infix fun IntRange.union(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.addAll(other) }

infix fun Int.union(other: IntRange): IntRangeSet = IntRangeSet(this).also { it.addAll(other) }

infix fun Collection<Int>.union(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.addAll(other) }

infix fun Iterable<Int>.union(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.addAll(other) }

@JvmName("IntRangeIterableUnionWithIntRange")
infix fun Iterable<IntRange>.union(other: IntRange): IntRangeSet =
  IntRangeSet(this).also { it.addAll(other) }

infix fun Int.union(other: IntRangeSet): IntRangeSet = IntRangeSet(this).also { it.addAll(other) }

infix fun Collection<Int>.union(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.addAll(other) }

infix fun Iterable<Int>.union(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.addAll(other) }

@JvmName("IntRangeIterableUnionWithIntRangeSet")
infix fun Iterable<IntRange>.union(other: IntRangeSet): IntRangeSet =
  IntRangeSet(this).also { it.addAll(other) }

@JvmName("IntRangeIterableUnion")
fun Iterable<IntRange>.union(): IntRangeSet = IntRangeSet(this)

@JvmName("IntRangeSetIterableUnion")
fun Iterable<IntRangeSet>.union(): IntRangeSet = IntRangeSet(this)
