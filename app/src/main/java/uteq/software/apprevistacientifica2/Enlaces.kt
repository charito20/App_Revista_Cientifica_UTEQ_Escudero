package uteq.software.apprevistacientifica2

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.widget.Toast

object Enlaces {
    fun seguro(url: String): Boolean = runCatching {
        val u = Uri.parse(url)
        u.scheme.equals("https", true) &&
            u.host.equals("revistas.uteq.edu.ec", true)
    }.getOrDefault(false)

    fun descargar(c: Context, vista: String) {
        if (!seguro(vista)) {
            Toast.makeText(c, "Enlace PDF no válido", Toast.LENGTH_SHORT).show()
            return
        }
        val url = vista.replace("/article/view/", "/article/download/")
        try {
            val solicitud = DownloadManager.Request(Uri.parse(url))
                .setTitle("Artículo UTEQ")
                .setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(c, Environment.DIRECTORY_DOWNLOADS,
                    "articulo_${System.currentTimeMillis()}.pdf")
            val dm = c.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(solicitud)
            Toast.makeText(c, "Descarga iniciada", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(c, "No se pudo descargar", Toast.LENGTH_LONG).show()
        }
    }
}
