package com.example.net

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import java.util.Locale

object CountryDetector {

    /**
     * Detects the player's 2-letter ISO country code using least-privilege sources:
     * 1. Coarse device location (if permission already granted) via Geocoder.
     * 2. Mobile network / SIM country ISO (zero permission).
     * 3. Device Locale country (zero permission).
     */
    @Suppress("DEPRECATION")
    fun detectCountryCode(context: Context): String {
        // 1. Optional coarse location check
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasCoarse) {
            runCatching {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                val loc = lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                if (loc != null && Geocoder.isPresent()) {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val addresses = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                    val code = addresses?.firstOrNull()?.countryCode?.trim()?.uppercase()
                    if (!code.isNullOrBlank() && code.length == 2) return code
                }
            }
        }

        // 2. Network / SIM country ISO
        runCatching {
            val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
            val net = tm?.networkCountryIso?.trim()?.uppercase()
            if (!net.isNullOrBlank() && net.length == 2) return net
            val sim = tm?.simCountryIso?.trim()?.uppercase()
            if (!sim.isNullOrBlank() && sim.length == 2) return sim
        }

        // 3. System Locale country
        val locCountry = Locale.getDefault().country.trim().uppercase()
        return if (locCountry.length == 2) locCountry else "UN"
    }

    fun countryDisplayName(code: String): String {
        val clean = code.trim().uppercase()
        if (clean.length != 2 || clean == "UN") return "International"
        return Locale("", clean).getDisplayCountry(Locale.getDefault()).ifBlank { clean }
    }
}
