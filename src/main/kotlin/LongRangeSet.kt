import java.math.BigInteger

class LongRangeSet : MutableSet<Long> {

  private val ranges = sortedSetOf<LongRange>(compareBy({ it.first }, { it.last }))

  override val size: Int
    get() {
      val count = count()
      if (count > Int.MAX_VALUE.toBigInteger()) throw ArithmeticException("Overflow")
      return count.toInt()
    }

  fun copy(): LongRangeSet = LongRangeSet(this)

  fun count(): BigInteger = ranges.sumOf { it.count }

  override fun contains(element: Long): Boolean = containsAll(element..element)

  override fun containsAll(elements: Collection<Long>): Boolean = elements.all { contains(it) }

  fun containsAll(elements: LongRange): Boolean {
    if (elements.isEmpty()) return true
    val candidate = ranges.floor(elements.first..Long.MAX_VALUE) ?: return false
    return candidate.containsAll(elements)
  }

  fun containsAll(elements: Iterable<Long>): Boolean = elements.all { contains(it) }

  @JvmName("containsAllLongRangeIterable")
  fun containsAll(elements: Iterable<LongRange>): Boolean = elements.all { containsAll(it) }

  fun containsAll(elements: LongRangeSet): Boolean = containsAll(elements.ranges)

  fun containsAny(elements: Collection<Long>): Boolean = elements.any { contains(it) }

  fun containsAny(elements: LongRange): Boolean {
    if (elements.isEmpty() || ranges.isEmpty()) return false
    val candidate = ranges.floor(elements.last..Long.MAX_VALUE) ?: return false
    return candidate.containsAny(elements)
  }

  fun containsAny(elements: Iterable<Long>): Boolean = elements.any { contains(it) }

  @JvmName("containsAnyLongRangeIterable")
  fun containsAny(elements: Iterable<LongRange>): Boolean = elements.any { containsAny(it) }

  fun containsAny(elements: LongRangeSet): Boolean = containsAny(elements.ranges)

  override fun isEmpty(): Boolean = ranges.isEmpty()

  override fun iterator(): MutableIterator<Long> {
    val sequence = sequence { ranges.forEach { yieldAll(it) } }.iterator()
    return object : MutableIterator<Long> {
      override fun hasNext(): Boolean = sequence.hasNext()
      override fun next(): Long = sequence.next()
      override fun remove() = throw UnsupportedOperationException()
    }
  }

  fun ranges(): List<LongRange> = ranges.toList()

  override fun add(element: Long): Boolean = addAll(element..element)

  override fun addAll(elements: Collection<Long>): Boolean = elements.map { add(it) }.any { it }

  fun addAll(elements: LongRange): Boolean {
    if (elements.isEmpty()) return false

    val startBound = if (elements.first > Long.MIN_VALUE) elements.first - 1 else Long.MIN_VALUE
    val endBound = if (elements.last < Long.MAX_VALUE) elements.last + 1 else Long.MAX_VALUE

    val fromRange = ranges.floor(startBound..Long.MAX_VALUE)?.takeIf { it.contains(startBound) }
      ?: startBound..Long.MIN_VALUE
    val toRange = endBound..Long.MAX_VALUE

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

  fun addAll(elements: Iterable<Long>): Boolean = elements.map { add(it) }.any { it }

  @JvmName("addAllLongRangeIterable")
  fun addAll(elements: Iterable<LongRange>): Boolean = elements.map { addAll(it) }.any { it }

  fun addAll(elements: LongRangeSet): Boolean = addAll(elements.ranges())

  override fun clear(): Unit = ranges.clear()

  override fun remove(element: Long): Boolean = removeAll(element..element)

  override fun removeAll(elements: Collection<Long>): Boolean =
    elements.map { remove(it) }.any { it }

  fun removeAll(elements: LongRange): Boolean {
    if (elements.isEmpty() || ranges.isEmpty()) return false

    val fromRange =
      ranges.floor(elements.first..Long.MAX_VALUE)?.takeIf { it.contains(elements.first) }
        ?: (elements.first..Long.MIN_VALUE)
    val toRange = elements.last..Long.MAX_VALUE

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

  fun removeAll(elements: Iterable<Long>): Boolean = elements.map { remove(it) }.any { it }

  @JvmName("removeAllLongRangeIterable")
  fun removeAll(elements: Iterable<LongRange>): Boolean = elements.map { removeAll(it) }.any { it }

  fun removeAll(elements: LongRangeSet): Boolean =
    elements.ranges().map { removeAll(it) }.any { it }

  fun retain(element: Long): Boolean = retainAll(LongRangeSet(element))

  override fun retainAll(elements: Collection<Long>): Boolean = retainAll(LongRangeSet(elements))

  fun retainAll(elements: LongRange): Boolean = retainAll(LongRangeSet(elements))

  fun retainAll(elements: Iterable<Long>): Boolean = retainAll(LongRangeSet(elements))

  @JvmName("retainAllLongRangeIterable")
  fun retainAll(elements: Iterable<LongRange>): Boolean = retainAll(LongRangeSet(elements))

  fun retainAll(elements: LongRangeSet): Boolean {
    if (this === elements || ranges.isEmpty()) return false

    if (elements.isEmpty()) {
      ranges.clear()
      return true
    }

    val retainedRanges = mutableListOf<LongRange>()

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
      ranges.add(Long.MIN_VALUE..Long.MAX_VALUE)
      return
    }

    val invertedRanges = ArrayList<LongRange>(ranges.size + 1)
    var currentStart = Long.MIN_VALUE
    for (range in ranges) {
      if (range.first > currentStart) {
        invertedRanges.add(currentStart..<range.first)
      }

      if (range.last == Long.MAX_VALUE) {
        currentStart = Long.MAX_VALUE
        break
      }

      currentStart = range.last + 1
    }

    if (currentStart < Long.MAX_VALUE || ranges.last().last != Long.MAX_VALUE) {
      invertedRanges.add(currentStart..Long.MAX_VALUE)
    }

    ranges.clear()
    ranges.addAll(invertedRanges)
  }

  fun inverted(): LongRangeSet = LongRangeSet(this).also { it.invert() }

  infix fun intersect(other: Long): LongRangeSet = LongRangeSet(this).also { it.retain(other) }

  infix fun intersect(other: Collection<Long>): LongRangeSet =
    LongRangeSet(this).also { it.retainAll(other) }

  infix fun intersect(other: LongRange): LongRangeSet =
    LongRangeSet(this).also { it.retainAll(other) }

  infix fun intersect(other: Iterable<Long>): LongRangeSet =
    LongRangeSet(this).also { it.retainAll(other) }

  @JvmName("intersectLongRangeIterable")
  infix fun intersect(other: Iterable<LongRange>): LongRangeSet =
    LongRangeSet(this).also { it.retainAll(other) }

  infix fun intersect(other: LongRangeSet): LongRangeSet =
    LongRangeSet(this).also { it.retainAll(other) }

  fun max(): Long = ranges.last().last

  fun maxOrNull(): Long? = ranges.lastOrNull()?.last

  fun min(): Long = ranges.first().first

  fun minOrNull(): Long? = ranges.firstOrNull()?.first

  operator fun minusAssign(other: Long) {
    remove(other)
  }

  operator fun minusAssign(other: Collection<Long>) {
    removeAll(other)
  }

  operator fun minusAssign(other: LongRange) {
    removeAll(other)
  }

  operator fun minusAssign(other: Iterable<Long>) {
    removeAll(other)
  }

  @JvmName("minusAssignLongRangeIterable")
  operator fun minusAssign(other: Iterable<LongRange>) {
    removeAll(other)
  }

  operator fun minusAssign(other: LongRangeSet) {
    removeAll(other)
  }

  operator fun minus(other: Long): LongRangeSet = LongRangeSet(this).also { it.remove(other) }

  operator fun minus(other: Collection<Long>): LongRangeSet =
    LongRangeSet(this).also { it.removeAll(other) }

  operator fun minus(other: LongRange): LongRangeSet =
    LongRangeSet(this).also { it.removeAll(other) }

  operator fun minus(other: Iterable<Long>): LongRangeSet =
    LongRangeSet(this).also { it.removeAll(other) }

  @JvmName("minusLongRangeIterable")
  operator fun minus(other: Iterable<LongRange>): LongRangeSet =
    LongRangeSet(this).also { it.removeAll(other) }

  operator fun minus(other: LongRangeSet): LongRangeSet =
    LongRangeSet(this).also { it.removeAll(other) }

  operator fun plusAssign(other: Long) {
    add(other)
  }

  operator fun plusAssign(other: Collection<Long>) {
    addAll(other)
  }

  operator fun plusAssign(other: LongRange) {
    addAll(other)
  }

  operator fun plusAssign(other: Iterable<Long>) {
    addAll(other)
  }

  @JvmName("plusAssignLongRangeIterable")
  operator fun plusAssign(other: Iterable<LongRange>) {
    addAll(other)
  }

  operator fun plusAssign(other: LongRangeSet) {
    addAll(other)
  }

  operator fun plus(other: Long): LongRangeSet = LongRangeSet(this).also { it.add(other) }

  operator fun plus(other: Collection<Long>): LongRangeSet =
    LongRangeSet(this).also { it.addAll(other) }

  operator fun plus(other: LongRange): LongRangeSet = LongRangeSet(this).also { it.addAll(other) }

  operator fun plus(other: Iterable<Long>): LongRangeSet =
    LongRangeSet(this).also { it.addAll(other) }

  @JvmName("plusLongRangeIterable")
  operator fun plus(other: Iterable<LongRange>): LongRangeSet =
    LongRangeSet(this).also { it.addAll(other) }

  operator fun plus(other: LongRangeSet): LongRangeSet =
    LongRangeSet(this).also { it.addAll(other) }

  infix fun subtract(other: Long): LongRangeSet = this - other

  infix fun subtract(other: Collection<Long>): LongRangeSet = this - other

  infix fun subtract(other: LongRange): LongRangeSet = this - other

  infix fun subtract(other: Iterable<Long>): LongRangeSet = this - other

  @JvmName("subtractLongRangeIterable")
  infix fun subtract(other: Iterable<LongRange>): LongRangeSet = this - other

  infix fun subtract(other: LongRangeSet): LongRangeSet = this - other

  infix fun union(other: Long): LongRangeSet = LongRangeSet(this).also { it.add(other) }

  infix fun union(other: Collection<Long>): LongRangeSet =
    LongRangeSet(this).also { it.addAll(other) }

  infix fun union(other: LongRange): LongRangeSet = LongRangeSet(this).also { it.addAll(other) }

  infix fun union(other: Iterable<Long>): LongRangeSet =
    LongRangeSet(this).also { it.addAll(other) }

  @JvmName("unionLongRangeIterable")
  infix fun union(other: Iterable<LongRange>): LongRangeSet =
    LongRangeSet(this).also { it.addAll(other) }

  @JvmName("unionLongRangeSetIterable")
  infix fun union(other: Iterable<LongRangeSet>): LongRangeSet =
    LongRangeSet(this).also { set -> other.forEach { set.addAll(it) } }

  infix fun union(other: LongRangeSet): LongRangeSet = LongRangeSet(this).also { it.addAll(other) }

  override fun equals(other: Any?): Boolean {
    if (other !is LongRangeSet) return false
    return ranges == other.ranges
  }

  override fun hashCode(): Int = ranges.hashCode()

  override fun toString(): String = ranges.toString()
}

fun LongRangeSet(element: Long): LongRangeSet = LongRangeSet().also { it.add(element) }

fun LongRangeSet(elements: Collection<Long>): LongRangeSet =
  LongRangeSet().also { it.addAll(elements) }

fun LongRangeSet(elements: LongRange): LongRangeSet = LongRangeSet().also { it.addAll(elements) }

fun LongRangeSet(elements: Iterable<Long>): LongRangeSet =
  LongRangeSet().also { it.addAll(elements) }

@JvmName("LongRangeSetOfLongRangeIterable")
fun LongRangeSet(elements: Iterable<LongRange>): LongRangeSet =
  LongRangeSet().also { it.addAll(elements) }

@JvmName("LongRangeSetOfLongRangeSetIterable")
fun LongRangeSet(elements: Iterable<LongRangeSet>): LongRangeSet =
  LongRangeSet().also { set -> elements.forEach { set.addAll(it) } }

fun LongRangeSet(elements: LongRangeSet): LongRangeSet = LongRangeSet().also { it.addAll(elements) }

fun Long.toLongRangeSet(): LongRangeSet = LongRangeSet().also { it.add(this) }

fun Collection<Long>.toLongRangeSet(): LongRangeSet = LongRangeSet().also { it.addAll(this) }

fun LongRange.toLongRangeSet(): LongRangeSet = LongRangeSet().also { it.addAll(this) }

fun Iterable<Long>.toLongRangeSet(): LongRangeSet = LongRangeSet().also { it.addAll(this) }

@JvmName("LongRangeIterableToLongRangeSet")
fun Iterable<LongRange>.toLongRangeSet(): LongRangeSet = LongRangeSet().also { it.addAll(this) }

fun LongRangeSet.toLongRangeSet(): LongRangeSet = LongRangeSet().also { it.addAll(this) }

infix fun LongRange.intersect(other: Long): LongRangeSet =
  LongRangeSet(this).also { it.retain(other) }

infix fun LongRange.intersect(other: Collection<Long>): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

infix fun LongRange.intersect(other: Iterable<Long>): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

@JvmName("LongRangeIntersectWithLongRangeIterable")
infix fun LongRange.intersect(other: Iterable<LongRange>): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

infix fun LongRange.intersect(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

infix fun Long.intersect(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

infix fun Collection<Long>.intersect(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

infix fun Iterable<Long>.intersect(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

@JvmName("LongRangeIterableIntersectWithLongRange")
infix fun Iterable<LongRange>.intersect(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

infix fun Long.intersect(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

infix fun Collection<Long>.intersect(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

infix fun Iterable<Long>.intersect(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

@JvmName("LongRangeIterableIntersectWithLongRangeSet")
infix fun Iterable<LongRange>.intersect(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.retainAll(other) }

infix fun LongRange.subtract(other: Long): LongRangeSet =
  LongRangeSet(this).also { it.remove(other) }

infix fun LongRange.subtract(other: Collection<Long>): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

infix fun LongRange.subtract(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

infix fun LongRange.subtract(other: Iterable<Long>): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

@JvmName("LongRangeSubtractLongRangeIterable")
infix fun LongRange.subtract(other: Iterable<LongRange>): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

infix fun LongRange.subtract(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

infix fun Long.subtract(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

infix fun Collection<Long>.subtract(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

infix fun Iterable<Long>.subtract(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

@JvmName("LongRangeIterableSubtractLongRange")
infix fun Iterable<LongRange>.subtract(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

infix fun Long.subtract(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

infix fun Collection<Long>.subtract(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

infix fun Iterable<Long>.subtract(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

@JvmName("LongRangeIterableSubtractLongRangeSet")
infix fun Iterable<LongRange>.subtract(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.removeAll(other) }

infix fun LongRange.union(other: Long): LongRangeSet = LongRangeSet(this).also { it.add(other) }

infix fun LongRange.union(other: Collection<Long>): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

infix fun LongRange.union(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

infix fun LongRange.union(other: Iterable<Long>): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

@JvmName("LongRangeUnionWithLongRangeIterable")
infix fun LongRange.union(other: Iterable<LongRange>): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

infix fun LongRange.union(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

infix fun Long.union(other: LongRange): LongRangeSet = LongRangeSet(this).also { it.addAll(other) }

infix fun Collection<Long>.union(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

infix fun Iterable<Long>.union(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

@JvmName("LongRangeIterableUnionWithLongRange")
infix fun Iterable<LongRange>.union(other: LongRange): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

infix fun Long.union(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

infix fun Collection<Long>.union(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

infix fun Iterable<Long>.union(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

@JvmName("LongRangeIterableUnionWithLongRangeSet")
infix fun Iterable<LongRange>.union(other: LongRangeSet): LongRangeSet =
  LongRangeSet(this).also { it.addAll(other) }

@JvmName("LongRangeIterableUnion")
fun Iterable<LongRange>.union(): LongRangeSet = LongRangeSet(this)

@JvmName("LongRangeSetIterableUnion")
fun Iterable<LongRangeSet>.union(): LongRangeSet = LongRangeSet(this)
