package com.example.a0138_krona.ui.bloodpressure

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0138_krona.data.remote.ApiResult
import com.example.a0138_krona.data.remote.dto.BloodPressureDto
import com.example.a0138_krona.data.remote.dto.BloodPressureStatsDto
import com.example.a0138_krona.data.repository.BloodPressureRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class StatsPeriod(val label: String, val days: Long?) {
    ALL("Semua", null),
    LAST_7_DAYS("7 hari", 7),
    LAST_30_DAYS("30 hari", 30),
}

data class BloodPressureStatsUiState(
    val period: StatsPeriod = StatsPeriod.ALL,
    val stats: BloodPressureStatsDto? = null,
    val chartData: List<BloodPressureDto> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
)

class BloodPressureStatsViewModel(
    private val repository: BloodPressureRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BloodPressureStatsUiState())
    val uiState: StateFlow<BloodPressureStatsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun onPeriodChange(period: StatsPeriod) {
        _uiState.update { it.copy(period = period) }
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        // Batalkan permintaan lama agar hasilnya tidak menimpa periode yang baru dipilih.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            // Hari ini ikut dihitung, jadi 7 hari berarti hari ini dan 6 hari sebelumnya.
            val startDate = _uiState.value.period.days?.let { LocalDate.now().minusDays(it - 1) }
            val stats = repository.getStats(startDate = startDate)
            val list = repository.getBloodPressures(startDate = startDate)

            _uiState.update {
                when {
                    stats is ApiResult.Failure ->
                        it.copy(isLoading = false, error = stats.error.message)
                    list is ApiResult.Failure ->
                        it.copy(isLoading = false, error = list.error.message)
                    stats is ApiResult.Success && list is ApiResult.Success -> it.copy(
                        isLoading = false,
                        stats = stats.data,
                        // Server mengirim data terbaru lebih dulu, grafik butuh urutan sebaliknya.
                        chartData = list.data.data.reversed(),
                    )
                    else -> it
                }
            }
        }
    }
}