package com.makentoshe.dai.app.intellij.service

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import org.jetbrains.annotations.NonNls

@State(name = "com.makentoshe.dai.app.intellij.service.DaiProjectSettingsService", storages = [Storage("dai.xml")])
@Service(Service.Level.PROJECT)
class DaiProjectSettingsService : PersistentStateComponent<DaiProjectSettingsService.State> {

    class State(
        @NonNls
        var projectPath: String = "",

        @NonNls
        var androidArchivePath: String = "",
    )

    private var state: DaiProjectSettingsService.State = State()

    override fun getState(): DaiProjectSettingsService.State {
        return state
    }

    override fun loadState(state: DaiProjectSettingsService.State) {
        this@DaiProjectSettingsService.state = state
    }

    fun update(block: State.() -> Unit) {
        loadState(state.apply(block))
    }
}