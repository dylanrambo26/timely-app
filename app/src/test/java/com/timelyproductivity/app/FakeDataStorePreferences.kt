package com.timelyproductivity.app

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakePreferencesDataStore : DataStore<Preferences> {

    override val data: Flow<Preferences> =
        MutableStateFlow(emptyPreferences())

    override suspend fun updateData(
        transform: suspend (t: Preferences) -> Preferences
    ): Preferences {
        throw UnsupportedOperationException(
            "Preference writes are not needed for this test"
        )
    }
}