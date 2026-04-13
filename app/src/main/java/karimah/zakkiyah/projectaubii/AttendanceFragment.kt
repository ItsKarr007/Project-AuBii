package karimah.zakkiyah.projectaubii

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import karimah.zakkiyah.projectaubii.databinding.FragmentAttendanceBinding
import java.util.Calendar

class AttendanceFragment : Fragment() {

    private var _binding: FragmentAttendanceBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: DatabaseHelper

    private val statusList = arrayOf("Hadir", "Izin", "Sakit", "Absen")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAttendanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())


        val userNames = db.getAllUsers().map { it.name }

        val acAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            userNames
        )
        binding.actvUserName.setAdapter(acAdapter)

        // Spinner status
        val spinAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, statusList)
        spinAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerStatus.adapter = spinAdapter

        binding.etDate.setOnClickListener { showDatePicker() }

        binding.etCheckIn.setOnClickListener {
            showTimePicker { binding.etCheckIn.setText(it) }
        }

        binding.etCheckOut.setOnClickListener {
            showTimePicker { binding.etCheckOut.setText(it) }
        }

        binding.btnSaveAttendance.setOnClickListener { saveAttendance() }

        loadAttendanceList()
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, y, m, d ->
                val date = "%04d-%02d-%02d".format(y, m + 1, d)
                binding.etDate.setText(date)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker(onSet: (String) -> Unit) {
        val cal = Calendar.getInstance()
        TimePickerDialog(
            requireContext(),
            { _, h, min ->
                val time = "%02d:%02d".format(h, min)
                onSet(time)
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun saveAttendance() {
        val name = binding.actvUserName.text.toString().trim()
        val date = binding.etDate.text.toString().trim()
        val checkIn = binding.etCheckIn.text.toString().trim()
        val checkOut = binding.etCheckOut.text.toString().trim()
        val status = binding.spinnerStatus.selectedItem.toString()

        if (name.isEmpty() || date.isEmpty() || checkIn.isEmpty()) {
            Toast.makeText(requireContext(), "Nama, tanggal, dan check-in wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val attendance = Attendance(
            userName = name,
            date = date,
            checkIn = checkIn,
            checkOut = if (checkOut.isEmpty()) "-" else checkOut,
            status = status
        )

        db.insertAttendance(attendance)

        Toast.makeText(requireContext(), "Absensi berhasil disimpan", Toast.LENGTH_SHORT).show()

        clearForm()
        loadAttendanceList()
    }

    private fun loadAttendanceList() {
        val list = db.getAllAttendance()

        val displayList = list.map {
            "${it.date} | ${it.userName} | ${it.status} | ${it.checkIn}-${it.checkOut}"
        }

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_list_item_1,
            displayList
        )

        binding.listViewAttendance.adapter = adapter

        binding.listViewAttendance.setOnItemLongClickListener { _, _, position, _ ->
            val item = list[position]

            android.app.AlertDialog.Builder(requireContext())
                .setTitle("Hapus data?")
                .setPositiveButton("Hapus") { _, _ ->
                    db.deleteAttendance(item.id)
                    loadAttendanceList()
                }
                .setNegativeButton("Batal", null)
                .show()

            true
        }
    }

    private fun clearForm() {
        binding.actvUserName.text?.clear()
        binding.etDate.text?.clear()
        binding.etCheckIn.text?.clear()
        binding.etCheckOut.text?.clear()
        binding.spinnerStatus.setSelection(0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}