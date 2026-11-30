package com.example.hw_2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.hw_2.ui.feed.GifFeedScreen
import com.example.hw_2.ui.feed.GifFeedViewModel
import com.example.hw_2.ui.theme.Hw_2Theme

class MainActivity : ComponentActivity() {

    private val viewModel: GifFeedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Hw_2Theme {
                GifFeedScreen(viewModel = viewModel)
            }
        }
    }
}
