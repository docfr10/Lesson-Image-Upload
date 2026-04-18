package com.example.lesson_image_upload.data

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST
import retrofit2.http.Query

interface ImgBBApi {
    @FormUrlEncoded
    @POST("1/upload")
    suspend fun uploadImage(
        @Query("key") apiKey: String,
        @Field("image") imageBase64: String,
        @Field("name") name: String? = null
    ): ImgBBResponse
}