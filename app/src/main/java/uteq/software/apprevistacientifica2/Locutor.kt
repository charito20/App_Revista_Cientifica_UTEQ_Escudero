package uteq.software.apprevistacientifica2

import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import java.util.Locale

/**
 * Lee el resumen en voz alta con el Text-to-Speech del sistema.
 * Si el dispositivo no tiene voz, lo indica con un mensaje.
 */
object Locutor : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var pendiente: String? = null
    private var app: Context? = null
    private var listo = false

    fun hablar(contexto: Context, texto: String) {
        app = contexto.applicationContext
        if (tts == null) {
            pendiente = texto
            Toast.makeText(app, "Preparando la voz…", Toast.LENGTH_SHORT).show()
            tts = TextToSpeech(app, this)
        } else {
            emitir(texto)
        }
    }

    override fun onInit(estado: Int) {
        val t = tts
        if (t == null || estado != TextToSpeech.SUCCESS) {
            pendiente = null
            sinVoz()
            return
        }
        val esEC = Locale.forLanguageTag("es-EC")
        val es = Locale.forLanguageTag("es")
        val def = Locale.getDefault()
        val elegido = when {
            t.isLanguageAvailable(esEC) >= 0 -> esEC
            t.isLanguageAvailable(es) >= 0 -> es
            t.isLanguageAvailable(def) >= 0 -> def
            else -> null
        }
        if (elegido != null) t.language = elegido
        listo = true
        pendiente?.let { emitir(it) }
        pendiente = null
    }

    private fun emitir(texto: String) {
        val t = tts
        if (t == null || !listo) {
            pendiente = texto
            return
        }
        val r = t.speak(texto, TextToSpeech.QUEUE_FLUSH, null, "uteq-resumen")
        if (r == TextToSpeech.ERROR) {
            sinVoz()
        } else {
            Toast.makeText(app, "Leyendo el resumen…", Toast.LENGTH_SHORT).show()
        }
    }

    private fun sinVoz() {
        Toast.makeText(
            app,
            "No hay voz disponible. Instale \"Google Text-to-Speech\" en Ajustes",
            Toast.LENGTH_LONG
        ).show()
    }

    fun detener() {
        tts?.stop()
    }
}
