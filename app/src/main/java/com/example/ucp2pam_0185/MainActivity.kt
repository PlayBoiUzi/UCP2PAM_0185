package com.example.ucp2pam_0185

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.ucp2pam_0185.ui.navigation.PengelolaHalaman
import com.example.ucp2pam_0185.ui.theme.UCP2PAM_0185Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UCP2PAM_0185Theme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PengelolaHalaman()
                }
            }
        }
    }
}
