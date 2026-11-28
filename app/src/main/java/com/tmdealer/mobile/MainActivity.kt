package com.tmdealer.mobile

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import retrofit2.HttpException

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
    val context = LocalContext.current
    val api = remember { ApiClient.create(context) }
    val navStack = remember {
        mutableStateListOf(if (TokenStorage.get(context) == null) "home" else "checking")
    }
    val page = navStack.last()
    var currentUser by remember { mutableStateOf<UserDto?>(null) }
    var pendingEmail by remember { mutableStateOf("") }

    fun navigate(destination: String) { navStack.add(destination) }
    fun replacePage(destination: String) { navStack[navStack.lastIndex] = destination }
    fun goBack() {
        if (navStack.size > 1) navStack.removeAt(navStack.lastIndex)
    }
    fun logout() {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            runCatching { api.logout() }
        }
        TokenStorage.clear(context)
        currentUser = null
        navStack.clear()
        navStack.add("home")
    }

    BackHandler(enabled = navStack.size > 1) { goBack() }

    LaunchedEffect(page) {
        if (page == "checking") {
            try {
                val response = api.me()
                val userJson = response.getAsJsonObject("user")
                val role = userJson?.get("role")?.asString ?: "user"
                currentUser = UserDto(
                    id = userJson?.get("id")?.asLong ?: 0,
                    full_name = userJson?.get("full_name")?.asString,
                    username = userJson?.get("username")?.asString,
                    email = userJson?.get("email")?.asString,
                    phone = userJson?.get("phone")?.asString,
                    role = role,
                    status = userJson?.get("status")?.asString
                )
                replacePage(if (role.equals("manufacturer", true)) "manufacturer" else "user")
            } catch (_: Exception) {
                TokenStorage.clear(context)
                replacePage("home")
            }
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            onPrimary = Color.White,
            background = Pale,
            surface = Color.White
        )
    ) {
        Surface(Modifier.fillMaxSize().safeDrawingPadding(), color = Pale) {
            when (page) {
                "home" -> LandingPage(onSignIn = { navigate("login") }, onRegister = { navigate("register") })
                "login" -> LoginPage(
                    api = api, onBack = { goBack() }, onRegister = { navigate("register") },
                    onSuccess = { user ->
                        currentUser = user
                        replacePage(if (user.role.equals("manufacturer", true)) "manufacturer" else "user")
                    }
                )
                "register" -> RegisterPage(
                    api = api, onBack = { goBack() },
                    onRegistered = { email -> pendingEmail = email; navigate("verify") }
                )
                "verify" -> VerifyPage(
                    api = api, email = pendingEmail, onBack = { goBack() },
                    onVerified = { replacePage("login") }
                )
                "user" -> DashboardPage(
                    user = currentUser, manufacturer = false,
                    onScan = { navigate("scan") }, onHistory = { navigate("history") },
                    onStats = { navigate("stats") }, onSettings = { navigate("account") },
                    onLogout = { logout() }
                )
                "manufacturer" -> DashboardPage(
                    user = currentUser, manufacturer = true,
                    onScan = { navigate("scan") }, onHistory = { navigate("history") },
                    onStats = { navigate("stats") }, onSettings = { navigate("account") },
                    onLogout = { logout() }
                )
                "account" -> AccountPage(user = currentUser, onBack = { goBack() },
                    onChangePassword = { navigate("password") },
                    onApplyManufacturer = { navigate("manufacturer-application") },
                    onLogout = { logout() })
                "password" -> PasswordResetPage(api = api, email = currentUser?.email.orEmpty(), onBack = { goBack() })
                "manufacturer-application" -> ManufacturerApplicationPage(onBack = { goBack() })
                "scan" -> ScanPage(api = api, manufacturer = currentUser?.role.equals("manufacturer", true), onBack = { goBack() })
                "history" -> DataPage(title = "Scan History", loader = { api.history() }, onBack = { goBack() })
                "stats" -> DataPage(title = "Statistics", loader = { api.statistics() }, onBack = { goBack() })
                else -> CenterMessage("Connecting to TMDealer…")
            }
        }
    }
}

@Composable
private fun LandingPage(onSignIn: () -> Unit, onRegister: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Brand()
            TextButton(onClick = onSignIn) { Text("Sign In", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
        }
        Column(
            Modifier.fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFFE3EDFF), Color(0xFFF4F7FC))))
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Surface(color = Color(0xFFD5E4FF), shape = RoundedCornerShape(50)) {
                Text("PRODUCT IDENTIFICATION PLATFORM", color = Blue, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp))
            }
            Text("Trust Every Product", color = Navy, fontSize = 33.sp, lineHeight = 39.sp,
                fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text("Verify with TMDealer", color = Blue, fontSize = 24.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text("Identify products, verify authenticity and connect manufacturers with customers through one simple platform.",
                color = Color(0xFF52627A), fontSize = 15.sp, lineHeight = 23.sp, textAlign = TextAlign.Center)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onRegister, modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(14.dp)) { Text("Create Account", fontWeight = FontWeight.Bold) }
                OutlinedButton(onClick = onSignIn, modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(14.dp)) { Text("Sign In", fontWeight = FontWeight.Bold) }
            }
            Box(
                Modifier.fillMaxWidth().height(178.dp)
                    .background(Brush.linearGradient(listOf(Color(0xFF102A56), Color(0xFF155EEF), Color(0xFF3995FF))), RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.QrCodeScanner, null, tint = Color.White, modifier = Modifier.size(58.dp))
                    Text("Scan • Verify • Trust", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Product information at your fingertips", color = Color(0xFFE1ECFF), fontSize = 13.sp)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TrustChip("QR verification", Modifier.weight(1f))
                TrustChip("Product details", Modifier.weight(1f))
                TrustChip("Manufacturer link", Modifier.weight(1f))
            }
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Text("One platform. More confidence.", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold)
            FeatureCard("QR Verification", "Scan a product code and access its verified information.")
            FeatureCard("Product Transparency", "Review product details, origin and manufacturer information before purchase.")
            FeatureCard("For Manufacturers", "Connect your products with customers through unique product identification.")
            Surface(
                color = Color(0xFFE8F0FF), shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Verified, null, tint = Blue, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Confidence starts with verification", color = Navy, fontWeight = FontWeight.Bold)
                        Text("Use TMDealer to check product identity with a QR scan.", color = Color(0xFF52627A), fontSize = 12.sp)
                    }
                }
            }
        }
        Text("© TMDealer • Product Identification Platform", color = Color(0xFF7A8799),
            fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(24.dp), textAlign = TextAlign.Center)
    }
}

@Composable
private fun TrustChip(label: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = Color.White.copy(alpha = 0.82f), shape = RoundedCornerShape(12.dp)) {
        Text(label, color = Navy, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 5.dp, vertical = 9.dp))
    }
}

@Composable
private fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(42.dp).background(Blue, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Text("TM", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }
        Text("TMDealer", color = Navy, fontWeight = FontWeight.Bold, fontSize = 21.sp)
    }
}

@Composable
private fun FeatureCard(title: String, description: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Navy, fontWeight = FontWeight.Bold)
            Text(description, color = Color(0xFF64748B), fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

@Composable
private fun LoginPage(api: TmDealerApi, onBack: () -> Unit, onRegister: () -> Unit, onSuccess: (UserDto) -> Unit) {
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    AuthFrame(title = "Welcome back", subtitle = "Sign in to your TMDealer account", onBack = onBack) {
        OutlinedTextField(login, { login = it; error = null }, label = { Text("Email or username") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
        OutlinedTextField(password, { password = it; error = null }, label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(14.dp))
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
        Button(
            onClick = {
                if (login.isBlank() || password.isBlank()) {
                    error = "Enter your email/username and password."
                } else {
                    busy = true
                    error = null
                    scope.launch {
                        try {
                            val result = api.login(LoginRequest(login.trim(), password))
                            if (!result.success || result.access_token.isNullOrBlank() || result.user == null) {
                                error = result.message ?: "Login failed."
                            } else {
                                TokenStorage.save(context, result.access_token)
                                onSuccess(result.user)
                            }
                        } catch (e: Exception) {
                            error = readableError(e)
                        } finally { busy = false }
                    }
                }
            },
            enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Sign In", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onRegister, modifier = Modifier.fillMaxWidth()) { Text("Don't have an account? Create one") }
    }
}

@Composable
private fun RegisterPage(api: TmDealerApi, onBack: () -> Unit, onRegistered: (String) -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AuthFrame(title = "Create account", subtitle = "Register your TMDealer account", onBack = onBack) {
        OutlinedTextField(fullName, { fullName = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(username, { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(email, { email = it }, label = { Text("Email address") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        OutlinedTextField(phone, { phone = it }, label = { Text("Phone number") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        OutlinedTextField(password, { password = it }, label = { Text("Password (minimum 12 characters)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
        OutlinedTextField(confirm, { confirm = it }, label = { Text("Confirm password") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp) }
        Button(onClick = {
            error = when {
                listOf(fullName, username, email, password, confirm).any { it.isBlank() } -> "Please complete all fields."
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email address."
                password.length < 12 -> "Password must contain at least 12 characters."
                password != confirm -> "Passwords do not match."
                else -> null
            }
            if (error == null) {
                busy = true
                scope.launch {
                    try {
                        val result = api.register(RegisterRequest(fullName.trim(), username.trim(), email.trim().lowercase(), phone.trim().ifBlank { null }, password, confirm))
                        if (result.success) onRegistered(email.trim())
                        else error = result.message ?: "Registration failed."
                    } catch (e: Exception) { error = readableError(e) }
                    finally { busy = false }
                }
            }
        }, enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(14.dp)) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Create Account", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun VerifyPage(api: TmDealerApi, email: String, onBack: () -> Unit, onVerified: () -> Unit) {
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AuthFrame(title = "Verify your email", subtitle = "Enter the six-digit code sent to $email", onBack = onBack) {
        OutlinedTextField(code, { value -> code = value.filter(Char::isDigit).take(6) },
            label = { Text("Verification code") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        message?.let { Text(it, color = if (isError) MaterialTheme.colorScheme.error else Color(0xFF16834A), fontSize = 13.sp) }
        Button(onClick = {
            if (code.length != 6) {
                message = "Enter the complete six-digit code."
                isError = true
            } else {
                busy = true
                scope.launch {
                    try {
                        val result = api.verifyEmail(VerifyEmailRequest(email, code))
                        if (result.success) onVerified()
                        else { message = result.message ?: "Verification failed."; isError = true }
                    } catch (e: Exception) { message = readableError(e); isError = true }
                    finally { busy = false }
                }
            }
        }, enabled = !busy, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Verify Email")
        }
        OutlinedButton(onClick = {
            busy = true
            scope.launch {
                try {
                    val result = api.resendVerification(ResendCodeRequest(email))
                    message = result.message ?: if (result.success) "A new code has been sent." else "Could not resend the code."
                    isError = !result.success
                } catch (e: Exception) { message = readableError(e); isError = true }
                finally { busy = false }
            }
        }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Resend verification code") }
    }
}

@Composable
private fun AuthFrame(title: String, subtitle: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
        Spacer(Modifier.height(4.dp))
        Text(title, color = Navy, fontSize = 29.sp, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = Color(0xFF64748B))
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun AccountPage(
    user: UserDto?,
    onBack: () -> Unit,
    onChangePassword: () -> Unit,
    onApplyManufacturer: () -> Unit,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text("Account & Settings", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Personal information", color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                ProductField("Full name", user?.full_name)
                ProductField("Username", user?.username)
                ProductField("Email", user?.email)
                ProductField("Phone", user?.phone)
                ProductField("Account type", user?.role?.replaceFirstChar { it.uppercase() } ?: "User")
                ProductField("Account status", user?.status)
            }
        }
        Text("Security", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        DashboardAction(Icons.Default.Verified, "Reset password", "Send a secure password reset link to your email", onChangePassword)
        Text("Account type", color = Navy, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (!user?.role.equals("manufacturer", true)) {
            DashboardAction(Icons.Default.Factory, "Apply for Manufacturer", "Request a manufacturer account for your company", onApplyManufacturer)
        } else {
            FeatureCard("Manufacturer account", "Your account is registered with the Manufacturer role.")
        }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Logout, null)
            Spacer(Modifier.width(8.dp))
            Text("Sign Out")
        }
    }
}

@Composable
private fun PasswordResetPage(api: TmDealerApi, email: String, onBack: () -> Unit) {
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text("Password reset", color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Text("We will send a secure password reset link to the email address registered to your TMDealer account.",
            color = Color(0xFF64748B))
        Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
            Text(email.ifBlank { "No email address is available for this account." },
                color = Navy, modifier = Modifier.fillMaxWidth().padding(16.dp), fontWeight = FontWeight.SemiBold)
        }
        message?.let { Text(it, color = if (isError) MaterialTheme.colorScheme.error else Color(0xFF16834A)) }
        Button(
            enabled = !busy && email.isNotBlank(),
            onClick = {
                busy = true
                message = null
                scope.launch {
                    try {
                        val result = api.forgotPassword(ResendCodeRequest(email))
                        message = result.message ?: if (result.success) "If the account exists, a reset link has been sent." else "Unable to request a password reset."
                        isError = !result.success
                    } catch (e: Exception) {
                        message = readableError(e)
                        isError = true
                    } finally { busy = false }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Send reset link")
        }
    }
}

@Composable
private fun ManufacturerApplicationPage(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text("Manufacturer application", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text("The mobile application form must use the same fields and submission handler as the TMDealer website.",
            color = Color(0xFF52627A))
        Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Application form is not connected yet", color = Navy, fontWeight = FontWeight.Bold)
                Text("I need the website's account.php / manufacturer application handler and its form-processing PHP file to reproduce the exact company fields, validation and approval workflow. No application will be submitted from this screen until it is connected to the real backend.",
                    color = Color(0xFF64748B), fontSize = 13.sp, lineHeight = 19.sp)
            }
        }
    }
}

@Composable
private fun DashboardPage(
    user: UserDto?,
    manufacturer: Boolean,
    onScan: () -> Unit,
    onHistory: () -> Unit,
    onStats: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Brand()
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSettings) { Icon(Icons.Default.Person, contentDescription = "Account settings", tint = Navy) }
                IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, contentDescription = "Log out", tint = Navy) }
            }
        }
        Text(if (manufacturer) "Manufacturer Dashboard" else "Welcome to TMDealer",
            color = Navy, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        Text(user?.full_name ?: user?.username ?: "TMDealer account", color = Color(0xFF64748B))
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, tint = Blue, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(user?.email ?: "Signed in", color = Navy, fontWeight = FontWeight.Bold)
                    Text(if (manufacturer) "Manufacturer account" else "Customer account", color = Color(0xFF64748B), fontSize = 12.sp)
                }
            }
        }
        if (manufacturer) {
            Text("Manage your product activity and review platform statistics.", color = Color(0xFF64748B))
            DashboardAction(Icons.Default.Factory, "Manufacturer workspace", "Product and account tools", onStats)
        } else {
            Text("Scan a product QR code to check its information and authenticity.", color = Color(0xFF64748B))
        }
        DashboardAction(Icons.Default.QrCodeScanner, "Scan QR Code", "Verify a product", onScan)
        DashboardAction(Icons.Default.History, "Scan History", "View your recent activity", onHistory)
        DashboardAction(Icons.Default.BarChart, "Statistics", "Review account statistics", onStats)
    }
}

@Composable
private fun DashboardAction(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Blue, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Navy, fontWeight = FontWeight.Bold)
                Text(subtitle, color = Color(0xFF64748B), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ScanPage(api: TmDealerApi, manufacturer: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var result by remember { mutableStateOf<JsonObject?>(null) }
    var scannedCode by remember { mutableStateOf("") }
    var saleMessage by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var scanning by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
    }

    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text("Scan Product QR", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text("Point your camera at a TMDealer product QR code.", color = Color(0xFF64748B))
        if (!hasPermission) {
            Spacer(Modifier.weight(1f))
            Text("Camera permission is required to scan product codes.", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }, modifier = Modifier.fillMaxWidth()) {
                Text("Allow Camera")
            }
            Spacer(Modifier.weight(1f))
        } else {
            Box(Modifier.weight(1f).fillMaxWidth().background(Color.Black, RoundedCornerShape(18.dp))) {
                if (scanning && !busy && result == null) QrCameraPreview { code ->
                    if (!busy && result == null) {
                        scanning = false
                        scannedCode = code
                        busy = true
                        scope.launch {
                            try {
                                val response = api.scan(ScanRequest(code))
                                result = response
                                if (response.get("success")?.asBoolean == false || response.get("found")?.asBoolean == false) error = response.get("message")?.asString ?: "Product not found."
                            } catch (e: Exception) { error = readableError(e) }
                            finally { busy = false }
                        }
                    }
                }
                if (busy) CircularProgressIndicator(Modifier.align(Alignment.Center), color = Color.White)
            }
            error?.let { message ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(message, color = MaterialTheme.colorScheme.error)
                    if (result == null && !busy) {
                        OutlinedButton(onClick = { error = null; scanning = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Try scanning again")
                        }
                    }
                }
            }
            result?.let { response ->
                val product = response.getAsJsonObject("product")
                Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            if (response.get("found")?.asBoolean == true) "Product verified" else "Verification result",
                            color = Navy, fontWeight = FontWeight.Bold
                        )
                        if (product != null) {
                            ProductField("Product", product.stringValue("product_name", "name"))
                            ProductField("Model", product.stringValue("model"))
                            ProductField("Manufacturer", product.stringValue("manufacturer_name"))
                            ProductField("Category", product.stringValue("category_name"))
                            ProductField("Country of origin", product.stringValue("country_of_origin"))
                            ProductField("Description", product.stringValue("description"))
                            ProductField("QR code", product.stringValue("code_value"))
                            if (product.get("is_sold")?.asBoolean == true) {
                                Text("SOLD", color = Color(0xFFB42318), fontWeight = FontWeight.Bold)
                                ProductField("Sold at", product.stringValue("sold_at"))
                                ProductField("Sold by", product.stringValue("sold_by_name"))
                            } else if (manufacturer) {
                                Button(
                                    enabled = !busy,
                                    onClick = {
                                        busy = true
                                        scope.launch {
                                            try {
                                                val sale = api.sell(ScanRequest(scannedCode))
                                                saleMessage = sale.get("message")?.asString
                                                    ?: if (sale.get("success")?.asBoolean == true) "Sale registered successfully." else "Sale could not be registered."
                                                if (sale.get("success")?.asBoolean == true) product.addProperty("is_sold", true)
                                            } catch (e: Exception) {
                                                saleMessage = readableError(e)
                                            } finally { busy = false }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Mark as sold") }
                            }
                        } else {
                            Text(response.get("message")?.asString ?: "No product details returned.", color = Color(0xFF52627A))
                        }
                        saleMessage?.let { Text(it, color = Blue, fontSize = 13.sp) }
                    }
                }
                Button(onClick = { result = null; error = null; saleMessage = null; scanning = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Scan Another Product")
                }
            }
        }
    }
}

@Composable
private fun DataPage(title: String, loader: suspend () -> JsonObject, onBack: () -> Unit) {
    var data by remember { mutableStateOf<JsonObject?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    LaunchedEffect(title) {
        try { data = loader() }
        catch (e: Exception) { error = readableError(e) }
        finally { loading = false }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(title, color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        when {
            loading -> CircularProgressIndicator()
            error != null -> Text(error!!, color = MaterialTheme.colorScheme.error)
            title == "Statistics" && data != null -> {
                val stats = data!!.getAsJsonObject("statistics") ?: data!!
                Text("Your activity", color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DataMetric("Total scans", stats.stringValue("total_scans") ?: "0", Modifier.weight(1f))
                    DataMetric("Found", stats.stringValue("found_scans") ?: "0", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DataMetric("Not found", stats.stringValue("not_found_scans") ?: "0", Modifier.weight(1f))
                    DataMetric("Last scan", stats.stringValue("last_scanned_at") ?: "—", Modifier.weight(1f))
                }
            }
            title == "Scan History" && data != null -> {
                val items = data!!.getAsJsonArray("items")
                if (items == null || items.size() == 0) {
                    Text("No scan history yet.", color = Color(0xFF64748B))
                } else {
                    items.forEach { element ->
                        val item = element.asJsonObject
                        Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.stringValue("product_name") ?: item.stringValue("code_value") ?: "Scanned product",
                                    color = Navy, fontWeight = FontWeight.Bold)
                                ProductField("Code", item.stringValue("code_value"))
                                ProductField("Model", item.stringValue("model"))
                                ProductField("Manufacturer", item.stringValue("manufacturer_name"))
                                ProductField("Scanned at", item.stringValue("scanned_at"))
                                Text(item.stringValue("result") ?: "Unknown result",
                                    color = if (item.stringValue("result").equals("found", true)) Color(0xFF16834A) else Color(0xFFB42318),
                                    fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            data != null -> Surface(color = Color.White, shape = RoundedCornerShape(16.dp)) {
                Text(data!!.toString(), modifier = Modifier.padding(16.dp), color = Navy, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun DataMetric(label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier, color = Color.White, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, color = Color(0xFF64748B), fontSize = 11.sp)
            Text(value, color = Blue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
private fun CenterMessage(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(message, color = Navy) }
}

private fun readableError(error: Exception): String {
    if (error is HttpException) {
        val body = error.response()?.errorBody()?.string()
        if (!body.isNullOrBlank()) {
            return runCatching {
                com.google.gson.JsonParser.parseString(body).asJsonObject.get("message")?.asString
            }.getOrNull() ?: "Server error (HTTP ${error.code()})."
        }
        return "Server error (HTTP ${error.code()})."
    }
    return error.localizedMessage ?: "Network error. Please try again."
}


private fun JsonObject.stringValue(vararg keys: String): String? {
    for (key in keys) {
        val value = get(key)
        if (value != null && !value.isJsonNull) {
            val text = runCatching { value.asString }.getOrNull()
            if (!text.isNullOrBlank()) return text
        }
    }
    return null
}

@Composable
private fun ProductField(label: String, value: String?) {
    if (!value.isNullOrBlank()) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, color = Color(0xFF64748B), fontSize = 11.sp)
            Text(value, color = Navy, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
