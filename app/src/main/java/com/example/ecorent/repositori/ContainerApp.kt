package com.example.ecorent.repositori

import android.app.Application
import android.content.Context
import com.example.ecorent.apiservice.ServiceApiEcoRent
import com.example.ecorent.apiservice.ServiceApiRefresh
import com.example.ecorent.modeldata.RefreshRequest
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException

/** Emulator: 10.0.2.2. HP asli: ganti dengan IP laptop. */
const val SERVER_URL = "http://10.0.2.2:3000/"

interface ContainerApp {
    val manajerSesi: ManajerSesi
    val penyimpananLokal: PenyimpananLokal
    val repositoryAuth: RepositoryAuth
    val repositoryAlat: RepositoryAlat
    val repositoryBooking: RepositoryBooking
    val repositoryUlasan: RepositoryUlasan
    val repositoryPengguna: RepositoryPengguna
}

class DefaultContainerApp(context: Context) : ContainerApp {
    override val manajerSesi = ManajerSesi(context)
    override val penyimpananLokal = PenyimpananLokal(context)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    private fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(SERVER_URL + "api/")
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val apiRefresh = retrofit(OkHttpClient()).create(ServiceApiRefresh::class.java)

    /** Menambahkan header Authorization: Bearer <access_token> */
    private val pasangToken = Interceptor { chain ->
        val token = manajerSesi.sesi.value?.accessToken
        val request = if (token == null) chain.request()
        else chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        chain.proceed(request)
    }

    /** Dipanggil OkHttp saat server membalas 401: perbarui token lalu ulangi (SRS 3.1.2) */
    private val perbaruiToken = object : Authenticator {
        override fun authenticate(route: Route?, response: Response): Request? {
            if (response.request.url.encodedPath.contains("/auth/")) return null
            if (response.priorResponse != null) return null

            synchronized(this) {
                val sesi = manajerSesi.sesi.value ?: return null
                var token = sesi.accessToken
                // jika permintaan lain sudah memperbarui token, langsung pakai yang baru
                if (response.request.header("Authorization") == "Bearer $token") {
                    val hasil = try {
                        apiRefresh.refresh(RefreshRequest(sesi.refreshToken)).execute()
                    } catch (e: IOException) {
                        return null
                    }
                    val baru = hasil.body()?.data?.accessToken
                    if (baru == null) {
                        if (hasil.code() == 401) manajerSesi.hapus()
                        return null
                    }
                    manajerSesi.simpan(sesi.copy(accessToken = baru))
                    token = baru
                }
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            }
        }
    }

    private val api: ServiceApiEcoRent = retrofit(
        OkHttpClient.Builder()
            .addInterceptor(pasangToken)
            .authenticator(perbaruiToken)
            .build()
    ).create(ServiceApiEcoRent::class.java)

    override val repositoryAuth = RepositoryAuth(api, manajerSesi)
    override val repositoryAlat = RepositoryAlat(api)
    override val repositoryBooking = RepositoryBooking(api)
    override val repositoryUlasan = RepositoryUlasan(api)
    override val repositoryPengguna = RepositoryPengguna(api)
}

class AplikasiEcoRent : Application() {
    lateinit var container: ContainerApp
    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}
