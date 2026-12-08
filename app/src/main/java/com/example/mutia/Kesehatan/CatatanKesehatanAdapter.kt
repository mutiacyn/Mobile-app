package com.example.mutia.Kesehatan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mutia.Data.model.CatatanKesehatan
import com.example.mutia.Data.model.FormatWaktu
import com.example.mutia.Data.model.JenisKesehatan
import com.example.mutia.databinding.ItemCatatanKesehatanBinding

class CatatanKesehatanAdapter(
    private val list: List<CatatanKesehatan>,
    private val onEdit: (CatatanKesehatan) -> Unit,
    private val onHapus: (CatatanKesehatan) -> Unit
) : RecyclerView.Adapter<CatatanKesehatanAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCatatanKesehatanBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCatatanKesehatanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        // list urut dari terbaru, jadi catatan sebelumnya (jenis sama) ada di posisi setelahnya
        val sebelumnya = list.drop(position + 1).firstOrNull { it.jenis == item.jenis }
        val status = JenisKesehatan.status(item, sebelumnya)

        with(holder.binding) {
            tvJenis.text = item.jenis
            tvNilai.text = JenisKesehatan.nilaiLengkap(item.jenis, item.nilai)
            tvTanggal.text = FormatWaktu(item.tanggal, item.jam)
            tvKeterangan.text = item.keterangan

            tvStatus.text = status.teks
            tvStatus.setTextColor(status.warnaTeks)
            tvStatus.setBackgroundColor(status.warnaLatar)

            btnEdit.setOnClickListener { onEdit(item) }
            btnHapus.setOnClickListener { onHapus(item) }
        }
    }

    override fun getItemCount(): Int = list.size
}
