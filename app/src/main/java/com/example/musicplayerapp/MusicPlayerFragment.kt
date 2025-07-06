package com.example.musicplayerapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.example.musicplayerapp.databinding.FragmentMusicPlayerListDialogBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

const val ARG_ITEM_COUNT = "item_count"

class MusicPlayerFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentMusicPlayerListDialogBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _binding = FragmentMusicPlayerListDialogBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as? BottomSheetDialog
        dialog?.let {
            val bottomSheet = it.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) as? FrameLayout
            bottomSheet?.let { frameLayout ->
                val behavior = BottomSheetBehavior.from(frameLayout)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.peekHeight = 0 // Optional: Set peek height to 0 if you don't want it to peek initially

                // Optional: To make it truly full screen and draw behind status/navigation bars
                // This might require more theme adjustments
                // frameLayout.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT

                // More robust way to set height to match parent for the dialog's content view
                val layoutParams = frameLayout.layoutParams
                if (layoutParams != null) {
                    layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
                    frameLayout.layoutParams = layoutParams
                }
            }
        }

    }

    companion object {
        // TODO: Customize parameters
        fun newInstance(itemCount: Int): MusicPlayerFragment =
            MusicPlayerFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_ITEM_COUNT, itemCount)
                }
            }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}