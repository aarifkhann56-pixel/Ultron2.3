package com.ultron.ai.engines

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

object NetworkStatus {
    fun report(context: Context): String {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return "Network: Offline"
        val caps = manager.getNetworkCapabilities(network) ?: return "Network: Unknown"
        val wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        val mobile = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        val ethernet = caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        val type = when {
            wifi -> "Wi-Fi"
            mobile -> "Mobile data"
            ethernet -> "Ethernet"
            else -> "Other"
        }
        return "Network: Connected ($type)"
    }
}
