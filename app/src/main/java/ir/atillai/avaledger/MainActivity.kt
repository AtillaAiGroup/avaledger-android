package ir.atillai.avaledger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.atillai.avaledger.data.LedgerDatabase
import ir.atillai.avaledger.data.LedgerEntry
import ir.atillai.avaledger.parse.ParsedCommand
import ir.atillai.avaledger.parse.PersianCommandParser
import ir.atillai.avaledger.voice.SpeechInput
import ir.atillai.avaledger.voice.SpeechOutput
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = LedgerDatabase.get(this)
        val tts = SpeechOutput(this)
        setContent {
            MaterialTheme {
                var transcript by remember { mutableStateOf("") }
                var pending by remember { mutableStateOf<ParsedCommand?>(null) }
                var entries by remember { mutableStateOf<List<LedgerEntry>>(emptyList()) }
                val scope = rememberCoroutineScope()
                val speech = remember { SpeechInput(this) { text ->
                    transcript = text
                    pending = PersianCommandParser.parse(text)
                } }
                LaunchedEffect(Unit) { entries = db.dao().all() }
                Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("آوالجر — دفتر مالی صوتی", style = MaterialTheme.typography.headlineSmall)
                    Button(onClick = { speech.listen() }) { Text("🎙 بگو") }
                    if (transcript.isNotEmpty()) Text("شنیدم: $transcript")
                    pending?.let { cmd ->
                        Card {
                            Column(Modifier.padding(12.dp)) {
                                Text("${cmd.intentFa} — ${cmd.amountToman} تومان — ${cmd.category}")
                                Row {
                                    Button(onClick = {
                                        scope.launch {
                                            db.dao().insert(LedgerEntry(
                                                amountToman = cmd.amountToman.toString(),
                                                intent = cmd.intent.name, category = cmd.category,
                                                note = transcript, createdAt = System.currentTimeMillis()))
                                            entries = db.dao().all()
                                            tts.speak("ثبت شد")
                                            pending = null
                                        }
                                    }) { Text("تأیید و ثبت") }
                                    Spacer(Modifier.width(8.dp))
                                    OutlinedButton(onClick = { pending = null }) { Text("لغو") }
                                }
                            }
                        }
                    }
                    LazyColumn {
                        items(entries) { e -> Text("${e.intent} • ${e.amountToman} تومان • ${e.category}") }
                    }
                }
            }
        }
    }
}
