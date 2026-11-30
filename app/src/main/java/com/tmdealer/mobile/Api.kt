package com.tmdealer.mobile

import android.content.Context
import com.google.gson.JsonObject
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

data class ApiMessage(
    val success: Boolean = false,
    val message: String? = null
)

data class UserDto(
    val id: Long = 0,
    val full_name: String? = null,
    val username: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val role: String? = null,
    val status: String? = null
)

data class LoginRequest(
    val login: String,
    val password: String,
    val device_name: String = "TMDealer Android"
)

data class LoginResponse(
    val success: Boolean = false,
    val message: String? = null,
    val token_type: String? = null,
    val access_token: String? = null,
    val expires_in: Long? = null,
    val user: UserDto? = null
)

data class RegisterRequest(
    val full_name: String,
    val username: String,
    val email: String,
    val phone: String?,
    val password: String,
    val confirm_password: String
)

data class VerifyEmailRequest(val email: String, val code: String)
data class ResendCodeRequest(val email: String)
data class ScanRequest(val code: String)

data class BusinessProfileRequest(
    val action: String = "apply",
    val profile_type: String = "retail_seller",
    val company_name: String,
    val registration_number: String? = null,
    val tax_number: String? = null,
    val country: String = "Turkmenistan",
    val address: String? = null,
    val contact_person: String? = null,
    val email: String? = null,
    val phone: String? = null
)

data class AccountActionRequest(
    val action: String,
    val full_name: String? = null,
    val phone: String? = null,
    val current_password: String? = null,
    val new_password: String? = null,
    val confirm_password: String? = null,
    val new_email: String? = null,
    val email_code: String? = null,
    val company_name: String? = null,
    val registration_number: String? = null,
    val tax_number: String? = null,
    val country: String? = null,
    val address: String? = null,
    val contact_person: String? = null,
    val email: String? = null
)

interface TmDealerApi {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): ApiMessage

    @POST("api/v1/auth/verify-email")
    suspend fun verifyEmail(@Body request: VerifyEmailRequest): ApiMessage

    @POST("api/v1/auth/resend-verification")
    suspend fun resendVerification(@Body request: ResendCodeRequest): ApiMessage

    @POST("api/v1/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ResendCodeRequest): ApiMessage

    @POST("api/v1/auth/logout")
    suspend fun logout(): ApiMessage

    @GET("api/v1/auth/me")
    suspend fun me(): JsonObject

    @POST("api/v1/scan")
    suspend fun scan(@Body request: ScanRequest): JsonObject

    @GET("api/v1/history")
    suspend fun history(@Query("limit") limit: Int = 20, @Query("offset") offset: Int = 0): JsonObject

    @GET("api/v1/statistics")
    suspend fun statistics(): JsonObject

    @GET("api/v1/account")
    suspend fun account(): JsonObject

    @POST("api/v1/account")
    suspend fun accountAction(@Body request: AccountActionRequest): JsonObject

    @POST("api/v1/sell")
    suspend fun sell(@Body request: ScanRequest): JsonObject

    @POST("api/v1/purchase")
    suspend fun confirmPurchase(@Body request: ScanRequest): JsonObject

    @GET("api/v1/profiles")
    suspend fun profiles(): JsonObject

    @POST("api/v1/profiles")
    suspend fun applyBusinessProfile(@Body request: BusinessProfileRequest): JsonObject

    @POST("api/v1/profiles")
    suspend fun switchBusinessProfile(@Body request: JsonObject): JsonObject
}

object TokenStorage {
    private const val PREFS = "tmdealer_session"
    private const val TOKEN = "access_token"

    fun save(context: Context, token: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(TOKEN, token).apply()
    }

    fun get(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(TOKEN, null)

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(TOKEN).apply()
    }
}

object ApiClient {
    private const val BASE_URL = "https://tmdealer.nstruebel.com/"

    fun create(context: Context): TmDealerApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(Interceptor { chain ->
                val request = chain.request().newBuilder().apply {
                    TokenStorage.get(context)?.let { header("Authorization", "Bearer $it") }
                    header("Accept", "application/json")
                }.build()
                chain.proceed(request)
            })
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmDealerApi::class.java)
    }
}
