import android.content.Context
import kotlinx.coroutines.*
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

fun loginUser(
    context: Context,
    email: String,
    password: String,
    onResult: (Boolean) -> Unit
) {
    CoroutineScope(Dispatchers.IO).launch {
        try {
            val url = URL("http://192.168.0.17/robotminisumo/login.php") // Cambia la IP si es necesario
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

            val postData = "email=${URLEncoder.encode(email, "UTF-8")}&password=${URLEncoder.encode(password, "UTF-8")}"
            connection.outputStream.use { it.write(postData.toByteArray()) }

            val response = connection.inputStream.bufferedReader().readText().trim()
            println("Respuesta login: '$response'") // Para debug

            withContext(Dispatchers.Main) {
                if (response == "ok") {
                    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                    prefs.edit().putString("user_email", email).apply()
                    onResult(true)
                } else {
                    onResult(false)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                onResult(false)
            }
        }
    }
}
