package com.consola.pruebaprivada

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Muestra el estado y una página que cuenta cuántas veces se ha abierto (localStorage y cookie).
 * Si los datos están aislados, la ventana privada empieza siempre en 1 y la normal sigue subiendo.
 */
abstract class VentanaBase : Activity() {

    abstract val esPrivada: Boolean

    private lateinit var informe: TextView
    private var web: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        informe = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 17f
        }
        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 30, 40, 30)
            setBackgroundColor(Color.BLACK)
            addView(informe)
        }
        setContentView(raiz)
        anotar((if (esPrivada) "VENTANA PRIVADA" else "VENTANA NORMAL") + "  (proceso ${Aplicacion.proceso0})")
        anotar("Cambio de motor: " + (if (Aplicacion.cambioOk) "aplicado" else "NO aplicado"))
        Aplicacion.error?.let { anotar("FALLO: $it") }
        try {
            val w = WebView(this)
            web = w
            w.settings.javaScriptEnabled = true
            w.settings.domStorageEnabled = true
            CookieManager.getInstance().setAcceptCookie(true)
            w.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    view.evaluateJavascript("navigator.userAgent.match(/Chrome\\/[0-9.]+/)[0]") { anotar("Motor: $it") }
                }

                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    anotar("FALLO: el proceso que dibuja la página se ha cerrado")
                    return true
                }
            }
            raiz.addView(w, LinearLayout.LayoutParams(-1, 0, 1f))
            w.loadDataWithBaseURL(
                "https://prueba.local/",
                "<body style='font-size:34px;background:#eef'><p id=t></p><script>" +
                    "var n=(parseInt(localStorage.getItem('n'))||0)+1;localStorage.setItem('n',n);" +
                    "var c=(parseInt((document.cookie.match(/c=(\\d+)/)||[])[1])||0)+1;" +
                    "document.cookie='c='+c+';max-age=86400;path=/';" +
                    "t.textContent='Aperturas: almacenamiento='+n+', cookie='+c;</script></body>",
                "text/html", "utf-8", null
            )
        } catch (e: Throwable) {
            anotar("FALLO al crear el WebView: $e (${e.cause})")
        }
    }

    private fun anotar(t: String) {
        informe.append(t + "\n")
    }

    override fun onDestroy() {
        if (esPrivada) {
            // Al cerrar la ventana privada se borra todo y se acaba el proceso
            try {
                CookieManager.getInstance().removeAllCookies(null)
                CookieManager.getInstance().flush()
                WebStorage.getInstance().deleteAllData()
            } catch (e: Throwable) {
            }
            web?.destroy()
            android.os.Process.killProcess(android.os.Process.myPid())
        }
        super.onDestroy()
    }
}

class VentanaNormal : VentanaBase() {
    override val esPrivada = false
}

class VentanaPrivada : VentanaBase() {
    override val esPrivada = true
}
