package mx.com.robotminisumo.appUI.navigation

import AutonomoView
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.robotminisumo.appUI.app.view.login.LoginView
import com.example.robotminisumo.appUI.app.view.login.RecuperarContraseñaView
import com.example.robotminisumo.appUI.app.view.manual.ManualView
import com.example.robotminisumo.appUI.app.view.menu.BluetoothDevicesView
import com.example.robotminisumo.appUI.app.view.menu.MenuView
import com.example.robotminisumo.appUI.app.view.register.RegisterView
import com.example.robotminisumo.appUI.navigation.AppsView
import com.x990.demo.appUI.app.view.splash.SplashView

@Composable
fun AppsNavigation(activity: FragmentActivity) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = AppsView.SplashView.name) {
        composable(AppsView.LoginView.name) {
            LoginView(navController = navController, activity = activity)
        }
        composable(AppsView.RegisterView.name) {
            RegisterView(navController = navController)
        }
        composable(AppsView.MenuView.name) {
            MenuView(navController = navController)
        }
        composable(AppsView.SplashView.name) {
            SplashView(navController = navController)
        }
        composable(AppsView.AutonomoView.name) {
            AutonomoView(navController = navController)
        }
        composable(AppsView.ManualView.name) {
            ManualView(navController = navController)
        }
        composable(AppsView.RecuperarContraseñaView.name) {
            RecuperarContraseñaView(navController = navController)
        }
        composable(AppsView.BluetoothDevicesView.name) {
            BluetoothDevicesView(navController = navController)
        }
    }
}