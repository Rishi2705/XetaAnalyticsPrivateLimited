package com.example.xetaanalyticsprivatelimited

import android.opengl.GLSurfaceView
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.ar.core.*
import com.google.ar.core.exceptions.*
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class ARActivity : AppCompatActivity(), GLSurfaceView.Renderer {

    private lateinit var instructionsText: TextView
    private lateinit var surfaceView: GLSurfaceView
    private var drillName: String = ""
    private var arSession: Session? = null
    private var isARInitialized = false
    private var userRequestedInstall = true

    companion object {
        private const val TAG = "ARActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_aractivity)

        drillName = intent.getStringExtra("DRILL_NAME") ?: "Unknown Drill"

        initViews()


        checkArAvailability()
    }

    private fun initViews() {
        instructionsText = findViewById(R.id.instructionsText)
        surfaceView = findViewById(R.id.surfaceView)

        instructionsText.text = "Checking AR compatibility for $drillName..."

        surfaceView.preserveEGLContextOnPause = true
        surfaceView.setEGLContextClientVersion(2)
        surfaceView.setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        surfaceView.setRenderer(this)
        surfaceView.renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY

        surfaceView.setOnClickListener {
            handleScreenTap()
        }
    }

    private fun checkArAvailability() {
        try {
            when (val availability = ArCoreApk.getInstance().checkAvailability(this)) {
                ArCoreApk.Availability.SUPPORTED_INSTALLED -> {
                    Log.d(TAG, "ARCore is supported and installed")
                    updateUI("ARCore supported! Initializing...")
                }
                ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED -> {
                    Log.d(TAG, "ARCore is supported but not installed")
                    updateUI("ARCore supported but not installed")
                }
                ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD -> {
                    Log.d(TAG, "ARCore APK is too old")
                    updateUI("ARCore needs to be updated")
                }
                ArCoreApk.Availability.UNKNOWN_CHECKING -> {
                    Log.d(TAG, "ARCore availability is being checked")
                    updateUI("Checking AR support...")
                    android.os.Handler().postDelayed({
                        checkArAvailability()
                    }, 1000)
                    return
                }
                ArCoreApk.Availability.UNKNOWN_ERROR,
                ArCoreApk.Availability.UNKNOWN_TIMED_OUT -> {
                    Log.w(TAG, "ARCore availability check failed: $availability")
                    updateUI("AR check failed, using simulation mode")
                    simulateARMode()
                }
                ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE -> {
                    Log.w(TAG, "Device is not capable of AR")
                    Toast.makeText(this, "Your device doesn't support AR", Toast.LENGTH_LONG).show()
                    simulateARMode()
                }
                else -> {
                    Log.w(TAG, "ARCore is not supported: $availability")
                    Toast.makeText(this, "AR is not supported on this device", Toast.LENGTH_LONG).show()
                    simulateARMode()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking ARCore availability", e)
            Toast.makeText(this, "Error checking AR: ${e.message}", Toast.LENGTH_LONG).show()
            simulateARMode()
        }
    }

    override fun onResume() {
        super.onResume()

        if (!CameraPermissionHelper.hasCameraPermission(this)) {
            CameraPermissionHelper.requestCameraPermission(this)
            return
        }

        try {
            if (arSession == null) {
                when (ArCoreApk.getInstance().requestInstall(this, userRequestedInstall)) {
                    ArCoreApk.InstallStatus.INSTALLED -> {
                        Log.d(TAG, "ARCore is installed, creating session")
                        createArSession()
                    }
                    ArCoreApk.InstallStatus.INSTALL_REQUESTED -> {

                        Log.d(TAG, "ARCore installation requested")
                        updateUI("Installing Google Play Services for AR...")
                        userRequestedInstall = false
                        return
                    }
                }
            } else {
                arSession?.resume()
                surfaceView.onResume()
                if (isARInitialized) {
                    updateUI("AR Active - Tap to place $drillName marker")
                }
            }
        } catch (e: UnavailableUserDeclinedInstallationException) {
            Log.w(TAG, "User declined ARCore installation")
            Toast.makeText(this, "ARCore installation declined - using simulation mode", Toast.LENGTH_LONG).show()
            simulateARMode()
        } catch (e: UnavailableArcoreNotInstalledException) {
            Log.w(TAG, "ARCore not installed")
            Toast.makeText(this, "Please install Google Play Services for AR", Toast.LENGTH_LONG).show()
            simulateARMode()
        } catch (e: UnavailableApkTooOldException) {
            Log.w(TAG, "ARCore APK too old")
            Toast.makeText(this, "Please update Google Play Services for AR", Toast.LENGTH_LONG).show()
            simulateARMode()
        } catch (e: UnavailableSdkTooOldException) {
            Log.w(TAG, "SDK too old for ARCore")
            Toast.makeText(this, "Please update your Android version", Toast.LENGTH_LONG).show()
            simulateARMode()
        } catch (e: Exception) {
            Log.e(TAG, "Exception creating session", e)
            Toast.makeText(this, "Failed to create AR session: ${e.message}", Toast.LENGTH_LONG).show()
            simulateARMode()
        }
    }

    private fun createArSession() {
        try {
            arSession = Session(this)

            val config = Config(arSession).apply {
                planeFindingMode = Config.PlaneFindingMode.HORIZONTAL
                lightEstimationMode = Config.LightEstimationMode.ENVIRONMENTAL_HDR
            }

            arSession?.configure(config)
            isARInitialized = true

            surfaceView.onResume()

            updateUI("AR Ready! Tap screen to place $drillName marker")
            Toast.makeText(this, "AR initialized successfully", Toast.LENGTH_SHORT).show()
            Log.d(TAG, "AR session created and configured successfully")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to create AR session", e)
            Toast.makeText(this, "Failed to create AR session: ${e.message}", Toast.LENGTH_LONG).show()
            simulateARMode()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (!CameraPermissionHelper.hasCameraPermission(this)) {
            Toast.makeText(this, "Camera permission is needed to run this application", Toast.LENGTH_LONG).show()

            if (!CameraPermissionHelper.shouldShowRequestPermissionRationale(this)) {
                // Permission denied with checking "Do not ask again".
                CameraPermissionHelper.launchPermissionSettings(this)
            }

            simulateARMode()
        }
    }

    private fun simulateARMode() {
        isARInitialized = false
        updateUI("Simulation Mode: Tap screen to place $drillName marker")
        Toast.makeText(this, "Running in simulation mode", Toast.LENGTH_SHORT).show()
        Log.d(TAG, "Running in AR simulation mode")
    }

    private fun updateUI(message: String) {
        runOnUiThread {
            instructionsText.text = message
        }
    }

    private fun handleScreenTap() {
        if (isARInitialized) {
            placeDrillMarkerAR()
        } else {
            placeDrillMarkerSimulation()
        }
    }

    private fun placeDrillMarkerAR() {
        try {
            arSession?.let { session ->


                val drillColor = getDrillColor(drillName)
                Toast.makeText(this, "$drillName marker placed! (AR Mode - $drillColor)", Toast.LENGTH_SHORT).show()
                updateUI("$drillName Marker Placed! (AR Mode) - Tap elsewhere to place another")
                Log.d(TAG, "AR marker placed for $drillName")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error placing AR marker", e)
            Toast.makeText(this, "Error placing AR marker: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun placeDrillMarkerSimulation() {
        val drillColor = getDrillColor(drillName)
        Toast.makeText(this, "$drillName marker placed! (Simulation - $drillColor)", Toast.LENGTH_SHORT).show()
        updateUI("$drillName Marker Placed! (Simulation) - Tap elsewhere to place another")
        Log.d(TAG, "Simulation marker placed for $drillName")
    }

    private fun getDrillColor(drillName: String): String {
        return when (drillName) {
            "Heavy Duty Drill Pro" -> "Red"
            "Precision Drill X1" -> "Blue"
            "Multi-Purpose Drill 2000" -> "Green"
            else -> "Gray"
        }
    }

    override fun onPause() {
        super.onPause()
        if (isARInitialized) {
            surfaceView.onPause()
            arSession?.pause()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            arSession?.close()
            arSession = null
        } catch (e: Exception) {
            Log.w(TAG, "Error closing AR session", e)
        }
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        android.opengl.GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        android.opengl.GLES20.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        android.opengl.GLES20.glClear(android.opengl.GLES20.GL_COLOR_BUFFER_BIT or android.opengl.GLES20.GL_DEPTH_BUFFER_BIT)

        if (isARInitialized && arSession != null) {
            try {

                arSession?.setCameraTextureName(0)
            } catch (e: Exception) {
                Log.e(TAG, "Error in onDrawFrame", e)
            }
        }
    }
}