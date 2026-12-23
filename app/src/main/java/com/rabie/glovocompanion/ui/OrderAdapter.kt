package com.rabie.glovocompanion.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.rabie.glovocompanion.data.OrderEvent
import com.rabie.glovocompanion.databinding.ItemOrderBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderAdapter : ListAdapter<OrderEvent, OrderAdapter.OrderViewHolder>(DIFF_CALLBACK) {

    private val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        val binding = ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return OrderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        holder.bind(getItem(position), dateFormat)
    }

    class OrderViewHolder(private val binding: ItemOrderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(event: OrderEvent, dateFormat: SimpleDateFormat) {
            binding.orderTitleText.text = event.title.ifBlank { "Glovo Rider" }
            binding.orderBodyText.text = event.text
            binding.orderTimeText.text = dateFormat.format(Date(event.timestamp))
            binding.orderAmountText.text = event.amount?.let { "%.2f MAD".format(it) } ?: ""
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<OrderEvent>() {
            override fun areItemsTheSame(oldItem: OrderEvent, newItem: OrderEvent) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: OrderEvent, newItem: OrderEvent) =
                oldItem == newItem
        }
    }
}
