import aoc.*
import kotlin.time.measureTime

fun main() {
    typealias Button = (Int) -> Int

    fun List<String>.toButtons(): List<Button> =
        first().split(' ').map{
            val t = it.substringAfter('[').substringBefore(']')
            when {
                t.length==1 -> { val v = t[0]; { d -> "$d$v".toInt() } } // Append
                t[0] == '*' -> { val v = t.drop(1).toInt(); { d -> d * v } }
                t[0] == '/' -> { val v = t.drop(1).toInt(); { d -> d / v } }
                t == "oct"  -> { d -> d.toString(8).toInt() }
                t == "bksp" -> { d -> d/10 }
                "->" in t   -> { val [a,b] = t.split("->"); { d -> d.toString().replace(a, b).toInt() } }
                else -> error("Invalid button $it")
            }
        }

    fun part1(buttons: List<Button>): Int {
        val numbers = mutableSetOf(0)
        fun genNumbers(display: Int, toPress: Int) {
            buttons.forEach { button ->
                val dspy = button(display)
                numbers.add(dspy)
                if (toPress > 1) genNumbers(dspy, toPress - 1)
            }
        }
        genNumbers(display = 0, toPress = 3)
        return numbers.sum()
    }

    fun part2(buttons: List<Button>): Int {
        val numbers = mutableSetOf(0)
        fun genNumbers(display: Int) {
            buttons.forEach { button ->
                val dspy = button(display)
                if (dspy <= 9999 && dspy !in numbers) {
                    numbers.add(dspy)
                    genNumbers(dspy)
                }
            }
        }
        genNumbers(display = 0)
        return numbers.sum()
    }

    val testInput = readInput("Day05_test").toButtons()
    check(part1(testInput) == 4268)
    check(part2(testInput) == 35332647)

    val input = readInput("Day05").toButtons()
    measureTime { part1(input).println() }.println() // 22644
    measureTime { part2(input).println() }.println() // 39659180
}
