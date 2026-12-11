import aoc.*
import java.util.*
import kotlin.time.measureTime

fun main() {
    typealias Maps = List<CharMatrix>

    fun Lines.toMaps(): Maps =
        splitBy { it.isEmpty() }.map{ it.map{ it.toCharArray()} }

    fun printMap(m: CharMatrix) {
        m.forEach { println(it.joinToString("")) }
    }

    fun Direction.toLetter() = when (this) {
        Direction.UP -> 'U'
        Direction.RIGHT -> 'R'
        Direction.DOWN -> 'D'
        Direction.LEFT -> 'L'
        else -> '?'
    }

    fun CharMatrix.pathOfRobot(start: Position): String {
        val queue = ArrayDeque<Position>()
        val cameFrom = mutableMapOf<Position, Pair<Position, Direction>>()
        val visited = mutableSetOf(start)
        queue.addLast(start)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (direction in orthogonalDirections) {
                val next = current + direction
                if (get(next) !in ".S" || !visited.add(next)) continue

                cameFrom[next] = current to direction
                if (get(next) == 'S') {
                    return buildString {
                        var position = next
                        while (position != start) {
                            val [previous, step] = cameFrom.getValue(position)
                            append(step.toLetter())
                            position = previous
                        }
                        reverse()
                    }
                }
                queue.addLast(next)
            }
        }
        error("No path from $start to a shelter")
    }

    typealias State = List<Position>

    fun CharMatrix.stepsOfRobots(): Int {
        val start = findAll('@').toList()
        val target = findAll('S').toList()
        operator fun State.plus(d: Direction) = map{ p -> (p + d).takeIf { get(it) != '#' } ?: p  }
        fun heuristic(s: State) = s.zip(target).maxOf { [robot, shelter] -> robot manhattan shelter }

        data class Node(val state: State, val steps: Int, val estimate: Int)

        val bestSteps = mutableMapOf(start to 0)
        val open = PriorityQueue<Node>(compareBy { it.estimate })
        open += Node(start, steps = 0, estimate = heuristic(start))

        while (open.isNotEmpty()) {
            val (state, steps) = open.remove()
            if (steps != bestSteps[state]) continue
            if (state == target) return steps

            orthogonalDirections.forEach { dir ->
                val next = state + dir
                if (next != state) {
                    val nextSteps = steps + 1
                    if (nextSteps < (bestSteps[next] ?: Int.MAX_VALUE)) {
                        bestSteps[next] = nextSteps
                        open += Node(next, nextSteps, nextSteps + heuristic(next))
                    }
                }
            }
        }
        error("No path reaches all shelters")
    }

    fun part1(maps: Maps): Long =
        maps.map{ m ->
            m.findAll('@').sumOf { m.pathOfRobot(it).length }.toLong()
        }.reduce(Long::times)

    fun part2(maps: Maps): Long =
        maps.map{ m -> m.stepsOfRobots().toLong() }.reduce(Long::times)

    val testInput = readInput("Day10a").toMaps()
    check(part1(testInput) == 48384L)
    check(part2(testInput) == 21L * 16 * 34)

    val input = readInput("Day10").toMaps()
    measureTime { part1(input).println() }.println() // 43687987200
    println("Part2")
    measureTime { part2(input).println() }.println() // 916164000
}
