import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

class Biometricos(private val activity: FragmentActivity) {

    fun puedeAutenticarse(): Boolean {
        val biometricManager = BiometricManager.from(activity)
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL

        val result = biometricManager.canAuthenticate(authenticators)

        when (result) {
            BiometricManager.BIOMETRIC_SUCCESS ->
                Log.d("Biometricos", "El dispositivo puede autenticarse con biometría.")
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                Log.e("Biometricos", "No hay hardware biométrico en el dispositivo.")
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                Log.e("Biometricos", "Hardware biométrico no disponible actualmente.")
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                Log.e("Biometricos", "No hay biometría registrada en el dispositivo.")
            else ->
                Log.e("Biometricos", "Error desconocido de biometría: $result")
        }

        return result == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun mostrarAutenticacion(
        alAutenticar: () -> Unit,
        alFallar: (String) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)

        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    alAutenticar()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    alFallar(errString.toString())
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    alFallar("Autenticación fallida. Intenta de nuevo.")
                }
            }
        )

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Iniciar sesión con biometría")
            .setSubtitle("Usa tu huella, rostro o PIN para acceder")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                        BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}
