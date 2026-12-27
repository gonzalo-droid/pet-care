package com.bestid.feature.pet

import androidx.compose.foundation.layout.size
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bestid.core.domain.usecase.ObserveSelectedPet
import com.bestid.core.domain.usecase.SaveFood
import com.bestid.core.model.Food
import com.bestid.core.model.Pet
import com.bestid.core.ui.Retry
import com.bestid.core.ui.attempt
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import kotlinx.datetime.number

data class FoodState(val loading: Boolean = true, val failed: Boolean = false, val pet: Pet? = null)

/** Ficha de comida de la mascota seleccionada. */
class FoodViewModel(observeSelectedPet: ObserveSelectedPet) : ViewModel() {
    private val retry = Retry()
    val state: StateFlow<FoodState> = retry.wrap(FoodState(loading = false, failed = true)) {
        observeSelectedPet().map { FoodState(loading = false, pet = it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FoodState())

    fun retry() = retry.retry()
}

data class FoodFormState(
    val loaded: Boolean = false,
    val loadFailed: Boolean = false,
    val saveFailed: Boolean = false,
    val petId: String? = null,
    val isEdit: Boolean = false,
    val name: String = "",
    val detail: String = "",
    val amount: String = "",
    val times: List<LocalTime> = emptyList(),
    val avoid: String = "",
    val notes: String = "",
    val nameMissing: Boolean = false,
    val saving: Boolean = false,
    val dirty: Boolean = false,
    val done: Boolean = false,
)

/** Anotar qué come, tal como lo escribe la persona. */
class FoodFormViewModel(private val observeSelectedPet: ObserveSelectedPet, private val saveFood: SaveFood) : ViewModel() {
    private val _state = MutableStateFlow(FoodFormState())
    val state: StateFlow<FoodFormState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(loadFailed = false) }
        viewModelScope.launch {
            attempt { observeSelectedPet().first() }
                .onSuccess { pet ->
                    val food = pet?.food
                    _state.value = FoodFormState(
                        loaded = true,
                        petId = pet?.id,
                        isEdit = food != null,
                        name = food?.name.orEmpty(),
                        detail = food?.detail.orEmpty(),
                        amount = food?.amount.orEmpty(),
                        times = food?.times.orEmpty(),
                        avoid = food?.avoid.orEmpty(),
                        notes = food?.notes.orEmpty(),
                    )
                }
                .onFailure { _state.update { it.copy(loadFailed = true) } }
        }
    }

    private fun edit(transform: (FoodFormState) -> FoodFormState) = _state.update { transform(it).copy(dirty = true) }

    fun onName(value: String) = edit { it.copy(name = value, nameMissing = false) }
    fun onDetail(value: String) = edit { it.copy(detail = value) }
    fun onAmount(value: String) = edit { it.copy(amount = value) }
    fun addTime(value: LocalTime) = edit { it.copy(times = (it.times + value).distinct().sorted()) }
    fun removeTime(value: LocalTime) = edit { it.copy(times = it.times - value) }
    fun onAvoid(value: String) = edit { it.copy(avoid = value) }
    fun onNotes(value: String) = edit { it.copy(notes = value) }

    fun save() {
        val s = _state.value
        if (s.name.isBlank()) return _state.update { it.copy(nameMissing = true) }
        store(Food(s.name, s.detail, s.amount, s.times, s.avoid, s.notes))
    }

    /** Sin nombre, [SaveFood] quita la ficha. */
    fun remove() = store(Food("", null, null, emptyList(), null, null))

    private fun store(food: Food) {
        val petId = _state.value.petId ?: return
        if (_state.value.saving) return
        _state.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val result = attempt { saveFood(petId, food) }
            _state.update { it.copy(saving = false, saveFailed = result.isFailure, done = result.isSuccess) }
        }
    }
}

/** "30 g" dos veces al día → "60 g". `null` si la cantidad no empieza con un número. */
internal fun Food.perDay(): String? {
    val (number, unit) = Regex("""^(\d+(?:[.,]\d+)?)\s*(\p{L}.*)$""").find(amount?.trim().orEmpty())?.destructured ?: return null
    val total = (number.replace(',', '.').toDouble() * times.size * 100).roundToInt()
    if (total == 0) return null
    val separator = number.firstOrNull { !it.isDigit() } ?: ','
    val decimals = (total % 100).toString().padStart(2, '0').trimEnd('0')
    return "${total / 100}${if (decimals.isEmpty()) "" else "$separator$decimals"} $unit"
}
