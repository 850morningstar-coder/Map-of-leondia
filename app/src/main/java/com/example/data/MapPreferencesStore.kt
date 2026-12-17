package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CustomPin
import com.example.model.MapLayerStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.leonidaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "leonida_map_prefs"
)

data class PersistedMapState(
    val discoveredIds: Set<String> = emptySet(),
    val bookmarkedIds: Set<String> = emptySet(),
    val customPins: List<CustomPin> = emptyList(),
    val mapLayer: MapLayerStyle = MapLayerStyle.SATELLITE,
    val showGrid: Boolean = true,
    val showHighways: Boolean = true,
    val showRegionLabels: Boolean = true,
    val hideDiscovered: Boolean = false
)

class MapPreferencesStore(private val context: Context) {

    private object Keys {
        val DISCOVERED_IDS = stringSetPreferencesKey("discovered_ids")
        val BOOKMARKED_IDS = stringSetPreferencesKey("bookmarked_ids")
        val CUSTOM_PINS = stringSetPreferencesKey("custom_pins_v1")
        val MAP_LAYER = stringPreferencesKey("map_layer")
        val SHOW_GRID = booleanPreferencesKey("show_grid")
        val SHOW_HIGHWAYS = booleanPreferencesKey("show_highways")
        val SHOW_REGION_LABELS = booleanPreferencesKey("show_region_labels")
        val HIDE_DISCOVERED = booleanPreferencesKey("hide_discovered")
    }

    val stateFlow: Flow<PersistedMapState> = context.leonidaDataStore.data.map { prefs ->
        val layerName = prefs[Keys.MAP_LAYER] ?: MapLayerStyle.SATELLITE.name
        val layer = runCatching { MapLayerStyle.valueOf(layerName) }.getOrDefault(MapLayerStyle.SATELLITE)
        val pins = (prefs[Keys.CUSTOM_PINS] ?: emptySet())
            .mapNotNull { deserializePin(it) }
            .sortedByDescending { it.createdAt }

        PersistedMapState(
            discoveredIds = prefs[Keys.DISCOVERED_IDS] ?: emptySet(),
            bookmarkedIds = prefs[Keys.BOOKMARKED_IDS] ?: emptySet(),
            customPins = pins,
            mapLayer = layer,
            showGrid = prefs[Keys.SHOW_GRID] ?: true,
            showHighways = prefs[Keys.SHOW_HIGHWAYS] ?: true,
            showRegionLabels = prefs[Keys.SHOW_REGION_LABELS] ?: true,
            hideDiscovered = prefs[Keys.HIDE_DISCOVERED] ?: false
        )
    }

    suspend fun toggleDiscovered(poiId: String) {
        context.leonidaDataStore.edit { prefs ->
            val current = prefs[Keys.DISCOVERED_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(poiId)) current.remove(poiId)
            prefs[Keys.DISCOVERED_IDS] = current
        }
    }

    suspend fun toggleBookmarked(poiId: String) {
        context.leonidaDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_IDS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(poiId)) current.remove(poiId)
            prefs[Keys.BOOKMARKED_IDS] = current
        }
    }

    suspend fun addCustomPin(pin: CustomPin) {
        context.leonidaDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_PINS]?.toMutableSet() ?: mutableSetOf()
            current.add(serializePin(pin))
            prefs[Keys.CUSTOM_PINS] = current
        }
    }

    suspend fun deleteCustomPin(pinId: String) {
        context.leonidaDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_PINS]?.toMutableSet() ?: mutableSetOf()
            current.removeAll { it.startsWith("$pinId|") }
            prefs[Keys.CUSTOM_PINS] = current
            val discovered = prefs[Keys.DISCOVERED_IDS]?.toMutableSet()
            if (discovered != null && discovered.remove(pinId)) {
                prefs[Keys.DISCOVERED_IDS] = discovered
            }
            val bookmarked = prefs[Keys.BOOKMARKED_IDS]?.toMutableSet()
            if (bookmarked != null && bookmarked.remove(pinId)) {
                prefs[Keys.BOOKMARKED_IDS] = bookmarked
            }
        }
    }

    suspend fun setMapLayer(layer: MapLayerStyle) {
        context.leonidaDataStore.edit { prefs ->
            prefs[Keys.MAP_LAYER] = layer.name
        }
    }

    suspend fun setShowGrid(enabled: Boolean) {
        context.leonidaDataStore.edit { it[Keys.SHOW_GRID] = enabled }
    }

    suspend fun setShowHighways(enabled: Boolean) {
        context.leonidaDataStore.edit { it[Keys.SHOW_HIGHWAYS] = enabled }
    }

    suspend fun setShowRegionLabels(enabled: Boolean) {
        context.leonidaDataStore.edit { it[Keys.SHOW_REGION_LABELS] = enabled }
    }

    suspend fun setHideDiscovered(enabled: Boolean) {
        context.leonidaDataStore.edit { it[Keys.HIDE_DISCOVERED] = enabled }
    }

    private fun serializePin(pin: CustomPin): String {
        val safeName = pin.name.replace("|", " ").replace("\n", " ").trim()
        val safeNote = pin.note.replace("|", " ").replace("\n", " ").trim()
        return "${pin.id}|${pin.x}|${pin.y}|${pin.createdAt}|$safeName|$safeNote"
    }

    private fun deserializePin(raw: String): CustomPin? {
        val parts = raw.split("|", limit = 6)
        if (parts.size < 5) return null
        val x = parts[1].toFloatOrNull() ?: return null
        val y = parts[2].toFloatOrNull() ?: return null
        val createdAt = parts[3].toLongOrNull() ?: 0L
        return CustomPin(
            id = parts[0],
            x = x,
            y = y,
            createdAt = createdAt,
            name = parts[4],
            note = parts.getOrElse(5) { "" }
        )
    }
}
