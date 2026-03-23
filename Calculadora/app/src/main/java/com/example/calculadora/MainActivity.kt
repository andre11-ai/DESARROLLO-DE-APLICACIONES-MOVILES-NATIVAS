package com.example.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.ui.theme.CalculadoraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculadoraTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
                    CalculadoraScreen()
                }
            }
        }
    }
}

@Composable
fun CalculadoraScreen() {
    var expresion by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("0") }
    val historial = remember { mutableStateListOf<String>() }
    val parseador = remember { Parseador() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .padding(top = 40.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Historial", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            reverseLayout = true
        ) {
            items(historial) { item ->
                Text(
                    text = item, color = Color.LightGray.copy(alpha = 0.7f),
                    fontSize = 18.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    textAlign = TextAlign.End
                )
            }
        }

        Divider(color = Color.DarkGray, thickness = 1.dp)

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = expresion, color = Color.Gray, fontSize = 28.sp,
                modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End, maxLines = 2
            )
            Text(
                text = resultado, color = Color.White, fontSize = 56.sp,
                fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val botones = listOf(
            listOf("AC", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "(", "=")
        )

        botones.forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                fila.forEach { texto ->
                    BotonCalculadora(
                        texto = texto,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when (texto) {
                                "AC" -> { // Borrar
                                    expresion = ""
                                    resultado = "0"
                                }
                                "⌫" -> { // Borrar
                                    if (expresion.isNotEmpty()) {
                                        expresion = expresion.dropLast(1)
                                    }
                                }
                                "=" -> {
                                    if (expresion.isNotEmpty()) {
                                        val res = parseador.evaluar(expresion)
                                        historial.add("$expresion = $res")
                                        resultado = res
                                        expresion = res
                                    }
                                }
                                else -> expresion += texto
                            }
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun BotonCalculadora(texto: String, modifier: Modifier, onClick: () -> Unit) {
    val colorBoton = when (texto) {
        "AC", "⌫" -> Color(0xFFE57373)
        "=", "+", "-", "×", "÷", "%" -> Color(0xFFFFB74D)
        else -> Color(0xFF2C2C2C)
    }
    val colorTexto = if (colorBoton == Color(0xFF2C2C2C)) Color.White else Color(0xFF121212)

    Button(
        onClick = onClick,
        modifier = modifier.aspectRatio(1f),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = colorBoton),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(text = texto, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = colorTexto)
    }
}