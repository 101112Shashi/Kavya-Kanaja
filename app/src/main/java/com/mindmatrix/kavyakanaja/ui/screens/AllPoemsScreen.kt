package com.mindmatrix.kavyakanaja.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mindmatrix.kavyakanaja.data.PoemRepository
import com.mindmatrix.kavyakanaja.model.Poem
import java.util.Locale

@Composable
fun AllPoemsScreen(repository: PoemRepository) {
    val poems = remember { repository.getAllPoems() }
    var selectedPoem by remember { mutableStateOf<Poem?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(poems) { poem ->
            PoemListItem(
                poem = poem,
                onClick = { selectedPoem = poem }
            )
        }
    }

    // Full poem dialog
    selectedPoem?.let { poem ->
        PoemDetailDialog(
            poem = poem,
            onDismiss = { selectedPoem = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoemListItem(
    poem: Poem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(8.dp)),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = poem.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "- ${poem.poet}",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = poem.text.split("\n").firstOrNull() ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            if (poem.audioFile != null) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Has audio",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun PoemDetailDialog(
    poem: Poem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showBhavartha by remember { mutableStateOf(false) }
    var selectedWord by remember { mutableStateOf<Pair<String, String>?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var ttsInitialized by remember { mutableStateOf(false) }

    // Initialize Text-to-Speech
    var textToSpeech by remember {
        mutableStateOf<TextToSpeech?>(null)
    }

    DisposableEffect(Unit) {
        val tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = textToSpeech?.setLanguage(Locale("kn", "IN"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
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

    fun toggleTextToSpeech() {
        if (isPlaying) {
            textToSpeech?.stop()
            isPlaying = false
        } else {
            if (ttsInitialized) {
                textToSpeech?.speak(
                    poem.text,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    poem.id.toString()
                )
                isPlaying = true
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = poem.title,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "- ${poem.poet}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        text = {
            Column {
                PoemTextWithMeanings(
                    text = poem.text,
                    wordMeanings = poem.wordMeanings,
                    onWordClick = { word, meaning ->
                        selectedWord = Pair(word, meaning)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Play button
                FilledTonalButton(
                    onClick = { toggleTextToSpeech() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = ttsInitialized
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Stop" else "Play"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isPlaying) "ನಿಲ್ಲಿಸಿ" else "ಕೇಳಿ")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { showBhavartha = !showBhavartha },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (showBhavartha) "ಭಾವಾರ್ಥ ಮರೆಮಾಡಿ" else "ಭಾವಾರ್ಥ ತೋರಿಸಿ")
                }

                if (showBhavartha) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = poem.bhavartha,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("ಮುಚ್ಚಿ")
            }
        }
    )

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
