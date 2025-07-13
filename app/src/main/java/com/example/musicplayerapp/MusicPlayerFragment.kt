package com.example.musicplayerapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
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

    // Get the Activity-scoped ViewModel
    private val musicPlayerViewModel: MusicPlayerViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _binding = FragmentMusicPlayerListDialogBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Observe ViewModel to show/hide UI parts
        musicPlayerViewModel.playerSystemState.observe(viewLifecycleOwner) { state ->
            when (state) {
                PlayerSystemState.COLLAPSED -> {
                    binding.miniPlayerView.visibility = View.VISIBLE
                    binding.fullPlayerView.visibility = View.GONE
                }
                PlayerSystemState.EXPANDED -> {
                    binding.miniPlayerView.visibility = View.GONE
                    binding.fullPlayerView.visibility = View.VISIBLE
                }
                PlayerSystemState.HIDDEN -> {
                    binding.miniPlayerView.visibility = View.GONE
                    binding.fullPlayerView.visibility = View.GONE
                }
            }
        }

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