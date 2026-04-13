package karimah.zakkiyah.projectaubii

import android.app.AlertDialog
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import karimah.zakkiyah.projectaubii.databinding.FragmentUserBinding

class UserFragment : Fragment() {

    private var _binding: FragmentUserBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: UserAdapter
    private val userList = mutableListOf<User>()
    private var editingUser: User? = null

    private val roles = arrayOf("Guru", "Siswa", "Wali", "Admin")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        db = DatabaseHelper(requireContext())

        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, roles)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRole.adapter = spinnerAdapter

        adapter = UserAdapter(requireContext(), userList)
        binding.listViewUsers.adapter = adapter

        loadUsers()

        binding.btnAddUser.setOnClickListener {
            editingUser = null
            clearForm()
            binding.tvFormTitle.text = "Tambah Pengguna Baru"
            binding.scrollForm.visibility = View.VISIBLE
        }

        binding.btnCancel.setOnClickListener {
            binding.scrollForm.visibility = View.GONE
            clearForm()
        }

        binding.btnSave.setOnClickListener { saveUser() }

        binding.listViewUsers.setOnItemClickListener { _, _, position, _ ->
            populateForm(userList[position])
        }

        binding.listViewUsers.setOnItemLongClickListener { _, _, position, _ ->
            showContextOptions(userList[position])
            true
        }
    }

    private fun loadUsers() {
        userList.clear()
        userList.addAll(db.getAllUsers())
        adapter.notifyDataSetChanged()
        binding.tvListHeader.text = "Daftar Pengguna (${userList.size})"
    }

    private fun saveUser() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()

        if (name.isEmpty()) {
            binding.etName.error = "Nama wajib diisi"
            return
        }

        val role = binding.spinnerRole.selectedItem.toString()
        val status = if (binding.rbAktif.isChecked) "Aktif" else "Nonaktif"
        val notif = binding.cbNotif.isChecked

        if (editingUser != null) {
            val updated = User(editingUser!!.id, name, email, phone, role, status, notif)
            db.updateUser(updated)
            Toast.makeText(requireContext(), "Data berhasil diperbarui", Toast.LENGTH_SHORT).show()
        } else {
            val newUser = User(name = name, email = email, phone = phone,
                role = role, status = status, notifEnabled = notif)
            db.insertUser(newUser)
            Toast.makeText(requireContext(), "Pengguna berhasil ditambahkan", Toast.LENGTH_SHORT).show()
        }

        binding.scrollForm.visibility = View.GONE
        clearForm()
        loadUsers()
    }

    private fun populateForm(user: User) {
        editingUser = user
        binding.etName.setText(user.name)
        binding.etEmail.setText(user.email)
        binding.etPhone.setText(user.phone)

        val roleIdx = roles.indexOf(user.role)
        if (roleIdx >= 0) binding.spinnerRole.setSelection(roleIdx)

        if (user.status == "Aktif") binding.rbAktif.isChecked = true
        else binding.rbNonAktif.isChecked = true

        binding.cbNotif.isChecked = user.notifEnabled
        binding.tvFormTitle.text = "Edit Pengguna"
        binding.scrollForm.visibility = View.VISIBLE
    }

    private fun showContextOptions(user: User) {
        val options = arrayOf("Edit", "Hapus")
        AlertDialog.Builder(requireContext())
            .setTitle(user.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> populateForm(user)
                    1 -> confirmDelete(user)
                }
            }.show()
    }

    private fun confirmDelete(user: User) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Pengguna?")
            .setMessage("Yakin ingin menghapus ${user.name}?")
            .setPositiveButton("Hapus") { _, _ ->
                db.deleteUser(user.id)
                loadUsers()
                Toast.makeText(requireContext(), "Data dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun clearForm() {
        binding.etName.text?.clear()
        binding.etEmail.text?.clear()
        binding.etPhone.text?.clear()
        binding.spinnerRole.setSelection(0)
        binding.rbAktif.isChecked = true
        binding.cbNotif.isChecked = true
        editingUser = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}