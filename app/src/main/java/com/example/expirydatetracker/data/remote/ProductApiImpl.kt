package com.example.expirydatetracker.data.remote

import com.example.expirydatetracker.data.remote.dto.ProductDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.serialization.SerializationException
import com.example.expirydatetracker.util.NetworkError
import com.example.expirydatetracker.util.Result

class ProductApiImpl(private val client: HttpClient): ProductApi {
    private suspend inline fun <reified T> safeCall(
        execute: () -> HttpResponse
    ): Result<T, NetworkError> {
        val response = try {
            execute()
        } catch (e: UnresolvedAddressException) {
            return Result.Error(NetworkError.NO_INTERNET)
        } catch (e: SerializationException) {
            return Result.Error(NetworkError.SERIALIZATION)
        } catch (e: Exception) {
            return Result.Error(NetworkError.UNKNOWN)
        }

        return when (response.status.value) {
            in 200..299 -> {
                val body = response.body<T>()
                Result.Success(body)
            }

            401 -> Result.Error(NetworkError.UNAUTHORIZED)
            409 -> Result.Error(NetworkError.CONFLICT)
            408 -> Result.Error(NetworkError.REQUEST_TIMEOUT)
            413 -> Result.Error(NetworkError.PAYLOAD_TOO_LARGE)
            423 -> Result.Error(NetworkError.TOO_MANY_REQUESTS)
            in 500..599 -> Result.Error(NetworkError.SERVER_ERROR)
            else -> Result.Error(NetworkError.UNKNOWN)
        }
    }


    override suspend fun getProductByBarcode(barcode: String): Result<ProductDto, NetworkError> = safeCall {
        val url = ProductApi.Endpoints.GetProductByBarcode.url.replace("{barcode}", barcode)

        client.get(url)
    }
}










