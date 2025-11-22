package com.nightgoat.secretsanta

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SecretSantaUI() {
    val engine = remember { SecretSantaEngine() }
    val state by engine.state.collectAsState()
    val participants = state.participants
    val pairs = state.pairs
    val restrictions = state.restrictions
    val status = state.status
    var showAddDialog by remember { mutableStateOf(false) }

    MaterialTheme {
        var showRestrictionDialog by remember { mutableStateOf(false) }
        var tempRestrictionA by remember { mutableStateOf("") }
        var tempRestrictionB by remember { mutableStateOf("") }
        Row(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // LEFT COLUMN ─ Participants + results
            Column(modifier = Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState())) {
                Text("Participants", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))

                participants.forEach { (n, l) ->
                    Text("• $n — ${if (l.isBlank()) "No wishlist" else l}")
                    Spacer(Modifier.height(4.dp))
                }

                Spacer(Modifier.height(16.dp))

                pairs.let { p ->
                    Text("Generated pairs", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    p.forEach { (giver, receiver) ->
                        val wish = participants.find { it.first == receiver }?.second
                        Text("$giver → $receiver")
                        if (!wish.isNullOrBlank()) Text("Wishlist: $wish")
                        Spacer(Modifier.height(8.dp))
                    }

                    // Restriction dialog
                    if (showRestrictionDialog) {
                        AlertDialog(
                            onDismissRequest = { showRestrictionDialog = false },
                            title = { Text("Add Restriction") },
                            text = {
                                Column {
                                    OutlinedTextField(
                                        tempRestrictionA,
                                        { tempRestrictionA = it },
                                        label = { Text("Participant 1") })
                                    OutlinedTextField(
                                        tempRestrictionB,
                                        { tempRestrictionB = it },
                                        label = { Text("Participant 2") })
                                }
                            },
                            confirmButton = {
                                Button(onClick = {
                                    if (tempRestrictionA.isNotBlank() && tempRestrictionB.isNotBlank()) {
                                        engine.addRestrictions(tempRestrictionB to tempRestrictionA)
                                    }
                                    showRestrictionDialog = false
                                }) { Text("Add") }
                            },
                            dismissButton = {
                                Button(onClick = { showRestrictionDialog = false }) { Text("Cancel") }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.width(24.dp))

            // RIGHT COLUMN ─ Buttons + Restrictions
            Column(
                modifier = Modifier.width(250.dp).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = { showAddDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Add participant")
                }

                Button(onClick = {
                    engine.generatePairs()
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Generate pairs")
                }

                Button(onClick = {
                    engine.printPairs()
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Save TXT Files")
                }

                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            engine.loadConfig()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Load config")
                    }
                    Button(
                        onClick = {
                            engine.saveConfig()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save config")
                    }
                }

                Button(
                    onClick = {
                        engine.reset()
                    }, modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Reset")
                }

                // Restrictions section
                Text("Restrictions", style = MaterialTheme.typography.titleMedium)
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    restrictions.forEach { (a, b) ->
                        Text("• $a ↔ $b", modifier = Modifier.padding(4.dp))
                    }
                }

                Button(onClick = {
                    // open dialog
                    tempRestrictionA = ""
                    tempRestrictionB = ""
                    showRestrictionDialog = true
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Add restriction")
                }

                if (status.isNotBlank()) Text(status)
            }
        }

        // Dialog for adding participant
        if (showAddDialog) {
            var name by remember { mutableStateOf("") }
            var link by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Add participant") },
                text = {
                    Column {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                        OutlinedTextField(
                            value = link,
                            onValueChange = { link = it },
                            label = { Text("Wishlist link") })
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (name.isNotBlank()) {
                            participants.add(name to link)
                            showAddDialog = false
                        }
                    }) { Text("Add") }
                },
                dismissButton = {
                    Button(onClick = { showAddDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}


