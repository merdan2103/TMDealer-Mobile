package com.tmdealer.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF102A56)
private val Blue = Color(0xFF155EEF)
private val Pale = Color(0xFFF4F7FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TMDealerApp() }
    }
}

@Composable
private fun TMDealerApp() {
    var page by remember { mutableStateOf("home") }
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            onPrimary = Color.White,
            background = Pale,
            surface = Color.White
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = Pale) {
            when (page) {
                "login" -> LoginPage(onBack = { page = "home" })
                else -> LandingPage(onSignIn = { page = "login" }, onGetStarted = { page = "login" })
            }
        }
    }
}

@Composable
private fun LandingPage(onSignIn: () -> Unit, onGetStarted: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(42.dp).background(Blue, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("TM", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                }
                Text("TMDealer", color = Navy, fontWeight = FontWeight.Bold, fontSize = 21.sp)
            }
            TextButton(onClick = onSignIn) { Text("Sign In", fontWeight = FontWeight.Bold) }
        }

        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFFEAF1FF), Pale)))
                .padding(horizontal = 24.dp, vertical = 38.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Surface(color = Color(0xFFDCE8FF), shape = RoundedCornerShape(50)) {
                    Text("PRODUCT IDENTIFICATION PLATFORM", color = Blue, fontSize = 11.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                }
                Text("Trust Every Product", color = Navy, fontSize = 34.sp, lineHeight = 40.sp,
                    fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Text("Verify with TMDealer", color = Blue, fontSize = 25.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(
                    "Identify products, verify authenticity and connect manufacturers with customers through one simple platform.",
                    color = Color(0xFF52627A), fontSize = 15.sp, lineHeight = 23.sp,
                    textAlign = TextAlign.Center
                )
                Button(onClick = onGetStarted, shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp)) {
                    Text("Get Started", fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier.fillMaxWidth().height(150.dp)
                        .background(Brush.linearGradient(listOf(Navy, Blue)), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null,
                            tint = Color.White, modifier = Modifier.size(64.dp))
                        Text("Scan • Verify • Trust", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Product information at your fingertips", color = Color(0xFFDCE7FF), fontSize = 12.sp)
                    }
                }
            }
        }

        Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("One platform. More confidence.", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            FeatureCard(Icons.Default.Verified, "QR Verification", "Scan a product code and access its verified information.")
            FeatureCard(Icons.Default.Security, "Product Transparency", "Get clear product details and improve confidence before purchase.")
            FeatureCard(Icons.Default.Factory, "For Manufacturers", "Manage products and QR identification codes in one place.")
        }
        Text("© TMDealer • Product Identification Platform", color = Color(0xFF7A8799),
            fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(24.dp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun FeatureCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(46.dp).background(Color(0xFFEAF0FF), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Blue)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = Navy, fontWeight = FontWeight.Bold)
                Text(description, color = Color(0xFF64748B), fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun LoginPage(onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Pale).verticalScroll(rememberScrollState()).padding(24.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
        Spacer(Modifier.height(24.dp))
        Text("Welcome back", color = Navy, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("Sign in to your TMDealer account", color = Color(0xFF64748B), modifier = Modifier.padding(top = 8.dp, bottom = 28.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email or username") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(22.dp))
        Button(onClick = { }, modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)) { Text("Sign In") }
        Text("Login screen layout initialized. API authentication will be connected in the next implementation step.",
            color = Color(0xFF7A8799), fontSize = 12.sp, modifier = Modifier.padding(top = 18.dp))
    }
}
