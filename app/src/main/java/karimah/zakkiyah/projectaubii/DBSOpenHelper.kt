package karimah.zakkiyah.projectaubii

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import android.database.Cursor

class DBSOpenHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "aubii.db"
        const val DATABASE_VERSION = 1

        const val TABLE_USERS = "users"
        const val U_ID = "id"
        const val U_NAMA = "nama"
        const val U_ROLE = "role"
        const val U_NO_HP = "no_hp"
        const val U_ALAMAT = "alamat"
        const val U_AKTIF = "aktif"

        const val TABLE_SISWA = "siswa"
        const val S_ID = "id"
        const val S_NAMA = "nama"
        const val S_LEVEL = "level"
        const val S_KEBUTUHAN = "kebutuhan"
        const val S_ID_WALI = "id_wali"

        const val TABLE_ABSENSI = "absensi"
        const val A_ID = "id"
        const val A_ID_GURU = "id_guru"
        const val A_TANGGAL = "tanggal"
        const val A_JAM_MASUK = "jam_masuk"
        const val A_JAM_KELUAR = "jam_keluar"
        const val A_STATUS = "status"

        const val TABLE_PEMBAYARAN = "pembayaran"
        const val P_ID = "id"
        const val P_ID_SISWA = "id_siswa"
        const val P_JENIS = "jenis"
        const val P_NOMINAL = "nominal"
        const val P_STATUS = "status"
        const val P_TANGGAL = "tanggal"
        const val P_VIA = "via"

        const val TABLE_ASSIGNMENT = "assignment"
        const val AS_ID = "id"
        const val AS_ID_SISWA = "id_siswa"
        const val AS_ID_GURU = "id_guru"
        const val AS_TANGGAL = "tanggal"
        const val AS_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createUsers = """
            CREATE TABLE $TABLE_USERS (
                $U_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $U_NAMA TEXT,
                $U_ROLE TEXT,
                $U_NO_HP TEXT,
                $U_ALAMAT TEXT,
                $U_AKTIF INTEGER
            )
        """.trimIndent()

        val createSiswa = """
            CREATE TABLE $TABLE_SISWA (
                $S_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $S_NAMA TEXT,
                $S_LEVEL TEXT,
                $S_KEBUTUHAN TEXT,
                $S_ID_WALI INTEGER,
                FOREIGN KEY($S_ID_WALI) REFERENCES $TABLE_USERS($U_ID)
            )
        """.trimIndent()

        val createAbsensi = """
            CREATE TABLE $TABLE_ABSENSI (
                $A_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $A_ID_GURU INTEGER,
                $A_TANGGAL TEXT,
                $A_JAM_MASUK TEXT,
                $A_JAM_KELUAR TEXT,
                $A_STATUS TEXT,
                FOREIGN KEY($A_ID_GURU) REFERENCES $TABLE_USERS($U_ID)
            )
        """.trimIndent()

        val createPembayaran = """
            CREATE TABLE $TABLE_PEMBAYARAN (
                $P_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $P_ID_SISWA INTEGER,
                $P_JENIS TEXT,
                $P_NOMINAL INTEGER,
                $P_STATUS TEXT,
                $P_TANGGAL TEXT,
                $P_VIA TEXT,
                FOREIGN KEY($P_ID_SISWA) REFERENCES $TABLE_SISWA($S_ID)
            )
        """.trimIndent()

        val createAssignment = """
            CREATE TABLE $TABLE_ASSIGNMENT (
                $AS_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $AS_ID_SISWA INTEGER,
                $AS_ID_GURU INTEGER,
                $AS_TANGGAL TEXT,
                $AS_STATUS TEXT,
                FOREIGN KEY($AS_ID_SISWA) REFERENCES $TABLE_SISWA($S_ID),
                FOREIGN KEY($AS_ID_GURU) REFERENCES $TABLE_USERS($U_ID)
            )
        """.trimIndent()

        db.execSQL(createUsers)
        db.execSQL(createSiswa)
        db.execSQL(createAbsensi)
        db.execSQL(createPembayaran)
        db.execSQL(createAssignment)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ASSIGNMENT")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PEMBAYARAN")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ABSENSI")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SISWA")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        onCreate(db)
    }

    // ================= CRUD USER =================

    fun insertUser(user: User): Boolean {
        val db = this.writableDatabase
        val values = ContentValues()

        values.put(U_NAMA, user.nama)
        values.put(U_ROLE, user.role)
        values.put(U_NO_HP, user.no_hp)
        values.put(U_ALAMAT, user.alamat)
        values.put(U_AKTIF, user.aktif)

        val result = db.insert(TABLE_USERS, null, values)
        return result != -1L
    }

    fun getAllUser(): List<User> {
        val list = ArrayList<User>()
        val db = this.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM $TABLE_USERS", null)

        if (cursor.moveToFirst()) {
            do {
                val user = User(
                    id = cursor.getInt(0),
                    nama = cursor.getString(1),
                    role = cursor.getString(2),
                    no_hp = cursor.getString(3),
                    alamat = cursor.getString(4),
                    aktif = cursor.getInt(5)
                )
                list.add(user)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteUser(id: Int): Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_USERS, "$U_ID=?", arrayOf(id.toString()))
        return result > 0
    }
}