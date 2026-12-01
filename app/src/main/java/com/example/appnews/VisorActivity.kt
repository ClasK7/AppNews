package com.example.appnews

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.net.URLEncoder

class VisorActivity : AppCompatActivity() {

    private lateinit var webViewVisor: WebView
    private lateinit var progressBarVisor: ProgressBar
    private lateinit var btnRegresar: ImageButton
    private lateinit var btnAbrirExterno: ImageButton

    private var urlOriginal = ""

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_visor)

        webViewVisor = findViewById(R.id.webViewVisor)
        progressBarVisor = findViewById(R.id.progressBarVisor)
        btnRegresar = findViewById(R.id.btnRegresar)
        btnAbrirExterno = findViewById(R.id.btnAbrirExterno)

        urlOriginal = intent.getStringExtra("EXTRA_URL") ?: ""
        if (urlOriginal.isBlank()) {
            Toast.makeText(this, "URL no válida", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Configuración para el visor
        val isPdf = intent.getBooleanExtra("EXTRA_IS_PDF", false) || urlOriginal.endsWith(".pdf", ignoreCase = true)

        btnRegresar.setOnClickListener {
            finish()
        }

        btnAbrirExterno.setOnClickListener {
            val intentExterno = Intent(Intent.ACTION_VIEW, Uri.parse(urlOriginal))
            startActivity(intentExterno)
        }

        setupWebView()

        if (isPdf) {
            // Android WebView no renderiza PDF nativamente. Se requiere usar Google Docs Viewer o similar.
            try {
                val urlCodificada = URLEncoder.encode(urlOriginal, "UTF-8")
                val urlGoogleDocs = "https://docs.google.com/gview?embedded=true&url=$urlCodificada"
                webViewVisor.loadUrl(urlGoogleDocs)
            } catch (e: Exception) {
                webViewVisor.loadUrl(urlOriginal)
            }
        } else {
            webViewVisor.loadUrl(urlOriginal)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val settings = webViewVisor.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.builtInZoomControls = true
        settings.displayZoomControls = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

        webViewVisor.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                progressBarVisor.visibility = View.GONE
            }
        }

        webViewVisor.webChromeClient = WebChromeClient()
    }
}
