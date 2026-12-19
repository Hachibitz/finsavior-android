package br.com.finsavior.core.network

import br.com.finsavior.data.model.AiAdviceDTO
import br.com.finsavior.data.model.AiAdviceResponseDTO
import br.com.finsavior.data.model.AiAnalysis
import br.com.finsavior.data.model.AuthTokenResponse
import br.com.finsavior.data.model.BillDTO
import br.com.finsavior.data.model.CardDTO
import br.com.finsavior.data.model.Category
import br.com.finsavior.data.model.ChangePasswordRequest
import br.com.finsavior.data.model.ChatHistoryDTO
import br.com.finsavior.data.model.ChatRequest
import br.com.finsavior.data.model.ChatResponse
import br.com.finsavior.data.model.DeleteAccountRequest
import br.com.finsavior.data.model.EnableWhatsappRequest
import br.com.finsavior.data.model.FixedBill
import br.com.finsavior.data.model.GenerateNextYearResponse
import br.com.finsavior.data.model.Goal
import br.com.finsavior.data.model.GoalAdviceResponse
import br.com.finsavior.data.model.QuickInsightResponse
import br.com.finsavior.data.model.InstallmentGroup
import br.com.finsavior.data.model.LoginRequest
import br.com.finsavior.data.model.MigrateStrategyRequest
import br.com.finsavior.data.model.PasswordRecoveryRequest
import br.com.finsavior.data.model.ResetPasswordRequest
import br.com.finsavior.data.model.SignUpRequest
import br.com.finsavior.data.model.SupportTicketRequest
import br.com.finsavior.data.model.ToggleActiveRequest
import br.com.finsavior.data.model.UpdateFixedBillPayload
import br.com.finsavior.data.model.UpdateInstallmentPayload
import br.com.finsavior.data.model.UserProfile
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Contrato HTTP do FinSavior (espelhando os services de finsavior-ui).
 * Nota: na Fase 1 já incluímos Auth, Bills, Cards e User.
 * Nas próximas fases adicionaremos IA, Coins, Google Play Billing, Categories, Goals e Support.
 */
interface FinSaviorApi {

    // ---------- Auth ----------
    @POST("auth/login-auth")
    suspend fun login(@Body request: LoginRequest): AuthTokenResponse

    @POST("auth/signup")
    suspend fun signUp(@Body request: SignUpRequest): ResponseBody

    @GET("auth/validate-token")
    suspend fun validateToken(): Boolean

    @POST("auth/refresh-token")
    suspend fun refreshToken(@Body refreshToken: RequestBody): ResponseBody

    @POST("auth/login-google")
    suspend fun loginWithGoogle(@Body idToken: RequestBody): AuthTokenResponse

    @POST("auth/register-google")
    suspend fun registerWithGoogle(@Body idToken: RequestBody): AuthTokenResponse

    @POST("auth/password-recovery")
    suspend fun passwordRecovery(@Body request: PasswordRecoveryRequest): ResponseBody

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): ResponseBody

    // ---------- User ----------
    @GET("user/get-profile-data")
    suspend fun getProfileData(): UserProfile

    @POST("user/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): ResponseBody

    @POST("user/delete-account")
    suspend fun deleteAccount(@Body request: DeleteAccountRequest): ResponseBody

    @PATCH("user/enable-whatsapp")
    suspend fun enableWhatsapp(@Body request: EnableWhatsappRequest): ResponseBody

    @PATCH("user/disable-whatsapp")
    suspend fun disableWhatsapp(@Body empty: Map<String, String> = emptyMap()): ResponseBody

    // ---------- Bills ----------
    @GET("bill/load-main-table-data")
    suspend fun getMainBills(@Query("billDate") billDate: String): List<BillDTO>

    @GET("bill/load-card-table-data")
    suspend fun getCardBills(@Query("billDate") billDate: String): List<BillDTO>

    @GET("bill/load-card-expenses")
    suspend fun getCardExpenses(
        @Query("billDate") billDate: String,
        @Query("cardId") cardId: String
    ): List<BillDTO>

    @GET("bill/load-payment-card-table-data")
    suspend fun getPaymentCardBills(@Query("billDate") billDate: String): List<BillDTO>

    @GET("bill/load-assets-table-data")
    suspend fun getAssetsBills(@Query("billDate") billDate: String): List<BillDTO>

    @POST("bill/bill-register")
    suspend fun createBill(@Body dto: BillDTO): BillDTO

    @PUT("bill/edit")
    suspend fun updateBill(@Body dto: BillDTO): BillDTO

    @DELETE("bill/delete")
    suspend fun deleteBill(
        @Query("itemId") itemId: String,
        @Query("deleteAll") deleteAll: Boolean = false
    ): ResponseBody

    @POST("bill/batch-register")
    suspend fun batchRegister(@Body bills: List<BillDTO>): ResponseBody

    // ---------- Fixed Bills ----------
    @GET("bill/fixed")
    suspend fun getFixedBills(): List<FixedBill>

    @POST("bill/fixed/generate-next-year")
    suspend fun generateNextYearFixedBills(@Query("year") year: Int): GenerateNextYearResponse

    @PUT("bill/fixed/{id}")
    suspend fun updateFixedBill(
        @Path("id") id: Long,
        @Body payload: UpdateFixedBillPayload
    ): FixedBill

    @PATCH("bill/fixed/{id}/strategy")
    suspend fun migrateFixedBillStrategy(
        @Path("id") id: Long,
        @Body request: MigrateStrategyRequest
    ): FixedBill

    @PATCH("bill/fixed/{id}/active")
    suspend fun toggleFixedBillActive(
        @Path("id") id: Long,
        @Body request: ToggleActiveRequest
    ): FixedBill

    @DELETE("bill/fixed/{id}")
    suspend fun deleteFixedBill(
        @Path("id") id: Long,
        @Query("deleteFutureOnly") deleteFutureOnly: Boolean = false
    ): ResponseBody

    // ---------- Installments ----------
    @GET("bill/installments")
    suspend fun getInstallments(): List<InstallmentGroup>

    @PUT("bill/installments/{id}")
    suspend fun updateInstallment(
        @Path("id") id: Long,
        @Body payload: UpdateInstallmentPayload
    ): InstallmentGroup

    @DELETE("bill/installments/{id}")
    suspend fun deleteInstallment(
        @Path("id") id: Long,
        @Query("deleteUnpaidOnly") deleteUnpaidOnly: Boolean = false
    ): ResponseBody

    // ---------- Cards ----------
    @GET("card/list")
    suspend fun getCards(): List<CardDTO>

    @POST("card/register")
    suspend fun createCard(@Body dto: CardDTO): CardDTO

    @PUT("card/update")
    suspend fun updateCard(@Body dto: CardDTO): CardDTO

    @DELETE("card/delete/{id}")
    suspend fun deleteCard(@Path("id") id: String): ResponseBody

    // ---------- Categories ----------
    @GET("categories")
    suspend fun getCategories(): List<Category>

    @POST("categories")
    suspend fun createCategory(@Body category: Category): Category

    @PUT("categories/{id}")
    suspend fun updateCategory(@Path("id") id: String, @Body category: Category): Category

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: String): ResponseBody

    // ---------- Goals ----------
    @GET("goals")
    suspend fun getGoals(): List<Goal>

    @POST("goals")
    suspend fun createGoal(@Body goal: Goal): Goal

    @PUT("goals/{id}")
    suspend fun updateGoal(@Path("id") id: String, @Body goal: Goal): Goal

    @DELETE("goals/{id}")
    suspend fun deleteGoal(@Path("id") id: String): ResponseBody

    @GET("ai/goals/{goalId}/advice")
    suspend fun getGoalAdvice(
        @Path("goalId") goalId: String,
        @Query("useCoins") useCoins: Boolean = false
    ): GoalAdviceResponse

    @GET("ai/goals/{goalId}/history")
    suspend fun getGoalAdviceHistory(@Path("goalId") goalId: String): List<GoalAdviceResponse>

    // ---------- AI Advice & Chat ----------
    @GET("ai-advice/quick-insight")
    suspend fun getQuickInsight(@Query("date") date: String): QuickInsightResponse

    @POST("ai-advice/generate-ai-advice-and-insights")
    suspend fun generateFullReport(@Body data: AiAdviceDTO): AiAdviceResponseDTO

    @GET("ai-advice/get-ai-advice-and-insights")
    suspend fun getAnalyses(): List<AiAnalysis>

    @GET("ai-advice/get-ai-advice/{adviceId}")
    suspend fun getAdviceById(@Path("adviceId") adviceId: String): AiAnalysis

    @DELETE("ai-advice/delete-analysis/{analysisId}")
    suspend fun deleteAnalysis(@Path("analysisId") analysisId: String): ResponseBody

    @POST("ai/chat")
    suspend fun chatWithSavi(@Body request: ChatRequest): ChatResponse

    @GET("ai/history")
    suspend fun getChatHistory(
        @Query("offset") offset: Int = 0,
        @Query("limit") limit: Int = 30
    ): List<ChatHistoryDTO>

    @DELETE("ai/delete-chat-history")
    suspend fun clearChatHistory(): ResponseBody

    // ---------- Terms & Privacy ----------
    @GET("terms-and-privacy/get-terms")
    suspend fun getTerms(): ResponseBody

    @GET("terms-and-privacy/get-privacy-policy")
    suspend fun getPrivacyPolicy(): ResponseBody

    // ---------- Support ----------
    @POST("contact")
    suspend fun sendSupportTicket(@Body ticket: SupportTicketRequest): ResponseBody

    @POST("contact/public")
    suspend fun sendPublicSupportTicket(@Body ticket: SupportTicketRequest): ResponseBody
}
