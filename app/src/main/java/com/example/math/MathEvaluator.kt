package com.example.math

import kotlin.math.*

object MathEvaluator {
    fun evaluate(expression: String): Double {
        val sanitized = expression
            .replace("×", "*")
            .replace("÷", "/")
            .replace("π", Math.PI.toString())
            .replace("e", java.lang.Math.E.toString())
            .replace(" ", "")
        
        return try {
            Parser(sanitized).parse()
        } catch (e: Exception) {
            Double.NaN
        }
    }

    private class Parser(val str: String) {
        var pos = -1
        var ch = 0

        fun nextChar() {
            ch = if (++pos < str.length) str[pos].code else -1
        }

        fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            if (pos < str.length) throw RuntimeException("Unexpected character: " + ch.toChar())
            return x
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                if (eat('+'.code)) x += parseTerm() // addition
                else if (eat('-'.code)) x -= parseTerm() // subtraction
                else break
            }
            return x
        }

        fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                if (eat('*'.code)) x *= parseFactor() // multiplication
                else if (eat('/'.code)) x /= parseFactor() // division
                else if (eat('%'.code)) x %= parseFactor() // modulus
                else break
            }
            return x
        }

        fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor() // unary plus
            if (eat('-'.code)) return -parseFactor() // unary minus

            var x: Double
            val startPos = this.pos
            if (eat('('.code)) { // parentheses
                x = parseExpression()
                eat(')'.code)
            } else if (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) { // numbers
                while (ch >= '0'.code && ch <= '9'.code || ch == '.'.code) nextChar()
                x = str.substring(startPos, this.pos).toDouble()
            } else if (ch >= 'a'.code && ch <= 'z'.code) { // functions & constants
                while (ch >= 'a'.code && ch <= 'z'.code) nextChar()
                val func = str.substring(startPos, this.pos)
                if (eat('('.code)) {
                    x = parseExpression()
                    eat(')'.code)
                    x = when (func) {
                        "sin" -> sin(Math.toRadians(x))
                        "cos" -> cos(Math.toRadians(x))
                        "tan" -> tan(Math.toRadians(x))
                        "cot" -> 1.0 / tan(Math.toRadians(x))
                        "sec" -> 1.0 / cos(Math.toRadians(x))
                        "cosec" -> 1.0 / sin(Math.toRadians(x))
                        "arcsin" -> Math.toDegrees(asin(x))
                        "arccos" -> Math.toDegrees(acos(x))
                        "arctan" -> Math.toDegrees(atan(x))
                        "ln" -> ln(x)
                        "log" -> log10(x)
                        "sqrt" -> sqrt(x)
                        "abs" -> abs(x)
                        else -> throw RuntimeException("Unknown function: $func")
                    }
                } else {
                    x = when (func) {
                        "pi" -> Math.PI
                        "e" -> java.lang.Math.E
                        else -> throw RuntimeException("Unknown constant: $func")
                    }
                }
            } else {
                throw RuntimeException("Unexpected: " + ch.toChar())
            }

            if (eat('^'.code)) x = x.pow(parseFactor()) // exponentiation

            return x
        }
    }

    // Helper functions for common single value conversions
    fun factorial(n: Double): Double {
        if (n < 0.0) return Double.NaN
        val intN = n.toInt()
        var result = 1.0
        for (i in 1..intN) {
            result *= i
        }
        return result
    }
}
