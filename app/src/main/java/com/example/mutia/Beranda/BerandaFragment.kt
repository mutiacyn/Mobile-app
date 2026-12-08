package com.example.mutia.Beranda

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.mutia.BaseActivity
import com.example.mutia.Data.AppDatabase
import com.example.mutia.Data.Entity.JadwalEntity
import com.example.mutia.DetailActivity
import com.example.mutia.Edukasi.EdukasiActivity
import com.example.mutia.Kehamilan.KehamilanActivity
import com.example.mutia.Profil.ProfilPref
import com.example.mutia.R
import com.example.mutia.databinding.FragmentBerandaBinding
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

class BerandaFragment : Fragment() {

    private var _binding: FragmentBerandaBinding? = null
    private val binding get() = _binding!!
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentBerandaBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnKesehatanIbu.setOnClickListener {
            (requireActivity() as? BaseActivity)?.navigateToTab(R.id.health)
        }
        binding.btnKalkulatorKehamilan.setOnClickListener {
            startActivity(Intent(requireContext(), KehamilanActivity::class.java))
        }
        binding.btnKalender.setOnClickListener {
            (requireActivity() as? BaseActivity)?.navigateToTab(R.id.jadwal)
        }
        binding.btnArtikelKesehatan.setOnClickListener {
            val intent = Intent(requireContext(), WebViewActivity::class.java)
            startActivity(intent)
        }
        binding.btnEdukasi.setOnClickListener {
            startActivity(Intent(requireContext(), EdukasiActivity::class.java))
        }
        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbar)

        // 3. Konfigurasi Judul, Subtitle, Logo, dan Navigation Icon
        super.onViewCreated(view, savedInstanceState)

        activity.setSupportActionBar(binding.toolbar)
        activity.supportActionBar?.apply {
            title = "Beranda"       // jarak dengan logo diatur oleh momcare_logo_toolbar (inset 12dp)
            subtitle = "MomCare"
            setDisplayHomeAsUpEnabled(false)   // tidak ada ikon kembali
            setDisplayShowHomeEnabled(true)    // dibutuhkan supaya logo tampil
            setLogo(R.drawable.momcare_logo_toolbar)
            setDisplayUseLogoEnabled(true)
        }

        // Kartu Janji Mendatang: ketuk untuk membuka tab Jadwal
        binding.cardJanjiMendatang.setOnClickListener {
            (requireActivity() as? BaseActivity)?.navigateToTab(R.id.jadwal)
        }

        pasangOptionMenu()
    }

    // Option menu (titik tiga) di toolbar Beranda.
    // MenuProvider terikat ke viewLifecycleOwner: otomatis hilang saat pindah tab.
    private fun pasangOptionMenu() {
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_beranda, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.menuKalkulator -> {
                        startActivity(Intent(requireContext(), KehamilanActivity::class.java))
                        true
                    }
                    R.id.menuEdukasi -> {
                        startActivity(Intent(requireContext(), EdukasiActivity::class.java))
                        true
                    }
                    R.id.menuTentang -> {
                        startActivity(Intent(requireContext(), DetailActivity::class.java))
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    // Dimuat ulang setiap Beranda tampil, termasuk setelah menambah/menghapus jadwal
    override fun onResume() {
        super.onResume()
        // Sapaan memakai nama dari halaman Profil, contoh: "Haloo, Ibu Mutia"
        val namaProfil = ProfilPref.baca(requireContext()).nama
        binding.textView10.text = "Haloo, ${ProfilPref.namaPanggilan(namaProfil)}"
        muatJanjiMendatang()
    }

    // [ROOM] Ambil jadwal terdekat yang belum lewat untuk kartu Janji Mendatang
    private fun muatJanjiMendatang() {
        val ctx = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            val semua = try {
                AppDatabase.getInstance(ctx).jadwalDao().getAll()   // urut tanggal & jam
            } catch (e: Exception) {
                emptyList()
            }
            if (_binding == null) return@launch

            val sekarang = LocalDateTime.now()
            val terdekat = semua.firstOrNull { waktuJadwal(it)?.isAfter(sekarang) == true }
            tampilkanJanji(terdekat)
        }
    }

    private fun waktuJadwal(jadwal: JadwalEntity): LocalDateTime? = try {
        LocalDateTime.of(LocalDate.parse(jadwal.dateKey), LocalTime.parse(jadwal.jam))
    } catch (e: Exception) {
        null
    }

    private fun tampilkanJanji(jadwal: JadwalEntity?) {
        if (jadwal == null) {
            // Keadaan kosong: belum ada jadwal mendatang
            binding.tvTitleJanji.text = "Belum ada janji"
            binding.cardBadgeCountdown.visibility = View.GONE
            binding.tvTanggalJanji.text = "Tambahkan jadwal kontrol di tab Jadwal"
            binding.tvKeteranganJanji.text = "Ketuk kartu ini untuk membuka Jadwal"
            return
        }

        val tanggal = LocalDate.parse(jadwal.dateKey)
        val formatTanggal = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("id", "ID"))
        binding.tvTitleJanji.text = jadwal.title
        binding.tvTanggalJanji.text =
            "${tanggal.format(formatTanggal)} • ${jadwal.jam.replace(':', '.')} WIB"
        binding.tvKeteranganJanji.text = "${jadwal.kategori} • ${jadwal.status}"

        // Hitung mundur: Hari ini / Besok / H-n Hari
        val selisihHari = ChronoUnit.DAYS.between(LocalDate.now(), tanggal)
        binding.tvBadgeCountdown.text = when (selisihHari) {
            0L -> "Hari ini"
            1L -> "Besok"
            else -> "H-$selisihHari Hari"
        }
        binding.cardBadgeCountdown.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}