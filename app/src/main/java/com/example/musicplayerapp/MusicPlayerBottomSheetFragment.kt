package com.example.musicplayerapp

import android.app.Dialog
import android.content.DialogInterface
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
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
import androidx.core.net.toUri
import java.util.concurrent.TimeUnit

// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

class MusicPlayerBottomSheetFragment : BottomSheetDialogFragment() {

    private var param1: String? = null
    private var param2: String? = null

    private var _binding: FragmentMusicPlayerBottomSheetBinding? = null
    private val binding get() = _binding!!

    private var mediaPlayer: MediaPlayer? = null

    private var isPlaying = false

    // Handler and Runnable for updating the SeekBar
    private lateinit var progressBarHandler: Handler
    private lateinit var progressBarRunnable: Runnable

    private var desiredSeekPosition: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
        progressBarHandler = Handler(Looper.getMainLooper())
    }

    private val musicPlayerViewModel: MusicPlayerViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentMusicPlayerBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        releaseMediaPlayer()
        _binding = null
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Observe the selected music item in the ViewModel
        musicPlayerViewModel.selectedMusicItem.observe(viewLifecycleOwner) { selectedSong ->
            binding.textViewSongNameBottomSheet.text = selectedSong.title
            binding.textView4.text = selectedSong.artist
            playSong(selectedSong.contentUri.toUri())
            isPlaying = true
        }

        // Handle play/pause button click
        binding.buttonPlayBottomSheet.setOnClickListener {
            if (isPlaying) {
                pauseSong()
                binding.buttonPlayBottomSheet.text = "Play"
                isPlaying = false
            } else {
                resumeSong()
                binding.buttonPlayBottomSheet.text = "Pause"
                isPlaying = true
            }
        }

        // Initialize ProgressBar and Time TextViews
        binding.seekBar.progress = 0
        binding.textViewProgress.text = formatDuration(0)
        binding.textViewDuration.text = formatDuration(0)

        // Implement SeekBar functionality
        binding.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                // Calculate the new position based on the progress.
                val newPosition = mediaPlayer!!.duration * progress / 100

                // If the user is interacting with the SeekBar, update the MediaPlayer position.
                // If the MediaPlayer is playing, update SeekBar to selected position. Else, save it.
                if (fromUser && mediaPlayer != null && mediaPlayer!!.isPlaying) {
                    mediaPlayer?.seekTo(progress)
                    binding.textViewProgress.text = formatDuration(
                        newPosition.toLong()
                    )
                } else if (fromUser && mediaPlayer != null && !mediaPlayer!!.isPlaying) {
                    desiredSeekPosition = newPosition
                    binding.textViewProgress.text = formatDuration(
                        progress.toLong()
                    )
                }
            }

            override fun onStartTrackingTouch(p0: SeekBar?) {
            }

            override fun onStopTrackingTouch(p0: SeekBar?) {
            }
        })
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
                behavior.skipCollapsed = true // Important to go directly to expanded
                behavior.isFitToContents = false // Allows it to expand to full height
                // No dimming: The default BottomSheetDialog style might not dim much,
                // or you can set a custom theme for the dialog if needed.
                // Forcing full height
                val layoutParams = it.layoutParams
                layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
                it.layoutParams = layoutParams

                behavior.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
                    override fun onStateChanged(bottomSheet: View, newState: Int) {
                        if (newState == BottomSheetBehavior.STATE_HIDDEN || newState == BottomSheetBehavior.STATE_COLLAPSED && behavior.skipCollapsed) {
                            // If user drags it to a point where it would hide or collapse (and skipCollapsed is true)
                            // then dismiss it.
                            if (isAdded) { // Check if fragment is still added to prevent crash
                                dismissAllowingStateLoss() // Use dismissAllowingStateLoss if state changes can happen rapidly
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
        releaseMediaPlayer()
    }



    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment MusicPlayerBottomSheetFragment.
         */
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
// *************************************************************************************************
// *                                         Functions                                             *
// *************************************************************************************************

    fun playSong(songUri: Uri) {
        // Release any existing MediaPlayer instance
        releaseMediaPlayer()

        mediaPlayer = MediaPlayer().apply {
            try {
                // Sets the data source, keep the device awake while playing
                setDataSource(requireContext(), songUri)
                setWakeMode(requireContext(), PowerManager.PARTIAL_WAKE_LOCK) // Keep CPU running during playback

               // Prepare and start playback
                setOnPreparedListener {
                    start()
                    // You can update UI here (e.g., show playing state, duration)
                    // Sets the maximum value of the SeekBar to the duration of the song
                    // and displays the duration in the TextView
                    binding.seekBar.max = it.duration
                    binding.textViewDuration.text = formatDuration(it.duration.toLong())

                    // Start updating the SeekBar
                    updateProgressBar()
                }

                // Handle completion event
                setOnCompletionListener {
                    // Handle song completion (e.g., play next song, update UI)
                    releaseMediaPlayer() // Good practice to release after completion if not playing next
                    // Stop progress bar update
                    releaseMediaPlayer()
                    stopProgressBarUpdates()
                }

                // Handle errors
                setOnErrorListener { mp, what, extra ->
                    releaseMediaPlayer()
                    true // Return true to indicate the error has been handled
                }

                // Prepare the MediaPlayer
                prepareAsync()
                binding.buttonPlayBottomSheet.text = "Pause"
            } catch (_: Exception) {
                releaseMediaPlayer()
                // Handle exceptions (e.g., file not found, invalid URI)
            }
        }
    }

    // Paused the current song playback
    fun pauseSong() {
        if (mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            // Update UI
            stopProgressBarUpdates()
        }
    }

    // Resume playback from the current position
    fun resumeSong() {
        if (mediaPlayer != null && !(mediaPlayer!!.isPlaying)) {
            // This is currently not working. The desiredSeekPosition is not being applied.
            // It needs to be used in updateProgressBar() to update the SeekBar position.
            desiredSeekPosition?.let {
                // Apply desired seek position if it exists
                desiredSeekPosition?.let { seekPos ->
                    if (seekPos >= 0 && seekPos <= mediaPlayer!!.duration) { // Basic validation
                        mediaPlayer?.seekTo(seekPos)
                        // Update current time text immediately after seek before starting
                        binding.textViewProgress.text = formatDuration(seekPos.toLong())
                        binding.seekBar.progress = seekPos // Also update progress bar visually
                    }
                    desiredSeekPosition = null // Clear after applying
                }
            }
            mediaPlayer?.start()
            // Update UI
            updateProgressBar()
        }
    }

    // Update the SeekBar progress every second. Called from playSong() & resumeSong()
    private fun updateProgressBar() {
        // Assigns the current position of the media player to the SeekBar. Converts the
        // currentPosition value to a timestamp string, and updates the TextView.
        progressBarRunnable = object : Runnable {
            override fun run() {
                try {
                    if (mediaPlayer != null && isPlaying) {
                        val currentPosition = mediaPlayer!!.currentPosition
                        binding.seekBar.progress = currentPosition
                        binding.textViewProgress.text = formatDuration(currentPosition.toLong())
                        progressBarHandler.post(this)
                    }
                } catch (e: Exception) {
                    Log.e("ProgressBar", "MediaPlayer in invalid state during progress update.", e)
                    // This can happen if mediaPlayer is released while runnable is still pending
                    stopProgressBarUpdates()

                }
            }

        }
        progressBarHandler.postDelayed(progressBarRunnable, 1000)
    }

    // Stop updating the SeekBar
    private fun stopProgressBarUpdates() {
     if (::progressBarRunnable.isInitialized) {
         progressBarHandler.removeCallbacks (progressBarRunnable)
     }
    }

    // Helper function to format the duration in minutes:seconds format
    private fun formatDuration(durationMillis: Long): String {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(durationMillis)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(durationMillis) -
                TimeUnit.MINUTES.toSeconds(minutes)
        return String.format("%01d:%02d", minutes, seconds)
    }

    // Release MediaPlayer resources, and reset variables and UI
    private fun releaseMediaPlayer() {
        mediaPlayer?.release()
        mediaPlayer = null
        isPlaying = false

        binding.seekBar.progress = 0
        binding.textViewProgress.text = formatDuration(0)
        binding.textViewDuration.text = formatDuration(0)
        binding.buttonPlayBottomSheet.text = "Play"
    }

}