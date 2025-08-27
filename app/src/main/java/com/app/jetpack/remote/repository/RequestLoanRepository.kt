package com.app.jetpack.remote.repository

import android.content.Context
import android.net.Uri
import com.app.jetpack.model.RequestLoanModel
import com.app.jetpack.model.RequestLoanResponse
import com.app.jetpack.model.ResponseErrorModel
import com.app.jetpack.remote.ApiNetwork
import com.app.jetpack.remote.SafeApiRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import javax.inject.Inject
import kotlin.toString

class RequestLoanRepository @Inject constructor(
    val api : ApiNetwork,
    @ApplicationContext private val context: Context
): SafeApiRequest() {
    suspend fun getAllRequestLoan(): RequestLoanResponse{
        return apiRequest { api.getAllLoanRequest() }
    }

    suspend fun requestLoan(request: RequestLoanModel): ResponseErrorModel {
       return apiRequest {
           api.requestLoan(
               employeeType = request.employeeType.toRequestBody(MultipartBody.FORM),
               position = request.position.toRequestBody(MultipartBody.FORM),
               income = request.income.toString().toRequestBody(MultipartBody.FORM),
               loanAmount = request.loanAmount.toString().toRequestBody(MultipartBody.FORM),
               loanDuration = request.loanDuration.toString().toRequestBody(MultipartBody.FORM),
               loanType = request.loanType.toRequestBody(MultipartBody.FORM),
               bankStatement = request.bankStatement?.let { createMultipartFromUri("bank_statement", it) }
           )
       }

    }

    private fun createMultipartFromUri(partName: String, uri: Uri): MultipartBody.Part? {
       try{
           val contentResolver = context.contentResolver
           val inputStream = contentResolver.openInputStream(uri) ?: return null
           val bytes = inputStream.readBytes()
           inputStream.close()

           val mimeType = contentResolver.getType(uri) ?: "application/pdf" // Default to PDF if type not found
           val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
           val fileName = getFileName(uri)
           return MultipartBody.Part.createFormData(partName, fileName, requestBody)
       }catch (e : Exception){
              e.printStackTrace()
              return null // Return null if there's an error
       }
    }

    private fun getFileName(uri: Uri): String {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndexOrThrow("_display_name")
            if (cursor.moveToFirst()) {
                return cursor.getString(nameIndex)
            }
        }
        return "file" // Default name if not found
    }
}