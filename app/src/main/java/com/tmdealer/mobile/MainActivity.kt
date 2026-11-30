package com.tmdealer.mobile

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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

private val LocalAppLanguage = androidx.compose.runtime.staticCompositionLocalOf { "en" }

private val appTranslations = mapOf(
    "Sign In" to listOf("Sign In", "Войти", "Giriş"),
    "Create Account" to listOf("Create Account", "Создать аккаунт", "Hasap döretmek"),
    "My Account" to listOf("My Account", "Мой аккаунт", "Meniň hasabym"),
    "Manage your TMDealer profile and account settings." to listOf("Manage your TMDealer profile and account settings.", "Управление профилем и настройками TMDealer.", "TMDealer profiliňizi we sazlamalaryňyzy dolandyryň."),
    "Retry" to listOf("Retry", "Повторить", "Gaýtadan synanyş"),
    "Profile" to listOf("Profile", "Профиль", "Profil"),
    "Full name" to listOf("Full name", "Полное имя", "Doly ady"),
    "Username" to listOf("Username", "Имя пользователя", "Ulanyjy ady"),
    "Email address" to listOf("Email address", "Адрес электронной почты", "Email salgysy"),
    "Phone" to listOf("Phone", "Телефон", "Telefon"),
    "Save profile" to listOf("Save profile", "Сохранить профиль", "Profili ýatda sakla"),
    "Change password" to listOf("Change password", "Изменить пароль", "Açar sözi üýtget"),
    "Current password" to listOf("Current password", "Текущий пароль", "Häzirki açar söz"),
    "New password (minimum 12 characters)" to listOf("New password (minimum 12 characters)", "Новый пароль (не менее 12 символов)", "Täze açar söz (iň az 12 harp)"),
    "Confirm new password" to listOf("Confirm new password", "Подтвердите новый пароль", "Täze açar sözi tassyklaň"),
    "Change email address" to listOf("Change email address", "Изменить email", "Email salgysyny üýtget"),
    "New email address" to listOf("New email address", "Новый email", "Täze email salgysy"),
    "Send verification code" to listOf("Send verification code", "Отправить код подтверждения", "Tassyklaýyş koduny iber"),
    "Email verification code" to listOf("Email verification code", "Код подтверждения email", "Email tassyklaýyş kody"),
    "Confirm email change" to listOf("Confirm email change", "Подтвердить смену email", "Email üýtgetmesini tassykla"),
    "Manufacturer application" to listOf("Manufacturer application", "Заявка производителя", "Öndüriji arzasy"),
    "Your application is under review." to listOf("Your application is under review.", "Ваша заявка рассматривается.", "Arzaňyza seredilýär."),
    "Your manufacturer application has been approved." to listOf("Your manufacturer application has been approved.", "Ваша заявка производителя одобрена.", "Öndüriji hökmünde arzanyňyz tassyklandy."),
    "Your application was rejected." to listOf("Your application was rejected.", "Ваша заявка отклонена.", "Arzaňyz ret edildi."),
    "Company details" to listOf("Company details", "Данные компании", "Kompaniýa maglumatlary"),
    "Company name *" to listOf("Company name *", "Название компании *", "Kompaniýanyň ady *"),
    "Registration number *" to listOf("Registration number *", "Регистрационный номер *", "Hasaba alyş belgisi *"),
    "Tax number (optional)" to listOf("Tax number (optional)", "Налоговый номер (необязательно)", "Salgyt belgisi (hökmany däl)"),
    "Country *" to listOf("Country *", "Страна *", "Ýurt *"),
    "Company address (optional)" to listOf("Company address (optional)", "Адрес компании (необязательно)", "Kompaniýanyň salgysy (hökmany däl)"),
    "Contact person *" to listOf("Contact person *", "Контактное лицо *", "Habarlaşylýan adam *"),
    "Company email (optional)" to listOf("Company email (optional)", "Email компании (необязательно)", "Kompaniýanyň email-i (hökmany däl)"),
    "Company phone (optional)" to listOf("Company phone (optional)", "Телефон компании (необязательно)", "Kompaniýanyň telefony (hökmany däl)"),
    "Sign Out" to listOf("Sign Out", "Выйти", "Hasapdan çyk"),
    "Manufacturer Dashboard" to listOf("Manufacturer Dashboard", "Кабинет производителя", "Öndürijiniň paneli"),
    "Welcome to TMDealer" to listOf("Welcome to TMDealer", "Добро пожаловать в TMDealer", "TMDealer-e hoş geldiňiz"),
    "Manufacturer account" to listOf("Manufacturer account", "Аккаунт производителя", "Öndüriji hasaby"),
    "Customer account" to listOf("Customer account", "Аккаунт пользователя", "Ulanyjy hasaby"),
    "Manage your product activity and review platform statistics." to listOf("Manage your product activity and review platform statistics.", "Управляйте товарами и просматривайте статистику платформы.", "Önüm işjeňligiňizi we platformanyň statistikasyny dolandyryň."),
    "Manufacturer workspace" to listOf("Manufacturer workspace", "Рабочее пространство производителя", "Öndürijiniň iş paneli"),
    "Product and account tools" to listOf("Product and account tools", "Инструменты товаров и аккаунта", "Önüm we hasap gurallary"),
    "Scan QR Code" to listOf("Scan QR Code", "Сканировать QR-код", "QR kody skanirle"),
    "Verify a product" to listOf("Verify a product", "Проверить товар", "Önümi barla"),
    "Scan History" to listOf("Scan History", "История сканирований", "Skan taryhy"),
    "View your recent activity" to listOf("View your recent activity", "Последние действия", "Soňky hereketler"),
    "Statistics" to listOf("Statistics", "Статистика", "Statistika"),
    "Review account statistics" to listOf("Review account statistics", "Просмотр статистики аккаунта", "Hasap statistikasyny gör"),
    "Scan Product QR" to listOf("Scan Product QR", "Сканирование QR-кода товара", "Önümiň QR koduny skanirle"),
    "Point your camera at a TMDealer product QR code." to listOf("Point your camera at a TMDealer product QR code.", "Наведите камеру на QR-код товара TMDealer.", "Kamerany TMDealer önüm QR koduna gönükdiriň."),
    "Allow Camera" to listOf("Allow Camera", "Разрешить камеру", "Kamera rugsat ber"),
    "Try scanning again" to listOf("Try scanning again", "Повторить сканирование", "Täzeden skanirle"),
    "Mark as sold" to listOf("Mark as sold", "Отметить как проданный", "Satylan diýip belle"),
    "Scan Another Product" to listOf("Scan Another Product", "Сканировать другой товар", "Başga önümi skanirle"),
    "Your activity" to listOf("Your activity", "Ваша активность", "Siziň işjeňligiňiz"),
    "No scan history yet." to listOf("No scan history yet.", "История сканирований пока пуста.", "Skan taryhy entek ýok."),
    "Welcome back" to listOf("Welcome back", "С возвращением", "Täzeden hoş geldiňiz"),
    "Sign in to your TMDealer account" to listOf("Sign in to your TMDealer account", "Войдите в аккаунт TMDealer", "TMDealer hasabyňyza giriň"),
    "Create account" to listOf("Create account", "Создать аккаунт", "Hasap döretmek"),
    "Register your TMDealer account" to listOf("Register your TMDealer account", "Зарегистрируйте аккаунт TMDealer", "TMDealer hasabyňyzy bellige alyň"),
    "Verify your email" to listOf("Verify your email", "Подтвердите email", "Email-iňizi tassyklaň"),
    "Enter the six-digit code sent to {email}" to listOf("Enter the six-digit code sent to {email}", "Введите шестизначный код, отправленный на {email}", "{email} salgysyna iberilen alty belgili kody giriziň"),
    "QR verification" to listOf("QR verification", "Проверка QR-кода", "QR barlagy"),
    "Product details" to listOf("Product details", "Информация о товаре", "Önüm maglumatlary"),
    "Manufacturer link" to listOf("Manufacturer link", "Связь с производителем", "Öndüriji bilen baglanyşyk"),
    "QR Verification" to listOf("QR Verification", "Проверка QR-кода", "QR barlagy"),
    "Scan a product code and access its verified information." to listOf("Scan a product code and access its verified information.", "Сканируйте код товара и получите проверенную информацию.", "Önüm koduny skanirläp, tassyklanan maglumatlary alyň."),
    "Product Transparency" to listOf("Product Transparency", "Прозрачность информации о товаре", "Önüm maglumatlarynyň aýdyňlygy"),
    "Review product details, origin and manufacturer information before purchase." to listOf("Review product details, origin and manufacturer information before purchase.", "Проверяйте описание, происхождение и производителя перед покупкой.", "Satyn almazdan ozal önümiň beýanyny, gelip çykyşyny we öndürijisini barlaň."),
    "For Manufacturers" to listOf("For Manufacturers", "Для производителей", "Öndürijiler üçin"),
    "Connect your products with customers through unique product identification." to listOf("Connect your products with customers through unique product identification.", "Связывайте товары с покупателями с помощью уникальной идентификации.", "Özboluşly önüm belgileri arkaly önümleri müşderiler bilen birleşdiriň."),
    "Total scans" to listOf("Total scans", "Всего сканирований", "Jemi skanlar"),
    "Found" to listOf("Found", "Найдено", "Tapylan"),
    "Not found" to listOf("Not found", "Не найдено", "Tapylmady"),
    "Last scan" to listOf("Last scan", "Последнее сканирование", "Soňky skan"),
    "Welcome back" to listOf("Welcome back", "С возвращением", "Täzeden hoş geldiňiz"),
    "Sign in to your TMDealer account" to listOf("Sign in to your TMDealer account", "Войдите в аккаунт TMDealer", "TMDealer hasabyňyza giriň"),
    "Create account" to listOf("Create account", "Создать аккаунт", "Hasap döretmek"),
    "Register your TMDealer account" to listOf("Register your TMDealer account", "Зарегистрируйте аккаунт TMDealer", "TMDealer hasabyňyzy bellige alyň"),
    "Verify your email" to listOf("Verify your email", "Подтвердите email", "Email-iňizi tassyklaň"),
    "Enter the six-digit code sent to {email}" to listOf("Enter the six-digit code sent to {email}", "Введите шестизначный код, отправленный на {email}", "{email} salgysyna iberilen alty belgili kody giriziň"),
    "QR verification" to listOf("QR verification", "Проверка QR-кода", "QR barlagy"),
    "Product details" to listOf("Product details", "Информация о товаре", "Önüm maglumatlary"),
    "Manufacturer link" to listOf("Manufacturer link", "Связь с производителем", "Öndüriji bilen baglanyşyk"),
    "QR Verification" to listOf("QR Verification", "Проверка QR-кода", "QR barlagy"),
    "Scan a product code and access its verified information." to listOf("Scan a product code and access its verified information.", "Сканируйте код товара и получите проверенную информацию.", "Önüm koduny skanirläp, tassyklanan maglumatlary alyň."),
    "Product Transparency" to listOf("Product Transparency", "Прозрачность информации о товаре", "Önüm maglumatlarynyň aýdyňlygy"),
    "Review product details, origin and manufacturer information before purchase." to listOf("Review product details, origin and manufacturer information before purchase.", "Проверяйте описание, происхождение и производителя перед покупкой.", "Satyn almazdan ozal önümiň beýanyny, gelip çykyşyny we öndürijisini barlaň."),
    "For Manufacturers" to listOf("For Manufacturers", "Для производителей", "Öndürijiler üçin"),
    "Connect your products with customers through unique product identification." to listOf("Connect your products with customers through unique product identification.", "Связывайте товары с покупателями с помощью уникальной идентификации.", "Özboluşly önüm belgileri arkaly önümleri müşderiler bilen birleşdiriň."),
    "Confidence starts with verification" to listOf("Confidence starts with verification", "Уверенность начинается с проверки", "Ynam barlagdan başlanýar"),
    "Fields marked * are required. Applications are reviewed by the TMDealer administrator." to listOf("Fields marked * are required. Applications are reviewed by the TMDealer administrator.", "Поля со * обязательны. Заявки рассматривает администратор TMDealer.", "* bilen bellenen meýdanlar hökmany. Arzalara TMDealer dolandyryjysy seredýär."),
    "Camera permission is required to scan product codes." to listOf("Camera permission is required to scan product codes.", "Для сканирования QR-кодов требуется доступ к камере.", "QR kodlary skanirlemek üçin kamera rugsady gerek."),
    "SOLD" to listOf("SOLD", "ПРОДАНО", "SATYLDY"),
    "Product verified" to listOf("Product verified", "Товар подтверждён", "Önüm tassyklandy"),
    "Verification result" to listOf("Verification result", "Результат проверки", "Barlagyň netijesi"),
    "Product" to listOf("Product", "Товар", "Önüm"),
    "Model" to listOf("Model", "Модель", "Model"),
    "Manufacturer" to listOf("Manufacturer", "Производитель", "Öndüriji"),
    "Category" to listOf("Category", "Категория", "Kategoriýa"),
    "Country of origin" to listOf("Country of origin", "Страна происхождения", "Gelip çykan ýurdy"),
    "Description" to listOf("Description", "Описание", "Beýany"),
    "QR code" to listOf("QR code", "QR-код", "QR kod"),
    "Sold at" to listOf("Sold at", "Дата продажи", "Satylan senesi"),
    "Sold by" to listOf("Sold by", "Кем продан", "Kim tarapyndan satyldy"),
    "Code" to listOf("Code", "Код", "Kod"),
    "Scanned at" to listOf("Scanned at", "Дата сканирования", "Skan edilen senesi"),
    "Reason for rejection" to listOf("Reason for rejection", "Причина отказа", "Ret edilmeginiň sebäbi"),
    "Company name" to listOf("Company name", "Название компании", "Kompaniýanyň ady"),
    "Registration number" to listOf("Registration number", "Регистрационный номер", "Hasaba alyş belgisi"),
    "Tax number" to listOf("Tax number", "Налоговый номер", "Salgyt belgisi"),
    "Company address" to listOf("Company address", "Адрес компании", "Kompaniýanyň salgysy"),
    "Contact person" to listOf("Contact person", "Контактное лицо", "Habarlaşylýan adam"),
    "Company email" to listOf("Company email", "Email компании", "Kompaniýanyň email-i"),
    "Company phone" to listOf("Company phone", "Телефон компании", "Kompaniýanyň telefony"),
    "Total scans" to listOf("Total scans", "Всего сканирований", "Jemi skanlar"),
    "Found" to listOf("Found", "Найдено", "Tapylan"),
    "Not found" to listOf("Not found", "Не найдено", "Tapylmady"),
    "Last scan" to listOf("Last scan", "Последнее сканирование", "Soňky skan"),
    "PRODUCT IDENTIFICATION PLATFORM" to listOf("PRODUCT IDENTIFICATION PLATFORM", "ПЛАТФОРМА ИДЕНТИФИКАЦИИ ПРОДУКЦИИ", "ÖNÜM ÖZLEŞDIRIŞ PLATFORMASY"),
    "Trust Every Product" to listOf("Trust Every Product", "Доверяйте каждому товару", "Her önüme ynanyň"),
    "Verify with TMDealer" to listOf("Verify with TMDealer", "Проверяйте с TMDealer", "TMDealer bilen barlaň"),
    "Identify products, verify authenticity and connect manufacturers with customers through one simple platform." to listOf("Identify products, verify authenticity and connect manufacturers with customers through one simple platform.", "Идентифицируйте товары, проверяйте подлинность и связывайте производителей с покупателями на одной платформе.", "Önümleri anyklaň, hakykylygyny barlaň we öndürijileri müşderiler bilen bir platformada birleşdiriň."),
    "Scan • Verify • Trust" to listOf("Scan • Verify • Trust", "Сканируй • Проверяй • Доверяй", "Skanirle • Barla • Ynan"),
    "Product information at your fingertips" to listOf("Product information at your fingertips", "Информация о товаре всегда под рукой", "Önüm barada maglumat elýeterli"),
    "One platform. More confidence." to listOf("One platform. More confidence.", "Одна платформа. Больше уверенности.", "Bir platforma. Has köp ynam."),
    "Confidence starts with verification" to listOf("Confidence starts with verification", "Уверенность начинается с проверки", "Ynam barlagdan başlanýar"),
    "Use TMDealer to check product identity with a QR scan." to listOf("Use TMDealer to check product identity with a QR scan.", "Используйте TMDealer для проверки товара по QR-коду.", "QR kod arkaly önümi barlamak üçin TMDealer ulanyň."),
    "Email or username" to listOf("Email or username", "Email или имя пользователя", "Email ýa-da ulanyjy ady"),
    "Password" to listOf("Password", "Пароль", "Açar söz"),
    "Don't have an account? Create one" to listOf("Don't have an account? Create one", "Нет аккаунта? Создайте его", "Hasabyňyz ýokmy? Dörediň"),
    "Phone number" to listOf("Phone number", "Номер телефона", "Telefon belgisi"),
    "Password (minimum 12 characters)" to listOf("Password (minimum 12 characters)", "Пароль (не менее 12 символов)", "Açar söz (iň az 12 harp)"),
    "Confirm password" to listOf("Confirm password", "Подтвердите пароль", "Açar sözi tassyklaň"),
    "Verification code" to listOf("Verification code", "Код подтверждения", "Tassyklaýyş kody"),
    "Verify Email" to listOf("Verify Email", "Подтвердить email", "Email-i tassyklaň"),
    "Resend verification code" to listOf("Resend verification code", "Отправить код повторно", "Kody täzeden iber"),
    "Manufacturer Workspace" to listOf("Manufacturer Workspace", "Рабочее пространство производителя", "Öndürijiniň iş paneli"),
    "Manage product verification and sales activity from one place." to listOf("Manage product verification and sales activity from one place.", "Управляйте проверкой товаров и продажами в одном месте.", "Önüm barlagyny we satuw işjeňligini bir ýerden dolandyryň."),
    "Verify / Register a Sale" to listOf("Verify / Register a Sale", "Проверить / Зарегистрировать продажу", "Barla / Satuwy bellige al"),
    "Scan a product QR code and register its sale when eligible" to listOf("Scan a product QR code and register its sale when eligible", "Сканируйте QR-код товара и зарегистрируйте продажу, если это разрешено", "Önümiň QR koduny skanirläp, rugsat berilse satuwy bellige alyň"),
    "Product Activity" to listOf("Product Activity", "Активность товаров", "Önüm işjeňligi"),
    "Review recent product scans and verification results" to listOf("Review recent product scans and verification results", "Просмотр последних сканирований и результатов проверки", "Soňky skanlary we barlag netijelerini gör"),
    "Performance Statistics" to listOf("Performance Statistics", "Статистика работы", "Iş statistikasy"),
    "Review your account activity and platform statistics" to listOf("Review your account activity and platform statistics", "Просмотр активности аккаунта и статистики платформы", "Hasap işjeňligini we platforma statistikasyny gör"),
    "Product creation and editing are not connected to a manufacturer API yet. This workspace currently uses the available verification, sale, history and statistics endpoints." to listOf("Product creation and editing are not connected to a manufacturer API yet. This workspace currently uses the available verification, sale, history and statistics endpoints.", "Создание и редактирование товаров пока не подключены к API производителя. Сейчас доступны проверка, регистрация продажи, история и статистика.", "Önüm döretmek we redaktirlemek öndüriji API-sine entek birikdirilmedi. Häzirki wagtda barlag, satuwy bellige almak, taryh we statistika elýeterlidir."),
    "Scan a product QR code to check its information and authenticity." to listOf("Scan a product QR code to check its information and authenticity.", "Сканируйте QR-код товара для проверки информации и подлинности.", "Önümiň maglumatyny we hakykylygyny barlamak üçin QR kody skanirläň."),
    "Dealer workspace" to listOf("Dealer workspace", "Кабинет дилера", "Dileriň iş paneli"),
    "Dealer account" to listOf("Dealer account", "Аккаунт дилера", "Dealer hasaby"),
    "Retail Seller account" to listOf("Retail Seller account", "Аккаунт розничного продавца", "Bölek satujy hasaby"),
    "Business profiles" to listOf("Business profiles", "Бизнес-профили", "Biznes profilleri"),
    "Manufacturer — brand owner" to listOf("Manufacturer — brand owner", "Manufacturer — владелец бренда", "Manufacturer — brendiň eýesi"),
    "Dealer — brand distributor" to listOf("Dealer — brand distributor", "Dealer — дилер бренда", "Dealer — brendiň distribýutory"),
    "Retail Seller — retail store" to listOf("Retail Seller — retail store", "Retail Seller — розничный продавец", "Retail Seller — bölek satujy"),
    "Business / store name" to listOf("Business / store name", "Название компании / магазина", "Kompaniýanyň / dükanyň ady"),
    "Choose profile type" to listOf("Choose profile type", "Выберите тип профиля", "Profil görnüşini saýlaň"),
    "Choose brand" to listOf("Choose brand", "Выберите бренд", "Brendi saýlaň"),
    "Existing brand" to listOf("Existing brand", "Существующий бренд", "Bar bolan brend"),
    "Apply for a new brand" to listOf("Apply for a new brand", "Заявка на новый бренд", "Täze brend üçin arza"),
    "New brand name" to listOf("New brand name", "Название нового бренда", "Täze brendiň ady"),
    "New brand registration number" to listOf("New brand registration number", "Регистрационный номер нового бренда", "Täze brendiň hasaba alyş belgisi"),
    "Switch profile" to listOf("Switch profile", "Переключить профиль", "Profili çalyş"),
    "Active profile" to listOf("Active profile", "Активный профиль", "Işjeň profil"),
    "No approved brands are available yet." to listOf("No approved brands are available yet.", "Пока нет одобренных брендов.", "Entäk tassyklanan brend ýok."),
    "Application submitted for review." to listOf("Application submitted for review.", "Заявка отправлена на рассмотрение.", "Arza gözden geçirmek üçin iberildi."),
    "Pending" to listOf("Pending", "На рассмотрении", "Garaşylýar"),
    "Approved" to listOf("Approved", "Одобрено", "Tassyklandy"),
    "Rejected" to listOf("Rejected", "Отклонено", "Ret edildi"),
    "Manufacturer and Dealer profiles cannot be combined." to listOf("Manufacturer and Dealer profiles cannot be combined.", "Профили Manufacturer и Dealer нельзя совмещать.", "Manufacturer we Dealer profillerini bile ulanmak bolmaýar."),
    "Only one Manufacturer profile is allowed." to listOf("Only one Manufacturer profile is allowed.", "Разрешён только один профиль Manufacturer.", "Diňe bir Manufacturer profiline rugsat berilýär."),
)

@Composable
private fun tr(value: String): String {
    val index = when (LocalAppLanguage.current) { "ru" -> 1; "tk" -> 2; else -> 0 }
    return appTranslations[value]?.get(index) ?: value
}

@Composable
private fun LanguagePicker(current: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextButton(onClick = { expanded = true }) {
            Text(when (current) { "ru" -> "RU"; "tk" -> "TK"; else -> "EN" }, fontWeight = FontWeight.Bold)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(text = { Text("English") }, onClick = { expanded = false; onSelected("en") })
            DropdownMenuItem(text = { Text("Русский") }, onClick = { expanded = false; onSelected("ru") })
            DropdownMenuItem(text = { Text("Türkmençe") }, onClick = { expanded = false; onSelected("tk") })
        }
    }
}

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
        mutableStateListOf<String>().apply {
            add("home")
            if (TokenStorage.get(context) != null) add("checking")
        }
    }
    val page = navStack.last()
    var currentUser by remember { mutableStateOf<UserDto?>(null) }
    var activeBusinessProfile by remember { mutableStateOf<BusinessProfileDto?>(null) }
    var sessionError by remember { mutableStateOf<String?>(null) }
    var pendingEmail by remember { mutableStateOf("") }
    var appLanguage by remember {
        mutableStateOf(context.getSharedPreferences("tmdealer_preferences", android.content.Context.MODE_PRIVATE)
            .getString("language", "en") ?: "en")
    }
    fun changeLanguage(value: String) {
        appLanguage = value
        context.getSharedPreferences("tmdealer_preferences", android.content.Context.MODE_PRIVATE)
            .edit().putString("language", value).apply()
    }

    fun routeFor(profile: BusinessProfileDto?): String = when (profile?.profile_type) {
        "manufacturer", "dealer" -> "business"
        "retail_seller" -> "retail_seller"
        else -> if (currentUser?.role.equals("manufacturer", true)) "business" else "user"
    }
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
        activeBusinessProfile = null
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
                val loadedUser = UserDto(
                    id = userJson?.get("id")?.asLong ?: 0,
                    full_name = userJson?.get("full_name")?.asString,
                    username = userJson?.get("username")?.asString,
                    email = userJson?.get("email")?.asString,
                    phone = userJson?.get("phone")?.asString,
                    role = role,
                    status = userJson?.get("status")?.asString
                )
                currentUser = loadedUser
                val profileResponse = api.profiles()
                val approved = profileResponse.profiles.filter { it.status == "approved" }
                var selected = approved.firstOrNull { it.id == profileResponse.active_profile_id }
                    ?: approved.firstOrNull { it.is_default == 1 }
                    ?: approved.singleOrNull()
                if (selected != null && selected.id != profileResponse.active_profile_id) {
                    val switched = api.selectProfile(ProfileSelectRequest(profile_id = selected.id.toLong()))
                    if (switched.get("success")?.asBoolean != true) selected = null
                }
                activeBusinessProfile = selected
                replacePage(routeFor(selected))
            } catch (e: Exception) {
                if (e is HttpException && (e.code() == 401 || e.code() == 403)) {
                    TokenStorage.clear(context)
                    currentUser = null
                    activeBusinessProfile = null
                    replacePage("home")
                } else {
                    sessionError = readableError(e)
                    replacePage("session_error")
                }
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
        androidx.compose.runtime.CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
        Surface(Modifier.fillMaxSize().safeDrawingPadding(), color = Pale) {
            when (page) {
                "home" -> LandingPage(
                    language = appLanguage,
                    authenticated = currentUser != null,
                    onLanguageChange = { changeLanguage(it) },
                    onSignIn = { navigate("login") },
                    onProfile = { navigate(routeFor(activeBusinessProfile)) }
                )
                "session_error" -> Column(
                    Modifier.fillMaxSize().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Verified, null, tint = Blue, modifier = Modifier.size(48.dp))
                    Text("Your session is saved", color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(sessionError ?: "Could not connect. Please try again.", color = Color(0xFF64748B), textAlign = TextAlign.Center)
                    Button(onClick = { sessionError = null; replacePage("checking") }) { Text(tr("Retry")) }
                }
                "login" -> LoginPage(
                    api = api, onBack = { goBack() }, onRegister = { navigate("register") },
                    onSuccess = { user ->
                        currentUser = user
                        replacePage("checking")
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
                    user = currentUser, businessType = null, language = appLanguage, onLanguageChange = { changeLanguage(it) },
                    onScan = { navigate("scan") }, onHistory = { navigate("history") },
                    onPurchases = { navigate("purchases") }, showPurchases = true,
                    onStats = { navigate("stats") }, onSettings = { navigate("account") },
                    onLogout = { logout() }
                )
                "business" -> DashboardPage(
                    user = currentUser, businessType = activeBusinessProfile?.profile_type ?: "manufacturer",
                    language = appLanguage, onLanguageChange = { changeLanguage(it) },
                    onScan = { navigate("scan") }, onHistory = { navigate("history") },
                    onStats = { navigate("stats") }, onWorkspace = { navigate("workspace") },
                    onSettings = { navigate("account") }, onLogout = { logout() }
                )
                "retail_seller" -> DashboardPage(
                    user = currentUser, businessType = "retail_seller", language = appLanguage,
                    onLanguageChange = { changeLanguage(it) }, onScan = { navigate("scan") },
                    onHistory = { navigate("history") }, onStats = { navigate("stats") },
                    onSettings = { navigate("account") }, onLogout = { logout() }
                )
                "account" -> AccountPage(
                    api = api, user = currentUser, language = appLanguage,
                    onLanguageChange = { changeLanguage(it) }, onBack = { goBack() },
                    onLogout = { logout() }, onUserUpdated = { currentUser = it },
                    onActiveProfileChanged = { profile ->
                        activeBusinessProfile = profile
                        replacePage(routeFor(profile))
                    }
                )
                "workspace" -> ManufacturerWorkspacePage(
                    onScan = { navigate("scan") }, onHistory = { navigate("history") },
                    onStats = { navigate("stats") }, onBack = { goBack() }
                )
                "scan" -> ScanPage(
                    api = api,
                    retailSeller = activeBusinessProfile?.profile_type == "retail_seller",
                    ordinaryUser = currentUser?.role == "user" && activeBusinessProfile == null,
                    onBack = { goBack() }
                )
                "history" -> DataPage(title = "Scan History", loader = { api.history() }, onBack = { goBack() })
                "purchases" -> DataPage(title = "My purchases", loader = { api.purchases() }, onBack = { goBack() })
                "stats" -> DataPage(title = "Statistics", loader = { api.statistics() }, onBack = { goBack() })
                else -> CenterMessage("Connecting to TMDealer…")
            }
        }
        }
    }
}

@Composable
private fun LandingPage(
    language: String,
    authenticated: Boolean,
    onLanguageChange: (String) -> Unit,
    onSignIn: () -> Unit,
    onProfile: () -> Unit
) {
    val pageBackground = Brush.verticalGradient(
        listOf(Color(0xFFE7F0FF), Color(0xFFF8FAFF), Color(0xFFE9FBF5))
    )
    Column(Modifier.fillMaxSize().background(pageBackground).verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.96f))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Brand()
            Row(verticalAlignment = Alignment.CenterVertically) {
                LanguagePicker(language, onLanguageChange)
                Spacer(Modifier.width(8.dp))
                if (authenticated) {
                    IconButton(
                        onClick = onProfile,
                        modifier = Modifier.size(46.dp).background(Color(0xFFE8F1FF), RoundedCornerShape(16.dp))
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", tint = Blue,
                            modifier = Modifier.size(27.dp))
                    }
                } else {
                    Button(
                        onClick = onSignIn,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                    ) { Text(tr("Sign In"), fontWeight = FontWeight.Bold) }
                }
            }
        }

        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = Color(0xFFE5EEFF), shape = RoundedCornerShape(50)) {
                Text("PRODUCT IDENTIFICATION PLATFORM", color = Color(0xFF155EEF), fontSize = 10.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp))
            }
            Text(tr("Trust Every Product"), color = Navy, fontSize = 30.sp,
                lineHeight = 36.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
            Text(tr("Verify with TMDealer"), color = Blue, fontSize = 22.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(tr("Identify products, verify authenticity and connect manufacturers with customers through one simple platform."),
                color = Color(0xFF64748B), fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
            Surface(color = Color.White, shape = RoundedCornerShape(24.dp), shadowElevation = 5.dp,
                modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.product_verification_hero),
                    contentDescription = "A smartphone scanning the QR code on a product box, with verified product details",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Verified, null, tint = Color(0xFF0D9B83), modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(7.dp))
                Text("SCAN  •  VERIFY  •  TRUST", color = Navy,
                    fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
            }
        }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                LandingFeatureCard(Icons.Default.QrCodeScanner, tr("QR Verification"),
                    tr("Verify products instantly"), Color(0xFF155EEF), Modifier.weight(1f))
                LandingFeatureCard(Icons.Default.Verified, tr("Product Trust"),
                    tr("Reliable product information"), Color(0xFF0D9B83), Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                LandingFeatureCard(Icons.Default.Factory, tr("For Manufacturers"),
                    tr("Manage products and QR codes"), Color(0xFF8755D9), Modifier.weight(1f))
                LandingFeatureCard(Icons.Default.Person, tr("Easy to Use"),
                    tr("Everything in one app"), Color(0xFFE18A25), Modifier.weight(1f))
            }
        Text(tr("© TMDealer • Product Identification Platform"), color = Color(0xFF718096),
            fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            textAlign = TextAlign.Center)
    }
}

@Composable
private fun LandingFeatureCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, color = Color.White.copy(alpha = 0.97f),
        shape = RoundedCornerShape(20.dp), shadowElevation = 3.dp) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(Modifier.size(38.dp).background(accent.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(23.dp))
            }
            Text(title, color = Navy, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(description, color = Color(0xFF64748B), fontSize = 11.sp, lineHeight = 15.sp)
        }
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
    Image(
        painter = painterResource(id = R.drawable.tmdealer_logo),
        contentDescription = "TMDealer approved logo",
        modifier = Modifier.width(78.dp).height(92.dp)
    )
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

    AuthFrame(title = tr("Welcome back"), subtitle = tr("Sign in to your TMDealer account"), onBack = onBack) {
        OutlinedTextField(login, { login = it; error = null }, label = { Text(tr("Email or username")) },
            modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(14.dp))
        OutlinedTextField(password, { password = it; error = null }, label = { Text(tr("Password")) },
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
            else Text(tr("Sign In"), fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onRegister, modifier = Modifier.fillMaxWidth()) { Text(tr("Don't have an account? Create one")) }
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

    AuthFrame(title = tr("Create account"), subtitle = tr("Register your TMDealer account"), onBack = onBack) {
        OutlinedTextField(fullName, { fullName = it }, label = { Text(tr("Full name")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(username, { username = it }, label = { Text(tr("Username")) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(email, { email = it }, label = { Text(tr("Email address")) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        OutlinedTextField(phone, { phone = it }, label = { Text(tr("Phone number")) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        OutlinedTextField(password, { password = it }, label = { Text(tr("Password (minimum 12 characters)")) },
            modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
        OutlinedTextField(confirm, { confirm = it }, label = { Text(tr("Confirm password")) },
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
            else Text(tr("Create Account"), fontWeight = FontWeight.Bold)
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

    AuthFrame(title = tr("Verify your email"), subtitle = tr("Enter the six-digit code sent to {email}").replace("{email}", email), onBack = onBack) {
        OutlinedTextField(code, { value -> code = value.filter(Char::isDigit).take(6) },
            label = { Text(tr("Verification code")) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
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
            else Text(tr("Verify Email"))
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
        }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(tr("Resend verification code")) }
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
    api: TmDealerApi,
    user: UserDto?,
    language: String,
    onLanguageChange: (String) -> Unit,
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onUserUpdated: (UserDto) -> Unit,
    onActiveProfileChanged: (BusinessProfileDto?) -> Unit
) {
    val scope = rememberCoroutineScope()
    var accountData by remember { mutableStateOf<JsonObject?>(null) }
    var application by remember { mutableStateOf<JsonObject?>(null) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var messageError by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf(user?.full_name.orEmpty()) }
    var phone by remember { mutableStateOf(user?.phone.orEmpty()) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var emailCode by remember { mutableStateOf("") }

    var companyName by remember { mutableStateOf("") }
    var registrationNumber by remember { mutableStateOf("") }
    var taxNumber by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("Turkmenistan") }
    var companyAddress by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf(user?.full_name.orEmpty()) }
    var companyEmail by remember { mutableStateOf(user?.email.orEmpty()) }
    var companyPhone by remember { mutableStateOf(user?.phone.orEmpty()) }

    fun applySnapshot(response: JsonObject) {
        accountData = response
        // The API returns application: null for regular users who have
        // not submitted a manufacturer application. Gson's getAsJsonObject()
        // throws when that JSON value is JsonNull, so guard the value itself.
        val applicationValue = response.get("application")
        application = if (applicationValue != null && applicationValue.isJsonObject) {
            applicationValue.asJsonObject
        } else {
            null
        }

        val userValue = response.get("user")
        val profile = if (userValue != null && userValue.isJsonObject) {
            userValue.asJsonObject
        } else {
            null
        }
        if (profile != null) {
            val updated = profile.toUserDto()
            onUserUpdated(updated)
            fullName = updated.full_name.orEmpty()
            phone = updated.phone.orEmpty()
            contactPerson = contactPerson.ifBlank { updated.full_name.orEmpty() }
            companyEmail = companyEmail.ifBlank { updated.email.orEmpty() }
            companyPhone = companyPhone.ifBlank { updated.phone.orEmpty() }
        }
        application?.let { app ->
            companyName = app.stringValue("company_name").orEmpty()
            registrationNumber = app.stringValue("registration_number").orEmpty()
            taxNumber = app.stringValue("tax_number").orEmpty()
            country = app.stringValue("country") ?: "Turkmenistan"
            companyAddress = app.stringValue("address").orEmpty()
            contactPerson = app.stringValue("contact_person") ?: contactPerson
            companyEmail = app.stringValue("email") ?: companyEmail
            companyPhone = app.stringValue("phone") ?: companyPhone
        }
    }

    fun sendAction(request: AccountActionRequest, clearPasswordFields: Boolean = false) {
        if (busy) return
        busy = true
        error = null
        message = null
        scope.launch {
            try {
                val response = api.accountAction(request)
                if (response.get("success")?.asBoolean == true) {
                    applySnapshot(response)
                    message = response.get("message")?.asString ?: "Changes saved successfully."
                    messageError = false
                    if (clearPasswordFields) {
                        currentPassword = ""
                        newPassword = ""
                        confirmPassword = ""
                    }
                } else {
                    message = response.get("message")?.asString ?: "The request could not be completed."
                    messageError = true
                }
            } catch (e: Exception) {
                message = accountReadableError(e)
                messageError = true
            } finally { busy = false }
        }
    }

    LaunchedEffect(Unit) {
        try { applySnapshot(api.account()) }
        catch (e: Exception) { error = accountReadableError(e) }
        finally { loading = false }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(tr("My Account"), color = Navy, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            LanguagePicker(language, onLanguageChange)
        }
        Text(tr("Manage your TMDealer profile and account settings."), color = Color(0xFF64748B))
        if (loading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error)
            OutlinedButton(onClick = {
                loading = true
                scope.launch {
                    try { applySnapshot(api.account()); error = null }
                    catch (e: Exception) { error = accountReadableError(e) }
                    finally { loading = false }
                }
            }) { Text(tr("Retry")) }
        } else {
            message?.let { Text(it, color = if (messageError) MaterialTheme.colorScheme.error else Color(0xFF16834A), fontSize = 13.sp) }

            AccountSection(tr("Profile")) {
                ProductField("Username", user?.username)
                ProductField("Email", user?.email)
                ProductField("Account type", user?.role?.replaceFirstChar { it.uppercase() })
                ProductField("Status", user?.status)
                OutlinedTextField(fullName, { fullName = it }, label = { Text(tr("Full name")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text(tr("Phone")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                Button(enabled = !busy, onClick = {
                    if (fullName.isBlank() || fullName.length > 150 || phone.length > 40) {
                        message = "Enter a valid full name and phone number."
                        messageError = true
                    } else sendAction(AccountActionRequest(action = "update_profile", full_name = fullName.trim(), phone = phone.trim()))
                }, modifier = Modifier.fillMaxWidth()) { Text(tr("Save profile")) }
            }

            AccountSection(tr("Change password")) {
                OutlinedTextField(currentPassword, { currentPassword = it }, label = { Text(tr("Current password")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(newPassword, { newPassword = it }, label = { Text(tr("New password (minimum 12 characters)")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(confirmPassword, { confirmPassword = it }, label = { Text(tr("Confirm new password")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
                Button(enabled = !busy, onClick = {
                    when {
                        currentPassword.isBlank() -> { message = "Enter your current password."; messageError = true }
                        newPassword.length < 12 || newPassword != confirmPassword -> { message = "New password must contain at least 12 characters and match confirmation."; messageError = true }
                        else -> sendAction(AccountActionRequest(action = "change_password", current_password = currentPassword,
                            new_password = newPassword, confirm_password = confirmPassword), clearPasswordFields = true)
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text(tr("Change password")) }
            }

            AccountSection(tr("Change email address")) {
                OutlinedTextField(newEmail, { newEmail = it }, label = { Text(tr("New email address")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                OutlinedButton(enabled = !busy, onClick = {
                    if (!android.util.Patterns.EMAIL_ADDRESS.matcher(newEmail.trim()).matches()) {
                        message = "Enter a valid email address."
                        messageError = true
                    } else sendAction(AccountActionRequest(action = "request_email_change", new_email = newEmail.trim()))
                }, modifier = Modifier.fillMaxWidth()) { Text(tr("Send verification code")) }
                OutlinedTextField(emailCode, { emailCode = it.filter(Char::isDigit).take(6) },
                    label = { Text(tr("Email verification code")) }, modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Button(enabled = !busy, onClick = {
                    if (emailCode.length != 6) { message = "Enter the six-digit verification code."; messageError = true }
                    else sendAction(AccountActionRequest(action = "confirm_email_change", email_code = emailCode))
                }, modifier = Modifier.fillMaxWidth()) { Text(tr("Confirm email change")) }
            }

            if (!user?.role.equals("admin", true)) {
                BusinessProfilesSection(
                    api = api,
                    user = user,
                    onActiveProfileChanged = onActiveProfileChanged
                )
            }
        }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Logout, null)
            Spacer(Modifier.width(8.dp))
            Text(tr("Sign Out"))
        }
    }
}

@Composable
private fun BusinessProfilesSection(
    api: TmDealerApi,
    user: UserDto?,
    onActiveProfileChanged: (BusinessProfileDto?) -> Unit
) {
    val scope = rememberCoroutineScope()
    var profiles by remember { mutableStateOf<List<BusinessProfileDto>>(emptyList()) }
    var brands by remember { mutableStateOf<List<BrandDto>>(emptyList()) }
    var activeProfileId by remember { mutableStateOf<Long?>(null) }
    var loading by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var profileType by remember { mutableStateOf("manufacturer") }
    var typeExpanded by remember { mutableStateOf(false) }
    var brandMode by remember { mutableStateOf("existing") }
    var brandExpanded by remember { mutableStateOf(false) }
    var selectedBrandId by remember { mutableStateOf<Long?>(null) }
    var companyName by remember { mutableStateOf("") }
    var registrationNumber by remember { mutableStateOf("") }
    var taxNumber by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("Turkmenistan") }
    var address by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf(user?.full_name.orEmpty()) }
    var email by remember { mutableStateOf(user?.email.orEmpty()) }
    var phone by remember { mutableStateOf(user?.phone.orEmpty()) }
    var newBrandName by remember { mutableStateOf("") }
    var newBrandRegistration by remember { mutableStateOf("") }

    suspend fun refreshProfiles() {
        val response = api.profiles()
        profiles = response.profiles
        brands = response.available_brands
        activeProfileId = response.active_profile_id
        if (selectedBrandId == null) selectedBrandId = brands.firstOrNull()?.id
    }

    LaunchedEffect(Unit) {
        try { refreshProfiles() }
        catch (e: Exception) { error = readableError(e) }
        finally { loading = false }
    }

    val hasManufacturer = profiles.any { it.profile_type == "manufacturer" && it.status in listOf("pending", "approved", "suspended") }
    val hasDealer = profiles.any { it.profile_type == "dealer" && it.status in listOf("pending", "approved", "suspended") }
    LaunchedEffect(profiles) {
        if (hasDealer) profileType = "dealer"
        else if (hasManufacturer) profileType = "retail_seller"
    }
    val typeLabel = when (profileType) {
        "manufacturer" -> tr("Manufacturer — brand owner")
        "dealer" -> tr("Dealer — brand distributor")
        else -> tr("Retail Seller — retail store")
    }

    AccountSection(tr("Business profiles")) {
        if (loading) {
            CircularProgressIndicator()
        } else {
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (profiles.isEmpty()) Text("No business profiles yet.", color = Color(0xFF64748B))
            profiles.forEach { profile ->
                val label = when (profile.profile_type) {
                    "manufacturer" -> "Manufacturer"
                    "dealer" -> "Dealer"
                    else -> "Retail Seller"
                }
                Surface(color = if (profile.id == activeProfileId) Color(0xFFE8F1FF) else Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(12.dp)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("$label — ${profile.company_name}", color = Navy, fontWeight = FontWeight.Bold)
                        if (!profile.brand_name.isNullOrBlank()) ProductField("Brand", profile.brand_name)
                        Text(tr(profile.status.replaceFirstChar { it.uppercase() }), color = when (profile.status) {
                            "approved" -> Color(0xFF16834A)
                            "rejected" -> MaterialTheme.colorScheme.error
                            else -> Blue
                        }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        if (!profile.rejection_reason.isNullOrBlank()) ProductField("Reason for rejection", profile.rejection_reason)
                        if (profile.status == "approved") {
                            if (profile.id == activeProfileId) {
                                Text(tr("Active profile"), color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            } else {
                                OutlinedButton(enabled = !busy, onClick = {
                                    busy = true
                                    scope.launch {
                                        try {
                                            val result = api.selectProfile(ProfileSelectRequest(profile_id = profile.id.toLong()))
                                            if (result.get("success")?.asBoolean == true) {
                                                activeProfileId = profile.id
                                                message = "Active profile changed."
                                                onActiveProfileChanged(profile)
                                            } else message = result.get("message")?.asString ?: "Could not switch profile."
                                        } catch (e: Exception) { message = readableError(e) }
                                        finally { busy = false }
                                    }
                                }) { Text(tr("Switch profile")) }
                            }
                        }
                    }
                }
            }
            message?.let { Text(it, color = Blue, fontSize = 13.sp) }
            if (user?.role == "user") {
                OutlinedButton(
                    enabled = !busy && activeProfileId != null,
                    onClick = {
                        busy = true
                        scope.launch {
                            try {
                                val result = api.selectProfile(ProfileSelectRequest(action = "customer"))
                                if (result.get("success")?.asBoolean == true) {
                                    activeProfileId = null
                                    message = "Customer account selected."
                                    onActiveProfileChanged(null)
                                } else message = result.get("message")?.asString ?: "Could not switch to customer account."
                            } catch (e: Exception) { message = readableError(e) }
                            finally { busy = false }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(tr("Switch to customer account")) }
            }
            Divider()
            Text(tr("Choose profile type"), color = Navy, fontWeight = FontWeight.Bold)
            Box {
                OutlinedButton(onClick = { typeExpanded = true }, enabled = !busy) { Text(typeLabel) }
                DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text(tr("Manufacturer — brand owner")) },
                        enabled = !hasManufacturer && !hasDealer,
                        onClick = { profileType = "manufacturer"; typeExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text(tr("Dealer — brand distributor")) },
                        enabled = !hasManufacturer,
                        onClick = { profileType = "dealer"; typeExpanded = false }
                    )
                    DropdownMenuItem(
                        text = { Text(tr("Retail Seller — retail store")) },
                        onClick = { profileType = "retail_seller"; typeExpanded = false }
                    )
                }
            }
            if ((profileType == "manufacturer" && (hasManufacturer || hasDealer)) ||
                (profileType == "dealer" && hasManufacturer)) {
                Text(
                    if (hasManufacturer) tr("Only one Manufacturer profile is allowed.")
                    else tr("Manufacturer and Dealer profiles cannot be combined."),
                    color = MaterialTheme.colorScheme.error, fontSize = 12.sp
                )
            }
            OutlinedTextField(companyName, { companyName = it }, label = { Text(tr("Business / store name")) },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            if (profileType == "manufacturer") {
                OutlinedTextField(registrationNumber, { registrationNumber = it }, label = { Text(tr("Registration number *")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
            if (profileType == "dealer") {
                Text("Brand", color = Navy, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = brandMode == "existing", onClick = { brandMode = "existing" })
                    Text(tr("Existing brand"))
                    Spacer(Modifier.width(12.dp))
                    RadioButton(selected = brandMode == "new", onClick = { brandMode = "new" })
                    Text(tr("Apply for a new brand"))
                }
                if (brandMode == "existing") {
                    Box {
                        OutlinedButton(onClick = { brandExpanded = true }, enabled = brands.isNotEmpty()) {
                            Text(brands.firstOrNull { it.id == selectedBrandId }?.company_name ?: tr("Choose brand"))
                        }
                        DropdownMenu(expanded = brandExpanded, onDismissRequest = { brandExpanded = false }) {
                            brands.forEach { brand ->
                                DropdownMenuItem(text = { Text(brand.company_name) }, onClick = {
                                    selectedBrandId = brand.id
                                    brandExpanded = false
                                })
                            }
                        }
                    }
                    if (brands.isEmpty()) Text(tr("No approved brands are available yet."), color = Color(0xFF64748B), fontSize = 12.sp)
                } else {
                    OutlinedTextField(newBrandName, { newBrandName = it }, label = { Text(tr("New brand name")) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(newBrandRegistration, { newBrandRegistration = it }, label = { Text(tr("New brand registration number")) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
            }
            OutlinedTextField(taxNumber, { taxNumber = it }, label = { Text(tr("Tax number (optional)")) },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(country, { country = it }, label = { Text(tr("Country *")) },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(address, { address = it }, label = { Text(tr("Company address (optional)")) },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(contactPerson, { contactPerson = it }, label = { Text(tr("Contact person *")) },
                modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(email, { email = it }, label = { Text(tr("Company email (optional)")) },
                modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
            OutlinedTextField(phone, { phone = it }, label = { Text(tr("Company phone (optional)")) },
                modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
            Button(enabled = !busy && !loading, onClick = {
                val conflict = (profileType == "manufacturer" && (hasManufacturer || hasDealer)) ||
                    (profileType == "dealer" && hasManufacturer)
                when {
                    conflict -> message = if (hasManufacturer) "Only one Manufacturer profile is allowed."
                        else "Manufacturer and Dealer profiles cannot be combined."
                    companyName.isBlank() -> message = "Enter the business or store name."
                    country.isBlank() || contactPerson.isBlank() -> message = "Complete the required company details."
                    profileType == "manufacturer" && registrationNumber.isBlank() -> message = "Registration number is required."
                    profileType == "dealer" && brandMode == "existing" && selectedBrandId == null -> message = "No approved brands are available yet."
                    profileType == "dealer" && brandMode == "new" && (newBrandName.isBlank() || newBrandRegistration.isBlank()) -> message = "Enter the new brand name and registration number."
                    email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> message = "Enter a valid company email address."
                    else -> {
                        busy = true
                        message = null
                        scope.launch {
                            try {
                                val request = ProfileActionRequest(
                                    action = "apply",
                                    profile_type = profileType,
                                    brand_mode = if (profileType == "dealer") brandMode else null,
                                    manufacturer_id = if (profileType == "dealer" && brandMode == "existing") selectedBrandId else null,
                                    company_name = companyName.trim(),
                                    registration_number = registrationNumber.trim().ifBlank { null },
                                    tax_number = taxNumber.trim().ifBlank { null },
                                    country = country.trim(),
                                    address = address.trim().ifBlank { null },
                                    contact_person = contactPerson.trim(),
                                    email = email.trim().ifBlank { null },
                                    phone = phone.trim().ifBlank { null },
                                    new_brand_name = if (profileType == "dealer" && brandMode == "new") newBrandName.trim() else null,
                                    new_brand_registration_number = if (profileType == "dealer" && brandMode == "new") newBrandRegistration.trim() else null
                                )
                                val result = api.profileAction(request)
                                if (result.get("success")?.asBoolean == true) {
                                    message = "Application submitted for review."
                                    refreshProfiles()
                                    companyName = ""; registrationNumber = ""; taxNumber = ""
                                    newBrandName = ""; newBrandRegistration = ""
                                } else message = result.get("message")?.asString ?: "Could not submit application."
                            } catch (e: Exception) { message = readableError(e) }
                            finally { busy = false }
                        }
                    }
                }
            }, modifier = Modifier.fillMaxWidth()) {
                if (busy) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                else Text(tr("Submit application"))
            }
        }
    }
}

@Composable
private fun AccountSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(color = Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, color = Navy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun DashboardPage(
    user: UserDto?,
    businessType: String?,
    language: String,
    onLanguageChange: (String) -> Unit,
    onScan: () -> Unit,
    onHistory: () -> Unit,
    onPurchases: () -> Unit = onHistory,
    showPurchases: Boolean = false,
    onStats: () -> Unit,
    onWorkspace: () -> Unit = onStats,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    val manufacturer = businessType == "manufacturer"
    val dealer = businessType == "dealer"
    val business = manufacturer || dealer
    val dashboardTitle = when (businessType) { "manufacturer" -> "Manufacturer Dashboard"; "dealer" -> "Dealer Dashboard"; "retail_seller" -> "Retail Seller Dashboard"; else -> "Welcome to TMDealer" }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Brand()
            Row(verticalAlignment = Alignment.CenterVertically) {
                LanguagePicker(language, onLanguageChange)
                IconButton(onClick = onSettings) { Icon(Icons.Default.Person, contentDescription = "Account settings", tint = Navy) }
                IconButton(onClick = onLogout) { Icon(Icons.Default.Logout, contentDescription = "Log out", tint = Navy) }
            }
        }
        Text(tr(dashboardTitle),
            color = Navy, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        Text(user?.full_name ?: user?.username ?: "TMDealer account", color = Color(0xFF64748B))
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, tint = Blue, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(user?.email ?: "Signed in", color = Navy, fontWeight = FontWeight.Bold)
                    Text(tr(when (businessType) { "manufacturer" -> "Manufacturer account"; "dealer" -> "Dealer account"; "retail_seller" -> "Retail Seller account"; else -> "Customer account" }), color = Color(0xFF64748B), fontSize = 12.sp)
                }
            }
        }
        if (business) {
            Text(tr("Manage your product activity and review platform statistics."), color = Color(0xFF64748B))
            DashboardAction(Icons.Default.Factory, tr(if (dealer) "Dealer workspace" else "Manufacturer workspace"), tr("Product and account tools"), onWorkspace)
        } else {
            Text(tr("Scan a product QR code to check its information and authenticity."), color = Color(0xFF64748B))
        }
        DashboardAction(Icons.Default.QrCodeScanner, tr("Scan QR Code"), tr("Verify a product"), onScan)
        DashboardAction(Icons.Default.History, tr("Scan History"), tr("View your recent activity"), onHistory)
        if (!business && showPurchases) DashboardAction(Icons.Default.History, tr("My purchases"), tr("View products you confirmed buying"), onPurchases)
        DashboardAction(Icons.Default.BarChart, tr("Statistics"), tr("Review account statistics"), onStats)
    }
}

@Composable
private fun ManufacturerWorkspacePage(
    onScan: () -> Unit,
    onHistory: () -> Unit,
    onStats: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(tr("Manufacturer Workspace"), color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Text(tr("Manage product verification and sales activity from one place."),
            color = Color(0xFF64748B), fontSize = 15.sp)
        DashboardAction(Icons.Default.QrCodeScanner, tr("Verify / Register a Sale"),
            tr("Scan a product QR code and register its sale when eligible"), onScan)
        DashboardAction(Icons.Default.History, tr("Product Activity"),
            tr("Review recent product scans and verification results"), onHistory)
        DashboardAction(Icons.Default.BarChart, tr("Performance Statistics"),
            tr("Review your account activity and platform statistics"), onStats)
        Surface(color = Color(0xFFE8F0FF), shape = RoundedCornerShape(16.dp)) {
            Text(tr("Product creation and editing are not connected to a manufacturer API yet. This workspace currently uses the available verification, sale, history and statistics endpoints."),
                color = Navy, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(16.dp))
        }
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
private fun ScanPage(api: TmDealerApi, retailSeller: Boolean, ordinaryUser: Boolean, onBack: () -> Unit) {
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
    var showSaleDialog by remember { mutableStateOf(false) }
    var buyerConsent by remember { mutableStateOf<Boolean?>(null) }
    var buyerName by remember { mutableStateOf("") }
    var buyerPhone by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
    }

    if (showSaleDialog) {
        AlertDialog(
            onDismissRequest = { if (!busy) showSaleDialog = false },
            title = { Text(tr("Confirm sale")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr("Did the buyer agree to provide their details?"))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = buyerConsent == true, onClick = { buyerConsent = true })
                        Text(tr("Yes, buyer agrees"))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = buyerConsent == false, onClick = {
                            buyerConsent = false
                            buyerName = ""
                            buyerPhone = ""
                        })
                        Text(tr("No, register anonymously"))
                    }
                    if (buyerConsent == true) {
                        OutlinedTextField(value = buyerName, onValueChange = { buyerName = it },
                            label = { Text(tr("Buyer name")) }, singleLine = true)
                        OutlinedTextField(value = buyerPhone, onValueChange = { buyerPhone = it },
                            label = { Text(tr("Buyer phone")) }, singleLine = true)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !busy && buyerConsent != null &&
                        (buyerConsent == false || buyerName.isNotBlank() || buyerPhone.isNotBlank()),
                    onClick = {
                        val consent = buyerConsent ?: return@TextButton
                        showSaleDialog = false
                        busy = true
                        val request = SaleRequest(
                            code = scannedCode,
                            buyer_consent = consent,
                            buyer_name = buyerName.trim().takeIf { consent && it.isNotBlank() },
                            buyer_phone = buyerPhone.trim().takeIf { consent && it.isNotBlank() }
                        )
                        scope.launch {
                            try {
                                val sale = api.sell(request)
                                saleMessage = sale.get("message")?.asString ?: "Sale could not be registered."
                                if (sale.get("success")?.asBoolean == true) {
                                    result?.getAsJsonObject("product")?.addProperty("is_sold", true)
                                }
                            } catch (e: Exception) {
                                saleMessage = readableError(e)
                            } finally {
                                busy = false
                                buyerConsent = null
                                buyerName = ""
                                buyerPhone = ""
                            }
                        }
                    }
                ) { Text(tr("Register sale")) }
            },
            dismissButton = {
                TextButton(enabled = !busy, onClick = { showSaleDialog = false }) { Text(tr("Cancel")) }
            }
        )
    }

    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
            Text(tr("Scan Product QR"), color = Navy, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Text(tr("Point your camera at a TMDealer product QR code."), color = Color(0xFF64748B))
        if (!hasPermission) {
            Spacer(Modifier.weight(1f))
            Text("Camera permission is required to scan product codes.", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }, modifier = Modifier.fillMaxWidth()) {
                Text(tr("Allow Camera"))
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
                                if (response.get("success")?.asBoolean == false || response.get("found")?.asBoolean == false) {
                                    error = response.get("message")?.asString ?: "Product not found."
                                }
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
                            Text(tr("Try scanning again"))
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
                                Text(tr("SOLD"), color = Color(0xFFB42318), fontWeight = FontWeight.Bold)
                                ProductField("Sold at", product.stringValue("sold_at"))
                                ProductField("Sold by", product.stringValue("sold_by_name"))
                            }
                            if (retailSeller && product.get("is_sold")?.asBoolean != true) {
                                Button(enabled = !busy, onClick = {
                                    buyerConsent = null
                                    buyerName = ""
                                    buyerPhone = ""
                                    showSaleDialog = true
                                }, modifier = Modifier.fillMaxWidth()) { Text(tr("Register sale")) }
                            }
                            if (ordinaryUser) {
                                Button(enabled = !busy, onClick = {
                                    busy = true
                                    scope.launch {
                                        try {
                                            val purchase = api.purchase(PurchaseRequest(scannedCode))
                                            saleMessage = purchase.get("message")?.asString ?: "Purchase confirmation failed."
                                        } catch (e: Exception) {
                                            saleMessage = readableError(e)
                                        } finally { busy = false }
                                    }
                                }, modifier = Modifier.fillMaxWidth()) {
                                    Text(tr("I bought this product"))
                                }
                            }
                        } else {
                            Text(response.get("message")?.asString ?: "No product details returned.", color = Color(0xFF52627A))
                        }
                        saleMessage?.let { Text(it, color = Blue, fontSize = 13.sp) }
                    }
                }
                Button(onClick = {
                    result = null
                    error = null
                    saleMessage = null
                    scanning = true
                }, modifier = Modifier.fillMaxWidth()) { Text(tr("Scan Another Product")) }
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
            Text(tr(title), color = Navy, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        when {
            loading -> CircularProgressIndicator()
            error != null -> Text(error!!, color = MaterialTheme.colorScheme.error)
            title == "Statistics" && data != null -> {
                val stats = data!!.getAsJsonObject("statistics") ?: data!!
                Text(tr("Your activity"), color = Navy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DataMetric(tr("Total scans"), stats.stringValue("total_scans") ?: "0", Modifier.weight(1f))
                    DataMetric(tr("Found"), stats.stringValue("found_scans") ?: "0", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DataMetric(tr("Not found"), stats.stringValue("not_found_scans") ?: "0", Modifier.weight(1f))
                    DataMetric(tr("Last scan"), stats.stringValue("last_scanned_at") ?: "—", Modifier.weight(1f))
                }
            }
            title == "My purchases" && data != null -> {
                val items = data!!.getAsJsonArray("items")
                if (items == null || items.size() == 0) {
                    Text(tr("No purchases yet."), color = Color(0xFF64748B))
                } else {
                    items.forEach { element ->
                        val item = element.asJsonObject
                        Surface(color = Color.White, shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.stringValue("product_name") ?: item.stringValue("code_value") ?: "Purchased product",
                                    color = Navy, fontWeight = FontWeight.Bold)
                                ProductField("Model", item.stringValue("model"))
                                ProductField("Manufacturer", item.stringValue("manufacturer_name"))
                                ProductField("Code", item.stringValue("code_value"))
                                ProductField("Purchase date", item.stringValue("purchased_at"))
                            }
                        }
                    }
                }
            }
            title == "Scan History" && data != null -> {
                val items = data!!.getAsJsonArray("items")
                if (items == null || items.size() == 0) {
                    Text(tr("No scan history yet."), color = Color(0xFF64748B))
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
            Text(tr(label), color = Color(0xFF64748B), fontSize = 11.sp)
            Text(value, color = Blue, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
private fun CenterMessage(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(message, color = Navy) }
}

private fun accountReadableError(error: Exception): String {
    if (error is com.google.gson.JsonSyntaxException ||
        error.message.orEmpty().contains("malformed JSON", ignoreCase = true) ||
        error.message.orEmpty().contains("JsonReader", ignoreCase = true)
    ) {
        return "The Account API returned a non-JSON response. The account.php endpoint or its Nginx route may not be installed on the TMDealer server yet. Please deploy server-api/README.md instructions."
    }
    return readableError(error)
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


private fun JsonObject.toUserDto(): UserDto = UserDto(
    id = get("id")?.asLong ?: 0L,
    full_name = stringValue("full_name"),
    username = stringValue("username"),
    email = stringValue("email"),
    phone = stringValue("phone"),
    role = stringValue("role"),
    status = stringValue("status")
)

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
            Text(tr(label), color = Color(0xFF64748B), fontSize = 11.sp)
            Text(value, color = Navy, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
