package com.example.whattowatch.updates

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class UpdateViewModel : ViewModel() {
    internal val available = MutableLiveData<Update?>()

    // The ViewModel survives rotation, so we only check once per main activity session.
    init {
        viewModelScope.launch {
            try {
                available.value = checkForUpdate()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                // Offline, no release yet, or invalid metadata. Keep movie browsing available.
                Log.d("Updates", "Update check skipped", error)
            }
        }
    }
}
