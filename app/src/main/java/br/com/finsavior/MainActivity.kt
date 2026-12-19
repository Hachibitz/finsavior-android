package br.com.finsavior

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import br.com.finsavior.core.ui.theme.FinSaviorTheme
import br.com.finsavior.ui.AppRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as FinSaviorApplication).container

        setContent {
            FinSaviorTheme {
                AppRoot(container = container)
            }
        }
    }
}
