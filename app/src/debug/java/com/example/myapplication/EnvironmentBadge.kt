package com.example.myapplication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/**
 * @author runningpig66
 * @date 2026-05-01
 * @time 19:27
 */
@Composable
fun EnvironmentBadge(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.debug_mode),
        fontSize = 14.sp,
        color = Color.Red,
        modifier = Modifier
            .background(Color.Yellow.copy(alpha = 0.25f))
            .padding(
                horizontal = dimensionResource(R.dimen.padding_small),
                vertical = dimensionResource(R.dimen.padding_tiny)
            )
    )
}

@Preview
@Composable
fun EnvironmentBadgePreview() {
    EnvironmentBadge()
}
