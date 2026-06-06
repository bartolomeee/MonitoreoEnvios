package com.example.monitoreoenvios

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MapFragment : Fragment(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_map, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        loadVehicles()
    }

    private fun loadVehicles() {
        val prefs = requireContext().getSharedPreferences("prefs", 0)
        val token = "Bearer ${prefs.getString("token", "")}"

        val retrofit = Retrofit.Builder()
            .baseUrl("https://demoapp2026.alwaysdata.net/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val api = retrofit.create(ApiService::class.java)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = api.getVehicles(token)
                withContext(Dispatchers.Main) {
                    if (response.success) {
                        for (vehicle in response.data) {
                            addVehicleMarker(vehicle)
                        }
                        if (response.data.isNotEmpty()) {
                            val first = response.data[0]
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(
                                LatLng(first.latitude, first.longitude), 14f
                            ))
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(requireContext(), "Error cargando vehículos", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun addVehicleMarker(vehicle: Vehicle) {
        val color = if (vehicle.status == "green") Color.parseColor("#4CAF50") else Color.parseColor("#F44336")
        val bitmap = createVehicleBitmap(vehicle.plate, vehicle.speed, color)
        val marker = mMap.addMarker(
            MarkerOptions()
                .position(LatLng(vehicle.latitude, vehicle.longitude))
                .icon(BitmapDescriptorFactory.fromBitmap(bitmap))
                .rotation(vehicle.angle)
                .anchor(0.5f, 0.5f)
                .title(vehicle.plate)
                .snippet(vehicle.speed)
        )
    }

    private fun createVehicleBitmap(plate: String, speed: String, color: Int): Bitmap {
        val width = 160
        val height = 200
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Cuerpo del camión
        paint.color = color
        canvas.drawRoundRect(10f, 30f, 150f, 100f, 12f, 12f, paint)

        // Cabina
        paint.color = color
        canvas.drawRoundRect(90f, 10f, 150f, 60f, 8f, 8f, paint)

        // Ventana cabina
        paint.color = Color.WHITE
        paint.alpha = 180
        canvas.drawRoundRect(98f, 16f, 144f, 50f, 4f, 4f, paint)
        paint.alpha = 255

        // Ruedas
        paint.color = Color.DKGRAY
        canvas.drawCircle(35f, 105f, 14f, paint)
        canvas.drawCircle(125f, 105f, 14f, paint)

        // Centro ruedas
        paint.color = Color.LTGRAY
        canvas.drawCircle(35f, 105f, 7f, paint)
        canvas.drawCircle(125f, 105f, 7f, paint)

        // Fondo placa
        paint.color = Color.WHITE
        paint.alpha = 220
        canvas.drawRoundRect(8f, 125f, 152f, 155f, 6f, 6f, paint)
        paint.alpha = 255

        // Texto placa
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        textPaint.color = Color.BLACK
        textPaint.textSize = 22f
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.isFakeBoldText = true
        canvas.drawText(plate, width / 2f, 147f, textPaint)

        // Texto velocidad
        textPaint.textSize = 18f
        textPaint.color = color
        textPaint.isFakeBoldText = false
        canvas.drawText(speed, width / 2f, 178f, textPaint)

        return bitmap
    }
}