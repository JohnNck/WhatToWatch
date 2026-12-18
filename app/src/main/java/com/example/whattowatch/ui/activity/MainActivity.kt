package com.example.whattowatch.ui.activity

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import com.example.whattowatch.updates.UpdateViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import androidx.appcompat.app.AppCompatActivity
import com.example.whattowatch.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {


    private val updates: UpdateViewModel by viewModels()
    private var updateDialog: AlertDialog? = null

    override fun onDestroy() {
        updateDialog?.dismiss()
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottomNavigationView)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MoviesFragment())
                .commit()
        }

        updates.available.observe(this) { update ->
            if (update == null || isFinishing) return@observe
            updateDialog = MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.update_title, update.version))
                .setMessage(update.notes.ifBlank { getString(R.string.update_message) })
                .setNegativeButton(R.string.update_later) { _, _ -> updates.available.value = null }
                .setOnCancelListener { updates.available.value = null }
                .setPositiveButton(R.string.update_download) { _, _ ->
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(update.url)))
                        updates.available.value = null
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(this, R.string.no_browser, Toast.LENGTH_SHORT).show()
                    }
                }
                .show()
        }

        bottomNavigationView.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.homeMenu -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, MoviesFragment())
                        .commit()
                    true
                }
                R.id.tvSeriesMenu -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, TvSeriesFragment())
                        .commit()
                    true
                }
                R.id.searchMenu -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, SearchFragment())
                        .commit()
                    true
                }
                else -> false
            }
        }
    }
}