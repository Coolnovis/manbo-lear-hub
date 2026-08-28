package cn.heartbath.mambo_lear_hub.manbolearhub.redux.home

import cn.heartbath.mambo_lear_hub.manbolearhub.repository.home.HomeRepository
import org.reduxkotlin.Store
import org.reduxkotlin.applyMiddleware
import org.reduxkotlin.concurrent.createConcurrentStore

object HomeStoreProvider {

    fun create(repository: HomeRepository): Store<HomeState> {
        val middleware = HomeSideEffect.createHomeMiddleware(repository)

        return createConcurrentStore(
            reducer = homeReducer,
            preloadedState = HomeState(),
            enhancer = applyMiddleware(middleware)
        )
    }
}
