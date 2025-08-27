package com.app.jetpack.remote.repository

import android.telephony.SmsMessage
import com.app.jetpack.model.LoanDetailModel
import com.app.jetpack.model.LoanModel
import com.app.jetpack.remote.ApiNetwork
import com.app.jetpack.remote.SafeApiRequest
import javax.inject.Inject

class LoanRepository @Inject constructor(
    val api : ApiNetwork
): SafeApiRequest() {
    suspend fun getAllLoan() : LoanModel{
        return apiRequest {
            api.getAllLoan()
        }
    }

    suspend fun getLoanById(id: Int): LoanDetailModel{
        return  apiRequest{
            api.getLoanDetail(id)
        }
    }
}