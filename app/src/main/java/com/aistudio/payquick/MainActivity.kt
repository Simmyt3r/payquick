package com.aistudio.payquick

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aistudio.payquick.ui.PayquickApp
import com.aistudio.payquick.ui.PayquickViewModel
import com.aistudio.payquick.ui.theme.PayquickTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as PayquickApplication).container.repository
        setContent {
            PayquickTheme {
                val vm: PayquickViewModel = viewModel(
                    factory = PayquickViewModel.Factory(repository),
                )
                PayquickApp(viewModel = vm)
            }
        }
    }
}
