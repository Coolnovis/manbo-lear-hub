package cn.heartbath.mambo_lear_hub.manbolearhub.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.heartbath.mambo_lear_hub.manbolearhub.components.liquidglass.LiquidBottomTab
import cn.heartbath.mambo_lear_hub.manbolearhub.components.liquidglass.LiquidBottomTabs
import cn.heartbath.mambo_lear_hub.manbolearhub.ui.ManBoMainTabType
import cn.heartbath.mambo_lear_hub.manbolearhub.ui.TabDisplayItem
import com.kyant.backdrop.Backdrop

@Composable
internal fun BottomNavigationBar(
    items: List<TabDisplayItem>,
    currentTab: ManBoMainTabType,
    onItemClick: (TabDisplayItem) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier
) {
    val isLightTheme = !isSystemInDarkTheme()
    val contentColor = if (isLightTheme) Color.Black else Color.White
    val iconColorFilter = ColorFilter.tint(contentColor)
    val selectedTabIndex = rememberUpdatedState(items.indexOfFirst { it.tab == currentTab })

    LiquidBottomTabs(
        selectedTabIndex = { selectedTabIndex.value },
        onTabSelected = { index -> onItemClick(items[index]) },
        backdrop = backdrop,
        tabsCount = items.size,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 36.dp)
    ) {
        items.forEach { item ->
            LiquidBottomTab(onClick = { onItemClick(item) }) {
                Box(
                    Modifier
                        .size(28.dp)
                        .paint(rememberVectorPainter(item.icon), colorFilter = iconColorFilter)
                )
                BasicText(
                    item.label,
                    style = TextStyle(contentColor, 12.sp)
                )
            }
        }
    }
}
