package com.metanoia.app.presentation.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

abstract class MVIViewModel<State, Action, SideEffect> : ViewModel() {

    private val _state: MutableStateFlow<State> by lazy { MutableStateFlow(initialState()) }

    val state: StateFlow<State> get() = _state.asStateFlow()

    fun getState(): State = _state.value

    protected fun updateState(reducer: State.() -> State) {
        _state.update { it.reducer() }
    }

    fun sendAction(action: Action) {
        onAction(action)
    }

    protected abstract fun initialState(): State

    protected abstract fun onAction(action: Action)

    private val sideEffectChannel = Channel<SideEffect>(Channel.Factory.BUFFERED)
    val sideEffects: Flow<SideEffect> = sideEffectChannel.receiveAsFlow()

    protected fun postSideEffect(effect: SideEffect) {
        viewModelScope.launch {
            sideEffectChannel.send(effect)
        }
    }
}
