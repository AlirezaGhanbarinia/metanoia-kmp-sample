package com.metanoia.app.data.greeting.repository

import com.metanoia.app.domain.greeting.repository.PlatformRepository

class PlatformRepositoryImpl(private val platformName: String) : PlatformRepository {
    override fun getPlatformName(): String = platformName
}
