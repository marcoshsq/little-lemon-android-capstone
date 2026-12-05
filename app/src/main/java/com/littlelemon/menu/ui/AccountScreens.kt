package com.littlelemon.menu.ui

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.littlelemon.menu.R
import com.littlelemon.menu.data.UserPreferences
import com.littlelemon.menu.data.UserProfile
import com.littlelemon.menu.ui.theme.LemonDarkGray
import com.littlelemon.menu.ui.theme.LemonGreen
import com.littlelemon.menu.ui.theme.LemonYellow
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(preferences: UserPreferences, onRegistered: () -> Unit) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val firstNameInvalid = firstName.isBlank()
    val lastNameInvalid = lastName.isBlank()
    val emailInvalid = !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { LemonLogo() }
        Surface(color = LemonGreen, contentColor = androidx.compose.ui.graphics.Color.White) {
            Text("Let's get to know you",
                Modifier.fillMaxWidth().padding(24.dp),
                style = MaterialTheme.typography.headlineLarge)
        }
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Personal information", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = firstName, onValueChange = { firstName = it },
                label = { Text("First name") }, singleLine = true,
                isError = submitted && firstNameInvalid,
                supportingText = if (submitted && firstNameInvalid) { { Text("First name is required") } } else null,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = lastName, onValueChange = { lastName = it },
                label = { Text("Last name") }, singleLine = true,
                isError = submitted && lastNameInvalid,
                supportingText = if (submitted && lastNameInvalid) { { Text("Last name is required") } } else null,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email, onValueChange = { email = it },
                label = { Text("Email") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = submitted && emailInvalid,
                supportingText = if (submitted && emailInvalid) { { Text("Enter a valid email address") } } else null,
                modifier = Modifier.fillMaxWidth()
            )
            if (saveFailed) {
                Text("Could not save your information. Please try again.",
                    color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = {
                    submitted = true
                    if (!firstNameInvalid && !lastNameInvalid && !emailInvalid) {
                        saving = true
                        saveFailed = false
                        scope.launch {
                            if (preferences.register(UserProfile(firstName, lastName, email))) {
                                onRegistered()
                            } else {
                                saveFailed = true
                            }
                            saving = false
                        }
                    }
                },
                enabled = !saving,
                colors = ButtonDefaults.buttonColors(containerColor = LemonYellow, contentColor = LemonDarkGray),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text(if (saving) "Saving…" else "Register") }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun ProfileScreen(profile: UserProfile, preferences: UserPreferences, onBack: () -> Unit, onLoggedOut: () -> Unit) {
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_back), contentDescription = "Back")
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { LemonLogo() }
            Spacer(Modifier.width(48.dp))
        }
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Personal information", style = MaterialTheme.typography.titleLarge)
            Icon(painterResource(R.drawable.ic_profile), contentDescription = null,
                modifier = Modifier.size(80.dp), tint = LemonGreen)
            OutlinedTextField(profile.firstName, {}, label = { Text("First name") },
                readOnly = true, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(profile.lastName, {}, label = { Text("Last name") },
                readOnly = true, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(profile.email, {}, label = { Text("Email") },
                readOnly = true, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (saveFailed) Text("Could not log out. Please try again.", color = MaterialTheme.colorScheme.error)
            Button(
                onClick = {
                    saving = true
                    saveFailed = false
                    scope.launch {
                        if (preferences.logOut()) onLoggedOut() else saveFailed = true
                        saving = false
                    }
                },
                enabled = !saving,
                colors = ButtonDefaults.buttonColors(containerColor = LemonYellow, contentColor = LemonDarkGray),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Log out") }
            Spacer(Modifier.height(16.dp))
        }
    }
}
