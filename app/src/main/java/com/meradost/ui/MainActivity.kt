package com.meradost.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.meradost.databinding.ActivityMainBinding
import com.meradost.viewModels.AppViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val TAG = MainActivity::class.java.simpleName

    // APP VIEW MODEL
    private val appViewModel: AppViewModel by viewModels()

    // VIEW BINDING
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // INITIALIZE VIEW BINDING
        binding = ActivityMainBinding.inflate(layoutInflater)
        // enableEdgeToEdge()
        // SET CONTENT VIEW
        setContentView(binding.root)
        // VIEWMODEL OBSERVERS
        observeFCMToken()
    }

    private fun observeFCMToken() {
        appViewModel.fcmToken.observe(this) { token ->
            Log.d(TAG, "$token:")
        }
    }
}