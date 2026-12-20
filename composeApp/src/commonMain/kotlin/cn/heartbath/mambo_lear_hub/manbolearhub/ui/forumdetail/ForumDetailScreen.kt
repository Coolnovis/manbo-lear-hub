package cn.heartbath.mambo_lear_hub.manbolearhub.ui.forumdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cn.heartbath.mambo_lear_hub.manbolearhub.constants.CommonColors
import cn.heartbath.mambo_lear_hub.manbolearhub.viewmodel.forumdetail.ForumDetailViewModel
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import org.koin.compose.koinInject

@Composable
internal fun ForumDetailScreen(
    forumId: Int?,
    onBackToHome: () -> Unit,
    viewModel: ForumDetailViewModel = koinInject(),
) {
    // 入场动画结束后再更新详情内容，避免列表测量与切页动画重叠。
    val state by viewModel.forumDetailState.collectAsStateWithLifecycle(
        minActiveState = Lifecycle.State.RESUMED
    )
    val uiModel = state.forumDetailUIModel

    val imageLoader = SingletonImageLoader.get(LocalPlatformContext.current)

    val tabTitles = uiModel.header.tabList.map { it.title }
        .ifEmpty { listOf("最新", "精华", "热门") }

    val initialPage = uiModel.selectedTabIndex.coerceIn(0, (tabTitles.size - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { tabTitles.size }
    )

    // 防止 VM->UI 动画时，又被 settledPage 回传触发二次 dispatch
    var isSyncingFromVm by remember { mutableStateOf(false) }

    LaunchedEffect(forumId) {
        viewModel.fetchForumDetail(forumId)
    }

    // 关键：用 animateScrollToPage，不用 scrollToPage
    LaunchedEffect(uiModel.selectedTabIndex, tabTitles.size) {
        if (tabTitles.isEmpty()) return@LaunchedEffect
        val targetPage = uiModel.selectedTabIndex.coerceIn(0, tabTitles.lastIndex)
        if (pagerState.currentPage != targetPage && pagerState.targetPage != targetPage) {
            isSyncingFromVm = true
            pagerState.animateScrollToPage(targetPage)
            isSyncingFromVm = false
        }
    }

    LaunchedEffect(pagerState.settledPage, tabTitles.size) {
        if (tabTitles.isEmpty()) return@LaunchedEffect
        if (isSyncingFromVm) return@LaunchedEffect
        val settled = pagerState.settledPage.coerceIn(0, tabTitles.lastIndex)
        viewModel.onTabSelected(settled)
    }

    Scaffold(
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(top = 0.dp),
        topBar = {
            ForumTopActionBar(
                title = uiModel.header.forumName.ifBlank { "Forum" },
                onBack = onBackToHome,
                onSearchClick = {},
                onShareClick = {}
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* TODO */ },
                shape = CircleShape,
                containerColor = CommonColors.PrimaryBlue,
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .navigationBarsPadding()
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Create post",
                    tint = Color.White
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ForumDetailHeader(
                header = uiModel.header,
                onFollowClick = viewModel::onFavoriteClick
            )

            ForumDetailTabList(
                forumTabTitleList = tabTitles,
                selectedTabIndex = pagerState.currentPage,
                onTabSelected = { index ->
                    viewModel.onTabSelected(index)
                }
            )

            ForumThreadListPager(
                state = state,
                pagerState = pagerState,
                imageLoader = imageLoader,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
