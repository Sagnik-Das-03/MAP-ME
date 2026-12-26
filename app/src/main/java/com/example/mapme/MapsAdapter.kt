package com.example.mapme

import android.content.Context
import android.content.res.Configuration
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mapme.databinding.ItemUserMapBinding
import com.example.mapme.model.UserMap
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.MarkerOptions
import kotlin.math.PI
import kotlin.math.ln
import kotlin.math.log2
import kotlin.math.tan

private const val MAX_FIT_ZOOM = 14.0

class MapsAdapter(private val context: Context, private val userMaps: List<UserMap>, private val onClickListener: OnClickListener) : RecyclerView.Adapter<MapsAdapter.ViewHolder>() {

    interface OnClickListener {
        fun onItemClick(position: Int)

        fun onItemLongClick(position: Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemUserMapBinding.inflate(LayoutInflater.from(context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(userMaps[position])

    override fun getItemCount(): Int = userMaps.size

    override fun onViewRecycled(holder: ViewHolder) = holder.clear()

    inner class ViewHolder(private val binding: ItemUserMapBinding) : RecyclerView.ViewHolder(binding.root) {
        private var preview: GoogleMap? = null
        private var userMap: UserMap? = null

        init {
            // The preview is a still picture of the map, so touches go to the card above it
            binding.mapPreview.onCreate(null)
            binding.mapPreview.getMapAsync { map ->
                map.uiSettings.isMapToolbarEnabled = false
                val night = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                if (night == Configuration.UI_MODE_NIGHT_YES) {
                    map.setMapStyle(MapStyleOptions.loadRawResourceStyle(context, R.raw.map_night))
                }
                preview = map
                showPreview()
            }
            binding.touchArea.setOnClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) onClickListener.onItemClick(adapterPosition)
            }
            binding.touchArea.setOnLongClickListener {
                if (adapterPosition != RecyclerView.NO_POSITION) onClickListener.onItemLongClick(adapterPosition)
                true
            }
        }

        fun bind(userMap: UserMap) {
            this.userMap = userMap
            val places = userMap.places.filterNotNull()
            binding.tvMapTitle.text = userMap.title
            binding.tvCount.text = context.resources.getQuantityString(R.plurals.places, places.size, places.size)
            binding.tvPlaces.text = places.joinToString(", ") { it.title }
            binding.touchArea.contentDescription = "${userMap.title}, ${binding.tvCount.text}"
            showPreview()
        }

        fun clear() {
            userMap = null
            preview?.clear()
            preview?.mapType = GoogleMap.MAP_TYPE_NONE
        }

        private fun showPreview() {
            val map = preview ?: return
            val places = userMap?.places?.filterNotNull() ?: return
            map.clear()
            map.mapType = GoogleMap.MAP_TYPE_NORMAL
            places.forEach { place ->
                map.addMarker(
                    MarkerOptions()
                        .position(LatLng(place.latitude, place.longitude))
                        .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_CYAN))
                )
            }
            // Leaves room around the pins, which stand about 40 dp above their place
            map.showPlaces(userMap, context.resources.configuration.screenWidthDp - 120f, 70f)
        }
    }
}

/**
 * Moves the camera so every place of [userMap] fits in an area of the given size, in dp.
 * The zoom is worked out here because small still previews can't fit bounds themselves.
 */
fun GoogleMap.showPlaces(userMap: UserMap?, width: Float, height: Float) {
    val points = userMap?.places.orEmpty().filterNotNull().map { LatLng(it.latitude, it.longitude) }
    if (points.isEmpty()) return
    val bounds = LatLngBounds.builder().apply { points.forEach { include(it) } }.build()
    val east = bounds.northeast.longitude
    val west = bounds.southwest.longitude
    val across = (if (east >= west) east - west else east - west + 360) / 360
    val down = mercator(bounds.northeast.latitude) - mercator(bounds.southwest.latitude)
    // The whole world is 256 dp wide at zoom 0 and doubles with every step
    val zoom = minOf(log2(width / (256 * across)), log2(height / (256 * down)), MAX_FIT_ZOOM)
    moveCamera(CameraUpdateFactory.newLatLngZoom(bounds.center, maxOf(zoom, 0.0).toFloat()))
}

/** Height of a latitude on the map, as a share of the whole world */
private fun mercator(latitude: Double) = ln(tan(PI / 4 + Math.toRadians(latitude) / 2)) / (2 * PI)
