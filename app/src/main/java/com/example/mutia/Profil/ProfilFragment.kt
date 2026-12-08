
package com.example.mutia.Profil

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.signature.ObjectKey
import com.example.mutia.DetailActivity
import com.example.mutia.LoginActivity
import com.example.mutia.R
import com.example.mutia.databinding.FragmentProfilBinding
import com.example.mutia.databinding.ItemMenuProfilBinding

class ProfilFragment : Fragment() {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    // Data menu Profil
    private val dataList = listOf(
        "Notifikasi & Pengingat",
        "Keamanan Akun & PIN",
        "Pengaturan Aplikasi & Bahasa",
        "Pusat Bantuan & Tanya Bidan",
        "Detail Aplikasi",
        "Keluar dari Akun"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentProfilBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ctx = requireContext()

        // Toolbar
        val activity = requireActivity() as AppCompatActivity
        activity.setSupportActionBar(binding.toolbar)

        activity.supportActionBar?.apply {
            title = "Profil"
            subtitle = "MomCare"
            setDisplayHomeAsUpEnabled(false)
            setDisplayShowHomeEnabled(true)
            setLogo(R.drawable.momcare_logo_toolbar)
            setDisplayUseLogoEnabled(true)
        }

        // Background komponen profil
        binding.tvBadgeVerifikasi.background = bentuk(
            Color.parseColor("#FBE4EC")
        )

        binding.tvCentang.background = bentuk(
            Color.parseColor("#2E9E75"),
            true
        )

        binding.btnEditProfil.background = bentuk(
            Color.parseColor("#F8E6EE"),
            true
        )

        // Tombol notifikasi
        binding.imgBell.setOnClickListener {
            Toast.makeText(
                ctx,
                "Notifikasi",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Tombol edit profil -> halaman Edit Profil
        binding.btnEditProfil.setOnClickListener { bukaEditProfil() }

        // ListView dengan item custom (ikon + judul + panah)
        binding.listViewMenu.adapter = MenuProfilAdapter()

        // Versi aplikasi di bawah daftar menu
        val versi = try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName
        } catch (e: Exception) {
            null
        }
        binding.tvVersi.text = "MomCare versi ${versi ?: "1.0"}"

        pasangOptionMenu()

        // Aksi ketika item ListView diklik
        binding.listViewMenu.setOnItemClickListener { _, _, position, _ ->

            val selectedItem = dataList[position]

            when (selectedItem) {

                "Detail Aplikasi" -> {
                    bukaDetailAplikasi()
                }

                "Keluar dari Akun" -> {
                    tampilkanDialogLogout()
                }

                else -> {
                    Toast.makeText(
                        requireContext(),
                        "Kamu memilih: $selectedItem",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    // Data profil dimuat ulang setiap halaman tampil (termasuk setelah Edit Profil disimpan)
    override fun onResume() {
        super.onResume()
        tampilkanProfil()
    }

    private fun tampilkanProfil() {
        val ctx = requireContext()
        val data = ProfilPref.baca(ctx)
        binding.tvNama.text = data.nama
        binding.tvEmail.text = data.email.ifEmpty { "Email belum diisi" }
        binding.tvTelepon.text = data.telepon.ifEmpty { "No. telepon belum diisi" }

        // Foto profil: foto pilihan Ibu (jika ada), atau gambar bawaan.
        // (URL avatar lama avatar.iran.liara.run sudah tidak aktif / 404)
        val fileFoto = ProfilPref.fileFoto(ctx)
        val request = if (fileFoto.exists()) {
            // signature: agar Glide memuat ulang saat foto diganti
            Glide.with(this).load(fileFoto).signature(ObjectKey(fileFoto.lastModified()))
        } else {
            Glide.with(this).load(R.drawable.logo_ibu_hamil)
        }
        request.circleCrop().into(binding.imgAvatar)
    }

    // Option menu (titik tiga) di toolbar Profil.
    // MenuProvider terikat ke viewLifecycleOwner: otomatis hilang saat pindah tab.
    private fun pasangOptionMenu() {
        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.menu_profil, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.menuEditProfil -> {
                        bukaEditProfil()
                        true
                    }
                    R.id.menuBagikan -> {
                        bagikanAplikasi()
                        true
                    }
                    R.id.menuKeluar -> {
                        tampilkanDialogLogout()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    // Bagikan ajakan memakai MomCare lewat pilihan berbagi bawaan Android (WhatsApp, dll.)
    private fun bagikanAplikasi() {
        val teks = "Yuk pakai MomCare! Aplikasi pendamping kehamilan untuk mencatat kesehatan, " +
                "jadwal pemeriksaan dengan pengingat, kalkulator usia kehamilan & HPL, " +
                "dan edukasi seputar kehamilan."
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "MomCare")
            putExtra(Intent.EXTRA_TEXT, teks)
        }
        startActivity(Intent.createChooser(intent, "Bagikan MomCare lewat"))
    }

    private fun bukaEditProfil() {
        startActivity(Intent(requireContext(), EditProfilActivity::class.java))
    }

    // Ikon untuk setiap menu (urutannya sama dengan dataList)
    private val ikonMenu = listOf(
        R.drawable.ic_bell,
        android.R.drawable.ic_lock_idle_lock,
        R.drawable.ic_pengaturan,
        android.R.drawable.ic_menu_help,
        android.R.drawable.ic_menu_info_details,
        android.R.drawable.ic_lock_power_off
    )

    // Adapter ListView: ikon dalam kotak pink, judul, dan panah; "Keluar dari Akun" berwarna merah
    private inner class MenuProfilAdapter :
        ArrayAdapter<String>(requireContext(), 0, dataList) {

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val itemBinding = if (convertView == null) {
                ItemMenuProfilBinding.inflate(layoutInflater, parent, false)
            } else {
                ItemMenuProfilBinding.bind(convertView)
            }

            val judul = dataList[position]
            val keluar = judul == "Keluar dari Akun"
            val warna = Color.parseColor(if (keluar) "#C0392B" else "#8A4B5E")

            itemBinding.tvJudulMenu.text = judul
            itemBinding.tvJudulMenu.setTextColor(Color.parseColor(if (keluar) "#C0392B" else "#33252D"))
            itemBinding.imgIkonMenu.setImageResource(ikonMenu[position])
            itemBinding.imgIkonMenu.setColorFilter(warna)
            itemBinding.imgIkonMenu.background = GradientDrawable().apply {
                setColor(Color.parseColor(if (keluar) "#FDE2E1" else "#FCE4EC"))
                cornerRadius = 12 * resources.displayMetrics.density
            }
            itemBinding.tvPanah.visibility = if (keluar) View.GONE else View.VISIBLE
            return itemBinding.root
        }
    }

    // Membuka halaman Detail Aplikasi
    private fun bukaDetailAplikasi() {
        val intent = Intent(
            requireContext(),
            DetailActivity::class.java
        )

        startActivity(intent)
    }

    // Dialog Logout
    private fun tampilkanDialogLogout() {

        val sharedPref = requireContext().getSharedPreferences(
            "user_pref",
            Context.MODE_PRIVATE
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { dialog, _ ->

                sharedPref.edit().clear().apply()

                dialog.dismiss()

                val intent = Intent(
                    requireContext(),
                    LoginActivity::class.java
                )

                intent.flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                startActivity(intent)
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    // Membuat background komponen
    private fun bentuk(
        color: Int,
        oval: Boolean = false
    ): GradientDrawable {

        val drawable = GradientDrawable()

        drawable.shape = if (oval) {
            GradientDrawable.OVAL
        } else {
            GradientDrawable.RECTANGLE
        }

        drawable.setColor(color)
        drawable.cornerRadius = 8f

        return drawable
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
