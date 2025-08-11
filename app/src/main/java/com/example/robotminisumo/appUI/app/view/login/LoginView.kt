package com.example.robotminisumo.appUI.app.view.login

import Biometricos
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavController
import com.example.robotminisumo.R
import com.example.robotminisumo.appUI.navigation.AppsView
import kotlinx.coroutines.delay
import loginUser

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginView(navController: NavController?, activity: FragmentActivity) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loginResult by remember { mutableStateOf("") }

    var showSplashAfterLogin by remember { mutableStateOf(false) }
    var showSplashForRecovery by remember { mutableStateOf(false) }
    var showSplashForRegister by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val passwordFocusRequester = remember { FocusRequester() }

    val context = LocalContext.current
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    val savedEmail = prefs.getString("user_email", null)

    val biometricos = remember(activity) {
        Biometricos(activity)
    }

    if (showSplashAfterLogin) {
        SplashMini()
        LaunchedEffect(Unit) {
            delay(1500L)
            navController?.navigate(AppsView.MenuView.name) {
                popUpTo(AppsView.LoginView.name) { inclusive = true }
                launchSingleTop = true
            }
            showSplashAfterLogin = false
        }
        return
    }

    if (showSplashForRecovery) {
        SplashMini()
        LaunchedEffect(Unit) {
            delay(1500L)
            navController?.navigate(AppsView.RecuperarContraseñaView.name) {
                popUpTo(AppsView.LoginView.name) { inclusive = true }
                launchSingleTop = true
            }
            showSplashForRecovery = false
        }
        return
    }

    if (showSplashForRegister) {
        SplashMini()
        LaunchedEffect(Unit) {
            delay(1500L)
            navController?.navigate(AppsView.RegisterView.name) {
                popUpTo(AppsView.LoginView.name) { inclusive = true }
                launchSingleTop = true
            }
            showSplashForRegister = false
        }
        return
    }

    LaunchedEffect(Unit) {
        savedEmail?.let {
            email = it
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondologin1),
            contentDescription = "Fondo de pantalla",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            Text(
                "Iniciar sesión",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(30.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo electrónico") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { passwordFocusRequester.requestFocus() }
                ),
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    containerColor = Color.White,
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = Color.Black,
                    focusedLabelColor = Color.Black,
                    unfocusedLabelColor = Color.Gray
                ),
                textStyle = TextStyle(color = Color.Black)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passwordFocusRequester),
                colors = TextFieldDefaults.outlinedTextFieldColors(
                    containerColor = Color.White,
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Gray,
                    cursorColor = Color.Black,
                    focusedLabelColor = Color.Black,
                    unfocusedLabelColor = Color.Gray
                ),
                textStyle = TextStyle(color = Color.Black)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = {
                    showSplashForRecovery = true
                }) {
                    Text("¿Olvidaste tu contraseña?", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    loginUser(context, email, password) { success ->
                        if (success) {
                            showSplashAfterLogin = true
                        } else {
                            loginResult = "Correo o contraseña incorrectos"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White)
            ) {
                Text("Iniciar sesión", color = Color.Black)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { showSplashForRegister = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White)
            ) {
                Text("Registrarse", color = Color.Black)
            }

            if (savedEmail != null && biometricos.puedeAutenticarse()) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        biometricos.mostrarAutenticacion(
                            alAutenticar = {
                                showSplashAfterLogin = true
                            },
                            alFallar = { error -> loginResult = error }
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text("Desbloquear con biometría", color = Color.Black)
                }
            }

            if (loginResult.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(loginResult, color = Color.White)
            }
        }
    }
}

@Composable
fun SplashMini() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF001F3F), Color.Black),
                    radius = 600f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.logosplash),
                contentDescription = "Logo",
                modifier = Modifier.size(240.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(
                color = Color(0xFF00BFFF),
                strokeWidth = 3.dp
            )
        }
    }
}

@Preview(showBackground = true, name = "X990", device = "spec:width=360dp,height=640dp,dpi=320")
@Composable
fun LoginViewPreview() {
}
