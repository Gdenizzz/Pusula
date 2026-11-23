package com.pusula.app.updates

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class AppUpdateState(
    val checking: Boolean = false, val update: UpdateManifest? = null,
    val decision: UpdateDecision? = null, val error: String? = null,
    val showPrompt: Boolean = false, val checkedByUser: Boolean = false
)

internal class AppUpdateViewModel(
    private val repository: AppUpdateRepository,
    private val installedCode: Long, private val sdk: Int, private val certificate: String
) : ViewModel() {
    private val mutableState = MutableStateFlow(AppUpdateState())
    val state = mutableState.asStateFlow()
    private var checkJob: Job? = null
    init { check(false) }

    fun check(byUser: Boolean = true) {
        if (checkJob?.isActive == true) return
        mutableState.value = mutableState.value.copy(checking = true, error = null, checkedByUser = byUser)
        checkJob = viewModelScope.launch {
            try {
                val update = repository.latest()
                val decision = updateDecision(update, installedCode, sdk, certificate)
                mutableState.value = AppUpdateState(update = update, decision = decision,
                    showPrompt = decision == UpdateDecision.AVAILABLE, checkedByUser = byUser)
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) {
                // A free host waking up or an offline device must never prevent login or shopping.
                mutableState.value = mutableState.value.copy(checking = false,
                    error = if (byUser) "Güncellemeler kontrol edilemedi. İnternet bağlantını kontrol edip yeniden dene." else null)
            }
        }
    }
    fun dismiss() { mutableState.value = mutableState.value.copy(showPrompt = false) }
}
