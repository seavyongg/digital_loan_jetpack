package com.app.jetpack.remote

import android.content.Context
import com.app.jetpack.model.LoanDetailModel
import com.app.jetpack.model.LoanModel
import com.app.jetpack.model.PasswordModel
import com.app.jetpack.model.ProfileModel
import com.app.jetpack.model.RequestLoanResponse
import com.app.jetpack.model.ResponseErrorModel
import com.app.jetpack.model.SignInModel
import com.app.jetpack.model.SignInModelResponse
import com.app.jetpack.remote.interceptor.NetworkConnectionInterceptor
import com.app.jetpack.remote.interceptor.TokenInterceptor
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path


interface ApiNetwork {

    @POST("login")
    suspend fun SignIn(
        @Body info : SignInModel
    ): Response<SignInModelResponse>

    @GET("borrower/request-loan")
    suspend fun getAllLoanRequest(): Response<RequestLoanResponse>

    @GET("borrower/loan")
    suspend fun getAllLoan(): Response<LoanModel>

    @GET("borrower/loan/{id}")
    suspend fun getLoanDetail(
        @Path("id") id: Int
    ): Response<LoanDetailModel>

    @POST("borrower/request-loan")
    @Multipart
    suspend fun requestLoan(
//        @Body info : RequestLoanModel
        @Part("employee_type") employeeType: RequestBody,
        @Part("position") position: RequestBody,
        @Part("income") income: RequestBody,
        @Part("loan_amount") loanAmount: RequestBody,
        @Part("loan_duration") loanDuration: RequestBody,
        @Part("loan_type") loanType: RequestBody,
        @Part bankStatement: MultipartBody.Part? = null

    ) : Response<ResponseErrorModel>

    @POST("change-password")
    suspend fun changePassword(
        @Body info: PasswordModel
    ): Response<ResponseErrorModel>

    @GET("borrower/me")
    suspend fun getUserProfile(): Response<ProfileModel>

    @Multipart
    @POST("profile/update")
    suspend fun updateProfile(
        @Part("first_name") firstName: RequestBody,
        @Part("last_name") lastName: RequestBody,
        @Part("gender") gender: RequestBody,
        @Part("phone") phone: RequestBody,
        @Part("email") email: RequestBody,
        @Part("address") address: RequestBody,
        @Part("dob") dob: RequestBody,
        @Part image: MultipartBody.Part? = null
    ): Response<ResponseErrorModel>
    companion object{
        operator fun invoke(

            context: Context,
            networkConnectionInterceptor: NetworkConnectionInterceptor
        ): ApiNetwork {
            val tokenInterceptor = TokenInterceptor(context)
            val okHttpClient = okhttp3.OkHttpClient.Builder()
                .addInterceptor(networkConnectionInterceptor)
                .addInterceptor(tokenInterceptor)
                .build()
            val gson = com.google.gson.GsonBuilder()
                .setLenient()
                .create()
            return Retrofit.Builder()
                .baseUrl("https://api.jorngka.online/api/") // Replace with your base URL
                .client(okHttpClient)
                .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create(gson))
                .build()
                .create(ApiNetwork::class.java)
        }
    }
}