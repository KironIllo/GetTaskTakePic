package com.kironillo.getatapi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.kironillo.presentation.ui.theme.GeTaTaPiApp
import dagger.hilt.android.AndroidEntryPoint

/**
 * Единственная Activity приложения, hosting Compose-интерфейс GeTaTaPi.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    /**
     * Настраивает edge-to-edge отображение и устанавливает Compose-содержимое.
     *
     * @param savedInstanceState Сохранённое состояние Activity или `null` при первом создании.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { GeTaTaPiApp() }
    }
}
