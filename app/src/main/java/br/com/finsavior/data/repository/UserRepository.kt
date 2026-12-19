package br.com.finsavior.data.repository

import br.com.finsavior.core.network.FinSaviorApi
import br.com.finsavior.data.model.ChangePasswordRequest
import br.com.finsavior.data.model.DeleteAccountRequest
import br.com.finsavior.data.model.EnableWhatsappRequest
import br.com.finsavior.data.model.UserProfile

class UserRepository(
    private val api: FinSaviorApi
) {
    suspend fun getProfileData(): UserProfile = api.getProfileData()

    suspend fun changePassword(request: ChangePasswordRequest) {
        api.changePassword(request)
    }

    suspend fun deleteAccount(request: DeleteAccountRequest) {
        api.deleteAccount(request)
    }

    suspend fun enableWhatsapp(request: EnableWhatsappRequest) {
        api.enableWhatsapp(request)
    }

    suspend fun disableWhatsapp() {
        api.disableWhatsapp()
    }
}
