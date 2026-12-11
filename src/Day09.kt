import aoc.*
import kotlin.time.measureTime

fun main() {
    typealias Board = CharMatrix
    fun Lines.toBoard() = toCharMatrix()
    fun Board.println() {
        forEach { row -> println(row.joinToString("") { it.toString() }) }
    }

    fun Board.dirCanLinkOf(p: Position): List<Direction> =
        if (!p.inBounds(limits())) []
        else when(get(p)) {
            '#' -> []
            '.' -> orthogonalDirections
            '|' -> [Direction.UP, Direction.DOWN]
            '-' -> [Direction.LEFT, Direction.RIGHT]
            'F' -> [Direction.DOWN, Direction.RIGHT]
            '7' -> [Direction.DOWN, Direction.LEFT]
            'L' -> [Direction.UP, Direction.RIGHT]
            'J' -> [Direction.UP, Direction.LEFT]
            else -> throw Exception("Invalid tile")
        }
    fun Board.dirLinkedOf(p: Position): List<Direction> =
        dirCanLinkOf(p).let{ if (it == orthogonalDirections) [] else it }

    fun Board.deduce(): Board {
        val res: Board = this.copyOf()
        var damagesCount = Int.MAX_VALUE
        var damages: Set<Position>

        fun fillDamages(getLinks: Board.(Position)->List<Direction>): Boolean {
            damages = res.findAll('.')
            if (damages.size == damagesCount) return false
            damagesCount = damages.size
            damages.forEach { p ->
                val dirs = orthogonalDirections.map { it.reverse in res.getLinks(p + it) }
                val fix = when (dirs.joinToString("") { if (it) "*" else " " }) {
                    "**  " -> 'L'
                    " ** " -> 'F'
                    "  **" -> '7'
                    "*  *" -> 'J'
                    "* * " -> '|'
                    " * *" -> '-'
                    else -> null
                }
                fix?.let { res[p] = it }
            }
            return true
        }
        do {
            if (!fillDamages(Board::dirCanLinkOf)) break
        }while(fillDamages(Board::dirLinkedOf))
        return res
    }

    fun Board.printTime(): Long =
        limits().allPositions().sumOf { p ->
            val base = when (this[p]) {
                '|' -> 2
                '-' -> 3
                'F' -> 5
                '7' -> 7
                'L' -> 11
                'J' -> 13
                else -> 0
            }
            val factor = 1L + p.row + 1000 * p.col
            base * factor
        }

    fun part1(board: Board): Long =
        board.deduce().printTime()

    fun part2(board: Board): Long {
       return 0
    }

    val testInput1 = readInput("Day09a").toBoard()
    val testOutput1 = readInput("Day09af").toBoard()
    check(testInput1.deduce().isEqualTo(testOutput1))
    check(part1(testInput1) == 290521L)
    val testInput2 = readInput("Day09b").toBoard()
    val testOutput2 = readInput("Day09bf").toBoard()
    check(testInput2.deduce().isEqualTo(testOutput2))
    check(part1(testInput2) == 1853455L)
    check(part2(testInput1) == 0L)

    val input = readInput("Day09").toCharMatrix()
    measureTime { part1(input).println() }.println() // 8027335701
    measureTime { part2(input).println() }.println() // ????
}
