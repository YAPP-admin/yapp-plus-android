package com.yapp.plus.feature.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.domain.auth.model.SessionAccess

@Composable
fun SplashScreen(
    onOpenMain: () -> Unit,
    onOpenLogin: () -> Unit,
    onUpdate: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenReview: (SessionAccess) -> Unit = {},
) {
    val viewModel: SplashViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val access = state.access

    LaunchedEffect(access) {
        when (access) {
            SessionAccess.Approved -> onOpenMain()
            SessionAccess.SignedOut -> onOpenLogin()
            null -> Unit
            else -> onOpenReview(access)
        }
    }

    SplashContent(modifier = modifier)
    if (state.isUpdateRequired) RequiredUpdateDialog(onUpdate = onUpdate)
}

@Composable
internal fun SplashContent(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    brush =
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    YappMainColor.brand,
                                    YappMainColor.splashGradientEnd,
                                ),
                        ),
                ),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_yapp_splash_symbol),
                contentDescription = null,
                modifier = Modifier.size(width = 50.dp, height = 70.dp),
                contentScale = ContentScale.Fit,
            )
        }
    }
}
