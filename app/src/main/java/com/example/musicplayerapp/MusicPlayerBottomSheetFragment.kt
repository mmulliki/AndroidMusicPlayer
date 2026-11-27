package com.example.musicplayerapp

import android.app.Dialog
import android.content.DialogInterface
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.SeekBar
import androidx.fragment.app.activityViewModels
import com.example.musicplayerapp.databinding.FragmentMusicPlayerBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.util.concurrent.TimeUnit

// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class MusicPlayerBottomSheetFragment : BottomSheetDialogFragment() {

// *************************************************************************************************
// *                                        Variables                                              *
// *************************************************************************************************

    private var param1: String? = null
    private var param2: String? = null

    private var _binding: FragmentMusicPlayerBottomSheetBinding? = null
    private val binding get() = _binding!!
    private var isUserSeeking = false

    // Use shared ViewModel
    private val musicPlayerViewModel: MusicPlayerViewModel by activityViewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentMusicPlayerBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupObservers()
        setupUIListeners()

        // Set the color of the icon
        binding.shapeableImageViewAlbumCoverMusicPlayer.drawable.setTint(
            resources.getColor(setIconColor(), null)
        )

        // If Shuffle mode is true, make the button background purple and the text black.
        // Otherwise, make it transparent and purple
        changeShuffleButtonState()
        changeRepeatButtonState()

        // Initialize UI with current ViewModel state if a song is already selected
        musicPlayerViewModel.selectedMusicItem.value?.let { song ->
            updateSongDetails(song)
        }
        musicPlayerViewModel.playbackState.value?.let { state ->
            updatePlaybackButton(state)
        }
        musicPlayerViewModel.duration.value?.let { duration ->
            binding.seekBar.max = duration
            binding.textViewDuration.text = formatDuration(duration.toLong())
        }
        musicPlayerViewModel.currentPosition.value?.let { position ->
            binding.seekBar.progress = position
            binding.textViewProgress.text = formatDuration(position.toLong())
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener { dialogInterface ->
            val d = dialogInterface as BottomSheetDialog
            val bottomSheet =
                d.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) as? FrameLayout
            bottomSheet?.let {
                val behavior = BottomSheetBehavior.from(it)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
                behavior.isFitToContents = false
                val layoutParams = it.layoutParams
                layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
                it.layoutParams = layoutParams

                behavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
                    override fun onStateChanged(bottomSheet: View, newState: Int) {
                        if (newState == BottomSheetBehavior.STATE_HIDDEN || newState == BottomSheetBehavior.STATE_COLLAPSED && behavior.skipCollapsed) {
                            if (isAdded) {
                                dismissAllowingStateLoss()
                            }
                        }
                    }

                    override fun onSlide(
                        bottomSheet: View,
                        slideOffset: Float
                    ) { /* No-op for now */
                    }
                })
            }
        }
        return dialog
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        musicPlayerViewModel.fullPlayerDismissed()
        // MediaPlayer lifecycle is now managed by the ViewModel
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        // Observers are automatically removed with viewLifecycleOwner
    }

// *************************************************************************************************
// *                                    Functions                                                  *
// *************************************************************************************************
    private fun setupObservers() {
        musicPlayerViewModel.selectedMusicItem.observe(viewLifecycleOwner) { selectedSong ->
            selectedSong?.let {
                updateSongDetails(it)
                // ViewModel now handles preparing the media player
            }
        }

        musicPlayerViewModel.playbackState.observe(viewLifecycleOwner) { state ->
            updatePlaybackButton(state)
            if (state == PlaybackState.PLAYING) {
                musicPlayerViewModel.updateCurrentPosition() // Start updating progress from ViewModel
            }
        }

        musicPlayerViewModel.duration.observe(viewLifecycleOwner) { duration ->
            binding.seekBar.max = duration
            binding.textViewDuration.text = formatDuration(duration.toLong())
        }

        musicPlayerViewModel.currentPosition.observe(viewLifecycleOwner) { position ->
            if (!isUserSeeking) {
                binding.seekBar.progress = position
                binding.textViewProgress.text = formatDuration(position.toLong())
            }
        }
    }

    private fun updateSongDetails(song: Songs) {
        binding.textViewSongNameBottomSheet.text = song.title
        binding.textViewArtistBottomSheet.text = song.artist
    }

    private fun updatePlaybackButton(state: PlaybackState?) {
        when (state) {
            PlaybackState.PLAYING -> {
                binding.buttonPlayBottomSheet.contentDescription = "Pause"

                // Change the Play button Icon to baseline_pause_24
                binding.buttonPlayBottomSheet.setIconResource(R.drawable.baseline_pause_24)
            }

            PlaybackState.PAUSED -> {
                binding.buttonPlayBottomSheet.contentDescription = "Play"

                // Change the Play button Icon to baseline_play_24.xml
                binding.buttonPlayBottomSheet.setIconResource(R.drawable.baseline_play_arrow_24)
            }

            PlaybackState.STOPPED -> {
                binding.buttonPlayBottomSheet.contentDescription = "Play"

                // Change the Play button Icon to baseline_play_24.xml
                binding.buttonPlayBottomSheet.setIconResource(R.drawable.baseline_play_arrow_24)

                binding.seekBar.progress = 0
                binding.textViewProgress.text = formatDuration(0)
            }

            PlaybackState.ERROR -> {
                binding.buttonPlayBottomSheet.contentDescription = "Error"

                binding.buttonPlayBottomSheet.setIconResource(R.drawable.baseline_error_outline_24)
            }

            null -> {
                binding.buttonPlayBottomSheet.contentDescription = "Play"

                // Change the Play button Icon to baseline_play_24.xml
                binding.buttonPlayBottomSheet.setIconResource(R.drawable.baseline_play_arrow_24)
            }
        }
    }

    private fun setupUIListeners() {
        binding.buttonPlayBottomSheet.setOnClickListener {
            musicPlayerViewModel.playPause()
        }

        binding.buttonShuffleBottomSheet.setOnClickListener {
            musicPlayerViewModel.isShuffleEnabled = !musicPlayerViewModel.isShuffleEnabled

            // Change the color of the Shuffle button
            changeShuffleButtonState()
        }

        binding.buttonRepeatBottomSheet.setOnClickListener {
            musicPlayerViewModel.isRepeatEnabled = !musicPlayerViewModel.isRepeatEnabled

            changeRepeatButtonState()
        }

        binding.buttonNext.setOnClickListener {
            if (musicPlayerViewModel.isShuffleEnabled) {
                musicPlayerViewModel.playRandomSong()
            } else {
                musicPlayerViewModel.playNextSong()
            }
        }

        binding.buttonPrevious.setOnClickListener {
            musicPlayerViewModel.playPreviousSong()
        }

        binding.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    binding.textViewProgress.text = formatDuration(progress.toLong())
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isUserSeeking = true
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val targetPosition = seekBar?.progress
                isUserSeeking = false
                targetPosition?.let { musicPlayerViewModel.seekTo(it) }
            }
        })
    }

    private fun formatDuration(durationMillis: Long): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMillis)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMillis) -
                TimeUnit.MINUTES.toSeconds(minutes)
        return String.format("%01d:%02d", minutes, seconds)
    }

    // Changes the background and text color of the Shuffle button based on the current state
    fun changeShuffleButtonState() {

        // If shuffle is enabled, make the button background black and the text purple.
        // Otherwise, make it white and purple
        if (musicPlayerViewModel.isShuffleEnabled) {
            binding.buttonShuffleBottomSheet.backgroundTintList =
                binding.buttonNext.textColors
            binding.buttonShuffleBottomSheet.setTextColor(
                requireContext()
                    .getColor(R.color.black)
            )
            binding.buttonShuffleBottomSheet.iconTint =
                requireContext().getColorStateList(R.color.black)
        } else {
            binding.buttonShuffleBottomSheet.backgroundTintList = requireContext()
                .getColorStateList(android.R.color.transparent)
            binding.buttonShuffleBottomSheet.setTextColor(binding.buttonNext.textColors)
            binding.buttonShuffleBottomSheet.iconTint = binding.buttonNext.textColors
        }
    }

    // Changes the background and text color of the Repeat button based on the current state
    fun changeRepeatButtonState() {
        if (musicPlayerViewModel.isRepeatEnabled) {
            binding.buttonRepeatBottomSheet.backgroundTintList =
                binding.buttonNext.textColors
            binding.buttonRepeatBottomSheet.setTextColor(
                requireContext().getColor(R.color.black)
            )
            binding.buttonRepeatBottomSheet.iconTint =
                requireContext().getColorStateList(R.color.black)
        } else {
            binding.buttonRepeatBottomSheet.backgroundTintList = requireContext()
                .getColorStateList(android.R.color.transparent)
            binding.buttonRepeatBottomSheet.setTextColor(binding.buttonNext.textColors)
            binding.buttonRepeatBottomSheet.iconTint = binding.buttonNext.textColors
        }
    }

    // Change the icon color based on the current state
    private fun setIconColor(): Int {
        // Determine if Night Mode is active
        val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return if (currentNightMode == Configuration.UI_MODE_NIGHT_YES) {
            R.color.white
        } else {
            R.color.black
        }
    }



    companion object {
        const val TAG = "MusicPlayerBottomSheetFragment"

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            MusicPlayerBottomSheetFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}
