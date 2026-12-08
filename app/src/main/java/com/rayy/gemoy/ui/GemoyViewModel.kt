package com.rayy.gemoy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rayy.gemoy.ai.Assessment
import com.rayy.gemoy.ai.ForecastAssessment
import com.rayy.gemoy.ai.PlantingAdvisor
import com.rayy.gemoy.ai.PlantingWindow
import com.rayy.gemoy.data.FakeSensorRepository
import com.rayy.gemoy.data.Scenario
import com.rayy.gemoy.data.SensorRepository
import com.rayy.gemoy.data.SensorSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GemoyUiState(
    val isRefreshing: Boolean = true,
    val scenario: Scenario = Scenario.TRANSITION,
    val snapshot: SensorSnapshot? = null,
    val assessment: Assessment? = null,
    val forecast: List<ForecastAssessment> = emptyList(),
    val window: PlantingWindow? = null,
    /** Pesan galat pembaruan terakhir; data lama tetap ditampilkan saat galat terjadi. */
    val errorMessage: String? = null
)

class GemoyViewModel : ViewModel() {

    // Ganti dengan implementasi server/database sungguhan saat IoT sudah terhubung.
    private val repository: SensorRepository = FakeSensorRepository()

    private val _state = MutableStateFlow(GemoyUiState())
    val state: StateFlow<GemoyUiState> = _state.asStateFlow()

    private var autoRefreshJob: Job? = null

    /** Dipanggil saat aplikasi terlihat (onStart): muat data dan mulai pembaruan berkala. */
    fun resume() {
        if (autoRefreshJob?.isActive != true) startAutoRefresh()
    }

    /** Dipanggil saat aplikasi di latar belakang (onStop): hentikan polling agar hemat baterai & data. */
    fun pause() {
        autoRefreshJob?.cancel()
        autoRefreshJob = null
        _state.update { it.copy(isRefreshing = false) }
    }

    /** Memuat ulang data sekarang, lalu mengulang otomatis tiap [REFRESH_INTERVAL_MS]. */
    fun refresh() = startAutoRefresh()

    fun selectScenario(scenario: Scenario) {
        _state.update { it.copy(scenario = scenario) }
        startAutoRefresh()
    }

    private fun startAutoRefresh() {
        autoRefreshJob?.cancel()
        autoRefreshJob = viewModelScope.launch {
            while (true) {
                load()
                delay(REFRESH_INTERVAL_MS)
            }
        }
    }

    private suspend fun load() {
        _state.update { it.copy(isRefreshing = true) }
        val snapshot = try {
            repository.fetchSnapshot(_state.value.scenario)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Jangan biarkan galat jaringan mematikan loop / menutup aplikasi; simpan data terakhir.
            _state.update {
                it.copy(
                    isRefreshing = false,
                    errorMessage = "Gagal memperbarui data. Menampilkan data terakhir."
                )
            }
            return
        }
        val assessment = PlantingAdvisor.assess(snapshot.current)
        val forecast = PlantingAdvisor.assessForecast(snapshot.forecast)
        val window = PlantingAdvisor.planningWindow(assessment, forecast)
        _state.update {
            it.copy(
                isRefreshing = false,
                errorMessage = null,
                snapshot = snapshot,
                assessment = assessment,
                forecast = forecast,
                window = window
            )
        }
    }

    private companion object {
        const val REFRESH_INTERVAL_MS = 30_000L
    }
}
