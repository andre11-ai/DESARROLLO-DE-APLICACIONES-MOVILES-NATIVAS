package com.example.calculadora

import java.util.Stack
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.tan
import kotlin.math.log10
import kotlin.math.ln

class Parseador {

    private fun precedencia(op: String): Int {
        return when (op) {
            "^", "√" -> 4
            "×", "÷", "%" -> 3
            "+", "-" -> 2
            "(", ")" -> 1
            else -> 0
        }
    }

    private fun tokenizar(expresion: String): List<String> {
        val tokens = mutableListOf<String>()
        val numero = StringBuilder()

        for (c in expresion) {
            if (c.isDigit() || c == '.') {
                numero.append(c)
            } else {
                if (numero.isNotEmpty()) {
                    tokens.add(numero.toString())
                    numero.setLength(0)
                }
                if (c != ' ') tokens.add(c.toString())
            }
        }
        if (numero.isNotEmpty()) tokens.add(numero.toString())
        return tokens
    }

    fun evaluar(expresion: String): String {
        return try {
            val tokens = tokenizar(expresion)
            val salida = mutableListOf<String>()
            val pilaOperadores = Stack<String>()

            // Shunting-yard
            for (token in tokens) {
                when {
                    token.toDoubleOrNull() != null -> salida.add(token)
                    token == "(" -> pilaOperadores.push(token)
                    token == ")" -> {
                        while (pilaOperadores.isNotEmpty() && pilaOperadores.peek() != "(") {
                            salida.add(pilaOperadores.pop())
                        }
                        pilaOperadores.pop()
                    }
                    else -> {
                        while (pilaOperadores.isNotEmpty() && precedencia(pilaOperadores.peek()) >= precedencia(token)) {
                            salida.add(pilaOperadores.pop())
                        }
                        pilaOperadores.push(token)
                    }
                }
            }
            while (pilaOperadores.isNotEmpty()) salida.add(pilaOperadores.pop())

            val pilaEvaluacion = Stack<Double>()
            for (token in salida) {
                if (token.toDoubleOrNull() != null) {
                    pilaEvaluacion.push(token.toDouble())
                } else {
                    val n2 = pilaEvaluacion.pop()
                    val n1 = if (pilaEvaluacion.isNotEmpty()) pilaEvaluacion.pop() else 0.0
                    pilaEvaluacion.push(operar(token, n1, n2))
                }
            }
            pilaEvaluacion.pop().toString()
        } catch (e: Exception) {
            "Error"
        }
    }

    private fun operar(op: String, n1: Double, n2: Double): Double {
        return when (op) {
            "+" -> n1 + n2
            "-" -> n1 - n2
            "×" -> n1 * n2
            "÷" -> if (n2 != 0.0) n1 / n2 else 0.0
            "^" -> n1.pow(n2)
            "√" -> n2.pow(1.0 / n1)
            "%" -> n1 % n2
            else -> 0.0
        }
    }
}