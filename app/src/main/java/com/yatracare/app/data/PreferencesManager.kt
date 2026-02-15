package com.yatracare.app.data

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.yatracare.app.data.model.EmergencyContact
import com.yatracare.app.data.model.Rating

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences = 
        context.getSharedPreferences("yatracare_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_EMERGENCY_CONTACTS = "emergency_contacts"
        private const val KEY_MECHANIC_BALANCE = "mechanic_balance"
        private const val KEY_MECHANIC_ONLINE = "mechanic_online"
        private const val KEY_RATINGS = "ratings"
        private const val KEY_MECHANIC_RATING = "mechanic_rating"
        private const val KEY_MECHANIC_TOTAL_RATINGS = "mechanic_total_ratings"
    }

    // ═══════════════════════════════════════════════════════════════
    // EMERGENCY CONTACTS
    // ═══════════════════════════════════════════════════════════════

    fun getEmergencyContacts(): List<EmergencyContact> {
        val json = prefs.getString(KEY_EMERGENCY_CONTACTS, null) ?: return emptyList()
        val type = object : TypeToken<List<EmergencyContact>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveEmergencyContacts(contacts: List<EmergencyContact>) {
        val json = gson.toJson(contacts)
        prefs.edit().putString(KEY_EMERGENCY_CONTACTS, json).apply()
    }

    fun addEmergencyContact(contact: EmergencyContact) {
        val contacts = getEmergencyContacts().toMutableList()
        val newContact = contact.copy(id = System.currentTimeMillis())
        contacts.add(newContact)
        saveEmergencyContacts(contacts)
    }

    fun deleteEmergencyContact(contactId: Long) {
        val contacts = getEmergencyContacts().toMutableList()
        contacts.removeAll { it.id == contactId }
        saveEmergencyContacts(contacts)
    }

    // ═══════════════════════════════════════════════════════════════
    // MECHANIC WALLET
    // ═══════════════════════════════════════════════════════════════

    fun getMechanicBalance(): Int {
        return prefs.getInt(KEY_MECHANIC_BALANCE, 500) // Default ₹500
    }

    fun setMechanicBalance(balance: Int) {
        prefs.edit().putInt(KEY_MECHANIC_BALANCE, balance).apply()
    }

    fun deductCommission(jobAmount: Int): Boolean {
        val currentBalance = getMechanicBalance()
        val commission = (jobAmount * 0.10).toInt() // 10%
        val newBalance = currentBalance - commission
        
        if (newBalance >= 0) {
            setMechanicBalance(newBalance)
            return true
        }
        return false
    }

    fun isMechanicOnline(): Boolean {
        return prefs.getBoolean(KEY_MECHANIC_ONLINE, false)
    }

    fun setMechanicOnline(online: Boolean) {
        prefs.edit().putBoolean(KEY_MECHANIC_ONLINE, online).apply()
    }

    // ═══════════════════════════════════════════════════════════════
    // RATINGS & REVIEWS
    // ═══════════════════════════════════════════════════════════════

    fun addRating(rating: Rating) {
        val ratings = getAllRatings().toMutableList()
        ratings.add(rating)
        saveAllRatings(ratings)
        
        // Update mechanic average rating
        updateMechanicRating(ratings)
    }

    fun getAllRatings(): List<Rating> {
        val json = prefs.getString(KEY_RATINGS, null) ?: return emptyList()
        val type = object : TypeToken<List<Rating>>() {}.type
        return gson.fromJson(json, type)
    }

    private fun saveAllRatings(ratings: List<Rating>) {
        val json = gson.toJson(ratings)
        prefs.edit().putString(KEY_RATINGS, json).apply()
    }

    private fun updateMechanicRating(ratings: List<Rating>) {
        if (ratings.isEmpty()) return
        
        val average = ratings.map { it.rating }.average().toFloat()
        val total = ratings.size
        
        prefs.edit()
            .putFloat(KEY_MECHANIC_RATING, average)
            .putInt(KEY_MECHANIC_TOTAL_RATINGS, total)
            .apply()
    }

    fun getMechanicAverageRating(): Float {
        return prefs.getFloat(KEY_MECHANIC_RATING, 0f)
    }

    fun getMechanicTotalRatings(): Int {
        return prefs.getInt(KEY_MECHANIC_TOTAL_RATINGS, 0)
    }

    fun getRatingsForMechanic(mechanicId: String): List<Rating> {
        return getAllRatings().filter { it.mechanicId == mechanicId }
    }
}
