import aoc.*
import java.util.PriorityQueue
import kotlin.comparisons.compareBy
import kotlin.time.measureTime

data class Door(val index: Long, val dir: Direction)
data class Path(val from: Door, val to: Door, val steps: Long)
data class Expansion(val n :Int, val paths: List<Path>)
data class Room(val recursive: CharMatrix, val mundane: CharMatrix, var expansions: List<Expansion>)
typealias Rooms = Map<Char,Room>

fun main() {

    fun CharMatrix.findMundanePath(from: Position, to: Position): Int? {
        val limits = limits()
        val visited = mutableMapOf(from to 0)
        val open = mutableListOf(from)
        while (open.isNotEmpty()) {
            val cur = open.removeFirst()
            orthogonalDirections.map { cur + it }
                .filter{ it in limits && get(it)=='.' && it !in visited }
                .forEach { next ->
                    visited[next] = visited.getValue(cur) + 1
                    if (next == to) return visited.getValue(to)
                    open.addLast(next)
                }
        }
        return null
    }

    fun CharMatrix.getMundaneExpansion() = buildList<Path> {
        val m = this@getMundaneExpansion
        val doors = [
            Direction.UP to Position(0,m.size/2),
            Direction.RIGHT to Position(m.size/2, m.lastIndex),
            Direction.DOWN to Position(m.lastIndex, m.size/2),
            Direction.LEFT to Position(m.size/2, 0),
        ].toMap()
        fun Direction.toDoor() = Door(dir = this, index = m.size/2L)
        for (from in doors.keys)
            doors.keys
                .filter { it!=from && none{ [f, t] -> f.dir==it && t.dir==from }}
                .forEach { to ->
                    m.findMundanePath(doors.getValue(from), doors.getValue(to))?.let { steps ->
                        add(Path(from.toDoor(), to.toDoor(), steps.toLong()))
                    }
            }
    }

    fun Door.adaptTo(row: Int, col: Int, size: Int) = copy(index = when(dir) {
        Direction.UP, Direction.DOWN -> index + col * size
        Direction.LEFT, Direction.RIGHT -> index + row * size
        else -> error("Invalid dir $dir")
    })

    fun List<Path>.adaptTo(row: Int, col: Int, size: Int) = buildSet {
        this@adaptTo.forEach { (from, to, steps) ->
            val f = from.adaptTo(row,col,size)
            val t = to.adaptTo(row,col,size)
            add(Path(f,t, steps))
            add(Path(t,f, steps))
        }
    }.toList()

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

    data class Way(val pos: Position, val door: Door)
    typealias ExpansionsGrid = List<List<List<Path>>>

    fun ExpansionsGrid.getPaths(start: Way, to: Set<Way>): List<Path> {
        val limits = Limits(size,size)
        val result = mutableListOf<Path>()
        val visited = mutableMapOf(start to 0L)
        data class Node(val state: Way, val cost: Long)
        val open = PriorityQueue<Node>(compareBy{ it.cost })
        open.add(Node(start, 0L))
        while (open.isNotEmpty()) {
            val [cur, cost] = open.remove()
            val pos = cur.pos
            val paths = get(pos.row)[pos.col].filter { it.from == cur.door }
            paths.forEach { path ->
                val steps = cost + path.steps
                val dir = path.to.dir
                val target = to.firstOrNull { it.pos == pos && it.door == path.to }
                if (target != null)
                    result.add( Path(start.door, target.door, steps))
                else {
                    val np = (pos + dir).takeIf { it.inBounds(limits) } ?: return@forEach
                    val door = path.to.copy(dir = dir.reverse)
                    val way = Way(np, door).takeIf { it !in visited } ?: return@forEach
                    visited[way] = steps+1
                    open.add(Node(way, steps+1))
                }
            }
        }
        return result
    }

    fun CharMatrix.genExpansion(rooms: Rooms, n: Int): Expansion {
        val paths = mutableListOf<Path>()
        val grid: ExpansionsGrid = List(size){ row -> List(size){ col ->
            rooms.getValue(get(row)[col]).expansions[n-1].paths.adaptTo(row,col,size)
        } }
        val ways = buildSet {
            limits().allBorderPosition().forEach { p ->
                val dirs = p.borderToDirections(lastIndex)
                addAll(grid[p.row][p.col].filter { it.from.dir in dirs }.map { Way(p,it.from) })
            }
        }
        ways.forEach { from ->
            paths.addAll( grid.getPaths(from, ways - from) )
        }
        return Expansion(n,paths)
    }

    fun Rooms.addExpansions(n: Int = 8) {
        fun Room.gen(n: Int) {
            keys.forEach { name ->
                val room = getValue(name)
                if (room.expansions.size < n)
                    room.gen(n-1)
            }
            expansions += recursive.genExpansion(this@addExpansions, n)
        }
        getValue('T').gen(n)
    }

    fun Lines.toRooms(): Rooms = splitBy { it.isEmpty() }
        .splitBy { it.isEmpty() }
        .associate { [header, recursive, mundane] ->
            val mundaneMap = mundane.toCharMatrix()
            val name = header.first()[6]
            name to Room(
                recursive.toCharMatrix(),
                mundaneMap,
                listOf(Expansion(0,mundaneMap.getMundaneExpansion()))
            )
        }.apply { addExpansions(8+1) }

    fun part1(rooms: Rooms): Long {
        val paths = rooms.getValue('T').expansions[8+1].paths
        return paths
            .filter { it.from.dir == Direction.LEFT && it.to.dir == Direction.RIGHT }
            .minOf { it.steps }
    }

    val testInput = readInput("Day12a").toRooms()
    measureTime { check(part1(testInput) == 19472200L) }.println()

    val input = readInput("Day12").toRooms()
    measureTime { part1(input).println() }.println() // 869421737046640
}
