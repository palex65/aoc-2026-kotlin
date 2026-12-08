import aoc.*
import kotlin.time.measureTime

fun main() {
    typealias Instructions = MutableMap<String, () -> Position>
    fun Instructions.loc(name: String): Position = getValue(name)()

    fun List<String>.toInstructions(): Instructions {
        val locs: Instructions = mutableMapOf()
        forEach {
            val [name, desc] = it.split(" is ")
            locs[name] = when {
                "at" in desc -> {
                    val pos = desc.substringAfter("at ").toPosition();
                    { pos }
                }
                "from" in desc -> {
                    val [ofs, a] = desc.split(" from ")
                    val o = ofs.toPosition();
                    { (locs.loc(a) + o) .also { locs[name] = { it } } }
                }
                "between" in desc -> {
                    val [a,b] = desc.substringAfter("between ").split(" and ");
                    { (locs.loc(a) between locs.loc(b)) .also { locs[name] = { it } } }
                }
                else -> error("Invalid description $desc")
            }
        }
        return locs
    }

    fun part1(input: List<String>): String {
        val instructions = input.toInstructions()
        val [r,c] = instructions.loc("SHOVEL")
        return "$r,$c"
    }

    val testInput = readInput("Day07a")
    check(part1(testInput) == "10185,13797")

    val input = readInput("Day07")
    measureTime { part1(input).println() }.println() // 18916,12073
}
