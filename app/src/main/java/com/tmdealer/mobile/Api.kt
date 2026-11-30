package com.tmdealer.mobile

import android.content.Context
import com.google.gson.JsonObject
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody.Companion.toResponseBody
import java.io.IOException
import java.util.concurrent.TimeUnit
import com.google.gson.JsonParser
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
data class PurchaseRequest(val code: String)
data class SaleRequest(
    val code: String,
    val buyer_consent: Boolean,
    val buyer_name: String? = null,
    val buyer_phone: String? = null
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

data class BusinessProfileDto(
    val id: Long = 0L,
    val profile_type: String = "",
    val manufacturer_id: Long? = null,
    val company_name: String = "",
    val status: String = "",
    val is_default: Int = 0,
    val brand_name: String? = null,
    val rejection_reason: String? = null
)

data class BrandDto(
    val id: Long = 0L,
    val company_name: String = ""
)

data class ProfilesResponse(
    val success: Boolean = false,
    val profiles: List<BusinessProfileDto> = emptyList(),
    val active_profile_id: Long? = null,
    val available_brands: List<BrandDto> = emptyList()
)

data class ProfileActionRequest(
    val action: String,
    val profile_id: Long? = null,
    val profile_type: String? = null,
    val brand_mode: String? = null,
    val manufacturer_id: Long? = null,
    val company_name: String? = null,
    val registration_number: String? = null,
    val tax_number: String? = null,
    val country: String? = null,
    val address: String? = null,
    val contact_person: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val new_brand_name: String? = null,
    val new_brand_registration_number: String? = null
)

data class ProfileSelectRequest(val profile_id: Long? = null, val action: String? = null)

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

    @GET("api/v1/profiles")
    suspend fun profiles(): ProfilesResponse

    @POST("api/v1/profiles")
    suspend fun profileAction(@Body request: ProfileActionRequest): JsonObject

    @POST("api/v1/profile/select")
    suspend fun selectProfile(@Body request: ProfileSelectRequest): JsonObject

    @GET("api/v1/purchases")
    suspend fun purchases(@Query("limit") limit: Int = 20, @Query("offset") offset: Int = 0): JsonObject

    @POST("api/v1/purchase")
    suspend fun purchase(@Body request: PurchaseRequest): JsonObject

    @POST("api/v1/sell")
    suspend fun sell(@Body request: SaleRequest): JsonObject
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

                val response = chain.proceed(request)
                val responseBody = response.body ?: return@Interceptor response
                val rawBody = responseBody.string()
                if (rawBody.isBlank()) {
                    return@Interceptor response.newBuilder()
                        .body(rawBody.toResponseBody(responseBody.contentType()))
                        .build()
                }

                val isJson = runCatching { JsonParser.parseString(rawBody) }.isSuccess
                if (!isJson) {
                    val preview = rawBody
                        .replace(Regex("\\s+"), " ")
                        .take(350)
                    val contentType = response.header("Content-Type") ?: "not provided"
                    throw IOException(
                        "API returned invalid JSON. HTTP ${response.code}; " +
                            "URL: ${request.url}; Content-Type: ${contentType}; " +
                            "Response preview: ${preview}"
                    )
                }

                response.newBuilder()
                    .body(rawBody.toResponseBody(responseBody.contentType()))
                    .build()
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
