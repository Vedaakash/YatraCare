package com.yatracare.app.service

import android.Manifest
import android.app.AlertDialog
import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.telephony.SmsManager
import android.util.Log
import android.view.LayoutInflater
import android.view.WindowManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.yatracare.app.R
import com.yatracare.app.YatraCareApp
import com.yatracare.app.data.PreferencesManager
import com.yatracare.app.databinding.DialogSafetyCheckBinding
import com.yatracare.app.ui.MainActivity
import kotlin.math.sqrt

class SafetyService : Service(), SensorEventListener {

    companion object {
        private const val TAG = "SafetyService"
        private const val NOTIFICATION_ID = 1001
        private const val CRASH_NOTIFICATION_ID = 1002
        
        // DEMO MODE: Lower threshold for shake detection
        private const val G_FORCE_THRESHOLD = 2.0f    // Lowered from 2.5 for demo
        private const val GRAVITY = 9.81f
        private const val COUNTDOWN_SECONDS = 15
    }

    private lateinit var sensorManager: SensorManager
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var prefsManager: PreferencesManager
    private lateinit var vibrator: Vibrator
    
    private var mediaPlayer: MediaPlayer? = null
    private var lastLocation: Location? = null
    private var crashAlreadyDetected = false
    private var safetyDialog: AlertDialog? = null
    private var countdownHandler: Handler? = null
    private var countdownRunnable: Runnable? = null
    private var remainingSeconds = COUNTDOWN_SECONDS

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.lastLocation?.let { location ->
                lastLocation = location
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        prefsManager = PreferencesManager(this)
        
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildForegroundNotification())
        startAccelerometerMonitoring()
        startLocationUpdates()
        Log.d(TAG, "SafetyService started in DEMO MODE (shake detection)")
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        fusedLocationClient.removeLocationUpdates(locationCallback)
        stopAlarm()
        safetyDialog?.dismiss()
        Log.d(TAG, "SafetyService stopped")
    }

    // ═══════════════════════════════════════════════════════════════
    // SENSOR LOGIC (SHAKE DETECTION)
    // ═══════════════════════════════════════════════════════════════

    private fun startAccelerometerMonitoring() {
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelerometer != null) {
            sensorManager.registerListener(
                this, accelerometer, SensorManager.SENSOR_DELAY_UI
            )
        } else {
            Log.w(TAG, "Accelerometer sensor not available")
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Total acceleration magnitude in m/s²
        val totalAcceleration = sqrt(x * x + y * y + z * z)

        // Convert to G-force
        val gForce = totalAcceleration / GRAVITY

        // DEMO MODE: Trigger on shake only (no speed check)
        if (gForce > G_FORCE_THRESHOLD) {
            if (!crashAlreadyDetected) {
                crashAlreadyDetected = true
                onCrashDetected()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { /* no-op */ }

    // ═══════════════════════════════════════════════════════════════
    // LOCATION UPDATES
    // ═══════════════════════════════════════════════════════════════

    private fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Location permission not granted")
            return
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY, 2000L
        ).setMinUpdateIntervalMillis(1000L).build()

        fusedLocationClient.requestLocationUpdates(
            locationRequest, locationCallback, Looper.getMainLooper()
        )
    }

    // ═══════════════════════════════════════════════════════════════
    // CRASH RESPONSE (ALARM STATE MACHINE)
    // ═══════════════════════════════════════════════════════════════

    private fun onCrashDetected() {
        Log.e(TAG, "🚨 CRASH DETECTED! G-Force exceeded threshold")
        
        // Step 1: Play loud sound + vibrate
        playAlarmSound()
        vibratePhone()
        
        // Step 2: Show "Are you safe?" popup
        showSafetyCheckDialog()
        
        // Step 3: Start 15-second countdown
        startCountdown()
        
        showCrashNotification()
    }

    private fun playAlarmSound() {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .build()
                )
                
                // Use default alarm sound
                val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                setDataSource(applicationContext, alarmUri)
                
                // Force max volume even in silent mode
                val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
                val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM)
                audioManager.setStreamVolume(AudioManager.STREAM_ALARM, maxVolume, 0)
                
                isLooping = true
                prepare()
                start()
            }
            Log.d(TAG, "Alarm sound started")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play alarm sound", e)
        }
    }

    private fun vibratePhone() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val pattern = longArrayOf(0, 500, 200, 500, 200, 500)
                val effect = VibrationEffect.createWaveform(pattern, 0) // 0 = repeat
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                val pattern = longArrayOf(0, 500, 200, 500, 200, 500)
                vibrator.vibrate(pattern, 0) // 0 = repeat
            }
            Log.d(TAG, "Vibration started")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to vibrate", e)
        }
    }

    private fun showSafetyCheckDialog() {
        val dialogBinding = DialogSafetyCheckBinding.inflate(LayoutInflater.from(this))
        
        safetyDialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .setCancelable(false)
            .create()

        dialogBinding.btnImSafe.setOnClickListener {
            onUserSafe()
        }

        // Make dialog show over lock screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            safetyDialog?.window?.setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY)
        } else {
            @Suppress("DEPRECATION")
            safetyDialog?.window?.setType(WindowManager.LayoutParams.TYPE_SYSTEM_ALERT)
        }
        
        safetyDialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        safetyDialog?.show()
        
        // Update countdown text
        countdownHandler = Handler(Looper.getMainLooper())
        countdownRunnable = object : Runnable {
            override fun run() {
                dialogBinding.textCountdown.text = remainingSeconds.toString()
                countdownHandler?.postDelayed(this, 1000)
            }
        }
        countdownHandler?.post(countdownRunnable!!)
    }

    private fun startCountdown() {
        remainingSeconds = COUNTDOWN_SECONDS
        
        Handler(Looper.getMainLooper()).postDelayed({
            if (crashAlreadyDetected && safetyDialog?.isShowing == true) {
                // User didn't respond - send emergency SMS
                sendEmergencySms()
                stopAlarm()
                safetyDialog?.dismiss()
                
                // Reset after 30 seconds
                Handler(Looper.getMainLooper()).postDelayed({
                    crashAlreadyDetected = false
                }, 30_000)
            }
        }, (COUNTDOWN_SECONDS * 1000).toLong())
        
        // Decrement counter every second
        val decrementHandler = Handler(Looper.getMainLooper())
        val decrementRunnable = object : Runnable {
            override fun run() {
                remainingSeconds--
                if (remainingSeconds > 0 && crashAlreadyDetected) {
                    decrementHandler.postDelayed(this, 1000)
                }
            }
        }
        decrementHandler.postDelayed(decrementRunnable, 1000)
    }

    private fun onUserSafe() {
        Log.d(TAG, "User confirmed safe")
        stopAlarm()
        safetyDialog?.dismiss()
        crashAlreadyDetected = false
        
        // Reset after a short delay
        Handler(Looper.getMainLooper()).postDelayed({
            crashAlreadyDetected = false
        }, 5_000)
    }

    private fun stopAlarm() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            vibrator.cancel()
            countdownHandler?.removeCallbacks(countdownRunnable!!)
            Log.d(TAG, "Alarm stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping alarm", e)
        }
    }

    private fun showCrashNotification() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(this, YatraCareApp.CHANNEL_CRASH)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("🚨 Crash Detected!")
            .setContentText("An accident has been detected. Emergency services notified.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(this).notify(CRASH_NOTIFICATION_ID, notification)
        }
    }

    private fun sendEmergencySms() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "SMS permission not granted, skipping emergency SMS")
            return
        }

        try {
            val location = lastLocation
            val locationText = if (location != null) {
                "https://maps.google.com/?q=${location.latitude},${location.longitude}"
            } else {
                "Location unavailable"
            }

            val message = "YatraCare ALERT: Possible accident detected! Location: $locationText"
            
            // Get emergency contacts
            val contacts = prefsManager.getEmergencyContacts()
            val smsManager = SmsManager.getDefault()
            
            if (contacts.isEmpty()) {
                // Fallback to default emergency number
                smsManager.sendTextMessage("112", null, message, null, null)
                Log.d(TAG, "Emergency SMS sent to 112")
            } else {
                // Send to all emergency contacts
                contacts.forEach { contact ->
                    smsManager.sendTextMessage(contact.phone, null, message, null, null)
                    Log.d(TAG, "Emergency SMS sent to ${contact.name} (${contact.phone})")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send emergency SMS", e)
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // NOTIFICATIONS
    // ═══════════════════════════════════════════════════════════════

    private fun buildForegroundNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, YatraCareApp.CHANNEL_SAFETY)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("YatraCare Active")
            .setContentText("Monitoring your safety (Demo: Shake detection)")
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .build()
    }
}
