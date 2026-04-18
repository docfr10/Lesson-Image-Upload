package com.example.lesson_image_upload

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.lesson_image_upload.ui.UploadScreen
import com.example.lesson_image_upload.ui.theme.LessonImageUploadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LessonImageUploadTheme {
                UploadScreen()
            }
        }
    }
}
