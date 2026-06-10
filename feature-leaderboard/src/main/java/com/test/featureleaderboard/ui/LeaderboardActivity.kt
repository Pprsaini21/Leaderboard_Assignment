package com.test.featureleaderboard.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.test.corescoreengine.ScoreGenerator
import com.test.featureleaderboard.R
import com.test.featureleaderboard.adapter.LeaderboardAdapter
import com.test.featureleaderboard.databinding.ActivityLeaderboardBinding
import com.test.featureleaderboard.domain.LeaderboardRepository
import kotlinx.coroutines.launch

class LeaderboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLeaderboardBinding
    private val leaderboardAdapter = LeaderboardAdapter()

    private lateinit var viewModel: LeaderboardViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLeaderboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupUi()

        val scoreGenerator = ScoreGenerator()
        val repository = LeaderboardRepository(scoreGenerator)

        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LeaderboardViewModel(repository) as T
            }
        })[LeaderboardViewModel::class.java]

        setupRecyclerView()
        observeLeaderboard()
    }

    private fun setupUi(){
        val appBarLayout = findViewById<com.google.android.material.appbar.AppBarLayout>(R.id.appBarLayout)
        val llScrollStateWidgets = findViewById<android.view.View>(R.id.llScrollStateWidgets)

        llScrollStateWidgets.visibility = android.view.View.GONE

        appBarLayout.addOnOffsetChangedListener { appBar, verticalOffset ->
            val totalScrollRange = appBar.totalScrollRange

            if (Math.abs(verticalOffset) >= totalScrollRange - 50) {
                if (llScrollStateWidgets.visibility != android.view.View.VISIBLE) {
                    llScrollStateWidgets.visibility = android.view.View.VISIBLE
                }
            } else {
                if (llScrollStateWidgets.visibility != android.view.View.GONE) {
                    llScrollStateWidgets.visibility = android.view.View.GONE
                }
            }
        }
    }

    private fun setupRecyclerView() {
        binding.rvLeaderboard.apply {
            layoutManager = LinearLayoutManager(this@LeaderboardActivity)
            adapter = leaderboardAdapter

            (itemAnimator as? androidx.recyclerview.widget.SimpleItemAnimator)?.supportsChangeAnimations = false
        }
    }

    private fun observeLeaderboard() {
        lifecycleScope.launch {
            // repeatOnLifecycle context switches safely to prevent background memory leaks
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.leaderboardState.collect { list ->
                    leaderboardAdapter.submitList(list)
                }
            }
        }
    }
}
