import aoc.*
import kotlin.time.measureTime

fun main() {
    typealias Operation = (Long) -> Long
    typealias Program = List<Operation>

    fun Lines.toProgram(): Program =
        map{ line ->
            val words = line.split(' ')
            val isAdd = words[3] == "+"
            val isCond = words.size > 5
            val isLess = isCond && words[7]=="<"
            val value = (if (isAdd) words[4] else words[2]).toLong()
            val limit = if (isCond) words[8].toLong() else 0L
            val op: Operation = when {
                isAdd && !isCond  -> { a -> a + value }
                isAdd && isLess   -> { a -> if (a < limit) a + value else a }
                isAdd && !isLess  -> { a -> if (a > limit) a + value else a }
                !isAdd && !isCond -> { a -> value - a }
                !isAdd && isLess  -> { a -> if (a < limit) value - a else a }
                !isAdd && !isLess -> { a -> if (a > limit) value - a else a }
                else -> error("Invalid Operation $line")
            }
            op
        }

    typealias Vals = Set<Long>
    //typealias Vals = List<LongRange>

    typealias Oper = (Vals) -> Vals
    typealias RProgram = List<Oper>

    operator fun Vals.minus(x: Long) = map{ it - x }.toSet()
    operator fun Long.minus(v: Vals) = v.map{ this - it }.toSet()

    fun Vals.less(limit: Long, op: Operation) = buildSet {
        this@less .forEach { v ->
            if (v >= limit) add(v)
            op(v).let { if (it < limit) add(it) }
        }
    }
    fun Vals.greater(limit: Long, op: Operation) = buildSet {
        this@greater .forEach { v ->
            if (v <= limit) add(v)
            op(v).let { if (it > limit) add(it) }
        }
    }
/*
    operator fun Vals.minus(x: Long) = map{ r -> (r.first - x)..(r.last - x) }
    operator fun Long.minus(v: Vals) = v.map{ r -> (this - r.first)..(this - r.last) }

    fun Vals.simplify(): Vals = buildList {
        val sorted = this@simplify.sortedBy{ it.first }
        add( sorted.first() )
        sorted.drop(1).forEach {
            val prev = last()
            if (prev.last+1 == it.first) {
                removeLast()
                add(prev.first..it.last)
            } else add(it)
        }
    }

    fun Vals.less(limit: Long, op: Operation) = buildList {
        this@less.forEach { r ->
            if (r.first>=limit) add(r)
            if (r.first<limit && r.last>=limit) add(limit..r.last)
            val f = op(r.first)
            val l = op(r.last)
            if (f<=l) {
                if (l < limit) add(f..l)
                else if (f < limit) add(f..<limit)
            }
            else {
                if (f<limit) add(l..f)
                else if (l < limit) add(l..<limit)
            }
        }
    }.simplify()

    fun Vals.greater(limit: Long, op: Operation) = buildList {
        this@greater.forEach { r ->
            if (r.last<=limit) add(r)
            if (r.last>limit && r.first<=limit) add(r.first..limit)
            val f = op(r.first)
            val l = op(r.last)
            if (f<=l) {
                if (f > limit) add(f..l)
                else if (l > limit) add((limit+1)..l)
            }
            else {
                if (l > limit) add(l..f)
                else if (f > limit) add((limit+1)..f)
            }
        }
    }.simplify()
*/

    fun Vals.compute(isLess: Boolean, limit: Long, op: Operation) =
        if (isLess) less(limit, op) else greater(limit, op)

    fun Lines.toReverseProgram(): RProgram =
        map{ line ->
            val words = line.split(' ')
            val isAdd = words[3] == "+"
            val isCond = words.size > 5
            val isLess = isCond && words[7]=="<"
            val value = (if (isAdd) words[4] else words[2]).toLong()
            val limit = if (isCond) words[8].toLong() else 0L
            val op: Oper = when {
                isAdd && !isCond  -> { v -> v - value }
                !isAdd && !isCond -> { v -> value - v }
                isAdd  -> { v -> v.compute(isLess, limit) { it - value } }
                !isAdd -> { v -> v.compute(isLess, limit) { value - it } }
                else -> error("Invalid Operation $line")
            }
            op
        }.reversed()


    fun part1(prg: Program): Long {
        var acc = 2026L
        prg.forEach { op -> acc = op(acc) }
        return acc
    }

    fun part2(prg: RProgram): Long {
        var acc = setOf(2026L)
        //var acc = [2026L..2026L]
        prg.forEach { op ->
            acc = op(acc)
        }
        return acc.size.toLong()
        //return acc.sumOf{ it.last-it.first+1L }
    }

    val testInput = readInput("Day11a")
    check(part1(testInput.toProgram()) == 3545L)
    check(part2(testInput.toReverseProgram()) == 40L)

    val input = readInput("Day11")
    measureTime { part1(input.toProgram()).println() }.println() // 114416610143
    measureTime { part2(input.toReverseProgram()).println() }.println() // ????
}
