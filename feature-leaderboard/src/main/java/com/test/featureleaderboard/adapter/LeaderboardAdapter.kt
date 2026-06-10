package com.test.featureleaderboard.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.test.featureleaderboard.databinding.ItemLeaderboardBinding
import com.test.featureleaderboard.model.LeaderboardUser

class LeaderboardAdapter : ListAdapter<LeaderboardUser, LeaderboardAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLeaderboardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ViewHolder(private val binding: ItemLeaderboardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(user: LeaderboardUser) {
            binding.tvRank.text = "${user.rank}."
            binding.tvName.text = user.username
            binding.tvScore.text = "${user.score}"

            if (user.userId == "5") {
                binding.root.setBackgroundColor(Color.parseColor("#FF5A00"))
            } else {
                binding.root.setBackgroundColor(Color.TRANSPARENT)
            }

            binding.imgUpdateView.animate().cancel()

            if (user.isUpdated) {
                binding.imgUpdateView.apply {
                    alpha = 1f
                    visibility = View.VISIBLE

                    animate()
                        .alpha(0f)
                        .setDuration(500)
                        .setListener(object : android.animation.AnimatorListenerAdapter() {
                            override fun onAnimationEnd(animation: android.animation.Animator) {
                                visibility = View.GONE
                            }
                        })
                }
            } else {
                binding.imgUpdateView.visibility = View.GONE
            }
        }
    }
    class DiffCallback : DiffUtil.ItemCallback<LeaderboardUser>() {
        override fun areItemsTheSame(oldItem: LeaderboardUser, newItem: LeaderboardUser): Boolean {
            return oldItem.username == newItem.username
        }

        override fun areContentsTheSame(oldItem: LeaderboardUser, newItem: LeaderboardUser): Boolean {
            return oldItem == newItem
        }
    }
}