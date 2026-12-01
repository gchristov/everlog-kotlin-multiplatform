package com.everlog.android.common.data.model

interface FirestoreDto {

    fun documentId(): String?
    fun asMap(): Map<String, Any?>

    companion object {
        fun <T : FirestoreDto> asMappedList(items: List<T>): List<Map<String, Any?>> {
            return items.map { it.asMap() }
        }
    }
}