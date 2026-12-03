import aoc.*

fun main() {
    val way = "roygbv"
    fun way(pos: Int) = way[pos % way.length]

    fun part1(program: String): Int {
        var pos = 1
        program.forEach {
            while (way(pos) != it) pos++
            pos++
        }
        return pos-1
    }

    fun distance(pos: Int, color: Char): Int {
        var i = pos+1
        while( way(i) != color) i++
        return i - pos
    }
    fun part2(program: String): Int {
        val instructions = IntArray(way.length)
        program.forEach { instructions[way.indexOf(it)]++ }
        var pos = 0
        repeat(program.length) {
            val distances = instructions.mapIndexed { idx, ctr ->
                if (ctr == 0) 0 else distance(pos, way(idx))
            }
            val indexOfMax = distances.indexOf(distances.maxOrNull() ?: 0)
            pos += distances[indexOfMax]
            instructions[indexOfMax]--
        }
        return pos
    }

    val testInput = readInput("Day02_test1").first()
    check(part1(testInput) == 16)
    val testInput2 = readInput("Day02_test2").first()
    check(part2(testInput2) == 32)

    val input = readInput("Day02").first()
    part1(input).println() // 3529
    part2(input).println() // 5815
}
