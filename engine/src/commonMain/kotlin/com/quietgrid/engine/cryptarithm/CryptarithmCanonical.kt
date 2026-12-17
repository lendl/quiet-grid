package com.quietgrid.engine.cryptarithm

const val CRYPTARITHM_CANONICAL_COMBINATION_CAP = 5040

data class CryptarithmCanonicalForm(val key: String, val equations: List<String>, val renaming: Map<Char, Char>)

fun cryptarithmCanonicalForm(entry: CryptarithmPuzzleEntry): CryptarithmCanonicalForm =
    if (entry.isGrid) gridCanonicalForm(entry.grid) else linesCanonicalForm(entry.equations())

fun cryptarithmDedupKey(entry: CryptarithmPuzzleEntry): String = cryptarithmCanonicalForm(entry).key

fun CryptarithmCanonicalForm.puzzle(entry: CryptarithmPuzzleEntry): CryptarithmPuzzle = CryptarithmPuzzle(
    equations.map(::parseCryptarithmEquation),
    entry.givens.toCharDigits().mapKeys { renaming[it.key] ?: it.key },
)

private fun compact(text: String): String = text.filterNot { it == ' ' }

private fun firstAppearanceRenaming(text: String): Map<Char, Char> {
    val renaming = LinkedHashMap<Char, Char>()
    for (c in text) if (c in 'A'..'Z' && c !in renaming) renaming[c] = 'A' + renaming.size
    return renaming
}

private fun renamed(text: String, renaming: Map<Char, Char>): String = text.map { renaming[it] ?: it }.joinToString("")

private fun shape(expression: CryptarithmExpression): String {
    val text = compact(formatCryptarithmExpression(expression))
    return renamed(text, firstAppearanceRenaming(text))
}

internal fun chainOperands(expression: CryptarithmExpression, operator: CryptarithmOperator): List<CryptarithmExpression> =
    if (expression is CryptarithmExpression.Binary && expression.operator == operator) {
        chainOperands(expression.left, operator) + chainOperands(expression.right, operator)
    } else {
        listOf(expression)
    }

private fun <T> permutations(items: List<T>): List<List<T>> {
    if (items.size <= 1) return listOf(items)
    val result = mutableListOf<List<T>>()
    for (i in items.indices) {
        val rest = items.subList(0, i) + items.subList(i + 1, items.size)
        for (tail in permutations(rest)) {
            result += listOf(items[i]) + tail
            if (result.size >= CRYPTARITHM_CANONICAL_COMBINATION_CAP) return result
        }
    }
    return result
}

private fun <T> product(choices: List<List<T>>): List<List<T>> {
    var result = listOf(emptyList<T>())
    for (options in choices) {
        val next = mutableListOf<List<T>>()
        loop@ for (prefix in result) {
            for (option in options) {
                next += prefix + listOf(option)
                if (next.size >= CRYPTARITHM_CANONICAL_COMBINATION_CAP) break@loop
            }
        }
        result = next
    }
    return result
}

private fun <T> orderedByShape(items: List<T>, shapeOf: (T) -> String): List<List<T>> {
    val sorted = items.sortedBy(shapeOf)
    val groups = mutableListOf<MutableList<T>>()
    for (item in sorted) {
        val last = groups.lastOrNull()
        if (last != null && shapeOf(last.first()) == shapeOf(item)) last += item else groups += mutableListOf(item)
    }
    return product(groups.map(::permutations)).map { it.flatten() }
}

private fun expressionVariants(expression: CryptarithmExpression): List<CryptarithmExpression> = when (expression) {
    is CryptarithmExpression.Word -> listOf(expression)
    is CryptarithmExpression.Root -> expressionVariants(expression.inner).map { CryptarithmExpression.Root(it) }
    is CryptarithmExpression.Binary -> {
        val operator = expression.operator
        if (operator == CryptarithmOperator.PLUS || operator == CryptarithmOperator.TIMES) {
            val operands = chainOperands(expression, operator).map { operand ->
                val variants = expressionVariants(operand)
                variants to variants.minOf(::shape)
            }
            orderedByShape(operands) { it.second }
                .flatMap { order -> product(order.map { it.first }) }
                .take(CRYPTARITHM_CANONICAL_COMBINATION_CAP)
                .map { chosen -> chosen.reduce { acc, next -> CryptarithmExpression.Binary(operator, acc, next) } }
        } else {
            product(listOf(expressionVariants(expression.left), expressionVariants(expression.right)))
                .map { (left, right) -> CryptarithmExpression.Binary(operator, left, right) }
        }
    }
}

private class EquationOptions(val variants: List<CryptarithmEquation>) {
    val shape: String = variants.minOf { shape(it.left) + "=" + shape(it.right) }
}

private fun equationOptions(equation: CryptarithmEquation): EquationOptions {
    val left = expressionVariants(equation.left)
    val right = expressionVariants(equation.right)
    val leftShape = left.minOf(::shape)
    val rightShape = right.minOf(::shape)
    val variants = mutableListOf<CryptarithmEquation>()
    for (l in left) for (r in right) {
        if (leftShape <= rightShape) variants += CryptarithmEquation(l, r)
        if (rightShape <= leftShape) variants += CryptarithmEquation(r, l)
        if (variants.size >= CRYPTARITHM_CANONICAL_COMBINATION_CAP) break
    }
    return EquationOptions(variants)
}

private fun linesCanonicalForm(equations: List<CryptarithmEquation>): CryptarithmCanonicalForm {
    val options = equations.map(::equationOptions)
    var best: Pair<String, List<String>>? = null
    var bestRenaming: Map<Char, Char> = emptyMap()
    var tried = 0
    search@ for (order in orderedByShape(options) { it.shape }) {
        for (chosen in product(order.map { it.variants })) {
            val texts = chosen.map { formatCryptarithmEquation(it) }
            val renaming = firstAppearanceRenaming(compact(texts.joinToString("|")))
            val renamedTexts = texts.map { renamed(it, renaming) }
            val key = "L:" + renamedTexts.joinToString("|") { compact(it) }
            if (best == null || key < best.first) {
                best = key to renamedTexts
                bestRenaming = renaming
            }
            if (++tried >= CRYPTARITHM_CANONICAL_COMBINATION_CAP) break@search
        }
    }
    val (key, texts) = requireNotNull(best)
    return CryptarithmCanonicalForm(key, texts, bestRenaming)
}

private fun gridCanonicalForm(grid: List<List<String>>): CryptarithmCanonicalForm {
    val forms = listOf(grid, transposeCryptarithmGrid(grid)).map { orientation ->
        val renaming = firstAppearanceRenaming(orientation.flatten().joinToString(""))
        val renamedGrid = orientation.map { row -> row.map { renamed(it, renaming) } }
        val key = "G:" + renamedGrid.joinToString("|") { row -> row.joinToString(",") }
        CryptarithmCanonicalForm(key, cryptarithmGridEquations(renamedGrid).map { formatCryptarithmEquation(it) }, renaming)
    }
    return forms.minBy { it.key }
}
