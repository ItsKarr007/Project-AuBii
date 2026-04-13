package karimah.zakkiyah.projectaubii

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import karimah.zakkiyah.projectaubii.databinding.FragmentDashboardBinding  // ← Pastikan import ini
import java.text.NumberFormat
import java.util.Locale

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!   // safe call setelah onCreateView

    private lateinit var db: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())

        try {
            // Cara Locale yang direkomendasikan (tidak deprecated)
            val fmt = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))

            val users = db.countUsers()
            val income = db.sumPemasukan()
            val expense = db.sumPengeluaran()
            val balance = income - expense

            // Pakai binding, bukan findViewById
            binding.tvStatUsers.text = users.toString()
            binding.tvStatBalance.text = "Rp ${fmt.format(balance)}"
            binding.tvStatIn.text = "Rp ${fmt.format(income)}"
            binding.tvStatOut.text = "Rp ${fmt.format(expense)}"

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null   // Penting! Hindari memory leak
    }
}