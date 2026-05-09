package com.example.khadma
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.khadma.ui.theme.api.RetrofitClient
import com.example.khadma.ui.theme.api.SessionManager
import com.example.khadma.ui.theme.navigation.AppNavGraph
import com.example.khadma.ui.theme.theme.KhadmaHubTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val sessionManager = SessionManager(this)
        
        // تعيين التوكن للـ Retrofit
        RetrofitClient.authToken = sessionManager.fetchAuthToken()
        
        // مسح أي توكن قديم إذا لم يكن المستخدم مسجلاً
        if (!sessionManager.isLoggedIn()) {
            RetrofitClient.authToken = null
        }
        
        enableEdgeToEdge()
        setContent {
            val sharedPreferences = remember { getSharedPreferences("khadma_prefs", android.content.Context.MODE_PRIVATE) }
            var isDarkMode by remember {
                mutableStateOf(sharedPreferences.getBoolean("dark_mode", false)) 
            }

            KhadmaHubTheme(useDarkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavGraph(
                        darkTheme = isDarkMode,
                        onToggleDarkMode = { 
                            isDarkMode = !isDarkMode 
                            sharedPreferences.edit().putBoolean("dark_mode", isDarkMode).apply()
                        }
                    )
                }
            }
        }
    }
}
