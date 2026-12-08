import aoc.*
import kotlin.time.measureTime


fun main() {
    data class Exp(val args: List<String>, val fx: () -> Position)
    typealias Instructions = MutableMap<String, List<Exp>>

    fun Instructions.canResolve(name: String, eval: Set<String>): Boolean {
        val e = get(name) ?:
            return false
        if (e.first().args.isEmpty())
            return true
        val exps = e.filter{ it.args.all{ it !in eval }}
        if (exps.isEmpty())
            return false
        return exps.any{ it.args.all{ canResolve(it, eval+name) } }
    }

    val eval = mutableSetOf<String>()
    fun Instructions.loc(name: String): Position {
        val e = getValue(name)
        if (name in eval)
            error("Recursive: $name -> $eval")
        val res = e.first().takeIf { it.args.isEmpty() }
        if (res != null) return res.fx()
        val exps = e.filter{ it.args.all{ it !in eval }}
        eval += name
        val exp = if (exps.size == 1) exps.first()
        else {
            println("$name: ${exps.size} paths.")
            if (exps.isEmpty())
                println("Zero?")
            exps.firstOrNull { it.args.all {
                canResolve(it, eval)
            } }
        }
        if (exp == null)
            error("cant resolve $name")
        return exp.fx().also { eval -= name }
    }
    fun Instructions.setFx(name: String, position: Position) {
        set(name, listOf(Exp(emptyList(), { position })))
    }
    fun Instructions.addFx(name: String, args: List<String>, fx: ()-> Position) {
        val lst = getOrDefault(name, listOf())
        if (lst.size == 1 && lst.first().args.isEmpty()) return
        set(name, lst + Exp(args, fx))
    }

    fun Instructions.simplifyBottomUp() {
        while (true) {
            val finals = filterValues { it.any { it.args.isEmpty() } }.keys
            println("Finals: ${finals.size}")
            val reducible = filterValues { it.size > 1 && it.any { it.args.all { it in finals } } }
            if (reducible.isEmpty()) return
            println("Reducible: ${reducible.size}")
            reducible.forEach { [name, list] ->
                setFx(name, list.first { it.args.all { it in finals } }.fx())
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
                    locs.addFx(name, listOf(a), { (locs.loc(a) + o).also { locs.setFx(name,it) }})
                    locs.addFx(a, listOf(name), { (locs.loc(name) - o).also { locs.setFx(a,it) }})
                }
                "between" in desc -> {
                    val [a,b] = desc.substringAfter("between ").split(" and ")
                    locs.addFx(name, listOf(a,b), { (locs.loc(a) between locs.loc(b)).also { locs.setFx(name,it) } })
                    locs.addFx(b, listOf(name,a), { val x = locs.loc(name); (x + (x-locs.loc(a))).also { locs.setFx(b,it) } } )
                    locs.addFx(a, listOf(name,b), { val x = locs.loc(name); (x + (x-locs.loc(b))).also { locs.setFx(a,it) } } )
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

    fun part2(input: List<String>): String {
        val instructions = input.toInstructions()
        instructions.simplify()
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
