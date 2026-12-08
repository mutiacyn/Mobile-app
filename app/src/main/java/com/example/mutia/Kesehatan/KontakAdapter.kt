package com.example.mutia.Kesehatan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mutia.Data.model.Kontak
import com.example.mutia.databinding.ItemKontakBidanBinding

class KontakAdapter(
    private val list: List<Kontak>,
    private val waTersedia: Boolean,              // tombol WhatsApp hanya tampil jika aplikasinya terpasang
    private val onTelepon: (Kontak) -> Unit,
    private val onWhatsapp: (Kontak) -> Unit,
    private val onEdit: (Kontak) -> Unit,
    private val onHapus: (Kontak) -> Unit
) : RecyclerView.Adapter<KontakAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemKontakBidanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemKontakBidanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        with(holder.binding) {
            tvNama.text = item.nama
            tvPeran.text = item.peran
            tvTelepon.text = item.noTelepon
            tvTempat.text = item.tempatPraktik

            btnWhatsapp.visibility = if (waTersedia) View.VISIBLE else View.GONE

            btnTelepon.setOnClickListener { onTelepon(item) }
            btnWhatsapp.setOnClickListener { onWhatsapp(item) }
            btnEdit.setOnClickListener { onEdit(item) }
            btnHapus.setOnClickListener { onHapus(item) }
        }
    }

    override fun getItemCount(): Int = list.size
}
