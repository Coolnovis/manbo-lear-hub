package cn.heartbath.mambo_lear_hub.manbolearhub

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import cn.heartbath.mambo_lear_hub.manbolearhub.ui.ManBoLearHubNavGraph
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.svg.SvgDecoder

@Composable
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }

    MaterialTheme {
        ManBoLearHubNavGraph()
    }
}
