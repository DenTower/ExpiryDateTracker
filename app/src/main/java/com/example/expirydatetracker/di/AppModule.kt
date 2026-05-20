package com.example.expirydatetracker.di

import android.content.Context
import androidx.room.Room
import com.example.expirydatetracker.data.ProductRepositoryImpl
import com.example.expirydatetracker.data.local.AppDatabase
import com.example.expirydatetracker.data.local.ProductDao
import com.example.expirydatetracker.data.remote.ProductApi
import com.example.expirydatetracker.data.remote.ProductApiImpl
import com.example.expirydatetracker.domain.ProductRepository
import com.example.expirydatetracker.domain.usecase.DeleteProductUseCase
import com.example.expirydatetracker.domain.usecase.GetConsumedProductsUseCase
import com.example.expirydatetracker.domain.usecase.MarkConsumedUseCase
import com.example.expirydatetracker.domain.usecase.ScanProductUseCase
import com.example.expirydatetracker.domain.usecase.UpdateProductUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import android.util.Log
import com.example.expirydatetracker.BuildConfig
import com.example.expirydatetracker.domain.usecase.GetProductsUseCase
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context = context,
            klass = AppDatabase::class.java,
            name = "products_db"
        ).build()

    @Provides
    fun provideProductDao(db: AppDatabase): ProductDao =
        db.productDao()

    @Provides
    @Singleton
    fun provideHttpClient(): HttpClient {
        return HttpClient(CIO) {
            if (BuildConfig.DEBUG) {
                install(Logging) {
                    level = LogLevel.ALL
                    logger = object : Logger {
                        override fun log(message: String) {
                            Log.d("Ktor", message)
                        }
                    }
                }
            }
            install(ContentNegotiation) {
                json(
                    json = Json {
                        ignoreUnknownKeys = true
                    }
                )
            }
        }
    }

    @Provides
    @Singleton
    fun provideProductApi(client: HttpClient): ProductApi =
        ProductApiImpl(client)

    @Provides
    @Singleton
    fun provideRepository(productDao: ProductDao, api: ProductApi): ProductRepository =
        ProductRepositoryImpl(productDao, api)

    @Provides
    fun provideScanProductUseCase(repository: ProductRepository): ScanProductUseCase =
        ScanProductUseCase(repository)

    @Provides
    fun provideGetProductUseCase(repository: ProductRepository): GetProductsUseCase =
        GetProductsUseCase(repository)

    @Provides
    fun provideDeleteProductUseCase(repository: ProductRepository): DeleteProductUseCase =
        DeleteProductUseCase(repository)

    @Provides
    fun provideMarkConsumedUseCase(repository: ProductRepository): MarkConsumedUseCase =
        MarkConsumedUseCase(repository)

    @Provides
    fun provideUpdateProductUseCase(repository: ProductRepository): UpdateProductUseCase =
        UpdateProductUseCase(repository)

    @Provides
    fun provideGetConsumedProductsUseCase(repository: ProductRepository): GetConsumedProductsUseCase =
        GetConsumedProductsUseCase(repository)
}