package com.meradost.libs.loadingScreen

import androidx.fragment.app.FragmentManager

class LoadingScreenManager(private val fragmentManager: FragmentManager) {
    private val TAG = LoadingScreenManager::class.java.simpleName
    private var loadingDialogFragment: LoadingDialogFragment? = null

    fun showLoadingScreen() {
        if (loadingDialogFragment == null) {
            loadingDialogFragment = LoadingDialogFragment()
        }
        loadingDialogFragment?.show(fragmentManager, TAG)
    }

    fun hideLoadingScreen() {
        loadingDialogFragment?.dismiss()
        loadingDialogFragment = null
    }
}