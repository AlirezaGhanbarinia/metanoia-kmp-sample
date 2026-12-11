package com.metanoia.app.app.di

import com.metanoia.app.Platform
import com.metanoia.app.data.greeting.repository.PlatformRepositoryImpl
import com.metanoia.app.domain.greeting.repository.PlatformRepository
import com.metanoia.app.domain.greeting.usecase.GetGreetingUseCase
import com.metanoia.app.feature.greeting.GreetingViewModel
import com.metanoia.app.getPlatform
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

private val coreModule = module {
    single { getPlatform() }
}

private val repositoryModule = module {
    single<PlatformRepository> { PlatformRepositoryImpl(platformName = get<Platform>().name) }
}

private val useCaseModule = module {
    factory { GetGreetingUseCase(platformRepository = get()) }
}

private val viewModelModule = module {
    viewModelOf(::GreetingViewModel)
}

val appModules: List<Module> = listOf(coreModule, repositoryModule, useCaseModule, viewModelModule)
