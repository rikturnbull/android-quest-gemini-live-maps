package uk.co.controlz.live.views


import android.content.Context
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import androidx.lifecycle.*
import androidx.lifecycle.setViewTreeLifecycleOwner
import com.meta.spatial.core.Entity
import com.meta.spatial.core.Pose
import com.meta.spatial.core.Quaternion
import com.meta.spatial.core.Vector2
import com.meta.spatial.core.Vector3
import com.meta.spatial.toolkit.DpDisplayOptions
import com.meta.spatial.toolkit.Grabbable
import com.meta.spatial.toolkit.LayoutXMLPanelRegistration
import com.meta.spatial.toolkit.Named
import com.meta.spatial.toolkit.PanelDimensions
import com.meta.spatial.toolkit.PanelRegistration
import com.meta.spatial.toolkit.Transform
import com.meta.spatial.toolkit.UIPanelSettings
import com.meta.spatial.toolkit.createPanelEntity
import uk.co.controlz.live.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.bindgen.Value
import uk.co.controlz.live.events.EventManager
import uk.co.controlz.live.events.FunctionCallEvent
import uk.co.controlz.live.events.FunctionResponseEvent
import uk.co.controlz.live.gemini.data.FunctionResponse
import androidx.lifecycle.Lifecycle
import com.mapbox.common.MapboxOptions
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.search.autocomplete.PlaceAutocomplete
import com.meta.spatial.toolkit.Visible
import kotlin.collections.first
import kotlin.collections.isNotEmpty
import kotlin.collections.orEmpty
import com.mapbox.maps.plugin.animation.flyTo
import uk.co.controlz.live.BuildConfig
import uk.co.controlz.live.events.SwipeBackEvent
import uk.co.controlz.live.events.SwipeForwardEvent

class MapboxView(
    context: Context,
    rootView: View,
    entity: Entity
) {
    class CustomLifecycleOwner : LifecycleOwner {
        private val lifecycleRegistry = LifecycleRegistry(this)

        override val lifecycle: Lifecycle
            get() = lifecycleRegistry

        fun handleLifecycleEvent(event: Lifecycle.Event) {
            lifecycleRegistry.handleLifecycleEvent(event)
        }
    }

    private val activityScope = CoroutineScope(Dispatchers.Main)

    private lateinit var mapView: MapView
    private lateinit var placeAutocomplete: PlaceAutocomplete

    init {
        val customLifecycleOwner = CustomLifecycleOwner()
        rootView.setViewTreeLifecycleOwner(customLifecycleOwner)
        rootView.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            override fun onViewAttachedToWindow(v: View) {
                customLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
                customLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_START)
                customLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)

                // 53.48093163815143, -2.236839184270495
                MapboxOptions.accessToken = BuildConfig.MAPBOX_ACCESS_TOKEN
                mapView = MapView(context)
                mapView.mapboxMap.loadStyle(Style.SATELLITE_STREETS) { style ->
                    mapView.mapboxMap.setCamera(
                        CameraOptions.Builder()
                            .center(Point.fromLngLat(-2.23, 53.4))
                            .pitch(0.0)
                            .zoom(18.0)
                            .bearing(0.0)
                            .build()
                    )
                    style.setStyleImportConfigProperty(
                        "basemap",
                        "show3dObjects",
                        Value.valueOf(true)
                    )
                }

                val mapboxLayout = rootView.findViewById<LinearLayout>(R.id.mapbox_layout)
                mapboxLayout.addView(mapView)

                activityScope.launch {
                    placeAutocomplete = PlaceAutocomplete.create(locationProvider = null)
                    Log.i("MapboxView", "PlaceAutocomplete created, thread: ${Thread.currentThread().name}")
                    EventManager.subscribeTo<FunctionCallEvent>().collect { event ->
                        entity.setComponent(Visible(true))
                        moveTo(mapView, placeAutocomplete, event.id, event.arguments["place"] as String)
                    }
                }

                activityScope.launch {
                    EventManager.subscribeTo<SwipeForwardEvent>().collect { event ->
                        if(event.isActive) {
                            val currentZoom = mapView.mapboxMap.cameraState.zoom
                            val zoomInAmount = 1.0

                            // Create new camera options with the increased zoom
                            val newCameraOptions = CameraOptions.Builder()
                                .zoom(currentZoom + zoomInAmount)
                                .build()

                            // Animate the camera to the new zoom level
                            mapView.mapboxMap.flyTo(newCameraOptions)                        }
                    }
                }

                activityScope.launch {
                    EventManager.subscribeTo<SwipeBackEvent>().collect { event ->
                        if(event.isActive) {
                            val currentZoom = mapView.mapboxMap.cameraState.zoom
                            val zoomInAmount = -1.0

                            // Create new camera options with the increased zoom
                            val newCameraOptions = CameraOptions.Builder()
                                .zoom(currentZoom + zoomInAmount)
                                .build()

                            // Animate the camera to the new zoom level
                            mapView.mapboxMap.flyTo(newCameraOptions)                        }
                    }
                }
            }

            override fun onViewDetachedFromWindow(v: View) {
                val mapboxLayout = rootView.findViewById<LinearLayout>(R.id.mapbox_layout)
                mapboxLayout.removeView(mapView)

                customLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
                customLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
                customLifecycleOwner.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            }
        })
    }

    companion object {
        private const val SCALE_FACTOR = 1.6f
        fun createPanelEntity() {
            Entity.createPanelEntity(
                R.layout.mapbox_view,
//                Transform(Pose(Vector3(-2f, 0f, -1.0f), Quaternion(90f, 0f, 0f))),
                Transform(Pose(Vector3(0f, 1f, -1.0f), Quaternion(0f, 180f, 0f))),
                PanelDimensions(Vector2(1f * SCALE_FACTOR, 1f * SCALE_FACTOR)),
                Grabbable(true),
                Visible(true),
                Named("MapboxView")
            )
        }

        fun registerPanel(context: Context): PanelRegistration
        {
            return LayoutXMLPanelRegistration(
                R.layout.mapbox_view,
                { _ -> R.layout.mapbox_view },
                { _ -> UIPanelSettings(
                    display = DpDisplayOptions(500f*SCALE_FACTOR,500f*SCALE_FACTOR)
                )
                },
                panelSetupWithRootView = { rootView, panel, entity ->
                    MapboxView(context, rootView, entity)
                }
            )
        }

        suspend fun moveTo(mapView: MapView, placeAutocomplete: PlaceAutocomplete, functionCallId: String?, place: String)
        {
            val response = placeAutocomplete.suggestions(query = place)
            if (response.isValue) {
                val suggestions = response.value.orEmpty()

                if (suggestions.isNotEmpty()) {
                    val result = placeAutocomplete.select(suggestions.first())
                    Log.i("MapboxView", "Selected: result, thread: ${Thread.currentThread().name}")
                    result.onValue { selectedResult ->
                        Log.i("MapboxView", "Selected: ${selectedResult.name} at ${selectedResult.coordinate}, thread: ${Thread.currentThread().name}")
                        val cameraOptions = CameraOptions.Builder()
                            .center(Point.fromLngLat(selectedResult.coordinate.longitude(), selectedResult.coordinate.latitude()))
                            .pitch(0.0)
                            .bearing(0.0)
                            .build()

                        mapView.mapboxMap.flyTo(cameraOptions,  animationOptions = MapAnimationOptions.Builder().duration(5000L).build())

                        EventManager.publish(FunctionResponseEvent(
                            FunctionResponse(
                                id = functionCallId ?: "",
                                name = "move_to",
                                response = mapOf<String, Any>("success" to true)//, "location" to selectedResult.name)
                            )
                        ))
                    }
                    result.onError { error ->
                        EventManager.publish(FunctionResponseEvent(
                            FunctionResponse(
                                id = functionCallId ?: "",
                                name = "move_to",
                                response = mapOf<String, Any>("success" to false, "error" to (error.message ?: "Unknown error"))
                            )
                        ))
                    }
                } else {
                    EventManager.publish(FunctionResponseEvent(
                        FunctionResponse(
                            id = functionCallId ?: "",
                            name = "move_to",
                            response = mapOf<String, Any>("success" to false, "error" to "No results found")
                        )
                    ))
                }
            } else {
                EventManager.publish(FunctionResponseEvent(
                    FunctionResponse(
                        id = functionCallId ?: "",
                        name = "move_to",
                        response = mapOf<String, Any>("success" to false, "error" to response.error.toString())
                    )
                ))
            }
        }
    }
}