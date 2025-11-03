package com.finance.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.finance.android.presentation.screen.MainScreen
import com.finance.android.presentation.ui.theme.FinanceAssistantTheme
import org.koin.compose.KoinContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FinanceAssistantTheme {
                KoinContext {
                    MainScreen()
                }
            }
        }
    }
}