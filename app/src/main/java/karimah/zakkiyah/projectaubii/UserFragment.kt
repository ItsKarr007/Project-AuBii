package karimah.zakkiyah.projectaubii

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import karimah.zakkiyah.projectaubii.databinding.FragmentUserBinding

class UserFragment : Fragment() {

    private var _binding: FragmentUserBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: UserAdapter
    private val userList = mutableListOf<User>()
    private var editingUser: User? = null

    private val roles = arrayOf("Siswa", "Guru")
    private val jenjangs = arrayOf("TK", "SD", "SMP")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DatabaseHelper(requireContext())

        setupSpinners()
        adapter = UserAdapter(requireContext(), userList)
        binding.listViewUsers.adapter = adapter

        loadUsers()

        binding.btnAddUser.setOnClickListener { showAddForm() }
        binding.btnCancel.setOnClickListener { hideForm() }
        binding.btnSave.setOnClickListener { saveUser() }

        binding.spinnerRole.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                toggleJenjangKelasVisibility(roles[position])
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        binding.listViewUsers.setOnItemClickListener { _, _, position, _ ->
            populateForm(userList[position])
        }

        binding.listViewUsers.setOnItemLongClickListener { _, _, position, _ ->
            showContextOptions(userList[position])
            true
        }
    }

    private fun setupSpinners() {
        binding.spinnerRole.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, roles)
        (binding.spinnerRole.adapter as ArrayAdapter<String>).setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.spinnerJenjang.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, jenjangs)
        (binding.spinnerJenjang.adapter as ArrayAdapter<String>).setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
    }

    private fun toggleJenjangKelasVisibility(role: String) {
        val isSiswa = role == "Siswa"
        binding.spinnerJenjang.visibility = if (isSiswa) View.VISIBLE else View.GONE
        binding.spinnerKelas.visibility = if (isSiswa) View.VISIBLE else View.GONE

        if (isSiswa) updateKelasSpinner()
    }

    private fun updateKelasSpinner() {
        val selected = binding.spinnerJenjang.selectedItem?.toString() ?: "TK"
        val list = when (selected) {
            "TK" -> arrayOf("A", "B")
            "SD" -> arrayOf("1 SD", "2 SD", "3 SD", "4 SD", "5 SD", "6 SD")
            "SMP" -> arrayOf("1 SMP", "2 SMP", "3 SMP")
            else -> arrayOf("A")
        }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, list)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerKelas.adapter = adapter
    }

    private fun showAddForm() {
        editingUser = null
        clearForm()
        binding.tvFormTitle.text = "Tambah Data Baru"
        binding.scrollForm.visibility = View.VISIBLE
        toggleJenjangKelasVisibility("Siswa")
    }

    private fun hideForm() {
        binding.scrollForm.visibility = View.GONE
        clearForm()
    }

    private fun saveUser() {
        val name = binding.etName.text.toString().trim()
        if (name.isEmpty()) {
            binding.etName.error = "Nama wajib diisi"
            return
        }

        val role = binding.spinnerRole.selectedItem.toString()
        val jenjang = if (role == "Siswa") binding.spinnerJenjang.selectedItem?.toString() ?: "" else ""
        val kelas = if (role == "Siswa") binding.spinnerKelas.selectedItem?.toString() ?: "" else ""
        val status = if (binding.rbAktif.isChecked) "Aktif" else "Nonaktif"
        val notif = binding.cbNotif.isChecked

        if (editingUser != null) {
            val updated = editingUser!!.copy(name = name, role = role, jenjang = jenjang, kelas = kelas, status = status, notifEnabled = notif)
            db.updateUser(updated)
            Toast.makeText(requireContext(), "Data diperbarui", Toast.LENGTH_SHORT).show()
        } else {
            val newUser = User(name = name, role = role, jenjang = jenjang, kelas = kelas, status = status, notifEnabled = notif)
            db.insertUser(newUser)
            Toast.makeText(requireContext(), "Data ditambahkan", Toast.LENGTH_SHORT).show()
        }

        hideForm()
        loadUsers()
    }

    private fun populateForm(user: User) {
        editingUser = user
        binding.etName.setText(user.name)
        binding.etEmail.setText(user.email)
        binding.etPhone.setText(user.phone)

        val roleIndex = roles.indexOf(user.role)
        if (roleIndex >= 0) binding.spinnerRole.setSelection(roleIndex)

        toggleJenjangKelasVisibility(user.role)

        if (user.role == "Siswa") {
            val jenjangIndex = jenjangs.indexOf(user.jenjang)
            if (jenjangIndex >= 0) binding.spinnerJenjang.setSelection(jenjangIndex)
            updateKelasSpinner()
        }

        binding.rbAktif.isChecked = user.status == "Aktif"
        binding.cbNotif.isChecked = user.notifEnabled
        binding.tvFormTitle.text = "Edit Data"
        binding.scrollForm.visibility = View.VISIBLE
    }

    private fun showContextOptions(user: User) {
        AlertDialog.Builder(requireContext())
            .setTitle(user.name)
            .setItems(arrayOf("Edit", "Hapus")) { _, which ->
                if (which == 0) populateForm(user)
                else confirmDelete(user)
            }.show()
    }

    private fun confirmDelete(user: User) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus?")
            .setMessage("Hapus ${user.name}?")
            .setPositiveButton("Ya") { _, _ ->
                db.deleteUser(user.id)
                loadUsers()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun loadUsers() {
        userList.clear()
        userList.addAll(db.getAllUsers())
        adapter.notifyDataSetChanged()
        binding.tvListHeader.text = "Daftar Pengguna (${userList.size})"
    }

    private fun clearForm() {
        binding.etName.text?.clear()
        binding.etEmail.text?.clear()
        binding.etPhone.text?.clear()
        binding.rbAktif.isChecked = true
        binding.cbNotif.isChecked = true
        editingUser = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}