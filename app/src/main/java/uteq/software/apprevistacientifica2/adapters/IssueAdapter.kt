package uteq.software.apprevistacientifica2.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import uteq.software.apprevistacientifica2.PubsActivity
import uteq.software.apprevistacientifica2.R
import uteq.software.apprevistacientifica2.models.Issue

class IssueAdapter(private val datos: List<Issue>) :
    RecyclerView.Adapter<IssueAdapter.Holder>() {
    class Holder(p: android.view.View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val meta: TextView = p.findViewById(R.id.meta)
        val fecha: TextView = p.findViewById(R.id.fecha)
        val doi: TextView = p.findViewById(R.id.doi)
        val portada: ImageView = p.findViewById(R.id.portada)
    }
    override fun onCreateViewHolder(p: ViewGroup, t: Int) = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_issue, p, false)
    )
    override fun getItemCount() = datos.size
    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = x.titulo
        h.meta.text = "Vol. ${x.volumen} · Núm. ${x.numero} · ${x.anio}"
        h.fecha.text = x.fecha
        h.doi.text = x.doi
        Glide.with(h.portada).load(x.portada)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery).into(h.portada)
        h.itemView.setOnClickListener {
            val i = Intent(it.context, PubsActivity::class.java)
            i.putExtra("issue_id", x.id)
            i.putExtra("titulo", x.titulo)
            i.putExtra("portada", x.portada)
            i.putExtra("subtitulo", "Vol. ${x.volumen} · Núm. ${x.numero} · ${x.anio}")
            it.context.startActivity(i)
        }
    }
}