package day05

import aoc.*
import kotlin.time.measureTime

abstract class Button {
    // APPEND, MULTIPLY, DIVIDE, REPLACE, OCTAL, BACKSAPCE
    abstract fun press(display: Int): Int
    open fun canPress(display: Int): Boolean = true
}
data class Append(val digit: Char): Button() {
    override fun press(display: Int) = "$display$digit".toInt()
}
data class Multiply(val value: Int): Button() {
    override fun press(display: Int) = display * value
    override fun canPress(display: Int) = display > 0
}
data class Divide(val value: Int): Button() {
    override fun press(display: Int) = display / value
    override fun canPress(display: Int) = display > 0
}
data object Octal: Button() {
    override fun press(display: Int) = display.toString(8).toInt()
    override fun canPress(display: Int) = display > 0
}
data object BackSpace: Button() {
    override fun press(display: Int) = display/10
    override fun canPress(display: Int) = display > 0
}
data class Replace(val from: Char, val to: Char): Button() {
    override fun press(display: Int) = display.toString().replace(from, to).toInt()
}

fun main() {
    fun List<String>.toButtons(): List<Button> =
        first().split(' ').map{
            val t = it.substringAfter('[').substringBefore(']')
            when{
                t.length == 1 -> Append(t[0])
                t[0] == '*' -> Multiply(t.drop(1).toInt())
                t[0] == '/' -> Divide(t.drop(1).toInt())
                t == "oct" -> Octal
                t == "bksp" -> BackSpace
                t.length == 4 && "->" in t -> Replace(t[0],t[3])
                else -> error("Invalid button $it")
            }
        }

    fun part1(buttons: List<Button>): Int {
        val numbers = mutableSetOf(0)
        fun genNumbers(display: Int, toPress: Int, pressed: List<Button>) {
            buttons.forEach { b ->
                if (b.canPress(display)) {
                    val dspy = b.press(display)
                    numbers.add(dspy)
                    if (toPress > 1) genNumbers(dspy, toPress - 1, pressed + b)
                }
            }
        }
        genNumbers(display = 0, toPress = 3, pressed = emptyList())
        return numbers.sum()
    }

    fun part2(buttons: List<Button>): Int {
        val numbers = mutableSetOf(0)
        fun genNumbers(display: Int, pressed: List<Button>) {
            buttons.forEach { b ->
                if (b.canPress(display)) {
                    val dspy = b.press(display)
                    if (dspy <= 9999 && dspy !in numbers) {
                        numbers.add(dspy)
                        genNumbers(dspy, pressed + b)
                    }
                }
            }
        }
        genNumbers(display = 0, pressed = emptyList())
        return numbers.sum()
    }

    val testInput = readInput("Day05_test").toButtons()
    check(part1(testInput) == 4268)
    check(part2(testInput) == 35332647)

    val input = readInput("Day05").toButtons()
    measureTime { part1(input).println() }.println() // 22644
    measureTime { part2(input).println() }.println() // 39659180
}
