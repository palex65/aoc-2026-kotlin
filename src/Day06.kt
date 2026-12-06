import aoc.*
import kotlin.math.sqrt
import kotlin.time.measureTime

fun main() {
    typealias Lights = MutableMap<Int,MutableList<Int>>
    fun Lights.link(from: Int, to: Int) {
        getOrPut(from) { mutableListOf() }.add(to)
        getOrPut(to) { mutableListOf() }.add(from)
    }
    fun List<String>.toLights(): Lights {
        val grid: Lights = mutableMapOf()
        forEach { line ->
            val [left,right] = line.split('-')
            val from = left.toInt()
            right.split(',').forEach { grid.link(from, it.toInt()) }
        }
        return grid
    }
    fun Lights.removePerimeter() {
        filterValues { it.size < 4 }.forEach { [light, links] ->
            links.forEach { link -> getValue(link).remove(light) }
            remove(light)
        }
    }

    fun part1(input: List<String>): Int {
        val grid = input.toLights()
        while(grid.size>1) grid.removePerimeter()
        return grid.entries.first().key
    }

    typealias IntMatrix = List<IntArray>
    fun IntMatrix.positionOf(light: Int): Position {
        for(row in indices) for(col in indices)
            if(get(row)[col] == light) return Position(row, col)
        error("No position found")
    }
    fun IntMatrix.rotate(): IntMatrix  =
        List(size) { IntArray(size) }.apply{
            for(row in indices) for(col in indices) get(col)[size-row-1] = this@rotate[row][col]
        }
    fun Lights.toMatrix(): IntMatrix {
        val side = sqrt(size.toDouble()).toInt()
        val matrix = List(side){ IntArray(side){ -1 } }
        val line = matrix[0]
        line[0] = filterValues { it.size == 2 }.keys.first()
        for(idx in 1..side-2)
            line[idx] = getValue(line[idx - 1]).first { getValue(it).size == 3 && it !in line }
        line[side-1] = getValue(line[side - 2]).first { getValue(it).size == 2 && it !in line }
        val visited = line.toMutableSet()
        for(l in 1..<side)
            matrix[l-1].forEachIndexed { idx, cur ->
                matrix[l][idx] = getValue(cur).first { it !in visited }.also { visited.add(it) }
            }
        return matrix
    }

    fun part2(input: List<String>, p1: Position, p2: Position, id: Int): String {
        var m = input.toLights().toMatrix()
        while( m.positionOf(2) + (p1 - m.positionOf(1)) != p2)
            m = m.rotate()
        val [row, col] = m.positionOf(id) + (p1 - m.positionOf(1))
        return "$row,$col"
    }

    val testInput = readInput("Day06a")
    check(part1(testInput) == 6)
    check(part2(testInput, Position(11,20), Position(10,22), 7) == "12,22")

    val input = readInput("Day06")
    measureTime { part1(input).println() }.println() // 827
    measureTime { part2(input, Position(47,30), Position(29,59), 2026).println() }.println() // 43,36
}
