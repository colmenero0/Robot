package com.x990.demo.appUI.app.view.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.robotminisumo.R
import com.example.robotminisumo.appUI.navigation.AppsView
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

@Composable
fun SplashView(navController: NavController) {
    val scale = remember { Animatable(0f) }

    LaunchedEffect(true) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 800,
                easing = { overshootInterpolator(it) }
            )
        )
        delay(2000L)
        navController.navigate(AppsView.LoginView.name) {
            popUpTo(AppsView.SplashView.name) { inclusive = true }
            launchSingleTop = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF001F3F), Color.Black),
//                    center = Alignment.Center,
                    radius = 600f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.logosplash),
                contentDescription = "Logo",
                modifier = Modifier
                    .scale(scale.value)
                    .size(240.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(
                color = Color(0xFF00BFFF),
                strokeWidth = 3.dp
            )
        }
    }
}

fun overshootInterpolator(t: Float): Float {
    val tension = 2.0f
    return (t - 1) * (t - 1) * ((tension + 1) * (t - 1) + tension) + 1
}

@Preview(showSystemUi = true)
@Composable
fun SplashContentPreview() {
    SplashView(navController = rememberNavController())
}
