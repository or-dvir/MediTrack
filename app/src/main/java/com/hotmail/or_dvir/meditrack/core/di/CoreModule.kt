package com.hotmail.or_dvir.meditrack.core.di

import com.hotmail.or_dvir.meditrack.core.data.AndroidConnectivityMonitor
import com.hotmail.or_dvir.meditrack.core.data.DataStoreThemePreferencesRepository
import com.hotmail.or_dvir.meditrack.core.data.FirestoreProvider
import com.hotmail.or_dvir.meditrack.core.domain.ConnectivityMonitor
import com.hotmail.or_dvir.meditrack.core.domain.ThemePreferencesRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val coreModule = module {
    singleOf(::AndroidConnectivityMonitor) { bind<ConnectivityMonitor>() }
    singleOf(::DataStoreThemePreferencesRepository) { bind<ThemePreferencesRepository>() }
    singleOf(::FirestoreProvider)
}
