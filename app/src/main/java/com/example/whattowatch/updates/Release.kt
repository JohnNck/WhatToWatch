package com.example.whattowatch.updates

import com.example.whattowatch.BuildConfig
import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

internal interface ReleasesApi {
    @GET("repos/JohnNck/WhatToWatch/releases/latest")
    suspend fun latest(): Release
}

internal data class Release(
    @SerializedName("tag_name") val tag: String?,
    val body: String?,
    val assets: List<Asset>?
)

internal data class Asset(
    val name: String?,
    @SerializedName("browser_download_url") val url: String?
)

internal data class Update(val version: String, val notes: String, val url: String)

// Only offer a numbered APK from our own release. Never follow links in release notes.
internal fun Release.updateFor(installedCode: Int): Update? {
    val label = tag ?: return null
    if (!Regex("v[0-9]+([.][0-9]+)+").matches(label)) return null
    val prefix = "https://github.com/JohnNck/WhatToWatch/releases/download/$label/"
    val pattern = Regex("WhatToWatch-([1-9][0-9]*)[.]apk")
    return assets.orEmpty().mapNotNull { asset ->
        val match = pattern.matchEntire(asset.name.orEmpty()) ?: return@mapNotNull null
        val code = match.groupValues[1].toIntOrNull() ?: return@mapNotNull null
        val url = prefix + asset.name
        if (code <= installedCode || url != asset.url) return@mapNotNull null
        code to Update(label, body.orEmpty().trim().take(500), url)
    }.maxByOrNull { it.first }?.second
}

internal suspend fun checkForUpdate(): Update? {
    val api = Retrofit.Builder()
        .baseUrl("https://api.github.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ReleasesApi::class.java)
    return api.latest().updateFor(BuildConfig.VERSION_CODE)
}
