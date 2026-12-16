package com.yapp.plus.feature.community.settlement

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.yapp.plus.core.designsystem.theme.YappTheme
import com.yapp.plus.feature.community.settlement.components.AfterpartyExternalLink

@Preview(showBackground = true)
@Composable
private fun AfterpartyExternalLinkPreview() = YappTheme { AfterpartyExternalLink("https://example.com/afterparty") }
