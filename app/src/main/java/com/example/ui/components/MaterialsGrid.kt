package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CrochetTheme
import com.example.util.dashedBorder

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MaterialsGrid(
    theme: CrochetTheme,
    materials: List<String>,
    checkedMaterials: Set<Int>,
    onToggleMaterial: (Int) -> Unit,
    onAddMaterial: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var newMaterialText by remember { mutableStateOf("") }
    var isAdding by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = theme.panelBgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .dashedBorder(2.5.dp, theme.mainColor, RoundedCornerShape(20.dp), on = 6.dp, off = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🧶 LISTA DE MATERIALES",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White,
                    modifier = Modifier
                        .background(theme.deepColor, CircleShape)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )

                Button(
                    onClick = { isAdding = !isAdding },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = theme.mainColor),
                    modifier = Modifier.testTag("btn_toggle_add_material")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Añadir", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (isAdding) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newMaterialText,
                        onValueChange = { newMaterialText = it },
                        placeholder = { Text("Ej: Lana Amarilla 50g") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_new_material")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newMaterialText.isNotBlank()) {
                                onAddMaterial(newMaterialText)
                                newMaterialText = ""
                                isAdding = false
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = theme.deepColor)
                    ) {
                        Text("OK", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                materials.forEachIndexed { index, item ->
                    val isChecked = checkedMaterials.contains(index)
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isChecked) Color.LightGray.copy(alpha = 0.2f) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isChecked) 0.dp else 2.dp),
                        modifier = Modifier
                            .border(
                                width = 2.5.dp, 
                                color = if (isChecked) Color.Transparent else theme.subBgColor, 
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onToggleMaterial(index) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            val emoji = if (item.isNotEmpty() && item[0].isSurrogate()) "" else "🧶 "
                            Text(text = emoji, fontSize = 14.sp)
                            Text(
                                text = item,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isChecked) Color.Gray.copy(alpha = 0.6f) else Color(0xFF5C2640),
                                textDecoration = if (isChecked) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                            )
                        }
                    }
                }
            }
        }
    }
}
