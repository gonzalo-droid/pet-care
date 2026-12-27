package com.bestid.core.domain.usecase

import com.bestid.core.domain.port.AppClock
import com.bestid.core.domain.port.HealthEventRepository
import com.bestid.core.domain.port.IdGenerator
import com.bestid.core.domain.port.PetDocumentRepository
import com.bestid.core.domain.port.PetRepository
import com.bestid.core.model.DocumentKind
import com.bestid.core.model.Food
import com.bestid.core.model.HealthEvent
import com.bestid.core.model.HealthEventKind
import com.bestid.core.model.PetDocument
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

/** Celo, gestación y esterilización se explican solos; lo demás necesita decir qué pasó. */
val HealthEventKind.needsTitle: Boolean
    get() = this != HealthEventKind.HEAT && this != HealthEventKind.PREGNANCY && this != HealthEventKind.STERILIZATION

/** Solo lo que dura varios días lleva fecha de fin. */
val HealthEventKind.hasEnd: Boolean get() = this == HealthEventKind.HEAT || this == HealthEventKind.PREGNANCY

/** Datos del formulario de Salud. `id == null` crea uno nuevo. */
data class HealthEventDraft(
    val id: String? = null,
    val petId: String,
    val kind: HealthEventKind,
    val date: LocalDate? = null,
    val endDate: LocalDate? = null,
    val title: String? = null,
    val notes: String? = null,
    val photoIds: List<String> = emptyList(),
)

enum class HealthEventError { TITLE_REQUIRED, DATE_REQUIRED, DATE_IN_FUTURE, END_BEFORE_START }

sealed interface SaveHealthEventResult {
    data class Saved(val event: HealthEvent) : SaveHealthEventResult
    data class Invalid(val errors: List<HealthEventError>) : SaveHealthEventResult
}

class ObserveHealthEvents(private val repo: HealthEventRepository) {
    operator fun invoke(petId: String): Flow<List<HealthEvent>> = repo.observeForPet(petId)
}

class GetHealthEvent(private val repo: HealthEventRepository) {
    suspend operator fun invoke(id: String): HealthEvent? = repo.get(id)?.takeIf { it.deletedAt == null }
}

class SaveHealthEvent(private val repo: HealthEventRepository, private val clock: AppClock, private val ids: IdGenerator) {
    suspend operator fun invoke(draft: HealthEventDraft): SaveHealthEventResult {
        val title = draft.title.cleaned()
        val endDate = draft.endDate.takeIf { draft.kind.hasEnd }
        val errors = buildList {
            if (title == null && draft.kind.needsTitle) add(HealthEventError.TITLE_REQUIRED)
            if (draft.date == null) add(HealthEventError.DATE_REQUIRED)
            if (draft.date != null && draft.date > clock.today()) add(HealthEventError.DATE_IN_FUTURE)
            if (draft.date != null && endDate != null && endDate < draft.date) add(HealthEventError.END_BEFORE_START)
        }
        if (errors.isNotEmpty()) return SaveHealthEventResult.Invalid(errors)
        val now = clock.now()
        val existing = draft.id?.let { repo.get(it) }
        val event = HealthEvent(
            id = existing?.id ?: ids.newId(),
            petId = draft.petId,
            kind = draft.kind,
            date = requireNotNull(draft.date),
            endDate = endDate,
            title = title,
            notes = draft.notes.cleaned(),
            photoIds = draft.photoIds.distinct(),
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
            deletedAt = null,
        )
        repo.upsert(event)
        return SaveHealthEventResult.Saved(event)
    }
}

class DeleteHealthEvent(private val repo: HealthEventRepository, private val clock: AppClock) {
    suspend operator fun invoke(id: String) {
        val event = repo.get(id) ?: return
        val now = clock.now()
        repo.upsert(event.copy(deletedAt = now, updatedAt = now))
    }
}

class RestoreHealthEvent(private val repo: HealthEventRepository, private val clock: AppClock) {
    suspend operator fun invoke(id: String) {
        val event = repo.get(id) ?: return
        repo.upsert(event.copy(deletedAt = null, updatedAt = clock.now()))
    }
}

/** Datos del formulario de documento. `id == null` crea uno nuevo. */
data class DocumentDraft(
    val id: String? = null,
    val petId: String,
    val kind: DocumentKind,
    val title: String? = null,
    val expiresOn: LocalDate? = null,
    val notes: String? = null,
    val photoIds: List<String> = emptyList(),
)

sealed interface SaveDocumentResult {
    data class Saved(val document: PetDocument) : SaveDocumentResult
    /** "Otro" necesita un nombre. */
    data object TitleRequired : SaveDocumentResult
}

class ObserveDocuments(private val repo: PetDocumentRepository) {
    operator fun invoke(petId: String): Flow<List<PetDocument>> = repo.observeForPet(petId)
}

class GetDocument(private val repo: PetDocumentRepository) {
    suspend operator fun invoke(id: String): PetDocument? = repo.get(id)?.takeIf { it.deletedAt == null }
}

class SaveDocument(private val repo: PetDocumentRepository, private val clock: AppClock, private val ids: IdGenerator) {
    suspend operator fun invoke(draft: DocumentDraft): SaveDocumentResult {
        val title = draft.title.cleaned().takeIf { draft.kind == DocumentKind.OTHER }
        if (title == null && draft.kind == DocumentKind.OTHER) return SaveDocumentResult.TitleRequired
        val now = clock.now()
        val existing = draft.id?.let { repo.get(it) }
        val document = PetDocument(
            id = existing?.id ?: ids.newId(),
            petId = draft.petId,
            kind = draft.kind,
            title = title,
            expiresOn = draft.expiresOn,
            notes = draft.notes.cleaned(),
            photoIds = draft.photoIds.distinct(),
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
            deletedAt = null,
        )
        repo.upsert(document)
        return SaveDocumentResult.Saved(document)
    }
}

class DeleteDocument(private val repo: PetDocumentRepository, private val clock: AppClock) {
    suspend operator fun invoke(id: String) {
        val document = repo.get(id) ?: return
        val now = clock.now()
        repo.upsert(document.copy(deletedAt = now, updatedAt = now))
    }
}

class RestoreDocument(private val repo: PetDocumentRepository, private val clock: AppClock) {
    suspend operator fun invoke(id: String) {
        val document = repo.get(id) ?: return
        repo.upsert(document.copy(deletedAt = null, updatedAt = clock.now()))
    }
}

/** Guarda la ficha de comida; sin nombre, la quita. */
class SaveFood(private val pets: PetRepository, private val clock: AppClock) {
    suspend operator fun invoke(petId: String, food: Food) {
        val pet = pets.get(petId) ?: return
        val cleaned = food.name.cleaned()?.let { name ->
            Food(name, food.detail.cleaned(), food.amount.cleaned(), food.times.distinct().sorted(), food.avoid.cleaned(), food.notes.cleaned())
        }
        pets.upsert(pet.copy(food = cleaned, updatedAt = clock.now()))
    }
}
