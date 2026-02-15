package com.yatracare.app.ui

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.RatingBar
import com.yatracare.app.R
import com.yatracare.app.data.PreferencesManager
import com.yatracare.app.data.model.Rating
import com.yatracare.app.data.model.RatedBy
import com.yatracare.app.databinding.DialogRateServiceBinding

class RatingDialog(
    private val context: Context,
    private val mechanicName: String,
    private val bookingId: String,
    private val onRatingSubmitted: (Rating) -> Unit
) {

    private lateinit var binding: DialogRateServiceBinding
    private lateinit var dialog: AlertDialog
    private var currentRating: Float = 0f

    fun show() {
        binding = DialogRateServiceBinding.inflate(LayoutInflater.from(context))
        
        dialog = AlertDialog.Builder(context)
            .setView(binding.root)
            .setCancelable(false)
            .create()

        setupUI()
        setupListeners()
        
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.show()
    }

    private fun setupUI() {
        binding.textMechanicName.text = mechanicName
    }

    private fun setupListeners() {
        // Rating Bar
        binding.ratingBar.onRatingBarChangeListener = RatingBar.OnRatingBarChangeListener { _, rating, _ ->
            currentRating = rating
            updateUIForRating(rating)
        }

        // Submit Button
        binding.btnSubmitRating.setOnClickListener {
            submitRating()
        }

        // Skip Button
        binding.btnSkip.setOnClickListener {
            dialog.dismiss()
        }
    }

    private fun updateUIForRating(rating: Float) {
        when {
            rating == 0f -> {
                binding.textRatingLabel.text = "Tap to rate"
                binding.btnSubmitRating.isEnabled = false
                binding.chipGroup.visibility = View.GONE
                binding.textChipsLabel.visibility = View.GONE
                binding.layoutReview.visibility = View.GONE
            }
            rating <= 2f -> {
                binding.textRatingLabel.text = getRatingLabel(rating)
                binding.btnSubmitRating.isEnabled = true
                binding.chipGroup.visibility = View.GONE
                binding.textChipsLabel.visibility = View.GONE
                binding.layoutReview.visibility = View.VISIBLE
                binding.layoutReview.hint = "What went wrong? (optional)"
            }
            rating <= 4f -> {
                binding.textRatingLabel.text = getRatingLabel(rating)
                binding.btnSubmitRating.isEnabled = true
                binding.chipGroup.visibility = View.VISIBLE
                binding.textChipsLabel.visibility = View.VISIBLE
                binding.textChipsLabel.text = "What could be better?"
                binding.layoutReview.visibility = View.VISIBLE
            }
            else -> {
                binding.textRatingLabel.text = getRatingLabel(rating)
                binding.btnSubmitRating.isEnabled = true
                binding.chipGroup.visibility = View.VISIBLE
                binding.textChipsLabel.visibility = View.VISIBLE
                binding.textChipsLabel.text = "What went well?"
                binding.layoutReview.visibility = View.VISIBLE
            }
        }
    }

    private fun getRatingLabel(rating: Float): String {
        return when (rating.toInt()) {
            1 -> "😞 Poor"
            2 -> "😐 Below Average"
            3 -> "🙂 Average"
            4 -> "😊 Good"
            5 -> "🌟 Excellent"
            else -> "Tap to rate"
        }
    }

    private fun submitRating() {
        val selectedChips = mutableListOf<String>()
        
        if (binding.chipFast.isChecked) selectedChips.add("Fast Service")
        if (binding.chipProfessional.isChecked) selectedChips.add("Professional")
        if (binding.chipFriendly.isChecked) selectedChips.add("Friendly")
        if (binding.chipQuality.isChecked) selectedChips.add("Quality Work")

        val reviewText = binding.editReview.text.toString().trim()
        val fullReview = if (selectedChips.isNotEmpty()) {
            "${selectedChips.joinToString(", ")}${if (reviewText.isNotEmpty()) ". $reviewText" else ""}"
        } else {
            reviewText
        }

        val rating = Rating(
            id = System.currentTimeMillis(),
            bookingId = bookingId,
            rating = currentRating,
            review = fullReview,
            timestamp = System.currentTimeMillis(),
            ratedBy = RatedBy.USER
        )

        // Save to preferences
        val prefsManager = PreferencesManager(context)
        prefsManager.addRating(rating)

        // Callback
        onRatingSubmitted(rating)

        dialog.dismiss()
    }
}
