package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.ui.theme.CalculatorTheme
import java.util.Stack

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Calculator(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Calculator(modifier: Modifier = Modifier) {
    var input by remember { mutableStateOf("0") }

    fun calculateResult(calculationString: String): String {
        fun isNumeric(str: String): Boolean = str.toDoubleOrNull() != null

        fun precedence(op: String): Int {
            return when (op) {
                "*", "/" -> 2
                "+", "-" -> 1
                else -> 0
            }
        }

        try {
            // 1. Tokenize
            val tokens = mutableListOf<String>()
            var i = 0
            while (i < calculationString.length) {
                val c = calculationString[i]
                if (c.isDigit() || c == '.') {
                    var num = ""
                    while (i < calculationString.length && (calculationString[i].isDigit() || calculationString[i] == '.')) {
                        num += calculationString[i]
                        i++
                    }
                    tokens.add(num)
                } else if ("+-*/()".contains(c)) {
                    tokens.add(c.toString())
                    i++
                } else {
                    i++
                }
            }

            // 2. Shunting Yard (Infix to Postfix)
            val outputQueue = mutableListOf<String>()
            val operatorStack = Stack<String>()

            for (token in tokens) {
                if (isNumeric(token)) {
                    outputQueue.add(token)
                } else if (token == "(") {
                    operatorStack.push(token)
                } else if (token == ")") {
                    while (operatorStack.isNotEmpty() && operatorStack.peek() != "(") {
                        outputQueue.add(operatorStack.pop())
                    }
                    if (operatorStack.isNotEmpty()) operatorStack.pop()
                } else if (precedence(token) > 0) {
                    while (operatorStack.isNotEmpty() && precedence(operatorStack.peek()) >= precedence(token)) {
                        outputQueue.add(operatorStack.pop())
                    }
                    operatorStack.push(token)
                }
            }
            while (operatorStack.isNotEmpty()) {
                outputQueue.add(operatorStack.pop())
            }

            // 3. Evaluate Postfix
            val evalStack = Stack<Double>()
            for (token in outputQueue) {
                if (isNumeric(token)) {
                    evalStack.push(token.toDouble())
                } else {
                    if (evalStack.size < 2) return "Error"
                    val b = evalStack.pop()
                    val a = evalStack.pop()
                    val res = when (token) {
                        "+" -> a + b
                        "-" -> a - b
                        "*" -> a * b
                        "/" -> if (b != 0.0) a / b else Double.NaN
                        else -> 0.0
                    }
                    evalStack.push(res)
                }
            }

            val finalResult = if (evalStack.isNotEmpty()) evalStack.pop() else 0.0

            return if (finalResult.isNaN()) {
                "Error"
            } else if (finalResult % 1 == 0.0) {
                finalResult.toLong().toString()
            } else {
                finalResult.toString()
            }

        } catch (e: Exception) {
            return "Error"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Input / Display
        Text(
            text = input,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            textAlign = TextAlign.End,
            fontSize = 48.sp,
            lineHeight = 48.sp,
            maxLines = 2
        )

        // Calculator Buttons
        val buttons = listOf(
            listOf("C", "(", ")", "/"),
            listOf("7", "8", "9", "*"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=", "")
        )

        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { label ->
                    if (label.isNotEmpty()) {
                        Button(
                            onClick = {
                                when (label) {
                                    "C" -> input = "0"
                                    "=" -> {
                                        input = calculateResult(input)
                                    }
                                    else -> {
                                        if (input == "0" && label != ".") input = label else input += label
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                        ) {
                            Text(text = label, fontSize = 24.sp)
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorPreview() {
    CalculatorTheme {
        Calculator()
    }
}
