package com.safeconnect.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(viewModel: SafetyViewModel = viewModel { SafetyViewModel() }) {
    val uiState by viewModel.uiState.collectAsState()
    val contacts by viewModel.contacts.collectAsState()
    val alerts by viewModel.alerts.collectAsState()

    val primaryPink = Color(0xFFD81B60)
    val darkBg = Color(0xFFFDF7F9)

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = primaryPink,
            background = darkBg,
            surface = Color.White
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("SafeConnect", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("Women Safety Companion", fontSize = 12.sp, color = Color.Gray)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(
                        selected = uiState.selectedTab == 0,
                        onClick = { viewModel.selectTab(0) },
                        icon = { Text("🛡️", fontSize = 18.sp) },
                        label = { Text("Home / SOS") }
                    )
                    NavigationBarItem(
                        selected = uiState.selectedTab == 1,
                        onClick = { viewModel.selectTab(1) },
                        icon = { Text("📞", fontSize = 18.sp) },
                        label = { Text("Contacts (${contacts.size})") }
                    )
                    NavigationBarItem(
                        selected = uiState.selectedTab == 2,
                        onClick = { viewModel.selectTab(2) },
                        icon = { Text("📋", fontSize = 18.sp) },
                        label = { Text("History") }
                    )
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(darkBg)
                    .padding(padding)
                    .padding(16.dp)
            ) {
                uiState.statusMessage?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (uiState.isSosActive) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
                        ),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = msg,
                            modifier = Modifier.padding(12.dp),
                            color = if (uiState.isSosActive) Color(0xFFC62828) else Color(0xFF2E7D32),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                when (uiState.selectedTab) {
                    0 -> HomeSosScreen(
                        uiState = uiState,
                        contactCount = contacts.size,
                        onTriggerSos = { viewModel.triggerSos() },
                        onCancelSos = { viewModel.cancelSos() },
                        onToggleLocation = { viewModel.toggleLocationSharing() }
                    )
                    1 -> ContactsScreen(
                        contacts = contacts,
                        onAddContact = { n, p, r -> viewModel.addEmergencyContact(n, p, r) },
                        onDeleteContact = { viewModel.removeEmergencyContact(it) }
                    )
                    2 -> HistoryScreen(alerts = alerts)
                }
            }
        }
    }
}

@Composable
fun HomeSosScreen(
    uiState: SafetyUiState,
    contactCount: Int,
    onTriggerSos: () -> Unit,
    onCancelSos: () -> Unit,
    onToggleLocation: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Location Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Live Location Sharing", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(uiState.currentLocation, fontSize = 12.sp, color = Color.Gray)
                }
                Switch(
                    checked = uiState.isLiveLocationSharing,
                    onCheckedChange = { onToggleLocation() }
                )
            }
        }

        // Big Circular SOS Button
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(190.dp)
                    .clip(CircleShape)
                    .background(if (uiState.isSosActive) Color(0xFFB71C1C) else Color(0xFFE91E63))
                    .clickable {
                        if (uiState.isSosActive) onCancelSos() else onTriggerSos()
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (uiState.isSosActive) "ACTIVE" else "SOS",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (uiState.isSosActive) "Tap to Cancel" else "Tap for Help",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Will notify $contactCount trusted contacts with live GPS",
                fontSize = 13.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center
            )
        }

        // Quick Safety Status Footer
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Text("🚓 Police: 112", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text("👩 Women Helpline: 1091", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun ContactsScreen(
    contacts: List<EmergencyContact>,
    onAddContact: (String, String, String) -> Unit,
    onDeleteContact: (Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Text("Add Trusted Contact", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                modifier = Modifier.weight(1.4f)
            )
            OutlinedTextField(
                value = relation,
                onValueChange = { relation = it },
                label = { Text("Relation") },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                onAddContact(name, phone, relation)
                name = ""; phone = ""; relation = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Save Contact")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Saved Contacts (${contacts.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(contacts) { contact ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${contact.name} (${contact.relation})", fontWeight = FontWeight.Bold)
                            Text(contact.phone, fontSize = 13.sp, color = Color.Gray)
                        }
                        TextButton(onClick = { onDeleteContact(contact.id) }) {
                            Text("Remove", color = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(alerts: List<SafetyAlertLog>) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Safety & SOS Alert History", fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(alerts) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(log.status, fontWeight = FontWeight.Bold, color = Color(0xFFD81B60))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("📍 ${log.location}", fontSize = 13.sp)
                        Text("🕒 ${log.timestamp}", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}