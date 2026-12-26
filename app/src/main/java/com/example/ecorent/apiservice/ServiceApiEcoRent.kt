package com.example.ecorent.apiservice

import com.example.ecorent.modeldata.Alat
import com.example.ecorent.modeldata.AlatRequest
import com.example.ecorent.modeldata.ApiResponse
import com.example.ecorent.modeldata.Booking
import com.example.ecorent.modeldata.BookingRequest
import com.example.ecorent.modeldata.DataLogin
import com.example.ecorent.modeldata.DataToken
import com.example.ecorent.modeldata.Kategori
import com.example.ecorent.modeldata.KategoriRequest
import com.example.ecorent.modeldata.LoginRequest
import com.example.ecorent.modeldata.ProfilRequest
import com.example.ecorent.modeldata.RefreshRequest
import com.example.ecorent.modeldata.RegisterRequest
import com.example.ecorent.modeldata.UbahBookingRequest
import com.example.ecorent.modeldata.Ulasan
import com.example.ecorent.modeldata.UlasanRequest
import com.example.ecorent.modeldata.User
import kotlinx.serialization.json.JsonElement
import okhttp3.MultipartBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiEcoRent {
    // Autentikasi
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<JsonElement>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<DataLogin>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): ApiResponse<JsonElement>

    // Kategori
    @GET("categories")
    suspend fun getKategori(@Query("q") q: String?): ApiResponse<List<Kategori>>

    @POST("categories")
    suspend fun tambahKategori(@Body body: KategoriRequest): ApiResponse<JsonElement>

    @PUT("categories/{id}")
    suspend fun ubahKategori(@Path("id") id: Int, @Body body: KategoriRequest): ApiResponse<JsonElement>

    @DELETE("categories/{id}")
    suspend fun hapusKategori(@Path("id") id: Int): ApiResponse<JsonElement>

    // Alat
    @GET("equipment")
    suspend fun getAlat(
        @Query("q") q: String?,
        @Query("kategori") kategori: String?,
        @Query("status") status: String?
    ): ApiResponse<List<Alat>>

    @GET("equipment/{id}")
    suspend fun getSatuAlat(@Path("id") id: Int): ApiResponse<Alat>

    @POST("equipment")
    suspend fun tambahAlat(@Body body: AlatRequest): ApiResponse<Alat>

    @PUT("equipment/{id}")
    suspend fun ubahAlat(@Path("id") id: Int, @Body body: AlatRequest): ApiResponse<Alat>

    @Multipart
    @POST("equipment/{id}/image")
    suspend fun unggahFoto(@Path("id") id: Int, @Part foto: MultipartBody.Part): ApiResponse<JsonElement>

    @DELETE("equipment/{id}")
    suspend fun hapusAlat(@Path("id") id: Int): ApiResponse<JsonElement>

    // Booking
    @GET("bookings")
    suspend fun getBooking(
        @Query("q") q: String?,
        @Query("status") status: String?
    ): ApiResponse<List<Booking>>

    @GET("bookings/{id}")
    suspend fun getSatuBooking(@Path("id") id: Int): ApiResponse<Booking>

    @POST("bookings")
    suspend fun tambahBooking(@Body body: BookingRequest): ApiResponse<Booking>

    @PUT("bookings/{id}")
    suspend fun ubahBooking(@Path("id") id: Int, @Body body: UbahBookingRequest): ApiResponse<Booking>

    @DELETE("bookings/{id}")
    suspend fun hapusBooking(@Path("id") id: Int): ApiResponse<JsonElement>

    // Ulasan
    @GET("reviews")
    suspend fun getUlasan(
        @Query("q") q: String?,
        @Query("rating") rating: Int?
    ): ApiResponse<List<Ulasan>>

    @GET("reviews/{id}")
    suspend fun getSatuUlasan(@Path("id") id: Int): ApiResponse<Ulasan>

    @POST("reviews")
    suspend fun tambahUlasan(@Body body: UlasanRequest): ApiResponse<JsonElement>

    @PUT("reviews/{id}")
    suspend fun ubahUlasan(@Path("id") id: Int, @Body body: UlasanRequest): ApiResponse<JsonElement>

    @DELETE("reviews/{id}")
    suspend fun hapusUlasan(@Path("id") id: Int): ApiResponse<JsonElement>

    // Profil dan anggota
    @GET("profile")
    suspend fun getProfil(): ApiResponse<User>

    @PUT("profile")
    suspend fun ubahProfil(@Body body: ProfilRequest): ApiResponse<JsonElement>

    @GET("users")
    suspend fun getAnggota(@Query("q") q: String?): ApiResponse<List<User>>

    @DELETE("users/{id}")
    suspend fun hapusAnggota(@Path("id") id: Int): ApiResponse<JsonElement>
}

/** Dipakai oleh Authenticator, sehingga harus sinkron (Call) */
interface ServiceApiRefresh {
    @POST("auth/refresh-token")
    fun refresh(@Body body: RefreshRequest): Call<ApiResponse<DataToken>>
}
