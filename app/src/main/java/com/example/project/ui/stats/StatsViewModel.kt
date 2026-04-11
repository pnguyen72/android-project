package com.example.project.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.project.data.local.AppRepository
import com.example.project.data.local.dao.GroupStudyTime
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth


data class StudyTime(val today: Long, val thisWeek: Long, val thisMonth: Long)

data class MonthlyState<T>(
    val month: YearMonth,
    val hasPrevMonth: Boolean,
    val hasNextMonth: Boolean,
    val data: T,
)

data class StatsUIState(
    val heatmap: MonthlyState<List<HeatLevel?>>? = null,
    val pieChart: MonthlyState<List<GroupStudyTime>>? = null,
    val studyTime: StudyTime? = null,
    val streaks: Streaks? = null,
)


class StatsViewModel(private val repo: AppRepository) : ViewModel() {
    val thisMonth: YearMonth = YearMonth.now()
    private val earliestMonthDeferred = viewModelScope.async(start = CoroutineStart.LAZY) {
        repo.getFirstSessionEpoch()?.toYearMonth()
    }

    private val _uiState = MutableStateFlow(StatsUIState())
    val uiState = _uiState.asStateFlow()

    val heatmap = Heatmap()
    val pieChart = PieChart()

    init {
        viewModelScope.launch { heatmap.changeMonth(thisMonth) }
        viewModelScope.launch { pieChart.changeMonth(thisMonth) }
        viewModelScope.launch { loadSummaryStats() }
    }

    private suspend fun loadSummaryStats() = coroutineScope {
        val timeToday = async { repo.getStudyTime(getTodayEpochRange()) }
        val timeThisWeek = async { repo.getStudyTime(getThisWeekEpochRange()) }
        val timeThisMonth = async { repo.getStudyTime(getThisMonthEpochRange()) }
        val allSessions = async { repo.getStudySessions() }

        val studyTime = StudyTime(
            timeToday.await(),
            timeThisWeek.await(),
            timeThisMonth.await(),
        )
        val streaks = calculateStreaks(
            activeDates = allSessions.await().map { it.startEpoch.toDate() }.toSet()
        )

        _uiState.update { it.copy(studyTime = studyTime, streaks = streaks) }
    }

    abstract inner class MonthlyComponent {
        protected abstract val state: MonthlyState<*>?

        val month: YearMonth get() = state?.month ?: thisMonth
        val hasPrevMonth: Boolean get() = state?.hasPrevMonth == true
        val hasNextMonth: Boolean get() = state?.hasNextMonth == true

        abstract suspend fun loadMonthData(month: YearMonth, hasPrev: Boolean, hasNext: Boolean)

        suspend fun changeMonth(month: YearMonth) {
            val earliestMonth = earliestMonthDeferred.await()
            loadMonthData(
                month,
                hasPrev = month > earliestMonth,
                hasNext = month < thisMonth
            )
        }

        fun toPrevMonth() {
            if (hasPrevMonth) {
                viewModelScope.launch { changeMonth(month.minusMonths(1)) }
            }
        }

        fun toNextMonth() {
            if (hasNextMonth) {
                viewModelScope.launch { changeMonth(month.plusMonths(1)) }
            }
        }
    }

    inner class Heatmap : MonthlyComponent() {
        override val state get() = uiState.value.heatmap

        override suspend fun loadMonthData(month: YearMonth, hasPrev: Boolean, hasNext: Boolean) {
            val dailyDuration = repo
                .getStudySessions(month.toEpochRange())
                .aggregateByDate()
            val heatLevels = month.toCalendarGrid().map { date ->
                if (date == null) null else dailyDuration[date].toHeatLevel()
            }
            _uiState.update {
                it.copy(
                    heatmap = MonthlyState(
                        month = month,
                        data = heatLevels,
                        hasPrevMonth = hasPrev,
                        hasNextMonth = hasNext
                    )
                )
            }
        }
    }

    inner class PieChart : MonthlyComponent() {
        override val state get() = uiState.value.pieChart

        override suspend fun loadMonthData(month: YearMonth, hasPrev: Boolean, hasNext: Boolean) {
            val data = repo.getGroupStudyTimes(month.toEpochRange())
            _uiState.update {
                it.copy(
                    pieChart = MonthlyState(
                        month = month,
                        data = data,
                        hasPrevMonth = hasPrev,
                        hasNextMonth = hasNext
                    )
                )
            }
        }
    }

    class Factory(private val repo: AppRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatsViewModel(repo = repo) as T
        }
    }
}