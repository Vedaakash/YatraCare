package com.yatracare.app.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.yatracare.app.R
import com.yatracare.app.data.PreferencesManager
import com.yatracare.app.data.model.EmergencyContact
import com.yatracare.app.databinding.ActivityContactsBinding
import com.yatracare.app.databinding.ItemContactBinding

class ContactsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContactsBinding
    private lateinit var prefsManager: PreferencesManager
    private lateinit var adapter: ContactsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContactsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefsManager = PreferencesManager(this)

        setupToolbar()
        setupRecyclerView()
        setupFab()
        loadContacts()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun setupRecyclerView() {
        adapter = ContactsAdapter(
            onDeleteClick = { contact ->
                deleteContact(contact)
            }
        )
        binding.recyclerContacts.layoutManager = LinearLayoutManager(this)
        binding.recyclerContacts.adapter = adapter
    }

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            showAddContactDialog()
        }
    }

    private fun loadContacts() {
        val contacts = prefsManager.getEmergencyContacts()
        adapter.submitList(contacts)
        
        binding.textEmpty.visibility = if (contacts.isEmpty()) View.VISIBLE else View.GONE
        binding.recyclerContacts.visibility = if (contacts.isNotEmpty()) View.VISIBLE else View.GONE
    }

    private fun showAddContactDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null)
        val editName = dialogView.findViewById<EditText>(R.id.editContactName)
        val editPhone = dialogView.findViewById<EditText>(R.id.editContactPhone)

        AlertDialog.Builder(this)
            .setTitle("Add Emergency Contact")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = editName.text.toString().trim()
                val phone = editPhone.text.toString().trim()
                
                if (name.isNotEmpty() && phone.isNotEmpty()) {
                    val contact = EmergencyContact(name = name, phone = phone)
                    prefsManager.addEmergencyContact(contact)
                    loadContacts()
                    Toast.makeText(this, "Contact added", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteContact(contact: EmergencyContact) {
        AlertDialog.Builder(this)
            .setTitle("Delete Contact")
            .setMessage("Are you sure you want to delete ${contact.name}?")
            .setPositiveButton("Delete") { _, _ ->
                prefsManager.deleteEmergencyContact(contact.id)
                loadContacts()
                Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ═══════════════════════════════════════════════════════════════
    // ADAPTER
    // ═══════════════════════════════════════════════════════════════

    class ContactsAdapter(
        private val onDeleteClick: (EmergencyContact) -> Unit
    ) : RecyclerView.Adapter<ContactsAdapter.ViewHolder>() {

        private var contacts = listOf<EmergencyContact>()

        fun submitList(newContacts: List<EmergencyContact>) {
            contacts = newContacts
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemContactBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(contacts[position])
        }

        override fun getItemCount() = contacts.size

        inner class ViewHolder(private val binding: ItemContactBinding) :
            RecyclerView.ViewHolder(binding.root) {

            fun bind(contact: EmergencyContact) {
                binding.textContactName.text = contact.name
                binding.textContactPhone.text = contact.phone
                binding.btnDelete.setOnClickListener {
                    onDeleteClick(contact)
                }
            }
        }
    }
}
