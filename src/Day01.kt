import aoc.*

fun main() {
    fun List<String>.toValuesSortedByOccurrence() =
        map{ it.toInt() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }

    fun List<Int>.multiply() =
        fold(1) { prod, id -> prod * id }

    fun part1(input: List<Int>): Int = input.take(3).multiply()

    fun part2(input: List<Int>): Int = input.takeLast(3).multiply()

    val testInput = readInput("Day01_test").toValuesSortedByOccurrence()
    check(part1(testInput) == 186276)
    check(part2(testInput) == 193050)

    val input = readInput("Day01").toValuesSortedByOccurrence()
    part1(input).println() // 399060480
    part2(input).println() // 539944710
}
