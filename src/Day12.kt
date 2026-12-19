import aoc.*
import kotlin.time.measureTime

data class Door(val index: Long, val dir: Direction /* up, down, left, right */)
data class Path(val from: Door, val to: Door, val steps: Long)
typealias Expansion = Set<Path>
data class Room(val recursive: CharMatrix, val mundane: CharMatrix, var expansions: List<Expansion>)
typealias Rooms = Map<Char,Room>
data class Way(val pos: Position, val door: Door)
typealias ExpansionsGrid = List<List<Expansion>>

fun main() {

    fun CharMatrix.findMundanePath(from: Position, to: Position): Int? {
        val limits = this.limits()
        val visited = mutableMapOf(from to 0)
        val open = mutableListOf(from)
        while (open.isNotEmpty()) {
            val cur = open.removeFirst()
            orthogonalDirections
                .mapNotNull{ dir -> (cur + dir)
                    .takeIf { pos -> pos in limits && get(pos)=='.' && pos !in visited }
                }
                .forEach { next ->
                    visited[next] = visited(cur) + 1
                    if (next == to) return visited(to)
                    open.addLast(next)
                }
        }
        return null
    }

    fun CharMatrix.getMundaneExpansion(): Expansion = buildSet {
        val m = this@getMundaneExpansion
        val doorways = mapOf (
            Direction.UP to Position(0,m.size/2),
            Direction.RIGHT to Position(m.size/2, m.lastIndex),
            Direction.DOWN to Position(m.lastIndex, m.size/2),
            Direction.LEFT to Position(m.size/2, 0),
        )
        fun Direction.toDoor() = Door(dir = this, index = m.size/2L)
        for (from in doorways.keys)
            for (to in doorways.keys-from) {
                if ( none { [f, t] -> f.dir == to && t.dir == from } ) {
                    m.findMundanePath(doorways(from), doorways(to))?.let { steps ->
                        add(Path(from.toDoor(), to.toDoor(), steps.toLong()))
                    }
                }
            }
    }

    fun Door.adaptTo(row: Int, col: Int, size: Int) = copy(index = when(dir) {
        Direction.UP, Direction.DOWN -> index + col * size
        Direction.LEFT, Direction.RIGHT -> index + row * size
        else -> error("Invalid dir $dir")
    })

    fun Expansion.adaptTo(row: Int, col: Int, size: Int) = buildSet {
        this@adaptTo.forEach { (from, to, steps) ->
            val f = from.adaptTo(row,col,size)
            val t = to.adaptTo(row,col,size)
            add(Path(f,t, steps))
            add(Path(t,f, steps))
        }
    }

    fun Position.borderToDirections(m: Int): List<Direction> = when {
        row == 0 && col == 0 -> [Direction.LEFT, Direction.UP]
        row == 0 && col == m -> [Direction.RIGHT, Direction.UP]
        row == m && col == 0 -> [Direction.LEFT, Direction.DOWN]
        row == m && col == m -> [Direction.RIGHT, Direction.DOWN]
        col == 0 -> [Direction.LEFT]
        col == m -> [Direction.RIGHT]
        row == 0 -> [Direction.UP]
        row == m -> [Direction.DOWN]
        else -> error("No border position $this")
    }

    fun getPaths(grid: ExpansionsGrid, start: Way, targets: Set<Way>): Expansion = buildSet {
        val limits = Limits(grid.size, grid.size)
        val visited = mutableMapOf(start to 0L)
        val open = mutableListOf(start)
        while (open.isNotEmpty()) {
            val cur = open.removeFirst()
            val pos = cur.pos
            val paths = grid[pos.row][pos.col].filter { it.from == cur.door }
            for((val to, val steps) in paths) {
                val cost = visited(cur) + steps
                if (targets.any{ it.pos == pos && it.door == to }) {
                    add(Path(start.door, to, cost))
                    break
                }
                val dir = to.dir
                val np = (pos + dir).takeIf { it.inBounds(limits) } ?: break
                val door = to.copy(dir = dir.reverse)
                val way = Way(np, door).takeIf { it !in visited } ?: break
                visited[way] = cost+1
                open.addLast(way)
            }
        }
    }

    fun CharMatrix.genExpansion(rooms: Rooms, n: Int): Expansion {
        val grid: ExpansionsGrid = List(size){ row -> List(size){ col ->
            rooms(get(row)[col]).expansions[n-1].adaptTo(row,col,size)
        } }
        val ways = limits().allBorderPosition().flatMap { p ->
            val dirs = p.borderToDirections(lastIndex)
            grid[p.row][p.col].filter { it.from.dir in dirs }.map { Way(p,it.from) }
        }.toSet()
        return ways.flatMap { getPaths(grid, it, ways - it) }.toSet()
    }

    context(rooms: Rooms)
    fun addExpansions(n: Int = 8) {
        fun Room.gen(n: Int) {
            for(room in rooms.values)
                if (room.expansions.size < n) room.gen(n-1)
            val expansion = recursive.genExpansion(rooms,n)
            expansions = expansions.plusElement(expansion)
        }
        rooms.getValue('T').gen(n)
    }

    fun Lines.toRooms(): Rooms = splitBy { it.isEmpty() }
        .splitBy { it.isEmpty() }
        .associate { [header, recursive, mundane] ->
            val mundaneMap = mundane.toCharMatrix()
            val name = header.first()[6]
            val expansion0 = mundaneMap.getMundaneExpansion()
            name to Room(recursive.toCharMatrix(), mundaneMap, [expansion0])
        }.apply { addExpansions(8+1) }

    fun part1(rooms: Rooms): Long {
        val paths = rooms('T').expansions.last()
        return paths
            .filter { it.from.dir == Direction.LEFT && it.to.dir == Direction.RIGHT }
            .minOf { it.steps }
    }

    val testInput = readInput("Day12a").toRooms()
    measureTime { check(part1(testInput) == 19472200L) }.println()

    val input = readInput("Day12").toRooms()
    measureTime { part1(input).println() }.println() // 869421737046640
}
