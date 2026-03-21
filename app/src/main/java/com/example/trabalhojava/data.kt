package com.example.trabalhojava

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class Endereco(
    val cep: String = "",
    val logradouro: String = "",
    val complemento: String = "",
    val bairro: String = "",
    val localidade: String = "",
    val uf: String = "",
    val erro: String? = null
)

// 2. A interface da API
interface ViaCepApi {
    @GET("{cep}/json/")
    suspend fun buscarCep(@Path("cep") cep: String): Endereco
}

// 3. O cliente do Retrofit
object RetrofitClient {
    val api: ViaCepApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://viacep.com.br/ws/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ViaCepApi::class.java)
    }
}