package com.example.rsu_ciudadano.ui.components

import android.graphics.Color
import android.preference.PreferenceManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.rsu_ciudadano.data.model.PuntoCoordenada
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline

@Composable
fun MapaCiudadanoOsm(
    modifier: Modifier = Modifier,
    poligonoZona: List<PuntoCoordenada> = emptyList(),
    rutaRecorrido: List<PuntoCoordenada> = emptyList(),
    ubicacionCiudadano: PuntoCoordenada? = null,
    ubicacionCamion: PuntoCoordenada? = null,
    mostrarMarcadoresInicioFin: Boolean = false
) {
    val contexto = LocalContext.current

    remember {
        val config = Configuration.getInstance()
        config.load(contexto, PreferenceManager.getDefaultSharedPreferences(contexto))
        config.userAgentValue = "RSUCiudadano/1.0"
        true
    }

    val fuenteMapaEsri: OnlineTileSourceBase = remember {
        object : XYTileSource(
            "EsriWorldStreetMap",
            0, 19, 256, ".jpg",
            arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Street_Map/MapServer/tile/")
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String {
                val zoom = MapTileIndex.getZoom(pMapTileIndex)
                val x = MapTileIndex.getX(pMapTileIndex)
                val y = MapTileIndex.getY(pMapTileIndex)
                return "$baseUrl$zoom/$y/$x"
            }
        }
    }

    val mapView = remember {
        MapView(contexto).apply {
            setTileSource(fuenteMapaEsri)
            setMultiTouchControls(true)
            controller.setZoom(15.5)
            controller.setCenter(GeoPoint(-6.7625, -79.8444))
        }
    }

    DisposableEffect(Unit) {
        onDispose { mapView.onDetach() }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { mapa ->
            mapa.overlays.clear()
            var puntoFoco: GeoPoint? = null

            // 1. Dibujar polígono de la zona si existe
            if (poligonoZona.size >= 3) {
                val puntosPoligono = poligonoZona.map { GeoPoint(it.latitud, it.longitud) }
                val poligono = Polygon().apply {
                    points = puntosPoligono
                    fillPaint.color = Color.argb(45, 13, 110, 253)
                    outlinePaint.color = Color.parseColor("#0D6EFD")
                    outlinePaint.strokeWidth = 6f
                }
                mapa.overlays.add(poligono)
                puntoFoco = puntosPoligono.first()
            }

            // 2. Dibujar ruta recorrida del camión
            if (rutaRecorrido.isNotEmpty()) {
                val puntosRuta = rutaRecorrido.map { GeoPoint(it.latitud, it.longitud) }
                val linea = Polyline().apply {
                    setPoints(puntosRuta)
                    outlinePaint.color = Color.parseColor("#0D6EFD")
                    outlinePaint.strokeWidth = 10f
                }
                mapa.overlays.add(linea)
                puntoFoco = puntosRuta.last()

                if (mostrarMarcadoresInicioFin) {
                    mapa.overlays.add(Marker(mapa).apply {
                        position = puntosRuta.first()
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = "Inicio del recorrido"
                    })
                    if (puntosRuta.size > 1) {
                        mapa.overlays.add(Marker(mapa).apply {
                            position = puntosRuta.last()
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            title = "Fin del recorrido"
                        })
                    }
                }
            }

            // 3. Ubicación del ciudadano
            if (ubicacionCiudadano != null) {
                val gpCiudadano = GeoPoint(ubicacionCiudadano.latitud, ubicacionCiudadano.longitud)
                mapa.overlays.add(Marker(mapa).apply {
                    position = gpCiudadano
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "Tu ubicación"
                })
                if (puntoFoco == null) puntoFoco = gpCiudadano
            }

            // 4. Ubicación en tiempo real del camión recolector
            if (ubicacionCamion != null) {
                val gpCamion = GeoPoint(ubicacionCamion.latitud, ubicacionCamion.longitud)
                mapa.overlays.add(Marker(mapa).apply {
                    position = gpCamion
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "Camión recolector"
                })
                puntoFoco = gpCamion
            }

            if (puntoFoco != null) {
                mapa.controller.animateTo(puntoFoco)
            }

            mapa.invalidate()
        }
    )
}