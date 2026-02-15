package com.yatracare.app.ui

import android.Manifest
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.yatracare.app.R
import com.yatracare.app.databinding.ActivityMainBinding
import com.yatracare.app.databinding.DialogFirstAidBinding
import com.yatracare.app.service.SafetyService

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isServiceRunning = false

    private val requiredPermissions = buildList {
        add(Manifest.permission.ACCESS_FINE_LOCATION)
        add(Manifest.permission.ACCESS_COARSE_LOCATION)
        add(Manifest.permission.SEND_SMS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.POST_NOTIFICATIONS)
        }
    }.toTypedArray()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            startSafetyService()
        } else {
            Toast.makeText(this, R.string.permissions_required, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        // Dashboard Cards
        binding.cardNavigate.setOnClickListener {
            openGoogleMaps()
        }

        binding.cardContacts.setOnClickListener {
            openContactsActivity()
        }

        binding.cardHospitals.setOnClickListener {
            openHospitalsNearby()
        }

        binding.cardFirstAid.setOnClickListener {
            showFirstAidDialog()
        }

        // Footer Buttons
        binding.btnStartSafety.setOnClickListener {
            if (isServiceRunning) {
                stopSafetyService()
            } else {
                requestPermissionsAndStart()
            }
        }

        binding.btnNeedHelp.setOnClickListener {
            showServiceBottomSheet()
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // DASHBOARD ACTIONS
    // ═══════════════════════════════════════════════════════════════

    private fun openGoogleMaps() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0")).apply {
                setPackage("com.google.android.apps.maps")
            }
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                // Fallback to browser
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com"))
                startActivity(webIntent)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to open Maps", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openContactsActivity() {
        val intent = Intent(this, ContactsActivity::class.java)
        startActivity(intent)
    }

    private fun openHospitalsNearby() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=hospital")).apply {
                setPackage("com.google.android.apps.maps")
            }
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                // Fallback
                val webIntent = Intent(Intent.ACTION_VIEW, 
                    Uri.parse("https://maps.google.com/maps?q=hospital"))
                startActivity(webIntent)
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Unable to search hospitals", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showFirstAidDialog() {
        val dialogBinding = DialogFirstAidBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnClose.setOnClickListener {
            dialog.dismiss()
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    // ═══════════════════════════════════════════════════════════════
    // SAFETY SERVICE
    // ═══════════════════════════════════════════════════════════════

    private fun requestPermissionsAndStart() {
        val notGranted = requiredPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (notGranted.isEmpty()) {
            startSafetyService()
        } else {
            permissionLauncher.launch(notGranted.toTypedArray())
        }
    }

    private fun startSafetyService() {
        val intent = Intent(this, SafetyService::class.java)
        ContextCompat.startForegroundService(this, intent)
        isServiceRunning = true
        binding.btnStartSafety.text = getString(R.string.stop_safety_monitor)
        binding.btnStartSafety.backgroundTintList = 
            ContextCompat.getColorStateList(this, android.R.color.holo_orange_dark)
        Toast.makeText(this, R.string.safety_started, Toast.LENGTH_SHORT).show()
    }

    private fun stopSafetyService() {
        stopService(Intent(this, SafetyService::class.java))
        isServiceRunning = false
        binding.btnStartSafety.text = getString(R.string.start_safety_monitor)
        binding.btnStartSafety.backgroundTintList = 
            ContextCompat.getColorStateList(this, android.R.color.holo_green_dark)
        Toast.makeText(this, R.string.safety_stopped, Toast.LENGTH_SHORT).show()
    }

    // ═══════════════════════════════════════════════════════════════
    // SERVICE BOOKING
    // ═══════════════════════════════════════════════════════════════

    private fun showServiceBottomSheet() {
        val serviceSheet = ServiceBottomSheet()
        serviceSheet.show(supportFragmentManager, "ServiceBottomSheet")
    }
}
