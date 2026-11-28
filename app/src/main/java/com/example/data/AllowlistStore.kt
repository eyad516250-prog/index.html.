package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.PortalSection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.allowlistDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dispacito_allowlist_prefs"
)

class AllowlistStore(private val context: Context) {

    private val companiesKey = stringSetPreferencesKey("companies_allowlist")
    private val firefightersKey = stringSetPreferencesKey("firefighters_allowlist")

    fun observeAllowlist(section: PortalSection): Flow<Set<String>> {
        val key = keyFor(section)
        return context.allowlistDataStore.data.map { prefs ->
            prefs[key] ?: emptySet()
        }
    }

    suspend fun addEmail(section: PortalSection, rawEmail: String) {
        val normalized = rawEmail.trim().lowercase()
        if (normalized.isEmpty()) return
        val key = keyFor(section)
        context.allowlistDataStore.edit { prefs ->
            val current = prefs[key] ?: emptySet()
            prefs[key] = current + normalized
        }
    }

    suspend fun removeEmail(section: PortalSection, email: String) {
        val normalized = email.trim().lowercase()
        val key = keyFor(section)
        context.allowlistDataStore.edit { prefs ->
            val current = prefs[key] ?: emptySet()
            prefs[key] = current - normalized
        }
    }

    private fun keyFor(section: PortalSection): Preferences.Key<Set<String>> =
        when (section) {
            PortalSection.COMPANIES -> companiesKey
            PortalSection.FIREFIGHTERS -> firefightersKey
            PortalSection.CITIZEN -> companiesKey
        }
}
