package io.github.nodolink.asistencia;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.GeolocationPermissions;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Abre la página de asistencia y le da acceso al GPS. Los cambios de la página llegan sin reinstalar. */
public class MainActivity extends Activity {
    private static final String SERVIDOR = "nodo-link.github.io";
    private static final String RUTA = "/talento-humano/";
    private static final String INICIO = "https://" + SERVIDOR + RUTA;
    private static final int PERMISO_UBICACION = 1;

    private WebView web;
    private View sinConexion;
    private boolean huboError;
    private String origenPendiente;
    private GeolocationPermissions.Callback respuestaPendiente;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        web = new WebView(this);
        web.setBackgroundColor(getColorFondo());
        WebSettings ajustes = web.getSettings();
        ajustes.setJavaScriptEnabled(true);
        ajustes.setDomStorageEnabled(true);
        ajustes.setAllowFileAccess(false);
        ajustes.setAllowContentAccess(false);
        web.setWebViewClient(new Navegacion());
        web.setWebChromeClient(new Ubicacion());

        sinConexion = crearAvisoSinConexion();
        FrameLayout raiz = new FrameLayout(this);
        raiz.addView(web);
        raiz.addView(sinConexion);
        setContentView(raiz);
        web.loadUrl(INICIO);
    }

    private int getColorFondo() {
        return Color.rgb(0x0B, 0x13, 0x2B);
    }

    private View crearAvisoSinConexion() {
        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setGravity(Gravity.CENTER);
        caja.setBackgroundColor(getColorFondo());
        caja.setClickable(true);
        TextView texto = new TextView(this);
        texto.setText(R.string.sin_conexion);
        texto.setTextColor(Color.WHITE);
        texto.setTextSize(17);
        texto.setGravity(Gravity.CENTER);
        texto.setPadding(48, 0, 48, 48);
        Button boton = new Button(this);
        boton.setText(R.string.reintentar);
        boton.setOnClickListener(v -> web.loadUrl(INICIO));
        LinearLayout.LayoutParams ancho = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        caja.addView(texto);
        caja.addView(boton, ancho);
        caja.setVisibility(View.GONE);
        return caja;
    }

    private class Navegacion extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView vista, WebResourceRequest pedido) {
            Uri destino = pedido.getUrl();
            String ruta = destino.getPath();
            if ("https".equals(destino.getScheme()) && SERVIDOR.equals(destino.getHost())
                    && ruta != null && ruta.startsWith(RUTA)) {
                return false;
            }
            // El mapa y cualquier otro enlace se abren fuera de la app
            if ("https".equals(destino.getScheme())) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, destino));
                } catch (ActivityNotFoundException ignorado) {
                    // No hay ninguna app para abrirlo
                }
            }
            return true;
        }

        @Override
        public void onPageStarted(WebView vista, String url, android.graphics.Bitmap icono) {
            huboError = false;
        }

        @Override
        public void onReceivedError(WebView vista, WebResourceRequest pedido, WebResourceError error) {
            if (pedido.isForMainFrame()) {
                huboError = true;
                sinConexion.setVisibility(View.VISIBLE);
            }
        }

        @Override
        public void onPageFinished(WebView vista, String url) {
            if (!huboError) sinConexion.setVisibility(View.GONE);
        }
    }

    private class Ubicacion extends WebChromeClient {
        @Override
        public void onGeolocationPermissionsShowPrompt(String origen, GeolocationPermissions.Callback respuesta) {
            if (!SERVIDOR.equals(Uri.parse(origen).getHost())) {
                respuesta.invoke(origen, false, false);
            } else if (tieneUbicacion()) {
                respuesta.invoke(origen, true, false);
            } else {
                origenPendiente = origen;
                respuestaPendiente = respuesta;
                requestPermissions(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION}, PERMISO_UBICACION);
            }
        }
    }

    private boolean tieneUbicacion() {
        return checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int codigo, String[] permisos, int[] resultados) {
        super.onRequestPermissionsResult(codigo, permisos, resultados);
        if (codigo == PERMISO_UBICACION && respuestaPendiente != null) {
            respuestaPendiente.invoke(origenPendiente, tieneUbicacion(), false);
            respuestaPendiente = null;
            origenPendiente = null;
        }
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }
}
