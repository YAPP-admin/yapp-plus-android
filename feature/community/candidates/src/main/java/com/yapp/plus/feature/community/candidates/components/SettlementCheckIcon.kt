package com.yapp.plus.feature.community.candidates.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.yapp.plus.feature.community.R

@Composable
fun SettlementCheckIcon(isChecked: Boolean) {
    val resource = if (isChecked) R.drawable.settlement_check_selected else R.drawable.settlement_check_default
    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Image(painterResource(resource), contentDescription = null, modifier = Modifier.fillMaxSize())
    }
}
