package com.yatracare.app.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.yatracare.app.data.PreferencesManager
import com.yatracare.app.databinding.ActivityMechanicDashboardBinding
import kotlin.random.Random

class MechanicDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMechanicDashboardBinding
    private lateinit var prefsManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMechanicDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefsManager = PreferencesManager(this)

        setupRatingDisplay()
        setupWallet()
        setupOnlineToggle()
        setupJobsList()
    }

    private fun setupRatingDisplay() {
        val averageRating = prefsManager.getMechanicAverageRating()
        val totalRatings = prefsManager.getMechanicTotalRatings()
        
        binding.textRating.text = String.format("%.1f", averageRating)
        binding.textTotalRatings.text = "($totalRatings ${if (totalRatings == 1) "rating" else "ratings"})"
    }

    private fun setupWallet() {
        updateWalletDisplay()
    }

    private fun updateWalletDisplay() {
        val balance = prefsManager.getMechanicBalance()
        binding.textBalance.text = "₹$balance"
        
        if (balance < 0) {
            binding.textBalance.setTextColor(Color.RED)
            binding.textBalanceStatus.text = "Negative balance! Cannot go online."
        } else {
            binding.textBalance.setTextColor(Color.parseColor("#4CAF50"))
            binding.textBalanceStatus.text = "10% commission on each job"
        }
    }

    private fun setupOnlineToggle() {
        val isOnline = prefsManager.isMechanicOnline()
        binding.switchOnline.isChecked = isOnline
        updateOnlineStatus(isOnline)

        binding.switchOnline.setOnCheckedChangeListener { _, isChecked ->
            val balance = prefsManager.getMechanicBalance()
            
            if (isChecked && balance < 0) {
                // Cannot go online with negative balance
                binding.switchOnline.isChecked = false
                Toast.makeText(
                    this,
                    "Cannot go online with negative balance!",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                prefsManager.setMechanicOnline(isChecked)
                updateOnlineStatus(isChecked)
                
                if (isChecked) {
                    Toast.makeText(this, "You are now online", Toast.LENGTH_SHORT).show()
                    simulateIncomingJob()
                } else {
                    Toast.makeText(this, "You are now offline", Toast.LENGTH_SHORT).show()
                    binding.textNoJobs.visibility = View.VISIBLE
                    binding.recyclerJobs.visibility = View.GONE
                }
            }
        }
    }

    private fun updateOnlineStatus(isOnline: Boolean) {
        if (isOnline) {
            binding.textOnlineStatus.text = "Accepting jobs"
            binding.textOnlineStatus.setTextColor(Color.parseColor("#4CAF50"))
        } else {
            binding.textOnlineStatus.text = "Start accepting jobs"
            binding.textOnlineStatus.setTextColor(Color.parseColor("#666666"))
        }
    }

    private fun setupJobsList() {
        binding.recyclerJobs.layoutManager = LinearLayoutManager(this)
        // Initially empty
        binding.textNoJobs.visibility = View.VISIBLE
        binding.recyclerJobs.visibility = View.GONE
    }

    private fun simulateIncomingJob() {
        // Simulate a job appearing after going online
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (prefsManager.isMechanicOnline()) {
                showSimulatedJob()
            }
        }, 2000)
    }

    private fun showSimulatedJob() {
        binding.textNoJobs.visibility = View.GONE
        binding.recyclerJobs.visibility = View.VISIBLE
        
        // For demo, show a simple job card
        Toast.makeText(
            this,
            "New job request: Puncture Repair - ₹170\nAccept to deduct 10% commission (₹17)",
            Toast.LENGTH_LONG
        ).show()
    }

    // Demo function to accept a job
    fun acceptJob(jobAmount: Int) {
        val success = prefsManager.deductCommission(jobAmount)
        
        if (success) {
            val commission = (jobAmount * 0.10).toInt()
            Toast.makeText(
                this,
                "Job accepted! Commission deducted: ₹$commission",
                Toast.LENGTH_SHORT
            ).show()
            updateWalletDisplay()
            
            // Check if balance is now negative
            if (prefsManager.getMechanicBalance() < 0) {
                binding.switchOnline.isChecked = false
                prefsManager.setMechanicOnline(false)
                updateOnlineStatus(false)
            }
        } else {
            Toast.makeText(
                this,
                "Insufficient balance to accept job",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
