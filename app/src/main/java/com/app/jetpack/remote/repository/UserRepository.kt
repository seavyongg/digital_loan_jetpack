package com.app.jetpack.remote.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.app.jetpack.model.PasswordModel
import com.app.jetpack.model.ProfileModel
import com.app.jetpack.model.ProfileUpdateModel
import com.app.jetpack.model.ResponseErrorModel
import com.app.jetpack.model.SignInModel
import com.app.jetpack.model.SignInModelResponse
import com.app.jetpack.remote.ApiNetwork
import com.app.jetpack.remote.SafeApiRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class UserRepository @Inject constructor (
    val api: ApiNetwork,
    @ApplicationContext val context: Context,
): SafeApiRequest() {

    suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ): ResponseErrorModel{
        return apiRequest {
            api.changePassword(
                PasswordModel(
                    currentPassword = currentPassword,
                    newPassword = newPassword
                )
            )
        }
    }

    suspend fun getUserProfile(): ProfileModel {
        return apiRequest {
            api.getUserProfile()
        }
    }

    suspend fun updateProfile( request: ProfileUpdateModel): ResponseErrorModel{
        return apiRequest {
            val firstname = request.firstname?.toRequestBody(MultipartBody.FORM) ?: "".toRequestBody(MultipartBody.FORM)
            val lastname = request.lastname?.toRequestBody(MultipartBody.FORM)?: "".toRequestBody(MultipartBody.FORM)
            val gender = request.gender?.toRequestBody(MultipartBody.FORM) ?: "".toRequestBody(MultipartBody.FORM)
            val dob = request.dob?.toRequestBody(MultipartBody.FORM) ?: "".toRequestBody(MultipartBody.FORM)
            val address = request.address?.toRequestBody(MultipartBody.FORM) ?: "".toRequestBody(MultipartBody.FORM)
            val email = request.email?.toRequestBody(MultipartBody.FORM) ?: "".toRequestBody(MultipartBody.FORM)
            val phone = request.phone?.toRequestBody(MultipartBody.FORM) ?: "".toRequestBody(MultipartBody.FORM)
//            val image = request.image?.let { uri ->
//                Log.d("UserRepository", "Image URI: $uri")
//                createMultipartFromUri("image", uri).also {
//                    Log.d("UserRepository", "Created Multipart: ${it?.body?.contentType()}")
//                }
//            }
            val image = request.image?.let { uri ->
                Log.d("UserRepository", "Image URI: $uri")
                createMultipartFromUri("image", uri)
            }
            api.updateProfile(
                firstname,
                lastname,
                gender,
                phone ,
                email ,
                address ,
                dob,
                image
            )
        }
    }
    private fun createMultipartFromUri(partName: String, uri : Uri): MultipartBody.Part?{
        try{
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val bytes = inputStream.readBytes()
            inputStream.close()
            val mimeType = contentResolver.getType(uri) ?: "image/jpeg" // Default to JPEG if type not found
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
        return "image.jpg" // Default name if not found
    }
//    private fun createMultipartFromUri(image: String, uri : Uri): MultipartBody.Part?{
//        try{
//            val resizeBitmap = context?.let { resizeImage(it, uri, 300, 300) } ?: return null //resize image using bitmap
//            val outputSteam = ByteArrayOutputStream()
//            resizeBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputSteam)
//            val bytes = outputSteam.toByteArray()
//            val mimeType = context?.contentResolver?.getType(uri) ?: "image/jpeg"
//            val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
//            val fileName = getFileName(uri)
//            return MultipartBody.Part.createFormData(
//                image,
//                fileName,
//                requestBody
//            )
//
//        }catch(e: Exception){
//            e.printStackTrace()
//            return null
//        }
//    }
//    private fun getFileName(uri : Uri): String{
//        context?.contentResolver?.query(uri, null, null, null, null)?.use { cursor ->
//            val nameIndex = cursor.getColumnIndexOrThrow(android.provider.MediaStore.MediaColumns.DISPLAY_NAME)
//            if (cursor.moveToFirst() && nameIndex != -1) {
//                return cursor.getString(nameIndex)
//            }
//        }
//        return "image.jpg" // Default name if not found
//    }
}