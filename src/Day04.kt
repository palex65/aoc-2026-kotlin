import aoc.*
import kotlin.time.measureTime

fun main() {
    fun String.isPatternRepeated(size: Int): Boolean {
        val pattern = CharArray(size) { get(it) }
        for (p in size..<length step size) for (i in 0..<size) {
            val c = getOrNull(p+i) ?: break
            val pc = pattern[i]
            if (c == '?' || pc == c) continue
            if (pc == '?') pattern[i] = c
            else return false
        }
        return true
    }

    fun shortestSequence(bar: String): Int =
        (1..bar.length).first { len -> bar.isPatternRepeated(len) }

    fun part1(input: List<String>): Int =
        input.sumOf{ bar -> shortestSequence(bar) }

    fun part2(input: List<String>): Int =
        shortestSequence(input.joinToString(""))

    check(part1(readInput("Day04_test")) == 16)
    check(part2(readInput("Day04_test2")) == 16)

    val input = readInput("Day04")
    measureTime { part1(input).println() }.println() // 7835
    measureTime { part2(input).println() }.println() // 1832
}
