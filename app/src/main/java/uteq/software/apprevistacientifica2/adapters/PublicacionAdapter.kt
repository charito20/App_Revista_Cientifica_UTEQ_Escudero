package uteq.software.apprevistacientifica2.adapters

import android.app.AlertDialog
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import uteq.software.apprevistacientifica2.HtmlActivity
import uteq.software.apprevistacientifica2.Locutor
import uteq.software.apprevistacientifica2.PdfActivity
import uteq.software.apprevistacientifica2.R
import uteq.software.apprevistacientifica2.models.Publicacion

class PublicacionAdapter(private val datos: List<Publicacion>) :
    RecyclerView.Adapter<PublicacionAdapter.Holder>() {
    class Holder(p: android.view.View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val seccion: TextView = p.findViewById(R.id.seccion)
        val autores: TextView = p.findViewById(R.id.autores)
        val fecha: TextView = p.findViewById(R.id.fecha)
        val doi: TextView = p.findViewById(R.id.doi)
        val pdf: MaterialButton = p.findViewById(R.id.pdf)
        val html: MaterialButton = p.findViewById(R.id.html)
        val resumen: MaterialButton = p.findViewById(R.id.resumen)
    }
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_pub, p, false)
    )
    override fun getItemCount() = datos.size
    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = x.titulo
        h.seccion.text = x.seccion
        h.autores.text = x.autores
        h.fecha.text = x.fecha
        h.doi.text = x.doi
        h.pdf.isEnabled = x.pdf.isNotBlank()
        h.html.isEnabled = x.html.isNotBlank()

        // PDF: se muestra en pantalla dentro de la app (sin ir a "Descargas")
        h.pdf.setOnClickListener {
            val i = Intent(it.context, PdfActivity::class.java)
            i.putExtra("url", x.pdf)
            it.context.startActivity(i)
        }
        h.html.setOnClickListener {
            val i = Intent(it.context, HtmlActivity::class.java)
            i.putExtra("url", x.html)
            it.context.startActivity(i)
        }
        // Resumen: diálogo con opción de escucharlo en voz alta
        h.resumen.setOnClickListener { v ->
            mostrarResumen(v.context, x.titulo, x.resumen)
        }
        h.itemView.setOnClickListener { v ->
            mostrarResumen(v.context, x.titulo, x.resumen)
        }
    }

    private fun mostrarResumen(ctx: android.content.Context, titulo: String, resumen: String) {
        val texto = if (resumen.isBlank()) "Este artículo no tiene resumen disponible."
        else HtmlCompat.fromHtml(resumen, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
        AlertDialog.Builder(ctx)
            .setTitle("Resumen del artículo")
            .setMessage(if (titulo.isBlank()) texto else "$titulo\n\n$texto")
            .setPositiveButton("Escuchar") { _, _ -> Locutor.hablar(ctx, texto) }
            .setNegativeButton("Cerrar") { _, _ -> Locutor.detener() }
            .setOnCancelListener { Locutor.detener() }
            .show()
    }
}
