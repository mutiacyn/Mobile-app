package com.example.mutia.Kesehatan

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mutia.Data.Api.RetrofitClient
import com.example.mutia.Data.model.CatatanKesehatan
import com.example.mutia.Data.model.FormatWaktu
import com.example.mutia.Data.model.JenisKesehatan
import com.example.mutia.Data.model.StatusKesehatan
import com.example.mutia.R
import com.example.mutia.databinding.FragmentKesehatanBinding
import com.example.mutia.databinding.ItemRiwayatKesehatanBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class KesehatanFragment : Fragment() {

    private var _binding: FragmentKesehatanBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentKesehatanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbar)

        activity.supportActionBar?.apply {
            title = "Kesehatan"
            subtitle = "MomCare"
            setDisplayHomeAsUpEnabled(false)
            setDisplayShowHomeEnabled(true)
            setLogo(R.drawable.momcare_logo_toolbar)
            setDisplayUseLogoEnabled(true)
        }

        binding.btnTambahData.setOnClickListener {
            startActivity(Intent(requireContext(), CatatanKesehatanActivity::class.java))
        }

        binding.btnKontakBidan.setOnClickListener {
            startActivity(Intent(requireContext(), KontakBidanActivity::class.java))
        }

        binding.tvRiwayatDetail.setOnClickListener {
            startActivity(Intent(requireContext(), CatatanKesehatanActivity::class.java))
        }

        binding.tvSemuaCatatan.setOnClickListener {
            startActivity(Intent(requireContext(), CatatanKesehatanActivity::class.java))
        }
    }

    // Dimuat ulang setiap tab tampil, termasuk setelah kembali dari halaman tambah/edit catatan
    override fun onResume() {
        super.onResume()
        loadData()
    }

    private fun loadData() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    RetrofitClient.kesehatanService.getKesehatan(RetrofitClient.API_KEY)
                }
                if (_binding == null) return@launch
                tampilkanVital(result)
                tampilkanRiwayat(result)
            } catch (e: Exception) {
                Log.e("SUPABASE", "Gagal memuat data kesehatan", e)
                context?.let {
                    Toast.makeText(it, "Gagal memuat data kesehatan: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Kartu Parameter Vital Harian: nilai terbaru per jenis (data dari Supabase sudah urut terbaru dulu)
    private fun tampilkanVital(list: List<CatatanKesehatan>) {
        isiKartuVital(list, JenisKesehatan.BERAT, binding.tvBeratNilai, binding.tvBeratStatus)
        isiKartuVital(list, JenisKesehatan.TEKANAN, binding.tvTekananNilai, binding.tvTekananStatus)
        isiKartuVital(list, JenisKesehatan.NADI, binding.tvNadiNilai, binding.tvNadiStatus)
        isiKartuVital(list, JenisKesehatan.SUHU, binding.tvSuhuNilai, binding.tvSuhuStatus)
    }

    private fun isiKartuVital(
        list: List<CatatanKesehatan>,
        jenis: String,
        tvNilai: TextView,
        tvStatus: TextView
    ) {
        val dataJenis = list.filter { it.jenis == jenis }
        val terbaru = dataJenis.getOrNull(0)

        if (terbaru == null) {
            tvNilai.text = "-"
            aturStatus(tvStatus, JenisKesehatan.BELUM_ADA_DATA, pakaiCentang = false)
            return
        }

        // Tekanan darah ditampilkan tanpa satuan agar muat di kartu (seperti desain awal)
        tvNilai.text = if (jenis == JenisKesehatan.TEKANAN) terbaru.nilai
        else JenisKesehatan.nilaiLengkap(jenis, terbaru.nilai)

        aturStatus(tvStatus, JenisKesehatan.status(terbaru, dataJenis.getOrNull(1)), pakaiCentang = true)
    }

    // Riwayat Kesehatan: 3 catatan terbaru
    private fun tampilkanRiwayat(list: List<CatatanKesehatan>) {
        binding.llRiwayat.removeAllViews()
        binding.tvRiwayatKosong.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE

        list.take(3).forEachIndexed { index, item ->
            val sebelumnya = list.drop(index + 1).firstOrNull { it.jenis == item.jenis }
            val itemBinding = ItemRiwayatKesehatanBinding.inflate(layoutInflater, binding.llRiwayat, false)

            with(itemBinding) {
                tvTanggal.text = FormatWaktu(item.tanggal, item.jam)
                tvJudul.text = "${item.jenis} ${JenisKesehatan.nilaiLengkap(item.jenis, item.nilai)}"
                tvKeterangan.text = item.keterangan
                tvKeterangan.visibility = if (item.keterangan.isBlank()) View.GONE else View.VISIBLE
                aturStatus(tvStatus, JenisKesehatan.status(item, sebelumnya), pakaiCentang = false)
                aturIkon(this, item.jenis)

                root.setOnClickListener {
                    startActivity(Intent(requireContext(), CatatanKesehatanActivity::class.java))
                }
            }
            binding.llRiwayat.addView(itemBinding.root)
        }
    }

    private fun aturStatus(tv: TextView, status: StatusKesehatan, pakaiCentang: Boolean) {
        val normal = status.warnaLatar == Color.parseColor("#DFF5E5")
        tv.text = if (pakaiCentang && normal) "✓ ${status.teks}" else status.teks
        tv.setTextColor(status.warnaTeks)
        tv.setBackgroundColor(status.warnaLatar)
    }

    // Ikon & warna mengikuti desain kartu riwayat sebelumnya
    private fun aturIkon(item: ItemRiwayatKesehatanBinding, jenis: String) {
        val (ikon, latar, warna) = when (jenis) {
            JenisKesehatan.BERAT -> Triple(android.R.drawable.ic_menu_crop, "#FCE4EC", "#8A4B5E")
            JenisKesehatan.PEMERIKSAAN -> Triple(android.R.drawable.ic_menu_my_calendar, "#FFEFE0", "#E07B39")
            else -> Triple(android.R.drawable.ic_menu_agenda, "#E3F6EE", "#2E9E75")
        }
        item.ivIcon.setImageResource(ikon)
        item.ivIcon.setBackgroundColor(Color.parseColor(latar))
        item.ivIcon.setColorFilter(Color.parseColor(warna))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
