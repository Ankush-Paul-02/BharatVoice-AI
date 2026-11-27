package com.bharatvoice.ai.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bharatvoice.ai.core.common.SupportedLanguage
import com.bharatvoice.ai.domain.repository.PreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bharatVoiceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bharatvoice_preferences"
)

class LanguagePreferencesStore(
    private val context: Context
) : PreferencesRepository {

    override val selectedLanguage: Flow<SupportedLanguage> =
        context.bharatVoiceDataStore.data.map { prefs ->
            SupportedLanguage.fromCode(prefs[KEY_LANGUAGE])
        }

    override suspend fun setSelectedLanguage(language: SupportedLanguage) {
        context.bharatVoiceDataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.code
        }
    }

    companion object {
        private val KEY_LANGUAGE = stringPreferencesKey("selected_language")
    }
}
