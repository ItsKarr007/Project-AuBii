package karimah.zakkiyah.projectaubii

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import karimah.zakkiyah.projectaubii.databinding.FragmentFinanceBinding
import java.text.NumberFormat
import java.util.*

class FinanceFragment : Fragment() {

    private var _binding: FragmentFinanceBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: DatabaseHelper

    private val fmt = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"))
    private val categories = arrayOf("SPP", "Honor Guru", "Operasional", "Peralatan", "Lain-lain")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFinanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())

        setupSpinners()
        setupDatePicker()
        setupButtons()

        loadFinanceList()
    }

    private fun setupSpinners() {
        val catAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, categories)
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = catAdapter
    }

    private fun setupDatePicker() {
        binding.etFinDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(), { _, y, m, d ->
                binding.etFinDate.setText("%04d-%02d-%02d".format(y, m + 1, d))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun setupButtons() {
        binding.btnAddFinance.setOnClickListener {
            binding.cardForm.visibility = View.VISIBLE
        }

        binding.btnFinCancel.setOnClickListener {
            binding.cardForm.visibility = View.GONE
            clearFinanceForm()
        }

        binding.btnFinSave.setOnClickListener { saveFinance() }

        // Tombol Generate Tagihan SPP Bulanan
        binding.btnGenerateSpp.setOnClickListener {
            generateSppInvoices()
        }
    }

    private fun generateSppInvoices() {
        val cal = Calendar.getInstance()
        val monthYear = "${cal.get(Calendar.YEAR)}-${String.format("%02d", cal.get(Calendar.MONTH) + 1)}"

        AlertDialog.Builder(requireContext())
            .setTitle("Generate Tagihan SPP")
            .setMessage("Generate tagihan SPP untuk bulan $monthYear kepada semua siswa?")
            .setPositiveButton("Ya") { _, _ ->
                val count = db.generateSppInvoices(monthYear)
                Toast.makeText(requireContext(), "Berhasil generate $count tagihan SPP", Toast.LENGTH_LONG).show()
                loadFinanceList()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun saveFinance() {
        val title = binding.etFinTitle.text.toString().trim()
        val amtStr = binding.etFinAmount.text.toString().trim()
        val date = binding.etFinDate.text.toString().trim()

        if (title.isEmpty() || amtStr.isEmpty() || date.isEmpty()) {
            Toast.makeText(requireContext(), "Judul, jumlah, dan tanggal wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val type = if (binding.rbPemasukan.isChecked) "Pemasukan" else "Pengeluaran"
        val category = binding.spinnerCategory.selectedItem.toString()
        val note = binding.etFinNote.text.toString().trim()

        val finance = Finance(
            title = title,
            amount = amtStr.toLongOrNull() ?: 0L,
            type = type,
            category = category,
            date = date,
            note = note
        )

        db.insertFinance(finance)
        Toast.makeText(requireContext(), "Transaksi berhasil disimpan", Toast.LENGTH_SHORT).show()
        binding.cardForm.visibility = View.GONE
        clearFinanceForm()
        loadFinanceList()
    }

    private fun loadFinanceList() {
        val list = db.getAllFinance()

        val income = list.filter { it.type == "Pemasukan" }.sumOf { it.amount }
        val expense = list.filter { it.type == "Pengeluaran" }.sumOf { it.amount }

        binding.tvTotalIn.text = "Rp ${fmt.format(income)}"
        binding.tvTotalOut.text = "Rp ${fmt.format(expense)}"

        val displayList = list.map { f ->
            val sign = if (f.type == "Pemasukan") "+" else "-"
            "$sign Rp ${fmt.format(f.amount)}  •  ${f.title}\n${f.date}  |  ${f.category}"
        }

        val listAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, displayList)
        binding.listViewFinance.adapter = listAdapter

        // Long click to delete
        binding.listViewFinance.setOnItemLongClickListener { _, _, position, _ ->
            val item = list[position]
            AlertDialog.Builder(requireContext())
                .setTitle("Hapus transaksi?")
                .setMessage(item.title)
                .setPositiveButton("Hapus") { _, _ ->
                    db.deleteFinance(item.id)
                    loadFinanceList()
                }
                .setNegativeButton("Batal", null)
                .show()
            true
        }
    }

    private fun clearFinanceForm() {
        binding.etFinTitle.text?.clear()
        binding.etFinAmount.text?.clear()
        binding.etFinDate.text?.clear()
        binding.etFinNote.text?.clear()
        binding.rbPemasukan.isChecked = true
        binding.spinnerCategory.setSelection(0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}