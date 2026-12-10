package com.consola.pruebaprivada

import android.app.Application
import android.webkit.WebView
import com.norman.webviewup.lib.UpgradeCallback
import com.norman.webviewup.lib.WebViewUpgrade
import com.norman.webviewup.lib.source.UpgradePackageSource

class Aplicacion : Application() {

    override fun onCreate() {
        super.onCreate()
        val proceso = getProcessName()
        proceso0 = proceso
        // Procesos auxiliares de la librería (:sandboxed_processN): no hay que tocar nada.
        if (proceso.contains(":sandboxed_process")) return
        try {
            // Cada proceso con WebView necesita su propia carpeta de datos
            if (proceso.endsWith(":privada")) {
                // Empieza siempre limpio: se borran los datos de la sesión privada anterior antes de crear ningún WebView
                borrarDatosPrivados()
                WebView.setDataDirectorySuffix("privada")
            }
        } catch (e: Throwable) {
            error = "Carpeta de datos: $e"
        }
        try {
            WebViewUpgrade.addUpgradeCallback(object : UpgradeCallback {
                override fun onUpgradeProcess(percent: Float) {}
                override fun onUpgradeComplete() {
                    cambioOk = true
                }

                override fun onUpgradeError(throwable: Throwable) {
                    error = "Cambio de motor: $throwable (${throwable.cause})"
                }
            })
            WebViewUpgrade.upgrade(UpgradePackageSource(this, "com.google.android.webview"))
        } catch (e: Throwable) {
            error = "Cambio de motor: $e"
        }
    }

    private fun borrarDatosPrivados() {
        try {
            val raices = listOfNotNull(dataDir, cacheDir, codeCacheDir)
            for (r in raices) {
                r.listFiles()?.filter { it.name.contains("privada", true) }?.forEach { it.deleteRecursively() }
            }
        } catch (e: Throwable) {
            error = "Borrado: $e"
        }
    }

    companion object {
        var proceso0 = "?"
        var cambioOk = false
        var error: String? = null
    }
}
