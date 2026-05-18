package com.example.kavya_kanaja

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavya_kanaja.ui.theme.Typography
import org.json.JSONArray
import java.util.*

data class Poem(
    val title: String,
    val poet: String,
    val content: String,
    val bhavartha: String,
    val difficultWords: Map<String, String> = emptyMap()
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KavyaKanajaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    KavyaApp()
                }
            }
        }
    }
}

@Composable
fun KavyaKanajaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF8D6E63),
            secondary = Color(0xFFD7CCC8),
            background = Color(0xFFFDF5E6) // Old paper feel
        ),
        typography = Typography,
        content = content
    )
}

fun loadPoemsFromAssets(context: Context): List<Poem> {
    val poems = mutableListOf<Poem>()
    try {
        val jsonString = context.assets.open("poems.json").bufferedReader().use { it.readText() }
        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val difficultWordsMap = mutableMapOf<String, String>()
            val dwObj = obj.optJSONObject("difficultWords")
            dwObj?.keys()?.forEach { key ->
                difficultWordsMap[key] = dwObj.getString(key)
            }
            poems.add(
                Poem(
                    title = obj.getString("title"),
                    poet = obj.getString("poet"),
                    content = obj.getString("content"),
                    bhavartha = obj.getString("bhavartha"),
                    difficultWords = difficultWordsMap
                )
            )
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return poems
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun KavyaApp() {
    val context = LocalContext.current
    val poems = remember { loadPoemsFromAssets(context) }

    if (poems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No poems found. Please check assets/poems.json")
        }
        return
    }

    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val dailyPoem = poems[dayOfYear % poems.size]

    var selectedWord by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showBhavartha by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Kavya Kanaja",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        )
        Text(
            text = "Poem of the Day",
            style = MaterialTheme.typography.labelLarge,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = dailyPoem.title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "- ${dailyPoem.poet}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = dailyPoem.content,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 20.sp,
                        lineHeight = 32.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { 
                    Toast.makeText(context, "Playing recitation...", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Listen")
            }

            Button(
                onClick = { showBhavartha = !showBhavartha },
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.Info, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Bhavartha")
            }
        }

        if (showBhavartha) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Bhavartha (Meaning)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = dailyPoem.bhavartha)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (dailyPoem.difficultWords.isNotEmpty()) {
            Text(
                text = "Difficult Words (Tap for meaning)",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                dailyPoem.difficultWords.forEach { (word, meaning) ->
                    SuggestionChip(
                        onClick = { selectedWord = word to meaning },
                        label = { Text(word) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Divider()
        
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Poet's Corner",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.align(Alignment.Start)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Learn about Jnanpith awardees like Kuvempu, Bendre, and more.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.align(Alignment.Start)
        )
        
        TextButton(
            onClick = { Toast.makeText(context, "Coming soon!", Toast.LENGTH_SHORT).show() },
            modifier = Modifier.align(Alignment.Start)
        ) {
            Text("Explore Biographies →")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (selectedWord != null) {
        AlertDialog(
            onDismissRequest = { selectedWord = null },
            title = { Text(text = selectedWord?.first ?: "") },
            text = { Text(text = selectedWord?.second ?: "") },
            confirmButton = {
                TextButton(onClick = { selectedWord = null }) {
                    Text("Close")
                }
            }
        )
    }
}
