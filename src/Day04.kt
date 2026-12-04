import aoc.*

fun main() {
    fun String.isRepeated(seq: String): Boolean {
        val parts = windowed(seq.length, seq.length, true)
        // Check if fixed colors are compatible with the sequence
        if (parts.any { p -> p.indices.any { i -> p[i]!='?' && seq[i]!='?' && p[i]!=seq[i] } })
            return false
        // Fix the sequence with the fixed colors from the parts
        val s = StringBuilder(seq)
        parts.forEach { p -> p.indices.forEach { i ->
            if (s[i]=='?' && p[i]!='?') s[i] = p[i]
        } }
        // Check if the fixed sequence is compatible with all parts
        return parts.all { p -> p.indices.all { i -> when(s[i]) {
            '?' -> p[i]=='?'
            else -> p[i]==s[i] || p[i]=='?'
        } } }
    }

    fun shortestSequence(bar: String): Int =
        (1..bar.length).first { len -> bar.drop(len).isRepeated(bar.take(len)) }

    fun part1(input: List<String>): Int =
        input.sumOf{ bar -> shortestSequence(bar) }

    fun part2(input: List<String>): Int =
        shortestSequence(input.joinToString(""))

    check(part1(readInput("Day04_test")) == 16)
    check(part2(readInput("Day04_test2")) == 16)

    val input = readInput("Day04")
    part1(input).println() // 7835
    part2(input).println() // 1832
}
