package com.mindmatrix.kavyakanaja.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.mindmatrix.kavyakanaja.data.PoemRepository
import com.mindmatrix.kavyakanaja.model.Poem
import java.util.Locale

@Composable
fun PoemTextWithMeanings(
    text: String,
    wordMeanings: Map<String, String>,
    onWordClick: (String, String) -> Unit
) {
    val annotatedString = buildAnnotatedString {
        val words = text.split(" ", "\n")
        var index = 0

        text.split("\n").forEach { line ->
            line.split(" ").forEachIndexed { wordIndex, word ->
                val cleanWord = word.trim()
                if (wordMeanings.containsKey(cleanWord)) {
                    pushStringAnnotation(tag = "WORD", annotation = cleanWord)
                    withStyle(
                        style = SpanStyle(
                            color = MaterialTheme.colorScheme.primary,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append(word)
                    }
                    pop()
                } else {
                    append(word)
                }
                if (wordIndex < line.split(" ").size - 1) append(" ")
            }
            append("\n")
        }
    }

    ClickableText(
        text = annotatedString,
        style = MaterialTheme.typography.bodyLarge.copy(
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        ),
        onClick = { offset ->
            annotatedString.getStringAnnotations(tag = "WORD", start = offset, end = offset)
                .firstOrNull()?.let { annotation ->
                    wordMeanings[annotation.item]?.let { meaning ->
                        onWordClick(annotation.item, meaning)
                    }
                }
        }
    )
}

@Composable
fun PoemOfTheDayScreen(repository: PoemRepository) {
    val context = LocalContext.current
    val poem = remember { repository.getPoemOfTheDay() }
    var showBhavartha by remember { mutableStateOf(false) }
    var selectedWord by remember { mutableStateOf<Pair<String, String>?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var ttsInitialized by remember { mutableStateOf(false) }


    // Initialize Text-to-Speech
    var textToSpeech by remember {
        mutableStateOf<TextToSpeech?>(null)
    }

    // Initialize TTS when component is first created
    DisposableEffect(Unit) {
        val tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Set language to Kannada
                val result = textToSpeech?.setLanguage(Locale("kn", "IN"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Kannada not available, try English as fallback
                    textToSpeech?.setLanguage(Locale.ENGLISH)
                }
                ttsInitialized = true
            }
        }
        textToSpeech = tts

        onDispose {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        }
    }

    // Function to handle TTS playback
    fun toggleTextToSpeech() {
        if (poem == null) return

        if (isPlaying) {
            // Stop speaking
            textToSpeech?.stop()
            isPlaying = false
        } else {
            // Start speaking the poem
            if (ttsInitialized) {
                textToSpeech?.speak(
                    poem.text,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    poem.id.toString()
                )
                isPlaying = true

                // Set up listener to update isPlaying when speech ends
                // Note: This is a simplified approach
            } else {
                // TTS not ready yet
                println("Text-to-Speech not initialized yet")
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        if (poem != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Date Info Card (for demonstration purposes)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "📅 ಮುಂದಿನ ದಿನಗಳ ಕವನಗಳು",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        run {
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider()
                            Spacer(modifier = Modifier.height(8.dp))

                            val epochDate = java.time.LocalDate.of(2024, 1, 1)
                            val today = java.time.LocalDate.now()

                            Text(
                                text = "� ಮುಂದಿನ ದಿನಗಳ ಕವನಗಳು:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            val allPoems = repository.getAllPoems()
                            for (i in 1..3) {
                                val futureDate = today.plusDays(i.toLong())
                                val futureDays = java.time.temporal.ChronoUnit.DAYS.between(epochDate, futureDate)
                                val futureIndex = (futureDays % 50).toInt()
                                val futurePoem = allPoems.getOrNull(futureIndex)

                                val dateFormatter = java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy")

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = futureDate.format(dateFormatter),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                                    )
                                    Text(
                                        text = futurePoem?.title ?: "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Poem Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title
                        Text(
                            text = poem.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Poet name
                        Text(
                            text = "- ${poem.poet}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Poem text with clickable words
                        PoemTextWithMeanings(
                            text = poem.text,
                            wordMeanings = poem.wordMeanings,
                            onWordClick = { word, meaning ->
                                selectedWord = Pair(word, meaning)
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Audio control button (Text-to-Speech)
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalButton(
                                onClick = { toggleTextToSpeech() },
                                modifier = Modifier.width(150.dp),
                                enabled = ttsInitialized
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Stop" else "Play"
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isPlaying) "ನಿಲ್ಲಿಸಿ" else "ಕೇಳಿ")
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Bhavartha toggle
                        OutlinedButton(
                            onClick = { showBhavartha = !showBhavartha },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (showBhavartha) "ಭಾವಾರ್ಥ ಮರೆಮಾಡಿ" else "ಭಾವಾರ್ಥ ತೋರಿಸಿ")
                        }

                        // Bhavartha content
                        if (showBhavartha) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "ಭಾವಾರ್ಥ:",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = poem.bhavartha,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Text(
                text = "ಕವನ ಲಭ್ಯವಿಲ್ಲ",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Word meaning dialog
        selectedWord?.let { (word, meaning) ->
            AlertDialog(
                onDismissRequest = { selectedWord = null },
                title = { Text(word) },
                text = { Text(meaning) },
                confirmButton = {
                    TextButton(onClick = { selectedWord = null }) {
                        Text("ಮುಚ್ಚಿ")
                    }
                }
            )
        }
    }
}
