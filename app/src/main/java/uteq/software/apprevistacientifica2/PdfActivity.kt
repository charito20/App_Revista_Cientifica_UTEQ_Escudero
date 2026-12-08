package uteq.software.apprevistacientifica2

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.ext.SdkExtensions
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.pdf.viewer.fragment.PdfViewerFragment
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/**
 * Visor de PDF dentro de la app (androidx.pdf).
 * El archivo vive en la caché interna: nunca aparece en "Descargas"
 * ni genera notificación del sistema.
 */
class PdfActivity : AppCompatActivity() {

    private lateinit var urlOriginal: String

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        urlOriginal = intent.getStringExtra("url").orEmpty()
        Log.i(TAG, "url_recibida=$urlOriginal")
        if (!Enlaces.seguro(urlOriginal)) {
            Toast.makeText(this, "Enlace PDF no válido", Toast.LENGTH_SHORT).show()
            finish(); return
        }
        setContentView(R.layout.activity_pdf)

        if (!soportaVisor()) {
            fallo("El dispositivo no soporta el visor interno (extensión de SDK < 13)")
            return
        }
        cargar()
    }

    private fun soportaVisor(): Boolean = runCatching {
        Build.VERSION.SDK_INT >= 31 &&
            SdkExtensions.getExtensionVersion(Build.VERSION_CODES.S) >= 13
    }.getOrDefault(false)

    /** OJS sirve el PDF en /article/download/... ; la vista previa viene de /article/view/... */
    private fun candidatas(): List<String> {
        val v = urlOriginal
        val out = mutableListOf<String>()
        if (v.contains("/article/view/")) out += v.replace("/article/view/", "/article/download/")
        out += (if (v.contains("?")) "&" else "?") + "download=1"
        out += v
        return out.distinct()
    }

    private fun cargar() {
        mostrarCargando("Cargando PDF…")
        val carpeta = File(cacheDir, "pdfs").apply { mkdirs() }
        val archivo = File(carpeta, "doc_${urlOriginal.hashCode()}.pdf")
        thread(name = "descarga-pdf") {
            var motivo = ""
            var ok = archivo.exists() && archivo.length() > 0 && esPdf(archivo)
            Log.i(TAG, "cache_previa=$ok bytes=${archivo.length()}")
            if (!ok) {
                val errores = mutableListOf<String>()
                for (u in candidatas()) {
                    val r = descargar(u, archivo)
                    Log.i(TAG, "intento $u -> $r")
                    if (r == null && esPdf(archivo)) { ok = true; break }
                    errores += r ?: "no es PDF"
                }
                if (!ok) motivo = errores.joinToString(" | ").take(300)
            }
            val resultado = ok
            val detalle = motivo
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (resultado) mostrar(archivo) else fallo(detalle)
            }
        }
    }

    /** Devuelve null si todo salió bien, o el motivo del fallo. */
    private fun descargar(url: String, destino: File): String? = try {
        val con = URL(url).openConnection() as HttpURLConnection
        con.connectTimeout = 15000
        con.readTimeout = 45000
        con.instanceFollowRedirects = true
        con.setRequestProperty("User-Agent",
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36")
        con.setRequestProperty("Accept", "application/pdf,text/html;q=0.9,*/*;q=0.8")
        con.connect()
        val codigo = con.responseCode
        var motivo: String? = null
        if (codigo in 200..299) {
            val tmp = File(destino.path + ".tmp")
            con.inputStream.use { e -> tmp.outputStream().use { s -> e.copyTo(s) } }
            if (tmp.length() > 100) {
                destino.delete()
                if (!tmp.renameTo(destino)) { tmp.copyTo(destino, overwrite = true); tmp.delete() }
            } else {
                tmp.delete()
                motivo = "respuesta vacía"
            }
        } else {
            motivo = "HTTP $codigo"
        }
        con.disconnect()
        motivo
    } catch (e: Exception) {
        Log.e(TAG, "descarga error: ${e.javaClass.simpleName}: ${e.message}")
        "${e.javaClass.simpleName}: ${e.message}"
    }

    private fun esPdf(f: File): Boolean = try {
        f.length() > 4 && f.inputStream().use { s ->
            val b = ByteArray(4)
            val n = s.read(b)
            n == 4 && String(b, Charsets.ISO_8859_1) == "%PDF"
        }
    } catch (e: Exception) { false }

    private fun mostrarCargando(texto: String) {
        val c = findViewById<View>(R.id.cargando)
        c.visibility = View.VISIBLE
        (c as? LinearLayout)?.getChildAt(0)?.visibility = View.VISIBLE
        findViewById<TextView>(R.id.aviso).text = texto
    }

    private fun mostrar(archivo: File) {
        try {
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", archivo)
            Log.i(TAG, "uri=$uri tamaño=${archivo.length()}")
            findViewById<View>(R.id.cargando).visibility = View.GONE
            val fragmento = PdfViewerFragment()
            fragmento.documentUri = uri
            supportFragmentManager.beginTransaction()
                .replace(R.id.contenedor_pdf, fragmento)
                .commitAllowingStateLoss()
        } catch (e: Exception) {
            Log.e(TAG, "visor error: ${e.javaClass.simpleName}: ${e.message}")
            fallo("Visor: ${e.javaClass.simpleName}: ${e.message}")
        }
    }

    private fun fallo(detalle: String) {
        Log.e(TAG, "FALLO: $detalle")
        val c = findViewById<View>(R.id.cargando)
        c.visibility = View.VISIBLE
        (c as? LinearLayout)?.getChildAt(0)?.visibility = View.GONE
        findViewById<TextView>(R.id.aviso).text = "No se pudo cargar el PDF"
        AlertDialog.Builder(this)
            .setTitle("No se pudo abrir el PDF")
            .setMessage(if (detalle.isBlank()) "Error desconocido." else "Detalle: $detalle")
            .setPositiveButton("Reintentar") { _, _ -> cargar() }
            .setNegativeButton("Abrir en el navegador") { _, _ ->
                abrirEnNavegador(); finish()
            }
            .setNeutralButton("Cerrar") { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    private fun abrirEnNavegador() {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(urlOriginal))) }
    }

    companion object { private const val TAG = "VisorPdf" }
}
