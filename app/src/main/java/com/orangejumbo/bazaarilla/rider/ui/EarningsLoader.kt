package com.orangejumbo.bazaarilla.rider.ui

import com.orangejumbo.bazaarilla.rider.model.MoneySummary
import kotlinx.coroutines.*
import retrofit2.HttpException

internal data class EarningsLoadState(val loading: Boolean = false, val summary: MoneySummary? = null, val error: String? = null)
/** Cancels obsolete requests and rejects late responses, including after account changes. */
internal class EarningsLoader(private val scope: CoroutineScope, private val fetch: suspend (String) -> MoneySummary,
    private val publish: (EarningsLoadState) -> Unit) {
    private var generation = 0L
    private var job: Job? = null
    fun clear() { generation++; job?.cancel(); publish(EarningsLoadState()) }
    fun load(period: String, online: Boolean) {
        clear()
        if (!online) { publish(EarningsLoadState(error = "You are offline. Reconnect and retry earnings.")); return }
        val request = generation
        publish(EarningsLoadState(loading = true))
        job = scope.launch {
            try { val result = fetch(period); if (request == generation) publish(EarningsLoadState(summary = result)) }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (failure: Exception) { if (request == generation) publish(EarningsLoadState(error = when(failure) {
                is HttpException -> "Financial statement unavailable (${failure.code()}). Check access or retry."
                else -> "Could not load the financial statement. Retry when connected."
            })) }
        }
    }
}
