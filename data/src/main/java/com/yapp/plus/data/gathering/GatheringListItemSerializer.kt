package com.yapp.plus.data.gathering

import com.yapp.plus.data.impromptu.ImpromptuApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal object GatheringListItemSerializer :
    JsonContentPolymorphicSerializer<GatheringListItemResponse>(GatheringListItemResponse::class) {
    override fun selectDeserializer(element: JsonElement) =
        when (element.jsonObject["type"]?.jsonPrimitive?.content) {
            "GATHERING" -> GatheringCardResponse.serializer()
            ImpromptuApi.CARD_TYPE -> ImpromptuCardResponse.serializer()
            else -> throw SerializationException("Unsupported gathering card type")
        }
}
