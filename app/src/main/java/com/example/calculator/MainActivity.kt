package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue // Thư viện bắt buộc cho chữ 'by'
import androidx.compose.runtime.setValue // Thư viện bắt buộc cho chữ 'by'
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp



//Nút bấm
@Composable
fun CalculatorButton(symbol: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val btnColor = when (symbol) {
        "C" -> Color(0xFFEBBAC0)
        "/", "x", "-", "+" -> Color(0xFFC7923E)
        "=" -> Color(0xFF63C082)
        else -> Color(0xFFF0F4F8)
    }

    //màu chữ
    val textColor = when (symbol) {
        "/", "x", "-", "+", "=" -> Color.White
        else -> Color.Black
    }

    //hình dáng nút
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CircleShape)
            .background(btnColor)
            .clickable { onClick() }
    ) {
        Text(
            text = symbol,
            fontSize = 28.sp,
            color = textColor
        )
    }
}
// hàm xử lí tính toán
fun evaluateExpression(expr : String): String {
    var currentNumber = ""
    var currentOp = '+'
    var result = 0.0
    val modifiedExpr = "$expr+"

    for (char in modifiedExpr) {
        if (char.isDigit() || char == '.') {
            currentNumber += char
        } else if (char in listOf('+', '-', '*', '/', '%')) {
            val num = currentNumber.toDoubleOrNull() ?: 0.0
            when (currentOp) {
                '+' -> result += num
                '-' -> result -= num
                '*' -> result *= num
                '/' -> result /= num
                '%' -> result %= num
            }
            currentOp = char
            currentNumber = ""
        }
    }
    if (result % 1 == 0.0) {
        return result.toLong().toString()
    } else {
        return result.toString()
    }
}

//Hàm xử lý hành động bấm nút
fun handleButtonClick(symbol: String, currentExpr: String, onUpdate: (String, String) -> Unit) {
    when (symbol) {
        "C" -> onUpdate("", "")
        "del" -> {
            if (currentExpr.isNotEmpty()) {
                onUpdate(currentExpr.dropLast(1), "")
            }
        }
        "=" -> {
            try {
                val res = evaluateExpression(currentExpr)
                onUpdate(currentExpr, res)
            } catch (e: Exception) {
                onUpdate(currentExpr, "Lỗi")
            }
        }
        else -> {
            val inputSymbol = if (symbol == "x") "*" else symbol
            onUpdate(currentExpr + inputSymbol, "")
        }
    }
}
// Giao diện màn hình chính
@Composable
fun CalculatorApp() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = expression,
            fontSize = 32.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )
        Text(
            text = result,
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )

        Spacer(modifier = Modifier.height(16.dp))
        //phím
        val buttons = listOf(
            listOf("C", "del", "%", "/"),
            listOf("7", "8", "9", "x"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("00", "0", ".", "=")
        )

        // Duyệt qua từng hàng ngang
        for (row in buttons) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                //Duyệt qua từng ký tự trong hàng đó
                for (symbol in row) {
                    CalculatorButton(
                        symbol = symbol,
                        modifier = Modifier.weight(1f).aspectRatio(1f),
                        onClick = {
                            handleButtonClick(symbol, expression) { newExpr, newRes ->
                                expression = newExpr
                                result = newRes
                            }

                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// nền Trắng
@Composable
fun CalculatorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(background = Color.White),
        content = content
    )
}
//Lớp khởi chạy ứng dụng và Theme nền sáng
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    CalculatorApp()
                }
            }
        }
    }
}

