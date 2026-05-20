package com.example.myapplication.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.utils.PhonePreviews

/**
 * @author runningpig66
 * @date 2026-05-10
 * @time 2:39
 */
@Composable
fun Codelab1() {
    Scaffold { paddingValues ->
        Row(
            modifier = Modifier
                .padding(paddingValues)
                .background(
                    color = Color.Red.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(16.dp)
        ) {
            Row {
                Image(
                    painter = painterResource(R.drawable.loading),
                    contentDescription = null,
                    modifier = Modifier
                        .clip(CircleShape)
                        .width(160.dp)
                        .aspectRatio(2f),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = "RunningPig",
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable(true) {

                        }
                        .background(Color.Green.copy(alpha = 0.5f))
                        .padding(8.dp),
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Button(
                    onClick = {}
                ) {
                    Text("Buy")
                }
                OutlinedButton(onClick = {}) { }
                TextButton(onClick = {}) { }
            }
        }
    }
}

@PhonePreviews
@Composable
fun Codelab1Preview() {
    MyApplicationTheme {
        Codelab1()
    }
}
