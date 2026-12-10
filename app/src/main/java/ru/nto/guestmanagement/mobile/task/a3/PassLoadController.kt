package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState

class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val ms = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = ms.asStateFlow()

    private var s1 = false
    private var s2 = false

    fun start() {
        if (s1) return
        s1 = true
        if (s2) return
        l1()
    }

    fun refresh() {
        val x = ms.value
        if (x !is PassScreenState.Content) return
        if (s2) return
        ms.value = x.copy(isRefreshing = true)
        l2(x)
    }

    fun retry() {
        if (ms.value !is PassScreenState.InitialError) return
        if (s2) return
        ms.value = PassScreenState.InitialLoading
        l1()
    }

    private fun l1() {
        s2 = true
        scope.launch {
            try {
                val r = repository.load()
                ms.value = r.fold(
                    onSuccess = { d ->
                        PassScreenState.Content(data = d, isRefreshing = false, isOffline = false)
                    },
                    onFailure = { e ->
                        PassScreenState.InitialError(e.m())
                    },
                )
            } finally {
                s2 = false
            }
        }
    }

    private fun l2(p: PassScreenState.Content) {
        s2 = true
        scope.launch {
            try {
                val r = repository.load()
                ms.value = r.fold(
                    onSuccess = { d ->
                        PassScreenState.Content(data = d, isRefreshing = false, isOffline = false)
                    },
                    onFailure = {
                        p.copy(isRefreshing = false, isOffline = true)
                    },
                )
            } finally {
                s2 = false
            }
        }
    }

    private fun Throwable.m(): String =
        message?.takeIf { it.isNotBlank() } ?: "Не удалось загрузить пропуск"
}
