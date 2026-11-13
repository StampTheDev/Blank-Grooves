package com.stampthedev.blankgrooves

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Body
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.DELETE
import retrofit2.http.Query

data class Record(
    val record_id: String,
    val name: String,
    val nfc_uid: String,
    val color: String
)

data class CreateRecordRequest(
    val name: String,
    val nfc_uid: String
)

data class CreateRecordResponse(
    val record_id: String
)

data class UpdateRecordRequest(
    val name: String
)

data class RecordSong(
    val track_id: String,
    val playlist_position: Int,
    val song_title: String,
    val artist_name: String,
    val duration_ms: Int
)

data class CreateSongRequest(
    val track_id: String,
    val song_title: String,
    val artist_name: String,
    val duration_ms: Int
)

data class SwapPlaylistsRequest(
    val first_record_id: String,
    val second_record_id: String
)

data class ReportRecord(
    val record_id: String,
    val name: String,
    val color: String,
    val identity_updated_at: String,
    val song_count: Int,
    val duration_ms: Long
)

data class CollectionReport(
    val total_records: Int,
    val total_songs: Int,
    val records: List<ReportRecord>
)

interface BlankGroovesApi {
    @GET("records")
    suspend fun getRecords(): List<Record>

    @POST("records")
    suspend fun createRecord(
        @Body request: CreateRecordRequest
    ): CreateRecordResponse

    @PATCH("records/{record_id}")
    suspend fun updateRecord(
        @Path("record_id") recordId: String,
        @Body request: UpdateRecordRequest
    )

    @DELETE("records/{record_id}")
    suspend fun deleteRecord(
        @Path("record_id") recordId: String
    )

    @POST("records/swap")
    suspend fun swapPlaylists(
        @Body request: SwapPlaylistsRequest
    )

    @GET("records/{record_id}/songs")
    suspend fun getRecordSongs(
        @Path("record_id") recordId: String
    ): List<RecordSong>

    @POST("records/{record_id}/songs")
    suspend fun addSong(
        @Path("record_id") recordId: String,
        @Body request: CreateSongRequest
    )

    @DELETE("records/{record_id}/songs/{playlist_position}")
    suspend fun removeSong(
        @Path("record_id") recordId: String,
        @Path("playlist_position") position: Int
    )

    @PATCH("records/{record_id}/songs/{playlist_position}/move/{direction}")
    suspend fun moveSong(
        @Path("record_id") recordId: String,
        @Path("playlist_position") position: Int,
        @Path("direction") direction: String
    )

    @GET("report/colors")
    suspend fun getReportColors(): List<String>

    @GET("report")
    suspend fun getCollectionReport(
        @Query("color") color: String? = null,
        @Query("min_songs") minSongs: Int? = null,
        @Query("max_songs") maxSongs: Int? = null,
        @Query("min_duration") minDuration: Long? = null,
        @Query("max_duration") maxDuration: Long? = null,
        @Query("identity_after") identityAfter: String? = null,
        @Query("identity_before") identityBefore: String? = null,
        @Query("required_song") requiredSong: String? = null,
        @Query("required_artist") requiredArtist: String? = null,
        @Query("sort") sort: String = "name_asc"
    ): CollectionReport
}

object ApiClient {
    private const val BASE_URL = "https://blank-grooves.cloud.run"

    val service: BlankGroovesApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(BlankGroovesApi::class.java)
}