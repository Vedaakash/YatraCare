package com.yatracare.app.ui

import android.app.AlertDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.yatracare.app.R
import com.yatracare.app.databinding.BottomSheetServiceBinding
import com.yatracare.app.databinding.DialogMechanicFoundBinding
import kotlin.random.Random

class ServiceBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetServiceBinding? = null
    private val binding get() = _binding!!

    private var selectedService: ServiceType? = null
    private var selectedTirePrice = 0
    private var totalPrice = 0

    enum class ServiceType(val basePrice: Int, val displayName: String) {
        PUNCTURE(120, "Puncture Repair"),
        MECHANIC(200, "Mechanic"),
        FUEL(50, "Fuel Delivery"),
        TIRE(0, "New Tire") // Price depends on selection
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetServiceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupTireSpinner()
        setupServiceCards()
        setupBookButton()
    }

    private fun setupTireSpinner() {
        val tireOptions = arrayOf(
            getString(R.string.tire_mrf),
            getString(R.string.tire_ceat)
        )
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, tireOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTire.adapter = adapter
    }

    private fun setupServiceCards() {
        binding.cardPuncture.setOnClickListener {
            selectService(ServiceType.PUNCTURE)
        }

        binding.cardMechanic.setOnClickListener {
            selectService(ServiceType.MECHANIC)
        }

        binding.cardFuel.setOnClickListener {
            selectService(ServiceType.FUEL)
        }

        binding.cardTire.setOnClickListener {
            selectService(ServiceType.TIRE)
        }
    }

    private fun selectService(service: ServiceType) {
        selectedService = service

        // Reset all card backgrounds
        binding.cardPuncture.setCardBackgroundColor(resources.getColor(android.R.color.white, null))
        binding.cardMechanic.setCardBackgroundColor(resources.getColor(android.R.color.white, null))
        binding.cardFuel.setCardBackgroundColor(resources.getColor(android.R.color.white, null))
        binding.cardTire.setCardBackgroundColor(resources.getColor(android.R.color.white, null))

        // Highlight selected card
        val selectedCard = when (service) {
            ServiceType.PUNCTURE -> binding.cardPuncture
            ServiceType.MECHANIC -> binding.cardMechanic
            ServiceType.FUEL -> binding.cardFuel
            ServiceType.TIRE -> binding.cardTire
        }
        selectedCard.setCardBackgroundColor(resources.getColor(android.R.color.holo_blue_light, null))

        // Calculate and show price
        showPriceBreakdown(service)
        binding.btnBook.isEnabled = true
    }

    private fun showPriceBreakdown(service: ServiceType) {
        // Simulate distance (for demo, use random 3-10 km)
        val distanceKm = Random.nextInt(3, 11)
        val distanceCharge = distanceKm * 10

        val basePrice = when (service) {
            ServiceType.TIRE -> {
                // Get selected tire price
                val selectedPosition = binding.spinnerTire.selectedItemPosition
                if (selectedPosition == 0) 1200 else 1100 // MRF or CEAT
            }
            else -> service.basePrice
        }

        val fittingCharge = if (service == ServiceType.TIRE) 100 else 0
        totalPrice = basePrice + distanceCharge + fittingCharge

        // Update UI
        binding.layoutPriceBreakdown.visibility = View.VISIBLE
        binding.textBasePrice.text = getString(R.string.base_price, basePrice)
        binding.textDistanceCharge.text = "Distance ($distanceKm km): ₹$distanceCharge"
        
        if (service == ServiceType.TIRE) {
            binding.textDistanceCharge.text = 
                "${binding.textDistanceCharge.text}\n${getString(R.string.tire_fitting)}"
        }
        
        binding.textTotalPrice.text = getString(R.string.total_price, totalPrice)
    }

    private fun setupBookButton() {
        binding.btnBook.setOnClickListener {
            startBookingSimulation()
        }
    }

    private fun startBookingSimulation() {
        // Hide service cards and price
        binding.cardPuncture.visibility = View.GONE
        binding.cardMechanic.visibility = View.GONE
        binding.cardFuel.visibility = View.GONE
        binding.cardTire.visibility = View.GONE
        binding.layoutPriceBreakdown.visibility = View.GONE
        binding.btnBook.visibility = View.GONE

        // Show progress
        binding.layoutProgress.visibility = View.VISIBLE

        // Simulate 3-second search
        Handler(Looper.getMainLooper()).postDelayed({
            dismiss()
            showMechanicFoundDialog()
        }, 3000)
    }

    private fun showMechanicFoundDialog() {
        val dialogBinding = DialogMechanicFoundBinding.inflate(LayoutInflater.from(requireContext()))
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogBinding.root)
            .create()

        dialogBinding.btnOk.setOnClickListener {
            dialog.dismiss()
            
            // Show rating dialog after a short delay (simulating service completion)
            Handler(Looper.getMainLooper()).postDelayed({
                showRatingDialog()
            }, 1000)
        }

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    private fun showRatingDialog() {
        val ratingDialog = RatingDialog(
            context = requireContext(),
            mechanicName = "Raju Repair Center",
            bookingId = "BOOK${System.currentTimeMillis()}",
            onRatingSubmitted = { rating ->
                Toast.makeText(
                    requireContext(),
                    "Thank you for rating! ${rating.rating}⭐",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
        ratingDialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
