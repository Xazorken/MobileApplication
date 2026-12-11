package com.tokobangunan.buildcraft.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.tokobangunan.buildcraft.domain.store.GeoPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

/** Lokasi pengguna untuk mencari toko terdekat. Aplikasi tetap berfungsi tanpa izin lokasi. */
interface LocationRepository {
    /** Izin lokasi (presisi atau perkiraan) sudah diberikan. */
    fun hasPermission(): Boolean

    /**
     * Pembaruan lokasi selama di-collect; berhenti (removeLocationUpdates) begitu collector
     * dibatalkan, mis. layar tidak aktif. Kosong bila izin belum diberikan.
     */
    fun locationUpdates(): Flow<GeoPoint>

    /** Alamat singkat untuk ditampilkan; null bila Geocoder tidak tersedia/gagal. */
    suspend fun addressOf(point: GeoPoint): String?
}

/**
 * [LocationRepository] dengan FusedLocationProviderClient (Prompt Fase 6): PRIORITY_BALANCED_POWER_ACCURACY
 * (±100 m, hemat baterai — cukup untuk toko dalam radius km), dibungkus callbackFlow.
 */
class FusedLocationRepository(context: Context) : LocationRepository {

    private val appContext = context.applicationContext
    private val client = LocationServices.getFusedLocationProviderClient(appContext)

    override fun hasPermission(): Boolean =
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any {
            ContextCompat.checkSelfPermission(appContext, it) == PackageManager.PERMISSION_GRANTED
        }

    @SuppressLint("MissingPermission") // dicek lewat hasPermission() sebelum meminta lokasi
    override fun locationUpdates(): Flow<GeoPoint> = callbackFlow {
        if (!hasPermission()) {
            close()
            return@callbackFlow
        }
        // Lokasi terakhir yang masih segar (≤ 2 menit) langsung ditampilkan sambil menunggu GPS.
        runCatching { client.lastLocation.await() }.getOrNull()
            ?.takeIf { System.currentTimeMillis() - it.time < LAST_LOCATION_MAX_AGE_MS }
            ?.let { trySend(GeoPoint(it.latitude, it.longitude, it.accuracy)) }

        val request = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, UPDATE_INTERVAL_MS)
            .setMinUpdateIntervalMillis(MIN_UPDATE_INTERVAL_MS)
            .setMinUpdateDistanceMeters(MIN_UPDATE_DISTANCE_M)
            .build()
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { trySend(GeoPoint(it.latitude, it.longitude, it.accuracy)) }
            }
        }
        client.requestLocationUpdates(request, callback, Looper.getMainLooper())
            .addOnFailureListener { close(it) }
        awaitClose { client.removeLocationUpdates(callback) }
    }

    override suspend fun addressOf(point: GeoPoint): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(appContext, Locale.forLanguageTag("id-ID"))
        val address: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocation(point.latitude, point.longitude, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (cont.isActive) cont.resume(addresses.firstOrNull())
                    }

                    override fun onError(errorMessage: String?) {
                        if (cont.isActive) cont.resume(null)
                    }
                })
            }
        } else {
            withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                runCatching { geocoder.getFromLocation(point.latitude, point.longitude, 1)?.firstOrNull() }.getOrNull()
            }
        }
        return address?.let { shortAddress(it) }
    }

    /** "Jl. KH. Noer Ali, Bekasi" — jalan + kelurahan/kota, bukan alamat lengkap. */
    private fun shortAddress(a: Address): String? {
        val street = a.thoroughfare ?: a.featureName
        val area = a.subLocality ?: a.locality ?: a.subAdminArea
        return listOfNotNull(street, area).distinct().joinToString(", ").ifBlank { null }
    }

    private companion object {
        const val UPDATE_INTERVAL_MS = 30_000L
        const val MIN_UPDATE_INTERVAL_MS = 10_000L
        const val MIN_UPDATE_DISTANCE_M = 50f
        const val LAST_LOCATION_MAX_AGE_MS = 2 * 60_000L
    }
}
