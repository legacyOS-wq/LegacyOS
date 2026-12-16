package com.legacy.os

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.URI

private val SecurityBackground = Color(0xFF050B16)
private val SecuritySurface = Color(0xFF0D1B2C)
private val SecurityBlue = Color(0xFF35BFFF)
private val SecurityMuted = Color(0xFF91AFC8)

internal data class LinkAssessment(
    val title: String,
    val explanation: String,
    val indicators: List<String>
)

@Composable
fun LegacySecurityCentre(onBack: () -> Unit) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val feedbackStore = remember {
        context.getSharedPreferences("legacy_security_feedback", android.content.Context.MODE_PRIVATE)
    }
    var lastSavedFeedback by remember {
        mutableStateOf(feedbackStore.getString("last_choice", null))
    }
    var submittedLink by remember { mutableStateOf("") }
    var assessment by remember { mutableStateOf<LinkAssessment?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SecurityBackground)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = SecurityBlue)
                Text(" BACK", color = SecurityBlue)
            }
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.Security, contentDescription = null, tint = SecurityBlue)
        }
        Text(
            "SECURITY CENTRE",
            color = Color.White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Text(
            "Check a link before opening it.",
            color = SecurityMuted,
            fontSize = 14.sp
        )
        OutlinedTextField(
            value = submittedLink,
            onValueChange = {
                submittedLink = it
                assessment = null
                feedback = null
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Website link", color = SecurityMuted) },
            placeholder = { Text("Paste a link here", color = SecurityMuted) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
            shape = RoundedCornerShape(16.dp)
        )
        Button(
            onClick = {
                assessment = assessSubmittedLink(submittedLink)
                feedback = null
            },
            enabled = submittedLink.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = SecurityBlue)
        ) {
            Text("CHECK LINK", color = SecurityBackground, fontWeight = FontWeight.Bold)
        }

        assessment?.let { result ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SecuritySurface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        result.title,
                        color = if (result.indicators.isEmpty()) SecurityBlue else Color(0xFFFFC266),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(result.explanation, color = Color.White, fontSize = 13.sp)
                    result.indicators.forEach { indicator ->
                        Text("• $indicator", color = SecurityMuted, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Was this assessment useful?", color = Color.White, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Scam", "Safe", "Not sure").forEach { choice ->
                            TextButton(onClick = {
                                feedback = choice
                                feedbackStore.edit().putString("last_choice", choice).apply()
                                lastSavedFeedback = choice
                            }) {
                                Text(choice, color = if (feedback == choice) SecurityBlue else SecurityMuted)
                            }
                        }
                    }
                    feedback?.let {
                        Text("Feedback selected: $it", color = SecurityBlue, fontSize = 12.sp)
                    }
                    TextButton(onClick = {
                        val reportText = buildString {
                            appendLine("LEGACY SECURITY link assessment")
                            appendLine("Submitted address: $submittedLink")
                            appendLine("Assessment: ${result.title}")
                            appendLine(result.explanation)
                            result.indicators.forEach { appendLine("- $it") }
                            appendLine("This is a local heuristic result, not a verified threat report.")
                        }
                        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, reportText)
                        }
                        runCatching {
                            context.startActivity(
                                android.content.Intent.createChooser(shareIntent, "Review and share report")
                            )
                        }.onFailure {
                            android.widget.Toast.makeText(
                                context,
                                "Android could not open the share sheet.",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    }) {
                        Text("SHARE AS REPORT", color = SecurityBlue, fontSize = 11.sp)
                    }
                    Text(
                        "Review the report in Android's share sheet. Nothing is submitted by LEGACY OS.",
                        color = SecurityMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }
        lastSavedFeedback?.let { saved ->
            Text("Last feedback saved on this device: $saved", color = SecurityMuted, fontSize = 11.sp)
            TextButton(onClick = {
                feedbackStore.edit().remove("last_choice").apply()
                lastSavedFeedback = null
            }) {
                Text("CLEAR SAVED FEEDBACK", color = SecurityBlue, fontSize = 10.sp)
            }
        }
        Text(
            "Checks run on this device. Feedback saves only your last selected category locally; the link itself is not saved or sent. This checker does not contact a threat database. No warning does not mean a link is safe.",
            color = SecurityMuted,
            fontSize = 11.sp
        )
    }
}

internal fun assessSubmittedLink(input: String): LinkAssessment {
    val candidate = input.trim()
    val hasExplicitScheme = Regex("^[A-Za-z][A-Za-z0-9+.-]*:").containsMatchIn(candidate)
    val usesHttpScheme = candidate.startsWith("http://", ignoreCase = true) ||
        candidate.startsWith("https://", ignoreCase = true)
    if (hasExplicitScheme && !usesHttpScheme) {
        return LinkAssessment(
            "LINK COULD NOT BE CHECKED",
            "This checker only examines HTTP and HTTPS website addresses. No safety conclusion was made.",
            emptyList()
        )
    }
    val normalized = if (usesHttpScheme) candidate else "https://$candidate"
    val uri = runCatching { URI(normalized) }.getOrNull()
    val host = uri?.host?.trimEnd('.')?.lowercase()

    if (uri == null || host.isNullOrBlank() || host.any { it.isWhitespace() }) {
        return LinkAssessment(
            "LINK COULD NOT BE CHECKED",
            "Enter a complete website address, such as example.com. No safety conclusion was made.",
            emptyList()
        )
    }

    if (!uri.scheme.equals("http", ignoreCase = true) &&
        !uri.scheme.equals("https", ignoreCase = true)
    ) {
        return LinkAssessment(
            "LINK COULD NOT BE CHECKED",
            "This checker only examines HTTP and HTTPS website addresses. No safety conclusion was made.",
            emptyList()
        )
    }

    val indicators = mutableListOf<String>()
    if (uri.rawUserInfo != null) {
        indicators += "The address contains text before the host that can disguise the real destination."
    }
    if (isIpv4Address(host)) {
        indicators += "The destination uses a numeric IP address instead of a normal domain name."
    }
    if (host.split('.').any { it.startsWith("xn--") }) {
        indicators += "The domain contains an internationalised label that may visually imitate another domain."
    }
    val shorteners = setOf("bit.ly", "tinyurl.com", "t.co", "is.gd", "ow.ly", "cutt.ly")
    if (host in shorteners) {
        indicators += "This is a link-shortening service, so the final destination is hidden until opened."
    }
    if (uri.scheme.equals("http", ignoreCase = true)) {
        indicators += "The link uses HTTP rather than HTTPS, so the connection is not protected by TLS."
    }

    return if (indicators.isEmpty()) {
        LinkAssessment(
            "NO OBVIOUS URL WARNING SIGNS",
            "The basic checks did not find the patterns this version knows how to recognise. This does not verify the website or prove it is safe.",
            emptyList()
        )
    } else {
        LinkAssessment(
            "POTENTIALLY SUSPICIOUS LINK",
            "One or more URL characteristics need attention. These indicators are not proof of a scam.",
            indicators
        )
    }
}


private fun isIpv4Address(host: String): Boolean {
    val octets = host.split('.')
    return octets.size == 4 && octets.all { octet ->
        octet.isNotEmpty() &&
            octet.all(Char::isDigit) &&
            octet.toIntOrNull()?.let { it in 0..255 } == true
    }
}
