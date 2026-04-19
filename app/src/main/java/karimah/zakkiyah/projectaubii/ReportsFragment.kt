package karimah.zakkiyah.projectaubii

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import karimah.zakkiyah.projectaubii.databinding.FragmentReportsBinding
import java.text.NumberFormat
import java.util.Locale

class ReportsFragment : Fragment() {

    private var _binding: FragmentReportsBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: DatabaseHelper

    private val fmt = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())

        binding.btnRefreshReport.setOnClickListener { loadReports() }

        loadReports()
    }

    private fun loadReports() {
        try {
            val allUsers = db.getAllUsers()
            val allAttendance = db.getAllAttendance()
            val allFinance = db.getAllFinance()

            // Ringkasan Umum
            val totalUsers = allUsers.size
            val totalStudents = allUsers.count { it.role == "Siswa" }
            val totalTeachers = allUsers.count { it.role == "Guru" }

            val totalIncome = allFinance.filter { it.type == "Pemasukan" }.sumOf { it.amount }
            val totalExpense = allFinance.filter { it.type == "Pengeluaran" }.sumOf { it.amount }
            val balance = totalIncome - totalExpense

            binding.tvTotalUsers.text = totalUsers.toString()
            binding.tvTotalStudents.text = totalStudents.toString()
            binding.tvTotalTeachers.text = totalTeachers.toString()
            binding.tvTotalIncome.text = "Rp ${fmt.format(totalIncome)}"
            binding.tvTotalExpense.text = "Rp ${fmt.format(totalExpense)}"
            binding.tvBalance.text = "Rp ${fmt.format(balance)}"

            // Absensi
            val totalAtt = allAttendance.size
            binding.tvTotalAttendance.text = totalAtt.toString()

            if (totalAtt > 0) {
                val hadirCount = allAttendance.count { it.status == "Hadir" }
                val percentage = (hadirCount.toFloat() / totalAtt * 100).toInt()
                binding.tvAttendanceRate.text = "$percentage%"
            } else {
                binding.tvAttendanceRate.text = "0%"
            }

            // 5 Absensi terbaru
            val recentAtt = allAttendance.take(5)
            val attList = recentAtt.map { "${it.date} | ${it.userName} | ${it.status}" }
            binding.listViewRecentAttendance.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, attList)

            // Keuangan
            val sppCount = allFinance.count { it.category == "SPP" }
            val honorCount = allFinance.count { it.category == "Honor Guru" }

            binding.tvSppTransactions.text = "$sppCount transaksi"
            binding.tvHonorTransactions.text = "$honorCount transaksi"

            // 10 Transaksi terbaru
            val recentFinance = allFinance.take(10)
            val finList = recentFinance.map { f ->
                val sign = if (f.type == "Pemasukan") "+" else "-"
                "$sign Rp ${fmt.format(f.amount)} • ${f.title} (${f.date})"
            }
            binding.listViewRecentFinance.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, finList)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Gagal memuat laporan", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}