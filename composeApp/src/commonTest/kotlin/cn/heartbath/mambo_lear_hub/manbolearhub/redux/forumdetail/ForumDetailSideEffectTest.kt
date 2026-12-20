package cn.heartbath.mambo_lear_hub.manbolearhub.redux.forumdetail

import cn.heartbath.mambo_lear_hub.manbolearhub.model.forumdetail.ForumDetailUiModel
import cn.heartbath.mambo_lear_hub.manbolearhub.repository.forumdetail.ForumDetailRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.reduxkotlin.Store
import org.reduxkotlin.applyMiddleware
import org.reduxkotlin.concurrent.createConcurrentStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ForumDetailSideEffectTest {

    @Test
    fun repeatedFetchAndSelectionShareInFlightRequest() {
        val repository = TestRepository()
        val store = createStore(repository)

        store.dispatch(ForumDetailAction.ForumThreadsFetch(0))
        store.dispatch(ForumDetailAction.ForumThreadsFetch(0))
        store.dispatch(ForumDetailAction.ForumTabSelect(0))

        assertEquals(listOf("latest"), repository.requests)
        assertEquals(setOf(0), store.state.loadingTabs)

        repository.results.getValue("latest").complete(emptyList())
        store.dispatch(ForumDetailAction.ForumTabSelect(0))

        assertTrue(store.state.loadingTabs.isEmpty())
        assertTrue(store.state.forumDetailUIModel.threadDataMap.containsKey(0))
        assertEquals(listOf("latest"), repository.requests)
    }

    @Test
    fun differentTabsCanLoadIndependently() {
        val repository = TestRepository()
        val store = createStore(repository)

        store.dispatch(ForumDetailAction.ForumThreadsFetch(0))
        store.dispatch(ForumDetailAction.ForumTabSelect(1))
        store.dispatch(ForumDetailAction.ForumThreadsFetch(1))

        assertEquals(listOf("latest", "hot"), repository.requests)
        assertEquals(setOf(0, 1), store.state.loadingTabs)

        repository.results.getValue("latest").complete(emptyList())
        assertEquals(setOf(1), store.state.loadingTabs)

        repository.results.getValue("hot").complete(emptyList())
        assertTrue(store.state.loadingTabs.isEmpty())
        assertEquals(setOf(0, 1), store.state.forumDetailUIModel.threadDataMap.keys)
    }

    @Test
    fun selectionDuringHeaderLoadDoesNotDuplicateInitialRequest() {
        val repository = TestRepository()
        val store = createStore(repository, ForumDetailState())
        var selected = false
        val unsubscribe = store.subscribe {
            if (!selected && store.state.forumDetailUIModel.header.tabList.isNotEmpty()) {
                selected = true
                store.dispatch(ForumDetailAction.ForumTabSelect(0))
            }
        }

        store.dispatch(ForumDetailAction.ForumDetailFetch("forum"))

        assertTrue(selected)
        assertEquals(listOf("latest"), repository.requests)
        repository.results.getValue("latest").complete(emptyList())
        unsubscribe()
    }

    @Test
    fun failedRequestReleasesLoadingTab() {
        val repository = TestRepository()
        val store = createStore(repository)

        store.dispatch(ForumDetailAction.ForumThreadsFetch(0))
        repository.results.getValue("latest").completeExceptionally(IllegalStateException("failed"))

        assertTrue(store.state.loadingTabs.isEmpty())
        assertTrue(store.state.isError)

        store.dispatch(ForumDetailAction.ForumThreadsFetch(0))

        assertEquals(listOf("latest", "latest"), repository.requests)
        assertFalse(store.state.isError)
        repository.results.getValue("latest").complete(emptyList())
        assertTrue(store.state.loadingTabs.isEmpty())
    }

    private fun createStore(
        repository: TestRepository,
        state: ForumDetailState = ForumDetailState(
            forumDetailUIModel = ForumDetailUiModel.Empty.copy(header = repository.header)
        )
    ): Store<ForumDetailState> = createConcurrentStore(
        reducer = forumDetailReducer,
        preloadedState = state,
        enhancer = applyMiddleware(
            ForumDetailSideEffect.createForumDetailMiddleware(
                repository = repository,
                scope = CoroutineScope(Dispatchers.Unconfined)
            )
        )
    )

    private class TestRepository : ForumDetailRepository {
        val header = ForumDetailUiModel.Empty.header.copy(
            tabList = listOf(
                ForumDetailUiModel.ForumTabUiModel("最新", "latest"),
                ForumDetailUiModel.ForumTabUiModel("热门", "hot")
            )
        )
        val requests = mutableListOf<String>()
        val results = mutableMapOf<String, CompletableDeferred<List<ForumDetailUiModel.ForumThreadItem>>>()

        override suspend fun fetchForumDetail(path: String) = header

        override suspend fun fetchForumThreads(path: String): List<ForumDetailUiModel.ForumThreadItem> {
            requests += path
            val result = CompletableDeferred<List<ForumDetailUiModel.ForumThreadItem>>()
            results[path] = result
            return result.await()
        }

        override suspend fun favoriteForum(actionUrl: String) = Unit
    }
}
