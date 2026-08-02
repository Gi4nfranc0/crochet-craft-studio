package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.CrochetTheme

@Composable
fun CreatePatternDialog(
    theme: CrochetTheme,
    onCreatePattern: (title: String, rawPatternText: String, materialsText: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var materialsText by remember { mutableStateOf("Ganchillo 3.0 mm, Lana Rosa 50g, Ojos de seguridad") }
    var rawPatternText by remember {
        mutableStateOf(
            """
            cabeza:
            1. 6 pb en anillo mágico [6]
            2. 6 aum (12 pb) [12]
            3. (1 pb, 1 aum) x 6 [18]
            4. Tejer 18 pb [18]
            5. (1 pb, 1 dism) x 6 [12]
            6. 6 dism y cerrar [6]
            
            orejas:
            1. 6 pb en anillo mágico [6]
            2. Tejer 6 pb [6]
            """.trimIndent()
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = theme.panelBgColor.copy(alpha = 0.92f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.5.dp, theme.mainColor, RoundedCornerShape(22.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🌸 Crear o Importar Patrón",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = theme.deepColor
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Nombre del Proyecto") },
                    placeholder = { Text("Ej: Amigurumi Gatito 🐱") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_pattern_title")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = materialsText,
                    onValueChange = { materialsText = it },
                    label = { Text("Materiales (separados por coma)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_pattern_materials")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = rawPatternText,
                    onValueChange = { rawPatternText = it },
                    label = { Text("Texto del Patrón / Instrucciones por Ronda") },
                    minLines = 6,
                    maxLines = 10,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_pattern_text")
                )

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = CircleShape
                    ) {
                        Text("Cancelar")
                    }

                    Button(
                        onClick = {
                            onCreatePattern(title, rawPatternText, materialsText)
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = theme.deepColor),
                        modifier = Modifier.testTag("btn_save_new_pattern")
                    ) {
                        Text("Guardar Patrón", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
