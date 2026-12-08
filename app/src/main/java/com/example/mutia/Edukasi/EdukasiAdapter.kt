package com.example.mutia.Edukasi

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.mutia.databinding.ItemEdukasiBinding

class EdukasiAdapter(
    private val itemList: List<EdukasiModel>,
    private val tinggiFotoDp: Int = 140,      // grid Nutrisi: 140dp, list Tips/Aktivitas: lebih tinggi
    private val onItemClick: (EdukasiModel) -> Unit
) : RecyclerView.Adapter<EdukasiAdapter.EdukasiViewHolder>() {

    // Warna latar lembut selama foto dimuat / jika gagal dimuat (tanpa internet)
    private val warnaLatar = listOf("#FCE4EC", "#F3E5F5", "#E8F5E9", "#FFF3E0", "#E3F2FD")

    // ViewHolder: menyimpan binding dari item_edukasi.xml untuk satu baris
    inner class EdukasiViewHolder(val binding: ItemEdukasiBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EdukasiViewHolder {
        val binding = ItemEdukasiBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        val density = parent.resources.displayMetrics.density
        binding.layoutGambar.layoutParams.height = (tinggiFotoDp * density).toInt()
        binding.tvDurasi.background = GradientDrawable().apply {
            setColor(Color.WHITE)
            cornerRadius = 50 * density
        }
        return EdukasiViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EdukasiViewHolder, position: Int) {
        val item = itemList[position]
        with(holder.binding) {
            // Aktivitas: "20 menit • keterangan" -> durasi jadi label di atas foto
            val bagian = item.subtitle.split(" • ", limit = 2)
            if (bagian.size == 2) {
                tvDurasi.text = bagian[0]
                tvDurasi.visibility = View.VISIBLE
                tvEdukasiSubtitle.text = bagian[1]
            } else {
                tvDurasi.visibility = View.GONE
                tvEdukasiSubtitle.text = item.subtitle
            }
            tvEdukasiTitle.text = item.title
            tvKreditFoto.text = item.kreditFoto

            // Foto dari internet (Wikimedia Commons) lewat Glide.
            // Header User-Agent dikirim sesuai kebijakan Wikimedia untuk aplikasi.
            val latar = ColorDrawable(Color.parseColor(warnaLatar[position % warnaLatar.size]))
            val url = GlideUrl(
                item.fotoUrl,
                LazyHeaders.Builder()
                    .addHeader("User-Agent", "MomCare/1.0 (Android; aplikasi edukasi kehamilan)")
                    .build()
            )
            Glide.with(imgEdukasi)
                .load(url)
                .placeholder(latar)
                .error(latar)
                .centerCrop()
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(imgEdukasi)

            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = itemList.size
}
