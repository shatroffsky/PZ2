package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    EmissionsCalculatorScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmissionsCalculatorScreen() {
    // — Константи (за PDF, але змінні в UI якщо потрібно)
    var QrCoal by remember { mutableStateOf("20.47") }      // MJ/kg (вугілля)
    var QrMazut by remember { mutableStateOf("40.40") }     // MJ/kg (мазут)
    var QrGas_m3 by remember { mutableStateOf("33.08") }    // MJ/m3 (газ)
    var gasDensity by remember { mutableStateOf("0.723") } // kg/m3 (газ)

    // — Витрати палива (вхідні)
    var coalTons by remember { mutableStateOf("1096363") }   // тонни
    var mazutTons by remember { mutableStateOf("70945") }    // тонни
    var gasM3 by remember { mutableStateOf("84762000") }     // м³

    // — Показники емісії (г/GJ)
    var kCoal by remember { mutableStateOf("150") }
    var kMazut by remember { mutableStateOf("0.57") }
    var kGas by remember { mutableStateOf("0") }

    val focusManager = LocalFocusManager.current
    val df = DecimalFormat("#,##0.000")

    fun parseDoubleSafe(s: String): Double =
        s.replace(",", ".").trim().let { if (it.isEmpty()) 0.0 else it.toDoubleOrNull() ?: 0.0 }

    // Розрахунки
    val coal_t = parseDoubleSafe(coalTons)
    val mazut_t = parseDoubleSafe(mazutTons)
    val gas_m3 = parseDoubleSafe(gasM3)

    val QrCoal_d = parseDoubleSafe(QrCoal)
    val QrMazut_d = parseDoubleSafe(QrMazut)
    val QrGas_m3_d = parseDoubleSafe(QrGas_m3)

    // Енергія (GJ)
    val energyCoal_GJ = coal_t * QrCoal_d
    val energyMazut_GJ = mazut_t * QrMazut_d
    val energyGas_GJ = gas_m3 * QrGas_m3_d / 1000.0

    // k (г/GJ)
    val kCoal_d = parseDoubleSafe(kCoal)
    val kMazut_d = parseDoubleSafe(kMazut)
    val kGas_d = parseDoubleSafe(kGas)

    // Валові викиди (тонни)
    val emissionCoal_t = kCoal_d * energyCoal_GJ / 1_000_000.0
    val emissionMazut_t = kMazut_d * energyMazut_GJ / 1_000_000.0
    val emissionGas_t = kGas_d * energyGas_GJ / 1_000_000.0
    val emissionTotal_t = emissionCoal_t + emissionMazut_t + emissionGas_t

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Мобільний калькулятор валових викидів", fontSize = 20.sp)
        Spacer(Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(6.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Вхідні дані", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = coalTons,
                    onValueChange = { coalTons = it },
                    label = { Text("Вугілля, тонни (t)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = mazutTons,
                    onValueChange = { mazutTons = it },
                    label = { Text("Мазут, тонни (t)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = gasM3,
                    onValueChange = { gasM3 = it },
                    label = { Text("Природний газ, м³") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(6.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Параметри палива", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = QrCoal,
                    onValueChange = { QrCoal = it },
                    label = { Text("Qr вугілля (MJ/kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = QrMazut,
                    onValueChange = { QrMazut = it },
                    label = { Text("Qr мазуту (MJ/kg)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = QrGas_m3,
                    onValueChange = { QrGas_m3 = it },
                    label = { Text("Qr газу (MJ/m³)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(6.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Показники емісії (k, г/GJ)", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = kCoal,
                    onValueChange = { kCoal = it },
                    label = { Text("k (вугілля)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = kMazut,
                    onValueChange = { kMazut = it },
                    label = { Text("k (мазут)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = kGas,
                    onValueChange = { kGas = it },
                    label = { Text("k (газ)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        kCoal = "150"
                        kMazut = "0.57"
                        kGas = "0"
                    }) { Text("Приклад") }

                    OutlinedButton(onClick = {
                        kCoal = ""; kMazut = ""; kGas = ""
                    }) { Text("Очистити") }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(6.dp)) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Результати", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))

                Text("Енергія:")
                Text("Вугілля: ${df.format(energyCoal_GJ)} GJ")
                Text("Мазут: ${df.format(energyMazut_GJ)} GJ")
                Text("Газ: ${df.format(energyGas_GJ)} GJ")

                Spacer(Modifier.height(8.dp))
                Text("Валові викиди:")
                Text("Вугілля: ${df.format(emissionCoal_t)} т")
                Text("Мазут: ${df.format(emissionMazut_t)} т")
                Text("Газ: ${df.format(emissionGas_t)} т")
                Text("Разом: ${df.format(emissionTotal_t)} т")
            }
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { focusManager.clearFocus(true) },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Оновити")
        }
        Spacer(Modifier.height(24.dp))
    }
}
