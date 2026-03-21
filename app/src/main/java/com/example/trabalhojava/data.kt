package com.example.trabalhojava

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class Situacao(
    val nome: String = "",
    val data: String = "",
    val motivo: String = ""
)

data class CnpjResponse(
    val cnpj: String = "",
    val razao_social: String = "",
    val nome_fantasia: String? = null,
    val natureza_juridica: String = "",
    val tipo: String = "",
    val telefone1: String? = null,
    val email: String? = null,
    val situacao: Situacao? = null
)

interface InvertextoApi {
    @GET("cnpj/{cnpj}")
    suspend fun buscarCnpj(
        @Path("cnpj") cnpj: String,
        // Passando o seu token direto na requisição como parâmetro
        @Query("token") token: String = "25278|klh19hTnoDl6SBm74ItMgaaR9wI0N3GK"
    ): CnpjResponse
}

object RetrofitClient {
    val api: InvertextoApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.invertexto.com/v1/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(InvertextoApi::class.java)
    }
}