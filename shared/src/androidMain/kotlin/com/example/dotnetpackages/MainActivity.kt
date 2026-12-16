package com.example.dotnetpackages

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.example.dotnetpackages.data.storage.PlatformStorage
import com.example.dotnetpackages.ui.navigation.NuGetAppNavigation

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NuGetAppNavigation(remember { PlatformStorage(applicationContext) })
        }
    }
}
