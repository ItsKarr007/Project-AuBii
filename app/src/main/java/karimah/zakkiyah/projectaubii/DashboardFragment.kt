package karimah.zakkiyah.projectaubii

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import karimah.zakkiyah.projectaubii.databinding.FragmentDashboardBinding
import java.text.NumberFormat
import java.util.Locale

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: DatabaseHelper

    private val fmt = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))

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

        loadDashboardData()
    }

    private fun loadDashboardData() {
        try {
            val allUsers = db.getAllUsers()
            val totalUsers = allUsers.size

            val allFinance = db.getAllFinance()
            val totalIncome = allFinance.filter { it.type == "Pemasukan" }.sumOf { it.amount }
            val totalExpense = allFinance.filter { it.type == "Pengeluaran" }.sumOf { it.amount }
            val balance = totalIncome - totalExpense

            // Update TextView yang ada di layout
            binding.tvStatUsers.text = totalUsers.toString()
            binding.tvStatBalance.text = "Rp ${fmt.format(balance)}"
            binding.tvStatIn.text = "Rp ${fmt.format(totalIncome)}"
            binding.tvStatOut.text = "Rp ${fmt.format(totalExpense)}"

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}