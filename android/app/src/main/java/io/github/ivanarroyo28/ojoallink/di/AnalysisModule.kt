package io.github.ivanarroyo28.ojoallink.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.ivanarroyo28.ojoallink.data.repository.RemoteUrlAnalysisRepository
import io.github.ivanarroyo28.ojoallink.domain.repository.UrlAnalysisRepository
import io.github.ivanarroyo28.ojoallink.domain.usecase.AnalyzeUrlUseCase

/**
 * Une las capas: cuando alguien pida el contrato del dominio, Hilt entrega la versión con Retrofit.
 * Así el dominio nunca sabe que existe Retrofit.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindUrlAnalysisRepository(impl: RemoteUrlAnalysisRepository): UrlAnalysisRepository
}

// El caso de uso no lleva @Inject para que el dominio siga sin depender de Hilt; se crea aquí.
@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideAnalyzeUrlUseCase(repository: UrlAnalysisRepository): AnalyzeUrlUseCase =
        AnalyzeUrlUseCase(repository)
}
