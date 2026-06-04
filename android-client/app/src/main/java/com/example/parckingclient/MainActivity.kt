package com.example.parckingclient

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.parckingclient.modelView.TcpViewModel
import com.example.parckingclient.ui.theme.AppContent


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val tcpViewModel = TcpViewModel()
            AppContent(tcpViewModel)
        }
    }
}
