package com.example.appnews

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    // Configuración del cliente Supabase (Usando BuildConfig para evitar subir claves a GitHub)
    private val supabase = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY
    ) {
        install(Postgrest)
        defaultSerializer = KotlinXSerializer(Json { ignoreUnknownKeys = true })
    }

    private lateinit var listView: ListView
    private lateinit var progressBar: ProgressBar
    private lateinit var btnNoticias: Button
    private lateinit var btnVideos: Button
    private lateinit var btnRevistas: Button

    // Mantendremos una lista en memoria de las URLs cargadas para gestionar los clics del ListView
    private var currentUrls: List<String> = emptyList()
    // Identificador para saber qué sección está activa. 0 = Noticias, 1 = Videos, 2 = Revistas
    private var currentViewMode = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inicializar vistas
        listView = findViewById(R.id.listView)
        progressBar = findViewById(R.id.progressBar)
        btnNoticias = findViewById(R.id.btnNoticias)
        btnVideos = findViewById(R.id.btnVideos)
        btnRevistas = findViewById(R.id.btnRevistas)

        setupListeners()

        // Por defecto, cargamos la sección de Noticias al abrir la app
        cargarNoticias()
    }

    private fun setupListeners() {
        btnNoticias.setOnClickListener { cargarNoticias() }
        btnVideos.setOnClickListener { cargarVideos() }
        btnRevistas.setOnClickListener { cargarRevistas() }

        // Manejo unificado de clics
        listView.setOnItemClickListener { _, _, position, _ ->
            if (position in currentUrls.indices) {
                val url = currentUrls[position]
                if (url.isNotBlank()) {
                    if (currentViewMode == 1) {
                        mostrarDialogoVideo(url)
                    } else {
                        val esPdf = (currentViewMode == 2)
                        abrirVisor(url, esPdf)
                    }
                }
            }
        }
    }

    private fun cargarNoticias() {
        mostrarLoading(true)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Petición a Supabase usando PostgREST
                val noticias = supabase.from("noticias")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(10)
                    }.decodeList<Noticia>()

                withContext(Dispatchers.Main) {
                    currentUrls = noticias.map { it.url }
                    currentViewMode = 0
                    listView.adapter = NoticiaAdapter(this@MainActivity, noticias)
                    mostrarLoading(false)
                }
            } catch (e: Exception) {
                manejarError(e)
            }
        }
    }

    private fun cargarVideos() {
        mostrarLoading(true)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Se cambió el nombre de la tabla de "videos" a "videos_youtube"
                val videos = supabase.from("videos_youtube")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(10)
                    }.decodeList<VideoYoutube>()

                withContext(Dispatchers.Main) {
                    currentUrls = videos.map { it.url }
                    currentViewMode = 1
                    listView.adapter = VideoAdapter(this@MainActivity, videos)
                    mostrarLoading(false)
                }
            } catch (e: Exception) {
                manejarError(e)
            }
        }
    }

    private fun cargarRevistas() {
        mostrarLoading(true)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val revistas = supabase.from("revistas")
                    .select {
                        order("anio", Order.DESCENDING)
                        order("mes", Order.DESCENDING)
                        limit(10)
                    }.decodeList<Revista>()

                withContext(Dispatchers.Main) {
                    currentUrls = revistas.map { it.url }
                    currentViewMode = 2
                    listView.adapter = RevistaAdapter(this@MainActivity, revistas)
                    mostrarLoading(false)
                }
            } catch (e: Exception) {
                manejarError(e)
            }
        }
    }

    private fun mostrarLoading(isLoading: Boolean) {
        if (isLoading) {
            progressBar.visibility = View.VISIBLE
            listView.visibility = View.GONE
        } else {
            progressBar.visibility = View.GONE
            listView.visibility = View.VISIBLE
        }
    }

    private suspend fun manejarError(e: Exception) {
        withContext(Dispatchers.Main) {
            mostrarLoading(false)
            Toast.makeText(this@MainActivity, "Error al cargar: ${e.message}", Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    private fun abrirVisor(url: String, esPdf: Boolean) {
        val intent = Intent(this, VisorActivity::class.java)
        intent.putExtra("EXTRA_URL", url)
        intent.putExtra("EXTRA_IS_PDF", esPdf)
        startActivity(intent)
    }

    private fun mostrarDialogoVideo(url: String) {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(R.layout.dialog_video)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
            android.view.ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val webViewVideo = dialog.findViewById<android.webkit.WebView>(R.id.webViewVideo)
        val btnOpenYoutube = dialog.findViewById<Button>(R.id.btnOpenYoutube)

        // Configurar WebView
        val settings = webViewVideo.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        webViewVideo.webChromeClient = android.webkit.WebChromeClient()

        // Extraer el ID de youtube de la url (Soporta shorts, /v/, watch?v=, youtu.be, etc)
        var videoId: String? = null
        val pattern = "(?<=watch\\?v=|/videos/|embed\\/|youtu.be\\/|\\/v\\/|\\/e\\/|watch\\?v%3D|watch\\?feature=player_embedded&v=|%2Fvideos%2F|embed%\u200C\u200B2F|youtu.be%2F|%2Fv%2F|shorts\\/)[^#\\&\\?\\n]*"
        val compiledPattern = java.util.regex.Pattern.compile(pattern)
        val matcher = compiledPattern.matcher(url)
        if (matcher.find()) {
            videoId = matcher.group()
        }

        if (videoId != null) {
            val html = """
                <html><body style="margin:0;padding:0;">
                <iframe width="100%" height="100%" src="https://www.youtube.com/embed/$videoId?autoplay=1" frameborder="0" allow="autoplay; encrypted-media" allowfullscreen></iframe>
                </body></html>
            """.trimIndent()
            webViewVideo.loadData(html, "text/html", "utf-8")
        } else {
            Toast.makeText(this, "No se pudo extraer el ID del video", Toast.LENGTH_SHORT).show()
        }

        btnOpenYoutube.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
            dialog.dismiss()
        }

        dialog.show()
    }
}
