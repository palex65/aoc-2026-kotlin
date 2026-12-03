

fun main() {
    data class Square(val topLeft: Position, val bottomRight: Position)

    fun MutableList<Square>.addSquares(trees: Set<Position>, a: Position, rotate: Int = 0) {
        trees.filter { it.row == a.row+rotate && it.col > a.col }.forEach { b ->
            val delta = b.col - a.col
            val c = Position(a.row+delta, a.col-rotate)
            val d = Position(b.row+delta, b.col-rotate)
            if (c in trees && d in trees) add(Square(a, d))
        }
    }

    fun part1(map: CharMatrix): Int {
        val trees = map.findAll('#')
        return buildList {
            trees.forEach { a -> addSquares(trees, a) }
        }.size
    }

    fun part2(map: CharMatrix): Int {
        val trees = map.findAll('#')
        return buildList {
            trees.forEach { a -> for(r in map.indices) addSquares(trees, a, r) }
        }.size
    }

    check(part1(readInput("Day03_test1").toCharMatrix()) == 5)
    check(part2(readInput("Day03_test2").toCharMatrix()) == 6)

    val input = readInput("Day03").toCharMatrix()
    part1(input).println() // 400
    part2(input).println() // 2228
}
