package com.hotmail.or_dvir.meditrack.auth.di

import com.hotmail.or_dvir.meditrack.auth.data.AndroidEmailPatternMatcher
import com.hotmail.or_dvir.meditrack.auth.data.FirebaseAuthRepository
import com.hotmail.or_dvir.meditrack.auth.data.FirestoreAccountRepository
import com.hotmail.or_dvir.meditrack.auth.domain.AccountRepository
import com.hotmail.or_dvir.meditrack.auth.domain.AuthRepository
import com.hotmail.or_dvir.meditrack.auth.domain.EmailPatternMatcher
import com.hotmail.or_dvir.meditrack.auth.presentation.AuthCooldownHolder
import com.hotmail.or_dvir.meditrack.auth.presentation.navigation.AppGateCoordinator
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val authModule = module {
    singleOf(::AndroidEmailPatternMatcher) { bind<EmailPatternMatcher>() }
    singleOf(::FirebaseAuthRepository) { bind<AuthRepository>() }
    single<AccountRepository> {
        FirestoreAccountRepository(
            firestoreProvider = get(),
            connectivityMonitor = get(),
        )
    }
    single { AuthCooldownHolder() }
    single {
        AppGateCoordinator(
            authRepository = get(),
            accountRepository = get(),
            connectivityMonitor = get(),
            cooldownHolder = get(),
        )
    }
}
