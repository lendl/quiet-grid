package com.quietgrid.engine.cryptarithm

enum class CryptarithmOperator(val ascii: Char, val display: Char, val precedence: Int) {
    PLUS('+', '+', 1),
    MINUS('-', '−', 1),
    TIMES('*', '×', 2),
    DIVIDE('/', '÷', 2),
    POWER('^', '^', 3),
}

sealed interface CryptarithmExpression {
    data class Word(val letters: String) : CryptarithmExpression

    data class Binary(
        val operator: CryptarithmOperator,
        val left: CryptarithmExpression,
        val right: CryptarithmExpression,
    ) : CryptarithmExpression

    data class Root(val inner: CryptarithmExpression) : CryptarithmExpression
}

data class CryptarithmEquation(val left: CryptarithmExpression, val right: CryptarithmExpression) {
    val words: List<String> by lazy { left.words + right.words }
    val letters: Set<Char> by lazy { words.flatMap { it.toList() }.toSet() }
}

val CryptarithmExpression.words: List<String>
    get() = when (this) {
        is CryptarithmExpression.Word -> listOf(letters)
        is CryptarithmExpression.Binary -> left.words + right.words
        is CryptarithmExpression.Root -> inner.words
    }

val CryptarithmExpression.operators: List<CryptarithmOperator>
    get() = when (this) {
        is CryptarithmExpression.Word -> emptyList()
        is CryptarithmExpression.Binary -> left.operators + operator + right.operators
        is CryptarithmExpression.Root -> inner.operators
    }

val CryptarithmExpression.hasRoot: Boolean
    get() = when (this) {
        is CryptarithmExpression.Word -> false
        is CryptarithmExpression.Binary -> left.hasRoot || right.hasRoot
        is CryptarithmExpression.Root -> true
    }

val CryptarithmEquation.operators: List<CryptarithmOperator> get() = left.operators + right.operators

val CryptarithmEquation.hasRoot: Boolean get() = left.hasRoot || right.hasRoot

private sealed interface Token {
    data class Letters(val text: String) : Token
    data class Op(val operator: CryptarithmOperator) : Token
    data object Open : Token
    data object Close : Token
    data object Sqrt : Token
    data object Equals : Token
}

private fun tokenize(text: String): List<Token> {
    val tokens = mutableListOf<Token>()
    var i = 0
    while (i < text.length) {
        val c = text[i]
        when {
            c.isWhitespace() -> i++
            c in 'A'..'Z' -> {
                val start = i
                while (i < text.length && text[i] in 'A'..'Z') i++
                tokens += Token.Letters(text.substring(start, i))
            }
            text.startsWith("sqrt", i) -> {
                tokens += Token.Sqrt
                i += 4
            }
            c == '√' -> {
                tokens += Token.Sqrt
                i++
            }
            c == '(' -> {
                tokens += Token.Open
                i++
            }
            c == ')' -> {
                tokens += Token.Close
                i++
            }
            c == '=' -> {
                tokens += Token.Equals
                i++
            }
            else -> {
                val operator = CryptarithmOperator.entries.firstOrNull { it.ascii == c || it.display == c }
                    ?: throw IllegalArgumentException("Unexpected '$c' in '$text'")
                tokens += Token.Op(operator)
                i++
            }
        }
    }
    return tokens
}

private class Parser(private val tokens: List<Token>, private val text: String) {
    private var position = 0

    fun peek(): Token? = tokens.getOrNull(position)

    fun expect(token: Token) {
        require(peek() == token) { "Expected $token at $position in '$text'" }
        position++
    }

    fun end() {
        require(position == tokens.size) { "Unexpected text after position $position in '$text'" }
    }

    fun expression(minPrecedence: Int): CryptarithmExpression {
        var left = primary()
        while (true) {
            val operator = (peek() as? Token.Op)?.operator ?: break
            if (operator.precedence < minPrecedence) break
            position++
            val nextMin = if (operator == CryptarithmOperator.POWER) operator.precedence else operator.precedence + 1
            left = CryptarithmExpression.Binary(operator, left, expression(nextMin))
        }
        return left
    }

    private fun primary(): CryptarithmExpression = when (val token = peek()) {
        is Token.Letters -> {
            position++
            CryptarithmExpression.Word(token.text)
        }
        Token.Open -> {
            position++
            val inner = expression(1)
            expect(Token.Close)
            inner
        }
        Token.Sqrt -> {
            position++
            expect(Token.Open)
            val inner = expression(1)
            expect(Token.Close)
            CryptarithmExpression.Root(inner)
        }
        else -> throw IllegalArgumentException("Expected a word at $position in '$text'")
    }
}

fun parseCryptarithmEquation(text: String): CryptarithmEquation {
    val parser = Parser(tokenize(text), text)
    val left = parser.expression(1)
    parser.expect(Token.Equals)
    val right = parser.expression(1)
    parser.end()
    return CryptarithmEquation(left, right)
}

fun parseCryptarithmExpression(text: String): CryptarithmExpression {
    val parser = Parser(tokenize(text), text)
    val expression = parser.expression(1)
    parser.end()
    return expression
}

private fun needsLeftBrackets(operator: CryptarithmOperator, child: CryptarithmExpression): Boolean =
    child is CryptarithmExpression.Binary &&
        (child.operator.precedence < operator.precedence || (operator == CryptarithmOperator.POWER && child.operator == CryptarithmOperator.POWER))

private fun needsRightBrackets(operator: CryptarithmOperator, child: CryptarithmExpression): Boolean =
    child is CryptarithmExpression.Binary &&
        (child.operator.precedence < operator.precedence || (child.operator.precedence == operator.precedence && operator != CryptarithmOperator.POWER))

fun formatCryptarithmExpression(expression: CryptarithmExpression, display: Boolean = false): String = when (expression) {
    is CryptarithmExpression.Word -> expression.letters
    is CryptarithmExpression.Root -> {
        val inner = formatCryptarithmExpression(expression.inner, display)
        when {
            !display -> "sqrt($inner)"
            expression.inner is CryptarithmExpression.Word -> "√$inner"
            else -> "√($inner)"
        }
    }
    is CryptarithmExpression.Binary -> {
        val left = formatCryptarithmExpression(expression.left, display)
            .let { if (needsLeftBrackets(expression.operator, expression.left)) "($it)" else it }
        val right = formatCryptarithmExpression(expression.right, display)
            .let { if (needsRightBrackets(expression.operator, expression.right)) "($it)" else it }
        val symbol = if (display) expression.operator.display else expression.operator.ascii
        "$left $symbol $right"
    }
}

fun formatCryptarithmEquation(equation: CryptarithmEquation, display: Boolean = false): String =
    "${formatCryptarithmExpression(equation.left, display)} = ${formatCryptarithmExpression(equation.right, display)}"

fun isCryptarithmWordToken(token: String): Boolean = token.isNotEmpty() && token.all { it in 'A'..'Z' }

private fun gridLineEquation(tokens: List<String>): CryptarithmEquation? {
    if (tokens.none { it == "=" } || tokens.none(::isCryptarithmWordToken)) return null
    return parseCryptarithmEquation(tokens.filter { it.isNotBlank() }.joinToString(" "))
}

fun cryptarithmGridEquations(grid: List<List<String>>): List<CryptarithmEquation> {
    val columns = grid.maxOfOrNull { it.size } ?: 0
    val across = grid.mapNotNull(::gridLineEquation)
    val down = (0 until columns).mapNotNull { col -> gridLineEquation(grid.map { it.getOrElse(col) { "" } }) }
    return across + down
}

fun transposeCryptarithmGrid(grid: List<List<String>>): List<List<String>> {
    val columns = grid.maxOfOrNull { it.size } ?: 0
    return List(columns) { col -> grid.map { it.getOrElse(col) { "" } } }
}
