package uteq.software.apprevistacientifica2

import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.card.MaterialCardView

/**
 * Monta la pantalla compartida: enlace de regreso, tarjeta de portada (hero),
 * encabezado de la sección, línea de estado y la lista.
 *
 * - [regresarA]: texto del enlace "← Regresar a X" (null = pantalla principal).
 * - [portada] / [subtitulo]: datos de la tarjeta héroe (null = no se muestra).
 */
fun AppCompatActivity.configurarLista(
    titulo: String,
    adaptador: RecyclerView.Adapter<*>,
    regresarA: String? = null,
    portada: String? = null,
    subtitulo: String? = null,
    recargar: () -> Unit
) {
    setContentView(R.layout.activity_lista)

    findViewById<TextView>(R.id.encabezado).text = titulo
    findViewById<TextView>(R.id.estado).setOnClickListener { recargar() }

    val enlace = findViewById<TextView>(R.id.regresar)
    if (regresarA.isNullOrBlank()) {
        enlace.visibility = android.view.View.GONE
    } else {
        enlace.text = "Regresar a $regresarA"
        enlace.visibility = android.view.View.VISIBLE
        enlace.setOnClickListener { finish() }
    }

    val hero = findViewById<MaterialCardView>(R.id.hero_tarjeta)
    val tituloHero = intent.getStringExtra("titulo")
    if (portada.isNullOrBlank() && tituloHero.isNullOrBlank()) {
        hero.visibility = android.view.View.GONE
    } else {
        hero.visibility = android.view.View.VISIBLE
        findViewById<TextView>(R.id.hero_titulo).text = tituloHero.orEmpty()
        findViewById<TextView>(R.id.hero_subtitulo).text = subtitulo.orEmpty()
        val imagen = findViewById<ImageView>(R.id.hero_portada)
        if (portada.isNullOrBlank()) {
            imagen.visibility = android.view.View.GONE
        } else {
            Glide.with(imagen).load(portada)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery).into(imagen)
        }
    }

    findViewById<RecyclerView>(R.id.lista).apply {
        layoutManager = LinearLayoutManager(this@configurarLista)
        adapter = adaptador
    }
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.raiz)) { v, w ->
        val i = w.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(i.left, i.top, i.right, i.bottom)
        w
    }
}
