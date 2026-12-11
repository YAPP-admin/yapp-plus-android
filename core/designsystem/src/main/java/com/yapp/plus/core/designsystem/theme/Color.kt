package com.yapp.plus.core.designsystem.theme

import androidx.compose.ui.graphics.Color

internal val Purple80 = Color(0xFFD0BCFF)
internal val PurpleGrey80 = Color(0xFFCCC2DC)
internal val Pink80 = Color(0xFFEFB8C8)

internal object YappColor {
    val black = Color.Black
    val white = Color.White
    val transparent = Color.Transparent

    val primary = Color(0xFFFA6027)
    val brand = Color(0xFFFF6600)
    val splashGradientEnd = Color(0xFFFF8500)
    val foregroundNeutral = Color(0xFF1A1C20)
    val foregroundMuted = Color(0xFF555D6D)
    val foregroundSubtle = Color(0xFF868B94)
    val foregroundFaint = Color(0xFFB0B3BA)
    val foregroundDisabled = Color(0xFFD1D3D8)
    val neutralSolid = Color(0xFF2A3038)
    val strokeNeutralWeak = Color(0xFFDCDEE3)
    val backgroundBasement = Color(0xFFF3F4F5)
    val backgroundCanvas = Color(0xFFF7F7F8)
    val layerFill = Color(0xFFF7F8F9)
    val informativeContrast = Color(0xFF0B4596)
    val informativeWeak = Color(0xFFEFF6FF)
    val critical = Color(0xFFFA342C)
    val criticalWeak = Color(0xFFFDF0F0)
    val transparentPressed = Color(0x07000000)
    val brandWeak = Color(0xFFFFEFE9)
    val brandWeakSurface = Color(0xFFFFF2EC)
    val brandContrast = Color(0xFFE14D00)
    val kakaoContainer = Color(0xFFFAE300)
    val orange = primary
    val orangeWeak = brandWeak
    val red = Color(0xFFE32908)
    val redWeak = Color(0xFFFEE6E1)
    val yellow = Color(0xFFFFAD31)
    val yellowWeak = Color(0xFFFFF7EA)
    val neutral = Color(0xFF474747)
    val neutralWeak = Color(0xFFDCDCDC)
    val neutralText = Color(0xFF5C5C5C)
    val coolNeutral = Color(0xFF70737C)
    val coolNeutralWeak = Color(0xFFF4F4F5)
    val lime = Color(0xFF58CF04)
    val limeWeak = Color(0xFFF0FEE6)
    val violet = Color(0xFF6541F2)
    val violetWeak = Color(0xFFECE7FD)
    val blue = Color(0xFF0568FC)
    val blueWeak = Color(0xFFE1EDFF)
    val lightBlue = Color(0xFF00AEFF)
    val lightBlueWeak = Color(0xFFE5F7FF)
    val pink = Color(0xFFF553DA)
    val pinkWeak = Color(0xFFFEECFB)

    val textPrimary = Color(0xFF171719)
    val textSecondary = Color(0xFF2E2F33)
    val placeholder = Color(0x4737383C)
    val contentDisabled = placeholder
    val disabledOutlineContent = Color(0x2937383C)
    val disabledSecondaryContent = Color(0xFFFDBBA2)
    val disabledSecondaryContainer = Color(0xFFFFF8F5)
    val border = Color(0x3870737C)
    val borderStrong = Color(0x8570737C)
    val selectionOverlay = Color(0x1470737C)
    val success = Color(0xFF00BF40)
    val error = Color(0xFFFF4242)
    val toastBackgroundDark = Color(0xE02E2F33)
    val divider = coolNeutral.copy(alpha = 0.22f)
    val scrollIndicator = coolNeutral.copy(alpha = 0.16f)
    val scrim = textPrimary.copy(alpha = 0.28f)
    val shimmerBase = Color(0xFFE8E9EC)
    val shimmerHighlight = Color(0xFFF4F4F6)
    val shimmerOnDarkBase = Color(0xFF2A2A2A)
    val shimmerOnDarkHighlight = Color(0xFF3D3D3D)
    val settlementFormulaBorder = Color(0xFFFFD5C0)
    val toastShadow = black.copy(alpha = 0.12f)
}

object YappShimmerColor {
    val darkBase = YappColor.shimmerOnDarkBase
    val darkHighlight = YappColor.shimmerOnDarkHighlight
}

object YappSettlementColor {
    val formulaBorder = YappColor.settlementFormulaBorder
}
