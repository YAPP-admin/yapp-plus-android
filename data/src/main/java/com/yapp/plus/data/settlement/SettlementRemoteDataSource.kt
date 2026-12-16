package com.yapp.plus.data.settlement

import com.yapp.plus.data.afterparty.AfterpartyPersonResponse
import com.yapp.plus.data.afterparty.CursorResponse
import com.yapp.plus.data.afterparty.afterpartyGet
import com.yapp.plus.data.afterparty.afterpartyPut
import com.yapp.plus.data.network.CURSOR_QUERY_KEY
import com.yapp.plus.data.network.UPLOAD_CHECKSUM_ALGORITHM
import com.yapp.plus.domain.settlement.model.SettlementDraft
import com.yapp.plus.domain.settlement.model.SettlementPaymentStatus
import io.ktor.client.HttpClient
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess
import io.ktor.util.encodeBase64
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import java.security.MessageDigest
import java.time.Instant

private const val SETTLEMENT_ID_KEY = "settlementId"
private const val PAYMENT_STATUS_KEY = "paymentStatus"

internal class SettlementRemoteDataSource(
    private val client: HttpClient,
    private val uploadClient: HttpClient,
) : SettlementDataSource {
    override suspend fun fetchSettlements(
        afterpartyId: Long,
        cursor: String?,
        all: Boolean,
    ): CursorResponse<SettlementItemResponse> {
        require(!all || cursor == null)
        return client.afterpartyGet(listPath(afterpartyId)) {
            if (all) append("all", "true")
            cursor?.let { append(CURSOR_QUERY_KEY, it) }
        }
    }

    override suspend fun fetchSettlement(
        afterpartyId: Long,
        settlementId: Long,
        edit: Boolean,
    ): SettlementDetailResponse {
        val path = detailPath(afterpartyId, settlementId)
        return client.afterpartyGet(if (edit) "$path/edit" else path)
    }

    override suspend fun fetchCandidates(
        afterpartyId: Long,
        settlementId: Long?,
    ): CursorResponse<SettlementCandidateResponse> =
        client.afterpartyGet("afterparties/$afterpartyId/settlement-participants") {
            settlementId?.let { append(SETTLEMENT_ID_KEY, it.toString()) }
        }

    override suspend fun uploadPhoto(
        afterpartyId: Long,
        settlementId: Long?,
        filename: String,
        contentType: String,
        bytes: ByteArray,
    ): Long {
        val request =
            buildJsonObject {
                put("filename", filename)
                put("contentType", contentType)
                put("sizeBytes", bytes.size.toLong())
                put("checksumSha256", MessageDigest.getInstance(UPLOAD_CHECKSUM_ALGORITHM).digest(bytes).encodeBase64())
                settlementId?.let { put(SETTLEMENT_ID_KEY, it) }
            }
        val reservation =
            client.settlementPost<SettlementPhotoReservation>(
                "afterparties/$afterpartyId/settlement-images/presign",
                request,
            )
        require(reservation.imageId > 0 && isSecurePhotoUrl(reservation.uploadUrl))
        check(Instant.parse(reservation.expiresAt).isAfter(Instant.now()))
        val response =
            uploadClient.put(reservation.uploadUrl) {
                reservation.signedHeaders.forEach { (name, value) -> headers.append(name, value) }
                setBody(bytes)
            }
        check(response.status.isSuccess())
        return reservation.imageId
    }

    override suspend fun saveSettlement(
        afterpartyId: Long,
        settlementId: Long?,
        expectedRevision: Long?,
        draft: SettlementDraft,
    ): SettlementDetailResponse {
        val request =
            buildJsonObject {
                put("bank", draft.account.bank.name)
                put("accountNumber", draft.account.number)
                put("accountHolder", draft.account.holder)
                put("totalAmount", draft.totalAmount)
                put("perPersonAmount", draft.perPersonAmount)
                putJsonArray("recipientUserIds") { draft.recipientUserIds.forEach { add(JsonPrimitive(it)) } }
                putJsonArray("imageIds") { draft.imageIds.forEach { add(JsonPrimitive(it)) } }
                expectedRevision?.let { put("expectedRevision", it) }
            }
        return if (settlementId == null) {
            client.settlementPost(listPath(afterpartyId), request)
        } else {
            client.afterpartyPut(detailPath(afterpartyId, settlementId), request)
        }
    }

    override suspend fun updatePayment(
        afterpartyId: Long,
        settlementId: Long,
        status: SettlementPaymentStatus,
    ): SettlementPaymentResponse =
        client.afterpartyPut(
            "${detailPath(afterpartyId, settlementId)}/payment",
            buildJsonObject { put(PAYMENT_STATUS_KEY, status.name) },
        )

    override suspend fun fetchSummary(
        afterpartyId: Long,
        settlementId: Long,
    ): SettlementSummaryResponse = client.afterpartyGet("${detailPath(afterpartyId, settlementId)}/summary")

    override suspend fun fetchRecipients(
        afterpartyId: Long,
        settlementId: Long,
        status: SettlementPaymentStatus,
        cursor: String?,
    ): CursorResponse<AfterpartyPersonResponse> =
        client.afterpartyGet("${detailPath(afterpartyId, settlementId)}/recipients") {
            append(PAYMENT_STATUS_KEY, status.name)
            cursor?.let { append(CURSOR_QUERY_KEY, it) }
        }

    private fun listPath(afterpartyId: Long): String = "afterparties/$afterpartyId/settlements"

    private fun detailPath(
        afterpartyId: Long,
        settlementId: Long,
    ): String = "${listPath(afterpartyId)}/$settlementId"
}
