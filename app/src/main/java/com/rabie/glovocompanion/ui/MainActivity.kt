package com.rabie.glovocompanion.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.rabie.glovocompanion.data.AppDatabase
import com.rabie.glovocompanion.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val adapter = OrderAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.ordersRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.ordersRecyclerView.adapter = adapter

        val dao = AppDatabase.getInstance(applicationContext).orderDao()

        dao.observeAll().observe(this) { orders ->
            adapter.submitList(orders)
            binding.emptyStateText.visibility = if (orders.isEmpty()) View.VISIBLE else View.GONE
        }

        dao.observeCount().observe(this) { count ->
            binding.ordersCountText.text = getString(com.rabie.glovocompanion.R.string.stats_orders, count ?: 0)
        }

        dao.observeTotal().observe(this) { total ->
            binding.totalAmountText.text = getString(com.rabie.glovocompanion.R.string.stats_total, total ?: 0.0)
        }

        binding.grantAccessButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }

        binding.clearButton.setOnClickListener {
            lifecycleScope.launch {
                dao.clearAll()
            }
        }
    }
}
