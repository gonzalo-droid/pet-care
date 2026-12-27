package com.bestid.core.domain.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.qualifier.named
import com.bestid.core.domain.usecase.DeletePet
import com.bestid.core.domain.usecase.DeleteVaccineRecord
import com.bestid.core.domain.usecase.GetVet
import com.bestid.core.domain.usecase.ObservePet
import com.bestid.core.domain.usecase.ObservePets
import com.bestid.core.domain.usecase.ObserveSelectedPet
import com.bestid.core.domain.usecase.ObserveVaccineRecord
import com.bestid.core.domain.usecase.ObserveVaccineRecords
import com.bestid.core.domain.usecase.ObserveVaccineTypes
import com.bestid.core.domain.usecase.ObserveVets
import com.bestid.core.domain.usecase.RestorePet
import com.bestid.core.domain.usecase.RestoreVaccineRecord
import com.bestid.core.domain.usecase.SavePet
import com.bestid.core.domain.usecase.SaveVaccineRecord
import com.bestid.core.domain.usecase.SelectPet
import com.bestid.core.domain.reminder.MarkNotificationPromptShown
import com.bestid.core.domain.reminder.ObserveNotificationPermission
import com.bestid.core.domain.reminder.ReminderCoordinator
import com.bestid.core.domain.reminder.ScheduleTestReminder
import com.bestid.core.domain.reminder.ShouldAskNotificationPermission
import com.bestid.core.domain.reminder.SyncReminders
import com.bestid.core.domain.usecase.DeleteCareTask
import com.bestid.core.domain.usecase.DeleteWeight
import com.bestid.core.domain.usecase.ObserveCareTask
import com.bestid.core.domain.usecase.ObserveCareTasks
import com.bestid.core.domain.usecase.ObserveWeights
import com.bestid.core.domain.usecase.RestoreCareTask
import com.bestid.core.domain.usecase.RestoreWeight
import com.bestid.core.domain.usecase.SaveCareTask
import com.bestid.core.domain.usecase.SaveWeight
import com.bestid.core.domain.usecase.MarkCareDone
import com.bestid.core.domain.usecase.ObserveTreatments
import com.bestid.core.domain.usecase.ObserveTreatment
import com.bestid.core.domain.usecase.SaveMedication
import com.bestid.core.domain.usecase.GiveDose
import com.bestid.core.domain.usecase.UndoDose
import com.bestid.core.domain.usecase.DeleteMedication
import com.bestid.core.domain.usecase.RestoreMedication
import com.bestid.core.domain.usecase.ObserveHealthEvents
import com.bestid.core.domain.usecase.GetHealthEvent
import com.bestid.core.domain.usecase.SaveHealthEvent
import com.bestid.core.domain.usecase.DeleteHealthEvent
import com.bestid.core.domain.usecase.RestoreHealthEvent
import com.bestid.core.domain.usecase.ObserveDocuments
import com.bestid.core.domain.usecase.GetDocument
import com.bestid.core.domain.usecase.SaveDocument
import com.bestid.core.domain.usecase.DeleteDocument
import com.bestid.core.domain.usecase.RestoreDocument
import com.bestid.core.domain.usecase.SaveFood
import com.bestid.core.domain.usecase.ObservePetVet
import com.bestid.core.domain.usecase.UndoCareDone
import com.bestid.core.domain.usecase.CleanUpPhotos
import com.bestid.core.domain.usecase.GetPhotos
import com.bestid.core.domain.usecase.ImportPhotos
import com.bestid.core.domain.usecase.ShareFilePaths
import com.bestid.core.domain.backup.DeleteAllData
import com.bestid.core.domain.backup.ExportBackup
import com.bestid.core.domain.backup.ImportBackup
import com.bestid.core.domain.share.BuildPetSheet
import com.bestid.core.domain.usecase.GetAppVersion
import com.bestid.core.domain.usecase.ShowDeveloperTools
import com.bestid.core.domain.usecase.ObserveLastBackup
import com.bestid.core.domain.usecase.ObserveReminderTime
import com.bestid.core.domain.usecase.SetReminderTime
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/** Casos de uso. Dependen solo de los puertos, que aporta `core/data`. */
/**
 * ARQ-05: scope de toda la app para trabajo que debe sobrevivir a la pantalla (reprogramar avisos
 * desde un receptor o la tarea de fondo de iOS). Nunca `GlobalScope`.
 */
val AppScope = named("AppScope")

val domainModule = module {
    single(AppScope) { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
    factoryOf(::ObservePets)
    factoryOf(::ObservePet)
    factoryOf(::ObserveSelectedPet)
    factoryOf(::SelectPet)
    factoryOf(::SavePet)
    factoryOf(::DeletePet)
    factoryOf(::RestorePet)
    factoryOf(::ObserveVaccineRecords)
    factoryOf(::ObserveVaccineRecord)
    factoryOf(::ObserveVaccineTypes)
    factoryOf(::ObserveVets)
    factoryOf(::GetVet)
    factoryOf(::SaveVaccineRecord)
    factoryOf(::DeleteVaccineRecord)
    factoryOf(::RestoreVaccineRecord)

    factoryOf(::ObserveCareTasks)
    factoryOf(::ObserveCareTask)
    factoryOf(::SaveCareTask)
    factoryOf(::MarkCareDone)
    factoryOf(::UndoCareDone)
    factoryOf(::DeleteCareTask)
    factoryOf(::RestoreCareTask)
    factoryOf(::ObserveWeights)
    factoryOf(::SaveWeight)
    factoryOf(::DeleteWeight)
    factoryOf(::RestoreWeight)

    factoryOf(::ObserveTreatments)
    factoryOf(::ObserveTreatment)
    factoryOf(::SaveMedication)
    factoryOf(::GiveDose)
    factoryOf(::UndoDose)
    factoryOf(::DeleteMedication)
    factoryOf(::RestoreMedication)
    factoryOf(::ObserveHealthEvents)
    factoryOf(::GetHealthEvent)
    factoryOf(::SaveHealthEvent)
    factoryOf(::DeleteHealthEvent)
    factoryOf(::RestoreHealthEvent)
    factoryOf(::ObserveDocuments)
    factoryOf(::GetDocument)
    factoryOf(::SaveDocument)
    factoryOf(::DeleteDocument)
    factoryOf(::RestoreDocument)
    factoryOf(::SaveFood)
    factoryOf(::ObservePetVet)

    factoryOf(::ImportPhotos)
    factoryOf(::GetPhotos)
    factory { CleanUpPhotos(get(), get(), get(), get(), get(), get(), get()) }

    factoryOf(::ExportBackup)
    factoryOf(::ImportBackup)
    factoryOf(::DeleteAllData)
    factoryOf(::BuildPetSheet)
    factoryOf(::ShareFilePaths)
    factoryOf(::ObserveReminderTime)
    factoryOf(::SetReminderTime)
    factoryOf(::ObserveLastBackup)
    factoryOf(::GetAppVersion)
    factoryOf(::ShowDeveloperTools)

    // Avisos: una sola instancia para que su Mutex evite sincronizaciones simultáneas.
    single { SyncReminders(get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    singleOf(::ReminderCoordinator)
    factoryOf(::ShouldAskNotificationPermission)
    factoryOf(::MarkNotificationPromptShown)
    factoryOf(::ObserveNotificationPermission)
    factoryOf(::ScheduleTestReminder)
}
