package com.example.chineselearning

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import com.example.chineselearning.ui.theme.ChineseLearningTheme

// Цвета приложения
val Orange = Color(0xFFFF4C00)
val Yellow = Color(0xFFEACD76)
val BlueGray = Color(0xFF50616D)
val LightBlue = Color(0xFFD6ECF0)
val Brown = Color(0xFF622A1D)
val Cream = Color(0xFFFFF9F1)

// Тестовые данные для входа
const val TEST_EMAIL = "student@mail.ru"
const val TEST_PASSWORD = "123456"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ChineseLearningTheme {
                val userPreferences = remember {
                    UserPreferences(applicationContext)
                }
                val scope = rememberCoroutineScope()

                var currentScreen by remember {
                    mutableStateOf("start")
                }
                var sessionLoaded by remember {
                    mutableStateOf(false)
                }

                val savedEmail by userPreferences.userEmail.collectAsState(
                    initial = TEST_EMAIL
                )
                val russianLevel by userPreferences.russianLevel.collectAsState(
                    initial = "A1"
                )

                // Сначала проверяем сохранённый вход, чтобы не показывать стартовый экран лишний раз.
                LaunchedEffect(Unit) {
                    val loggedIn = userPreferences.isLoggedIn.first()
                    currentScreen = if (loggedIn) "home" else "start"
                    sessionLoaded = true
                }

                if (!sessionLoaded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Cream)
                    )
                } else {
                    when (currentScreen) {
                        "start" -> StartScreen(
                            onStart = { currentScreen = "registration" },
                            onLogin = { currentScreen = "login" }
                        )

                        "registration" -> RegistrationScreen(
                            onBack = { currentScreen = "start" },
                            onLogin = { currentScreen = "login" }
                        )

                        "login" -> LoginScreen(
                            onBack = { currentScreen = "start" },
                            onSuccess = { email ->
                                scope.launch {
                                    userPreferences.saveLogin(email)
                                    currentScreen = "home"
                                }
                            }
                        )

                        "home" -> MainNavigationScreen(
                            email = savedEmail.ifBlank { TEST_EMAIL },
                            russianLevel = russianLevel,
                            onLevelChange = { level ->
                                scope.launch {
                                    userPreferences.saveRussianLevel(level)
                                }
                            },
                            onLogout = {
                                scope.launch {
                                    userPreferences.clearSession()
                                    currentScreen = "start"
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

// Стартовый экран
@Composable
fun StartScreen(
    onStart: () -> Unit,
    onLogin: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "РУССКИЙ  ·  中文",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Orange,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .size(176.dp)
                .background(
                    color = LightBlue,
                    shape = RoundedCornerShape(48.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "你好",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Brown
                )

                Text(
                    text = "ПРИВЕТ",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = BlueGray,
                    letterSpacing = 3.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = "Говорим\nвместе",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Brown,
            lineHeight = 46.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Новый язык. Новые возможности.",
            fontSize = 16.sp,
            color = BlueGray
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Orange
            )
        ) {
            Text(
                text = "Создать аккаунт",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onLogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Brown
            )
        ) {
            Text(
                text = "Уже есть аккаунт? Войти",
                fontSize = 15.sp
            )
        }
    }
}

// Экран регистрации
@Composable
fun RegistrationScreen(
    onBack: () -> Unit,
    onLogin: () -> Unit
) {

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {

        TextButton(onClick = onBack) {
            Text("← Назад", color = BlueGray)
        }

        Text(
            text = "СОЗДАЙ СВОЙ АККАУНТ",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Orange,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Добро\nпожаловать!",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = Brown,
            lineHeight = 42.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Заполни данные, чтобы начать.",
            fontSize = 15.sp,
            color = BlueGray
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                errorMessage = ""
            },
            label = { Text("Имя") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = appTextFieldColors()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            label = { Text("Электронная почта") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = appTextFieldColors()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            label = { Text("Пароль") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Text(
                        if (passwordVisible) "Скрыть" else "Показать",
                        color = Orange
                    )
                }
            },
            colors = appTextFieldColors()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                errorMessage = when {
                    name.isBlank() ->
                        "Введите своё имя"

                    email.isBlank() ||
                            !android.util.Patterns.EMAIL_ADDRESS
                                .matcher(email).matches() ->
                        "Введите корректную почту"

                    password.length < 6 ->
                        "Пароль должен содержать минимум 6 символов"

                    else ->
                        "Данные заполнены правильно!"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Orange
            )
        ) {
            Text(
                text = "Зарегистрироваться",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = errorMessage,
                color = if (errorMessage == "Данные заполнены правильно!") {
                    Color(0xFF388E3C)
                } else {
                    Orange
                },
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick = onLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Уже есть аккаунт? Войти", color = Brown)
        }
    }
}

// Экран авторизации
@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onSuccess: (String) -> Unit
) {

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {

        TextButton(onClick = onBack) {
            Text("← Назад", color = BlueGray)
        }

        Text(
            text = "С ВОЗВРАЩЕНИЕМ",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Orange,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "С возвращением!",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = Brown
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Войди в свой аккаунт, чтобы продолжить.",
            fontSize = 15.sp,
            color = BlueGray
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            label = { Text("Электронная почта") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = appTextFieldColors()
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            label = { Text("Пароль") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    }
                ) {
                    Text(
                        if (passwordVisible) "Скрыть" else "Показать",
                        color = Orange
                    )
                }
            },
            colors = appTextFieldColors()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                when {
                    email.isBlank() || password.isBlank() -> {
                        errorMessage = "Заполните все поля"
                    }

                    email == TEST_EMAIL && password == TEST_PASSWORD -> {
                        onSuccess(email)
                    }

                    else -> {
                        errorMessage = "Неверная почта или пароль"
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Orange
            )
        ) {
            Text(
                text = "Войти",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = errorMessage,
                color = Orange,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Тестовые данные для входа:",
            fontSize = 13.sp,
            color = BlueGray
        )

        Text(
            text = TEST_EMAIL,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Brown
        )

        Text(
            text = "Пароль: 123456",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Brown
        )
    }
}

// Экран после успешного входа

// Основная навигация приложения
@Composable
fun MainNavigationScreen(
    email: String,
    russianLevel: String,
    onLevelChange: (String) -> Unit,
    onLogout: () -> Unit
) {

    var selectedTab by remember {
        mutableStateOf(0)
    }

    Scaffold(
        containerColor = Cream,
        bottomBar = {
            NavigationBar(
                containerColor = LightBlue
            ) {

                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("⌂", fontSize = 22.sp) },
                    label = { Text("Главная") }
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("📚", fontSize = 20.sp) },
                    label = { Text("Обучение") }
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Text("●", fontSize = 22.sp) },
                    label = { Text("Профиль") }
                )
            }
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            when (selectedTab) {

                0 -> HomeTabScreen()

                1 -> LearningTabScreen()

                2 -> ProfileTabScreen(
                    email = email,
                    russianLevel = russianLevel,
                    onLevelChange = onLevelChange,
                    onLogout = onLogout
                )
            }
        }
    }
}

// Главная страница
@Composable
fun HomeTabScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "你好!",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Brown
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Добро пожаловать!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Brown
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Изучай русский язык и увереннее чувствуй себя в России.",
            fontSize = 16.sp,
            color = BlueGray
        )
    }
}

// Раздел обучения
@Composable
fun LearningTabScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Обучение",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Brown
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Здесь будут размещены уроки русского языка, диалоги и полезные выражения.",
            fontSize = 16.sp,
            color = BlueGray
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Раздел находится в разработке.",
            fontSize = 14.sp,
            color = Orange
        )
    }
}

// Профиль студента

@Composable
fun ProfileTabScreen(
    email: String,
    russianLevel: String,
    onLevelChange: (String) -> Unit,
    onLogout: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {

        Text(
            text = "МОЙ ПРОФИЛЬ",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Orange,
            letterSpacing = 1.5.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Карточка с информацией о студенте
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    LightBlue,
                    RoundedCornerShape(22.dp)
                )
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        Orange,
                        RoundedCornerShape(22.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "S",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "Студент",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Brown
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = email,
                    fontSize = 14.sp,
                    color = BlueGray
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Моё обучение",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Brown
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Уровень русского языка
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color.White,
                    RoundedCornerShape(18.dp)
                )
                .padding(20.dp)
        ) {

            Text(
                text = "Уровень русского языка",
                fontSize = 14.sp,
                color = BlueGray
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = russianLevel,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Orange
            )

            Text(
                text = when (russianLevel) {
                    "A1", "A2" -> "Начальный уровень"
                    "B1", "B2" -> "Средний уровень"
                    "C1", "C2" -> "Продвинутый уровень"
                    else -> "Начальный уровень"
                },
                fontSize = 14.sp,
                color = BlueGray
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Информация о прогрессе
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Color.White,
                    RoundedCornerShape(18.dp)
                )
                .padding(20.dp)
        ) {

            Text(
                text = "Прогресс обучения",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Brown
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Изучено уроков",
                    color = BlueGray,
                    fontSize = 14.sp
                )

                Text(
                    text = "0 из 20",
                    color = Brown,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { 0f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
                color = Orange,
                trackColor = LightBlue
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Продолжай изучать русский язык!",
            fontSize = 14.sp,
            color = BlueGray
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                val levels = listOf("A1", "A2", "B1", "B2", "C1", "C2")
                val currentIndex = levels.indexOf(russianLevel)
                val nextLevel = levels[(currentIndex + 1).mod(levels.size)]
                onLevelChange(nextLevel)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Brown
            )
        ) {
            Text("Уровень: $russianLevel · изменить")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Orange
            )
        ) {
            Text("Выйти из аккаунта")
        }
    }
}



// Общий стиль полей ввода
@Composable
fun appTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Orange,
    unfocusedBorderColor = BlueGray.copy(alpha = 0.4f),
    focusedLabelColor = Orange,
    unfocusedLabelColor = BlueGray
)
