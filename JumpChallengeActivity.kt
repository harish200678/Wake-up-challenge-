package com.wakeupchallenge

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import com.google.mlkit.vision.pose.PoseLandmark
import java.util.concurrent.Executors
import kotlin.math.abs

class JumpChallengeActivity : AppCompatActivity() {
    private lateinit var preview: PreviewView
    private lateinit var status: TextView
    private var jumps = 0
    private var lastAnkleY: Float? = null
    private var rising = false
    private val executor = Executors.newSingleThreadExecutor()
    private val requestCamera = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else status.text = "Camera permission needed for jump detection."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(0xFF10111A.toInt()) }
        status = TextView(this).apply { text = "Do 2 clear jumps in front of the camera"; textSize = 20f; setTextColor(-1); setPadding(20, 24, 20, 24) }
        preview = PreviewView(this)
        layout.addView(status); layout.addView(preview, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(layout)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) startCamera()
        else requestCamera.launch(Manifest.permission.CAMERA)
    }

    private fun startCamera() {
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val previewUseCase = Preview.Builder().build().also { it.setSurfaceProvider(preview.surfaceProvider) }
            val options = PoseDetectorOptions.Builder().setDetectorMode(PoseDetectorOptions.STREAM_MODE).build()
            val detector = PoseDetection.getClient(options)
            val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
            analysis.setAnalyzer(executor) { proxy ->
                val media = proxy.image
                if (media == null) { proxy.close(); return@setAnalyzer }
                val image = InputImage.fromMediaImage(media, proxy.imageInfo.rotationDegrees)
                detector.process(image)
                    .addOnSuccessListener { pose ->
                        val left = pose.getPoseLandmark(PoseLandmark.LEFT_ANKLE)?.position?.y
                        val right = pose.getPoseLandmark(PoseLandmark.RIGHT_ANKLE)?.position?.y
                        if (left != null && right != null) {
                            val ankle = (left + right) / 2f
                            val prev = lastAnkleY
                            if (prev != null) {
                                val delta = ankle - prev
                                if (delta < -22f) rising = true
                                if (rising && delta > 22f) {
                                    jumps++; rising = false
                                    runOnUiThread {
                                        status.text = "Jumps: $jumps / 2"
                                        if (jumps >= 2) {
                                            status.text = "MISSION COMPLETE! Alarm OFF. 🎉"
                                            AlarmScheduler.cancel(this)
                                            finishAffinity()
                                        }
                                    }
                                }
                            }
                            lastAnkleY = ankle
                        }
                    }.addOnCompleteListener { proxy.close() }
            }
            try {
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, previewUseCase, analysis)
            } catch (_: Exception) { status.text = "Could not start camera. Try again." }
        }, ContextCompat.getMainExecutor(this))
    }
    override fun onDestroy() { executor.shutdown(); super.onDestroy() }
}
