package com.advatek.scannerapp.network


import android.content.Context
import android.content.SharedPreferences
import android.util.Patterns
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import com.advatek.scannerapp.BuildConfig

object RetrofitClient {

    private const val PREFS_NAME = "api_prefs"
    private const val BASE_URL_KEY = "base_url"
    private const val ENVIRONMENT_KEY = "env"

    enum class Environment(val label: String, val url: String) {
        PRODUCTION("Production", BuildConfig.BASE_URL),
        STAGING("Staging", "http://192.168.1.50:8080"),
        DEVELOPMENT("Development", "http://10.0.2.2:5000")
    }

    private lateinit var prefs: SharedPreferences
    private var retrofit: Retrofit? = null

    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        getRetrofit() // initialize once
    }

    fun setBaseUrl(context: Context, url: String): Boolean {
        return if (isValidUrl(url)) {
            prefs.edit().putString(BASE_URL_KEY, url).putString(ENVIRONMENT_KEY, "Custom").apply()
            retrofit = buildRetrofit(url)
            true
        } else {
            false
        }
    }

    fun useEnvironment(context: Context, env: Environment) {
        prefs.edit().putString(BASE_URL_KEY, env.url).putString(ENVIRONMENT_KEY, env.name).apply()
        retrofit = buildRetrofit(env.url)
    }

    fun getBaseUrl(): String {
        return prefs.getString(BASE_URL_KEY, Environment.PRODUCTION.url) ?: Environment.PRODUCTION.url
    }

    fun getEnvironment(): String {
        return prefs.getString(ENVIRONMENT_KEY, Environment.PRODUCTION.name) ?: Environment.PRODUCTION.name
    }

    val apiService: APIService
        get() = getRetrofit().create(APIService::class.java)

    private fun getRetrofit(): Retrofit {
        if (retrofit == null) {
            retrofit = buildRetrofit(getBaseUrl())
        }
        return retrofit!!
    }

    private fun buildRetrofit(url: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl("$url/api/")
            .addConverterFactory(
                GsonConverterFactory.create(
                    GsonBuilder().setLenient().create()
                )
            )
            .build()
    }

    private fun isValidUrl(url: String): Boolean {
        return Patterns.WEB_URL.matcher(url).matches()
    }
}
