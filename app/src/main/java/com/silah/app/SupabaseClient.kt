package com.silah.app

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth

/**
 * Shared Supabase client for the Android app.
 * The publishable key is intended for client-side use; database access must still
 * be protected with Row Level Security (RLS).
 */
object SupabaseClient {
    val instance by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth)
        }
    }
}
