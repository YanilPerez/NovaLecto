package com.novalecto.di

import com.novalecto.core.dispatcher.AppDispatchers
import com.novalecto.core.dispatcher.DefaultAppDispatchers
import com.novalecto.core.platform.Platform
import com.novalecto.core.platform.getPlatform
import com.novalecto.data.local.database.DatabaseDriverFactory
import com.novalecto.data.local.database.NovaLectoDatabaseFactory
import com.novalecto.data.local.db.NovaLectoDatabase
import com.novalecto.data.local.security.createPlatformPinHasher
import com.novalecto.data.repository.AdministratorRepositoryImpl
import com.novalecto.data.repository.AppMetadataRepositoryImpl
import com.novalecto.data.repository.AvatarRepositoryImpl
import com.novalecto.data.repository.BookRepositoryImpl
import com.novalecto.data.repository.ChildProfileRepositoryImpl
import com.novalecto.data.repository.DictionaryRepositoryImpl
import com.novalecto.data.repository.FavoriteBookRepositoryImpl
import com.novalecto.data.repository.ReadingProgressRepositoryImpl
import com.novalecto.domain.repository.AdministratorRepository
import com.novalecto.domain.repository.AppMetadataRepository
import com.novalecto.domain.repository.AvatarRepository
import com.novalecto.domain.repository.BookRepository
import com.novalecto.domain.repository.ChildProfileRepository
import com.novalecto.domain.repository.DictionaryRepository
import com.novalecto.domain.repository.FavoriteBookRepository
import com.novalecto.domain.repository.ReadingProgressRepository
import com.novalecto.domain.security.AdminSessionManager
import com.novalecto.domain.security.PinHasher
import com.novalecto.domain.usecase.AuthorizeAdminUseCase
import com.novalecto.domain.usecase.ChangeAdminPinUseCase
import com.novalecto.domain.usecase.CheckAppSetupStatusUseCase
import com.novalecto.domain.usecase.CompleteInitialSetupUseCase
import com.novalecto.domain.usecase.ContinueReadingBookUseCase
import com.novalecto.domain.usecase.CreateChildProfileByAdminUseCase
import com.novalecto.domain.usecase.DeleteChildProfileByAdminUseCase
import com.novalecto.domain.usecase.EnsureDefaultAvatarsUseCase
import com.novalecto.domain.usecase.EnsureDemoLibraryUseCase
import com.novalecto.domain.usecase.EnsureLocalDictionaryUseCase
import com.novalecto.domain.usecase.GetWelcomeInfoUseCase
import com.novalecto.domain.usecase.LockAdminSessionUseCase
import com.novalecto.domain.usecase.LookupDictionaryWordUseCase
import com.novalecto.domain.usecase.MarkBookCompletedUseCase
import com.novalecto.domain.usecase.ObserveBookDetailUseCase
import com.novalecto.domain.usecase.ObserveChildIsolatedSummaryUseCase
import com.novalecto.domain.usecase.ObserveLibraryCatalogUseCase
import com.novalecto.domain.usecase.ObserveProfilesWithAvatarsUseCase
import com.novalecto.domain.usecase.ObserveSavedWordsUseCase
import com.novalecto.domain.usecase.OpenBookForReadingUseCase
import com.novalecto.domain.usecase.RemoveSavedWordUseCase
import com.novalecto.domain.usecase.SaveReadingPositionUseCase
import com.novalecto.domain.usecase.SelectChildProfileUseCase
import com.novalecto.domain.usecase.ToggleFavoriteBookUseCase
import com.novalecto.domain.usecase.ToggleSavedWordUseCase
import com.novalecto.domain.usecase.UpdateChildProfileByAdminUseCase
import com.novalecto.domain.usecase.UpdateReadingFontSizeUseCase
import com.novalecto.presentation.admin.AdminAuthViewModel
import com.novalecto.presentation.admin.AdminDashboardViewModel
import com.novalecto.presentation.child.ChildHomeViewModel
import com.novalecto.presentation.library.BookDetailViewModel
import com.novalecto.presentation.library.LibraryViewModel
import com.novalecto.presentation.profiles.ProfileSelectorViewModel
import com.novalecto.presentation.reader.ReaderViewModel
import com.novalecto.presentation.setup.InitialSetupViewModel
import com.novalecto.presentation.startup.StartupViewModel
import com.novalecto.presentation.welcome.WelcomeViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val coreModule = module {
    single<AppDispatchers> { DefaultAppDispatchers() }
    single<Platform> { getPlatform() }
    single<PinHasher> { createPlatformPinHasher() }
    single { AdminSessionManager() }
}

val dataModule = module {
    single<NovaLectoDatabase> {
        NovaLectoDatabaseFactory.create(get<DatabaseDriverFactory>().createDriver())
    }
    single<AppMetadataRepository> { AppMetadataRepositoryImpl(get()) }
    single<AdministratorRepository> { AdministratorRepositoryImpl(get(), get()) }
    single<AvatarRepository> { AvatarRepositoryImpl(get(), get()) }
    single<ChildProfileRepository> { ChildProfileRepositoryImpl(get(), get()) }
    single<BookRepository> { BookRepositoryImpl(get(), get()) }
    single<ReadingProgressRepository> { ReadingProgressRepositoryImpl(get(), get()) }
    single<FavoriteBookRepository> { FavoriteBookRepositoryImpl(get(), get()) }
    single<DictionaryRepository> { DictionaryRepositoryImpl(get(), get()) }
}

val domainModule = module {
    factory { GetWelcomeInfoUseCase(get()) }
    factory { EnsureDefaultAvatarsUseCase(get()) }
    factory { CheckAppSetupStatusUseCase(get(), get(), get()) }
    factory { CompleteInitialSetupUseCase(get(), get(), get()) }
    factory { AuthorizeAdminUseCase(get(), get(), get()) }
    factory { LockAdminSessionUseCase(get()) }
    factory { ChangeAdminPinUseCase(get(), get(), get()) }
    factory { ObserveProfilesWithAvatarsUseCase(get(), get()) }
    factory { SelectChildProfileUseCase(get()) }
    factory { CreateChildProfileByAdminUseCase(get(), get()) }
    factory { UpdateChildProfileByAdminUseCase(get(), get()) }
    factory { DeleteChildProfileByAdminUseCase(get(), get(), get(), get()) }
    factory { ObserveChildIsolatedSummaryUseCase(get(), get(), get(), get()) }
    factory { EnsureDemoLibraryUseCase(get()) }
    factory { EnsureLocalDictionaryUseCase(get()) }
    factory { ObserveLibraryCatalogUseCase(get(), get(), get()) }
    factory { ObserveBookDetailUseCase(get(), get(), get()) }
    factory { ToggleFavoriteBookUseCase(get(), get()) }
    factory { ContinueReadingBookUseCase(get(), get()) }
    factory { OpenBookForReadingUseCase(get(), get(), get()) }
    factory { SaveReadingPositionUseCase(get()) }
    factory { MarkBookCompletedUseCase(get()) }
    factory { UpdateReadingFontSizeUseCase(get()) }
    factory { LookupDictionaryWordUseCase(get()) }
    factory { ToggleSavedWordUseCase(get()) }
    factory { ObserveSavedWordsUseCase(get()) }
    factory { RemoveSavedWordUseCase(get()) }
}

val presentationModule = module {
    viewModel { WelcomeViewModel(get()) }
    viewModel { StartupViewModel(get(), get(), get()) }
    viewModel { InitialSetupViewModel(get(), get()) }
    viewModel { ProfileSelectorViewModel(get(), get()) }
    viewModel { params -> ChildHomeViewModel(params.get(), get(), get(), get()) }
    viewModel { params -> LibraryViewModel(params.get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { params -> BookDetailViewModel(params.get(0), params.get(1), get(), get(), get(), get()) }
    viewModel { params ->
        ReaderViewModel(
            profileId = params.get(0),
            bookId = params.get(1),
            ensureDemoLibraryUseCase = get(),
            ensureLocalDictionaryUseCase = get(),
            openBookForReadingUseCase = get(),
            saveReadingPositionUseCase = get(),
            markBookCompletedUseCase = get(),
            updateReadingFontSizeUseCase = get(),
            lookupDictionaryWordUseCase = get(),
            toggleSavedWordUseCase = get(),
            observeSavedWordsUseCase = get(),
            removeSavedWordUseCase = get(),
        )
    }
    viewModel { AdminAuthViewModel(get()) }
    viewModel { AdminDashboardViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get()) }
}

/**
 * Módulo específico de cada plataforma (Android ahora, iOS en el futuro).
 */
expect fun platformModule(): Module

fun appModules(): List<Module> = listOf(
    platformModule(),
    coreModule,
    dataModule,
    domainModule,
    presentationModule,
)
