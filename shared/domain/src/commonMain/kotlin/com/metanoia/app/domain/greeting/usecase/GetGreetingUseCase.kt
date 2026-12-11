package com.metanoia.app.domain.greeting.usecase

import com.metanoia.app.domain.greeting.repository.PlatformRepository

class GetGreetingUseCase(private val platformRepository: PlatformRepository) {
    operator fun invoke(): String = "Hello, ${platformRepository.getPlatformName()}!"
}
