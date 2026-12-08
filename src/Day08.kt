import aoc.*
import kotlin.math.sqrt
import kotlin.time.measureTime

fun main() {
    data class Input(val seed: String, val start: Int, val len: Int)

    fun List<String>.toInput() = Input(
        seed = get(0).substringAfter("Seed: "),
        start = get(1).substringAfter("Password start: ").toInt(),
        len = get(2).substringAfter("Password length: ").toInt()
    )

    fun part1(input: Input): String = with(input){
        val end = start + len
        val expanded = buildString {
            append(seed)
            var step = 1
            while(length < end) {
                for(from in 2*(step-1) downTo (step-1) )
                    append(get(from))
                step++
            }
        }
        return expanded.substring(start-1,end-1)
    }

    fun part2(input: Input): String = with(input) {
        fun getLetter(idx: Long): Char {
            var i = idx
            while (i >= seed.length) {
                val step = ((1 + sqrt(8.0 * (i - seed.length) + 1)) / 2).toLong() // step of index
                i = 2*(step-1) - i + seed.length + step * (step-1)/2              // source of index
            }
            return seed[i.toInt()]
        }

        val s = 100_000_000_000_000L + start -1
        return buildString {
            for(i in s..<s+len) append(getLetter(i))
        }
    }

    val testInput = readInput("Day08a").toInput()
    check(part1(testInput) == "dceacbed")
    check(part2(testInput) == "edebcaac")

    val input = readInput("Day08").toInput()
    measureTime { part1(input).println() }.println() // dfkhtpfbdhtpvkpf
    measureTime { part2(input).println() }.println() // kfpvdhtpvkbdhtfp
}
