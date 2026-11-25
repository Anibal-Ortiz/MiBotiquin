package com.inryukan.mibotiquin.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

private const val TEST_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

/** Only rendered from Inicio and Comparador, and only while isPro == false. */
@Composable
fun AdBannerBar(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxWidth().height(56.dp),
        factory = { context ->
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                adUnitId = TEST_BANNER_UNIT_ID
                loadAd(AdRequest.Builder().build())
            }
        }
    )
}
