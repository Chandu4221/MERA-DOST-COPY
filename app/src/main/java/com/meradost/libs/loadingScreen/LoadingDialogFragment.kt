package com.meradost.libs.loadingScreen

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.meradost.databinding.LoadingDialogBinding

class LoadingDialogFragment : DialogFragment() {
    private val TAG = LoadingDialogFragment::class.java.simpleName
    private var _binding: LoadingDialogBinding? = null
    private val binding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = LoadingDialogBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(binding.root)
            .setCancelable(false)
            .create()
        // PREVENTING DIALOG FROM CLOSING WHEN CLICKED OUTSIDE
        dialog.setCanceledOnTouchOutside(false)
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // PREVENTING DIALOG FROM CLOSING WHEN CLICKED BACK BUTTON
        isCancelable = false
        return super.onCreateView(inflater, container, savedInstanceState)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}