import aoc.CharMatrix
import aoc.Position
import aoc.findAll
import aoc.println
import aoc.readInput
import aoc.toCharMatrix


fun main() {
    typealias Trees = Set<Position>

    fun Trees.squaresOf(topLeft: Position, rotate: Int = 0): Int =
        count { (row, col) -> // topRight
            row == topLeft.row+rotate && col > topLeft.col
                && Position(topLeft.row + (col - topLeft.col), topLeft.col - rotate) in this // bottomLeft
                && Position(row + (col - topLeft.col), col - rotate) in this // bottomRight
        }

    fun part1(map: CharMatrix): Int = with(map.findAll('#')) {
        sumOf { a -> squaresOf(a, rotate = 0) }
    }

    fun part2(map: CharMatrix): Int = with(map.findAll('#')) {
        sumOf { a -> map.indices.sumOf { squaresOf(a, rotate = it) } }
    }

    check(part1(readInput("Day03_test1").toCharMatrix()) == 5)
    check(part2(readInput("Day03_test2").toCharMatrix()) == 6)

    val input = readInput("Day03").toCharMatrix()
    part1(input).println() // 400
    part2(input).println() // 2228
}
