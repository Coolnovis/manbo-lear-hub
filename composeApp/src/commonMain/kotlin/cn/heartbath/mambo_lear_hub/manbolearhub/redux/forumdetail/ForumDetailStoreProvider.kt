package cn.heartbath.mambo_lear_hub.manbolearhub.redux.forumdetail

import cn.heartbath.mambo_lear_hub.manbolearhub.repository.forumdetail.ForumDetailRepository
import org.reduxkotlin.Store
import org.reduxkotlin.applyMiddleware
import org.reduxkotlin.concurrent.createConcurrentStore

object ForumDetailStoreProvider {
    fun create(repository: ForumDetailRepository): Store<ForumDetailState> {
        val middleware = ForumDetailSideEffect.createForumDetailMiddleware(repository)

        return createConcurrentStore(
            reducer = forumDetailReducer,
            preloadedState = ForumDetailState(),
            enhancer = applyMiddleware(middleware)
        )
    }
}
