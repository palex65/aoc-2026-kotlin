package day07

import aoc.*
import kotlin.time.measureTime

typealias Instructions = MutableMap<String, List<Exp>>

sealed class Exp(val args: List<String>, val fx: (Instructions) -> Position)
data class At(val position: Position)
    :Exp([],{ position })
data class Offset(val from: String, val offset: Position)
    : Exp([from], { i -> i.loc(from) + offset })
data class Between(val a: String, val b: String)
    : Exp([a,b], {i -> i.loc(a) between i.loc(b)})
data class Same(val other: String)
    : Exp([other],{ i -> i.loc(other) })
data class Offset2(val m: String, val d: String)
    : Exp([m,d], { i -> val x = i.loc(m); x + (x - i.loc(d))})

val eval = mutableSetOf<String>()
fun Instructions.loc(name: String): Position {
    val e = getValue(name)
    if (name in eval)
        error("Recursive: $name -> $eval")
    val res = e.first().takeIf { it is At }
    if (res != null) return res.fx(this)
    val exps = e.filter{ it.args.all{ it !in eval }}
    eval += name
    val exp = if (exps.size == 1) exps.first()
    else {
        println("$name: ${exps.size} paths.")
        if (exps.isEmpty())
            println("Zero?")
        exps.firstOrNull { it.args.all { canResolve(it, eval) } }
    }
    if (exp == null)
        error("cant resolve $name")
    return exp.fx(this).also { eval -= name }
}

fun Instructions.canResolve(name: String, eval: Set<String>): Boolean {
    val e = get(name) ?: return false
    if (e.first() is At) return true
    val exps = e.filter{ it.args.all{ it !in eval }}
    return exps.any{ it.args.all{ canResolve(it, eval+name) } }
}

fun Instructions.setFx(name: String, position: Position) {
    set(name, listOf(At(position)))
}
fun Instructions.addFx(name: String, exp: Exp) {
    val lst = getOrDefault(name, listOf())
    if (lst.size == 1 && lst.first() is At) return
    if (lst.any { it == exp })
        return
    set(name, lst + exp)
}

fun Instructions.simplifyBottomUp() {
    while (true) {
        val finals = filterValues { it.any { it.args.isEmpty() } }.keys
        println("Finals: ${finals.size}")
        val reducible = filterValues { it.size > 1 && it.any { it.args.all { it in finals } } }
        if (reducible.isEmpty()) return
        println("Reducible: ${reducible.size}")
        reducible.forEach { [name, list] ->
            setFx(name, list.first { it.args.all { it in finals } }.fx(this))
        }
    }
}
fun Instructions.simplify() {
    simplifyBottomUp()
    while (true) {
        val solvable = filterValues { it.all { it.args.isNotEmpty() } }.keys.filter { canResolve(it, emptySet()) }
        if (solvable.isEmpty()) return
        println("Solvable: ${solvable.size}")
        solvable.forEach { name ->
            setFx(name,loc(name))
        }
        simplifyBottomUp()
    }
}

fun List<String>.toInstructions(): Instructions {
    val locs: Instructions = mutableMapOf()
    forEach {
        val [name, desc] = it.split(" is ")
        when {
            "at" in desc ->
                locs.setFx(name, desc.substringAfter("at ").toPosition())
            "from" in desc -> {
                val [ofs, a] = desc.split(" from ")
                val o = ofs.toPosition()
                locs.addFx(name, Offset(a,o))
                locs.addFx(a, Offset(name,-o))
            }
            "between" in desc -> {
                val [a,b] = desc.substringAfter("between ").split(" and ")
                locs.addFx(name, Between(a,b))
                locs.addFx(b, Offset2(name,a))
                locs.addFx(a, Offset2(name,b))
            }
            else -> error("Invalid description $desc")
        }
    }
    val between = locs.mapNotNull { [name, exps] ->
        val exp = exps.firstOrNull { it is Between } ?: return@mapNotNull null
        (name to exp as Between)
    }
    between.forEach { [name, exp] ->
        val [a, b] = exp.args
        between.filter { [n, e] ->
            val [x, y] = e.args
            name != n && (a == x && b == y) || (a == y && b == x)
        }.forEach { [n,_] ->
            locs.addFx(name, Same(n))
        }
        between.filter { [n, e] ->
            val [x, y] = e.args
            name == n && exp.args != e.args
                    && (a == x || a == y || b == x || b == y)
        }.forEach { [n,e] ->
            val args = (e.args + exp.args).distinct()
            locs.addFx(args[0], Same(args[1]))
        }
    }
    return locs
}

fun main() {
    fun part1(input: List<String>): String {
        val instructions = input.toInstructions()
        val [r,c] = instructions.loc("SHOVEL")
        return "$r,$c"
    }

    fun part2(input: List<String>): String {
        val instructions = input.toInstructions()
        //instructions.simplify()
        val [r,c] = instructions.loc("X")
        return "$r,$c"
    }

    val testInput = readInput("Day07a")
    check(part1(testInput) == "10185,13797")
    //check(part2(testInput) == 0)

    val input = readInput("Day07")
    measureTime { part1(input).println() }.println() // 18916,12073
    measureTime { part2(input).println() }.println() // ????
}
