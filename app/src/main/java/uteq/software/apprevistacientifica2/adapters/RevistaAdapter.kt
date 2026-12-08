package uteq.software.apprevistacientifica2.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import uteq.software.apprevistacientifica2.IssuesActivity
import uteq.software.apprevistacientifica2.R
import uteq.software.apprevistacientifica2.models.Revista

class RevistaAdapter(private val datos: List<Revista>) :
    RecyclerView.Adapter<RevistaAdapter.Holder>() {
    class Holder(p: android.view.View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val sigla: TextView = p.findViewById(R.id.sigla)
        val descripcion: TextView = p.findViewById(R.id.descripcion)
        val portada: ImageView = p.findViewById(R.id.portada)
    }
    override fun onCreateViewHolder(p: ViewGroup, t: Int): Holder = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_revista, p, false)
    )
    override fun getItemCount() = datos.size
    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = x.nombre
        h.sigla.text = x.sigla.uppercase()
        h.descripcion.text = HtmlCompat.fromHtml(
            x.descripcion, HtmlCompat.FROM_HTML_MODE_LEGACY
        ).toString()

        Glide.with(h.portada).load(x.portada)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery).into(h.portada)

        h.itemView.setOnClickListener {
            val i = Intent(it.context, IssuesActivity::class.java)
            i.putExtra("journal_id", x.id)
            i.putExtra("titulo", x.nombre)
            i.putExtra("portada", x.portada)
            i.putExtra("subtitulo", "Revista científica · UTEQ")
            it.context.startActivity(i)
        }
    }
}