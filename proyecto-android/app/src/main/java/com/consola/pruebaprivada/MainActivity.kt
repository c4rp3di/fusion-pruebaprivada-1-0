package com.consola.pruebaprivada

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val texto = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 17f
            text = "1) Abre la ventana normal 2 veces (debe subir a 2).\n" +
                "2) Abre la privada: debe decir 1 y no 2.\n" +
                "3) Vuelve, cierra la privada y ábrela otra vez: debe decir 1 de nuevo.\n" +
                "Cada ventana indica el motor (Chrome/158) y si hay FALLO."
        }
        val raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 30, 40, 30)
            setBackgroundColor(Color.BLACK)
            addView(texto)
            addView(Button(this@MainActivity).apply {
                text = "Ventana normal"
                setOnClickListener { startActivity(Intent(this@MainActivity, VentanaNormal::class.java)) }
            })
            addView(Button(this@MainActivity).apply {
                text = "Ventana privada"
                setOnClickListener { startActivity(Intent(this@MainActivity, VentanaPrivada::class.java)) }
            })
        }
        setContentView(raiz)
    }
}
