package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.ui.Codelab6
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.utils.PhonePreviews
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // BookkeepingMainScreen()
                Codelab6()
            }
        }
        lifecycleScope.launch {
        }
    }
}

@Composable
fun BookkeepingMainScreen(modifier: Modifier = Modifier) {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            EnvironmentBadge(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(dimensionResource(R.dimen.padding_medium))
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                val variantName = "${BuildConfig.FLAVOR}${BuildConfig.BUILD_TYPE.replaceFirstChar { it.uppercase() }}"
                InfoRow(label = "变体名称", value = variantName)
                InfoRow(label = "市场渠道", value = stringResource(R.string.flavor_market))
                InfoRow(label = "环境描述", value = stringResource(R.string.env_desc))
                Text(
                    text = stringResource(R.string.base_url, BuildConfig.BASE_URL),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Text(
        text = "$label : $value",
        fontSize = 16.sp,
        modifier = Modifier.padding(dimensionResource(R.dimen.padding_tiny))
    )
}

@PhonePreviews
@Composable
fun GreetingPreview() {
    MyApplicationTheme {
        Surface {
            BookkeepingMainScreen(modifier = Modifier.fillMaxSize())
        }
    }
}
