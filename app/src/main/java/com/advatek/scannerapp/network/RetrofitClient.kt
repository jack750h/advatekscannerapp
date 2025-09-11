//package com.advatek.scannerapp.network
//
//
//import android.content.Context
//import android.content.SharedPreferences
//import retrofit2.Retrofit
//import retrofit2.converter.gson.GsonConverterFactory
//import com.advatek.scannerapp.BuildConfig
//import com.google.gson.GsonBuilder
//
//object RetrofitClient {
//
//    private const val PREFS_NAME = "api_prefs"
//    private const val BASE_URL_KEY = "base_url"
//    private const val ENVIRONMENT_KEY = "env"
//
//    enum class Environment(val label: String, val url: String, isDebuggable: Boolean) {
//        PRODUCTION("Production", BuildConfig.BASE_URL, BuildConfig.IS_DEBUGGABLE),
//        STAGING("Staging", "http://192.168.1.50:8080", BuildConfig.IS_DEBUGGABLE),
//        DEVELOPMENT("Development", "http://10.0.2.2:5000", BuildConfig.IS_DEBUGGABLE)
//    }
//
//    private var prefs: SharedPreferences? = null
//    private var retrofit: Retrofit? = null
//
//    // Ensure prefs is initialized
//    private fun ensurePrefs(context: Context) {
//        if (prefs == null) {
//            prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
//        }
//    }
//
//    fun init(context: Context) {
//        ensurePrefs(context)
//        getRetrofit(context) // initialize retrofit once
//    }
//
//    fun setBaseUrl(context: Context, url: String): Boolean {
//        ensurePrefs(context)
//        return if (isValidUrl(url)) {
//            prefs!!.edit().putString(BASE_URL_KEY, url).putString(ENVIRONMENT_KEY, "Custom").apply()
//            retrofit = buildRetrofit(url)
//            true
//        } else {
//            false
//        }
//    }
//
//    fun useEnvironment(context: Context, env: Environment) {
//        ensurePrefs(context)
//        prefs!!.edit().putString(BASE_URL_KEY, env.url).putString(ENVIRONMENT_KEY, env.name).apply()
//        retrofit = buildRetrofit(env.url)
//    }
//
//    fun getBaseUrl(context: Context? = null): String {
//        prefs?.let { return it.getString(BASE_URL_KEY, Environment.PRODUCTION.url) ?: Environment.PRODUCTION.url }
//
//        // fallback if prefs is not initialized
//        return context?.let {
//            ensurePrefs(it)
//            prefs!!.getString(BASE_URL_KEY, Environment.PRODUCTION.url) ?: Environment.PRODUCTION.url
//        } ?: Environment.PRODUCTION.url
//    }
//
//    fun getEnvironment(context: Context? = null): String {
//        prefs?.let { return it.getString(ENVIRONMENT_KEY, Environment.PRODUCTION.name) ?: Environment.PRODUCTION.name }
//
//        return context?.let {
//            ensurePrefs(it)
//            prefs!!.getString(ENVIRONMENT_KEY, Environment.PRODUCTION.name) ?: Environment.PRODUCTION.name
//        } ?: Environment.PRODUCTION.name
//    }
//
//    val apiService: APIService
//        get() = getRetrofit().create(APIService::class.java)
//
//    private fun getRetrofit(context: Context? = null): Retrofit {
//        if (retrofit == null) {
//            retrofit = buildRetrofit(getBaseUrl(context))
//        }
//        return retrofit!!
//    }
//
//    private fun buildRetrofit(url: String): Retrofit {
//        val gson = GsonBuilder()
//            .setFieldNamingPolicy(com.google.gson.FieldNamingPolicy.UPPER_CAMEL_CASE)
//            .setLenient()
//            .create()
//
//
//        return Retrofit.Builder()
//            .baseUrl("$url/")
//            .addConverterFactory(
//                GsonConverterFactory.create(
//                    gson
//                )
//            )
//            .build()
//    }
//
//    private fun isValidUrl(url: String): Boolean {
//        return android.util.Patterns.WEB_URL.matcher(url).matches()
//    }
//}

package com.advatek.scannerapp.network

import android.content.Context
import android.content.SharedPreferences
import com.advatek.scannerapp.BuildConfig
import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val PREFS_NAME = "api_prefs"
    private const val BASE_URL_KEY = "base_url"
    private const val ENVIRONMENT_KEY = "env"

    enum class Environment(val label: String, val url: String, isDebuggable: Boolean) {
        PRODUCTION("Production", BuildConfig.BASE_URL, BuildConfig.IS_DEBUGGABLE),
        STAGING("Staging", "http://192.168.1.50:8080", BuildConfig.IS_DEBUGGABLE),
        DEVELOPMENT("Development", "http://10.0.2.2:5000", BuildConfig.IS_DEBUGGABLE)
    }

    private var prefs: SharedPreferences? = null
    private var retrofit: Retrofit? = null
    private var currentBaseUrl: String? = null

    /** Ensure SharedPreferences is initialized */
    private fun ensurePrefs(context: Context) {
        if (prefs == null) {
            prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    fun init(context: Context) {
        ensurePrefs(context)
        getRetrofit(context) // initialize Retrofit
    }

    /** Set a custom base URL dynamically */
    fun setBaseUrl(context: Context, url: String): Boolean {
        ensurePrefs(context)
        return if (isValidUrl(url)) {
            prefs!!.edit()
                .putString(BASE_URL_KEY, url)
                .putString(ENVIRONMENT_KEY, "Custom")
                .apply()
            retrofit = null // force rebuild on next apiService access
            true
        } else {
            false
        }
    }

    /** Switch to a predefined environment */
    fun useEnvironment(context: Context, env: Environment) {
        ensurePrefs(context)
        prefs!!.edit()
            .putString(BASE_URL_KEY, env.url)
            .putString(ENVIRONMENT_KEY, env.name)
            .apply()
        retrofit = null // force rebuild on next apiService access
    }

    /** Get the current base URL */
    fun getBaseUrl(context: Context? = null): String {
        prefs?.let {
            return it.getString(BASE_URL_KEY, Environment.PRODUCTION.url)
                ?: Environment.PRODUCTION.url
        }
        return context?.let {
            ensurePrefs(it)
            prefs!!.getString(BASE_URL_KEY, Environment.PRODUCTION.url)
                ?: Environment.PRODUCTION.url
        } ?: Environment.PRODUCTION.url
    }

    /** Get the current environment name */
    fun getEnvironment(context: Context? = null): String {
        prefs?.let {
            return it.getString(ENVIRONMENT_KEY, Environment.PRODUCTION.name)
                ?: Environment.PRODUCTION.name
        }
        return context?.let {
            ensurePrefs(it)
            prefs!!.getString(ENVIRONMENT_KEY, Environment.PRODUCTION.name)
                ?: Environment.PRODUCTION.name
        } ?: Environment.PRODUCTION.name
    }

    /** API service always uses the latest base URL */
    val apiService: APIService
        get() = getRetrofit().create(APIService::class.java)

    /** Build or reuse Retrofit instance */
    private fun getRetrofit(context: Context? = null): Retrofit {
        val url = getBaseUrl(context)
        if (retrofit == null || url != currentBaseUrl) {
            retrofit = buildRetrofit(url)
            currentBaseUrl = url
        }
        return retrofit!!
    }

    /** Build a Retrofit instance */
    private fun buildRetrofit(url: String): Retrofit {
        val gson = GsonBuilder()
            .setFieldNamingPolicy(FieldNamingPolicy.UPPER_CAMEL_CASE)
            .setLenient()
            .create()

        return Retrofit.Builder()
            .baseUrl("$url/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    /** Simple URL validation */
    private fun isValidUrl(url: String): Boolean {
        return android.util.Patterns.WEB_URL.matcher(url).matches()
    }
}
