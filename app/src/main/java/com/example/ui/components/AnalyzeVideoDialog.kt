package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
fun AnalyzeVideoDialog(
    theme: CrochetTheme,
    isAnalyzing: Boolean,
    onAnalyzeVideo: (videoUrlOrText: String, additionalNotes: String) -> Unit,
    onDismiss: () -> Unit
) {
    var videoUrlOrText by remember { mutableStateOf("") }
    var additionalNotes by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = theme.panelBgColor.copy(alpha = 0.92f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(3.5.dp, theme.mainColor, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.OndemandVideo,
                            contentDescription = null,
                            tint = theme.deepColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "🎥 Analizador de Video IA",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = theme.deepColor
                        )
                    }

                    IconButton(onClick = onDismiss, enabled = !isAnalyzing) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = theme.deepColor)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Pega un enlace de YouTube / TikTok o la descripción/transcripción con las instrucciones. La IA Gemini extraerá materiales y rondas automáticamente ✨",
                    fontSize = 12.sp,
                    color = Color.DarkGray,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = videoUrlOrText,
                    onValueChange = { videoUrlOrText = it },
                    label = { Text("Link de YouTube / TikTok o Texto del Video") },
                    placeholder = { Text("Ej: https://www.youtube.com/watch?v=... o https://tiktok.com/...") },
                    singleLine = false,
                    maxLines = 3,
                    enabled = !isAnalyzing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_video_url")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = additionalNotes,
                    onValueChange = { additionalNotes = it },
                    label = { Text("Subtítulos, Notas de Materiales o Ajustes (Opcional)") },
                    placeholder = { Text("Ej: Usar lana gruesa rosa y ganchillo 3.5mm") },
                    minLines = 2,
                    maxLines = 4,
                    enabled = !isAnalyzing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_video_notes")
                )

                Spacer(modifier = Modifier.height(18.dp))

                if (isAnalyzing) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = theme.deepColor,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Analizando video con Gemini IA... ✨",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = theme.deepColor
                            )
                        }
                    }
                } else {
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
                                if (videoUrlOrText.isNotBlank()) {
                                    onAnalyzeVideo(videoUrlOrText, additionalNotes)
                                }
                            },
                            enabled = videoUrlOrText.isNotBlank(),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = theme.deepColor),
                            modifier = Modifier.testTag("btn_start_video_analysis")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Analizar y Crear Patrón", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
