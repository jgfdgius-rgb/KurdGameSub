package com.kurdgamesub

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KurdGameSubScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KurdGameSubScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var apiKey by remember { mutableStateOf("") }
    var gameName by remember { mutableStateOf("General game") }
    var sourceText by remember { mutableStateOf("") }
    var kurdishText by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("ئامادەیە — وێنەیەکی شاشە هەڵبژێرە") }
    var busy by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            busy = true
            status = "دەق لە وێنەکە دەخوێنرێتەوە..."
            scope.launch {
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                try {
                    val image = InputImage.fromFilePath(context, uri)
                    val result = recognizer.process(image).await()
                    sourceText = result.text.trim()
                    status = if (sourceText.isBlank()) "هیچ دەقێک نەدۆزرایەوە؛ وێنەیەکی ڕوونتر تاقی بکەرەوە." else "دەق دۆزرایەوە؛ ئامادەی وەرگێڕانە."
                } catch (e: Exception) {
                    status = "هەڵە لە خوێندنەوەی وێنە: ${e.localizedMessage ?: "نادیار"}"
                } finally {
                    recognizer.close()
                    busy = false
                }
            }
        }
    }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(title = { Text("KurdGameSub", style = MaterialTheme.typography.titleLarge) })
            }
        ) { padding ->
            Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("ژێرنووسی یاری بۆ کوردیی سۆرانی", style = MaterialTheme.typography.titleMedium)
                Text("وەشانی بنەڕەتی 0.1 — خوێندنەوەی دەقی وێنە و وەرگێڕان", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = apiKey, onValueChange = { apiKey = it },
                    label = { Text("Gemini API Key") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = gameName, onValueChange = { gameName = it },
                    label = { Text("ناوی یاری") }, modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Button(
                    onClick = { picker.launch("image/*") },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("هەڵبژاردنی وێنەی شاشە") }

                OutlinedTextField(
                    value = sourceText, onValueChange = { sourceText = it },
                    label = { Text("دەقی ئینگلیزی / دەقی ناسراو") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp)
                )
                Button(
                    onClick = {
                        if (apiKey.isBlank()) {
                            status = "تکایە Gemini API Key بنووسە."
                        } else if (sourceText.isBlank()) {
                            status = "سەرەتا وێنە هەڵبژێرە یان دەقێک بنووسە."
                        } else {
                            busy = true
                            status = "وەرگێڕان دەکرێت..."
                            scope.launch {
                                try {
                                    kurdishText = GeminiTranslator(apiKey).translate(sourceText, gameName)
                                    status = "وەرگێڕان تەواو بوو."
                                } catch (e: Exception) {
                                    status = "هەڵەی وەرگێڕان: ${e.message ?: "نادیار"}"
                                } finally { busy = false }
                            }
                        }
                    },
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (busy) "تکایە چاوەڕێ بکە..." else "وەرگێڕان بۆ کوردی") }

                Text("دۆخ: $status", style = MaterialTheme.typography.bodySmall)
                HorizontalDivider()
                Text("وەرگێڕانی کوردی", style = MaterialTheme.typography.titleMedium)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = kurdishText.ifBlank { "لێرەدا وەرگێڕانەکە دەردەکەوێت..." },
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                Text(
                    "تێبینی: ئەم وەشانە وێنەی شاشە دەخوێنێتەوە. هێشتا خوێندنەوەی ڕاستەوخۆی PS4، overlay لەسەر یاری و ناردن بۆ Android TV تێیدا چالاک نەکراون.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
