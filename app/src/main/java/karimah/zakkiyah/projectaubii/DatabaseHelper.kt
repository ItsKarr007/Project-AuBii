package karimah.zakkiyah.projectaubii

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// ================== DATA CLASS ==================

data class User(
    val id: Int = 0,
    val name: String,
    val email: String = "",
    val phone: String = "",
    val role: String,
    val jenjang: String = "",
    val kelas: String = "",
    val status: String = "Aktif",
    val notifEnabled: Boolean = true
)

data class Attendance(
    val id: Int = 0,
    val userName: String,
    val date: String,
    val checkIn: String,
    val checkOut: String = "-",
    val status: String
)

data class Finance(
    val id: Int = 0,
    val title: String,
    val amount: Long,
    val type: String,
    val category: String,
    val date: String,
    val note: String = ""
)

// ================== DATABASE HELPER ==================

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "aubii.db", null, 3) {

    companion object {
        const val TABLE_USERS = "users"
        const val COL_U_ID = "id"
        const val COL_U_NAME = "name"
        const val COL_U_email = "email"
        const val COL_U_PHONE = "phone"
        const val COL_U_ROLE = "role"
        const val COL_U_JENJANG = "jenjang"
        const val COL_U_KELAS = "kelas"
        const val COL_U_STATUS = "status"
        const val COL_U_NOTIF = "notif"

        const val TABLE_ATTENDANCE = "attendance"
        const val COL_A_ID = "id"
        const val COL_A_USER = "user_name"
        const val COL_A_DATE = "date"
        const val COL_A_IN = "check_in"
        const val COL_A_OUT = "check_out"
        const val COL_A_STATUS = "status"

        const val TABLE_FINANCE = "finance"
        const val COL_F_ID = "id"
        const val COL_F_TITLE = "title"
        const val COL_F_AMOUNT = "amount"
        const val COL_F_TYPE = "type"
        const val COL_F_CATEGORY = "category"
        const val COL_F_DATE = "date"
        const val COL_F_NOTE = "note"

        const val TABLE_SPP_TARIF = "spp_tarif"
        const val COL_S_ID = "id"
        const val COL_S_JENJANG = "jenjang"
        const val COL_S_AMOUNT = "amount_per_month"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_USERS (
                $COL_U_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_U_NAME TEXT,
                $COL_U_email TEXT,
                $COL_U_PHONE TEXT,
                $COL_U_ROLE TEXT,
                $COL_U_JENJANG TEXT,
                $COL_U_KELAS TEXT,
                $COL_U_STATUS TEXT,
                $COL_U_NOTIF INTEGER
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_ATTENDANCE (
                $COL_A_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_A_USER TEXT,
                $COL_A_DATE TEXT,
                $COL_A_IN TEXT,
                $COL_A_OUT TEXT,
                $COL_A_STATUS TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_FINANCE (
                $COL_F_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_F_TITLE TEXT,
                $COL_F_AMOUNT INTEGER,
                $COL_F_TYPE TEXT,
                $COL_F_CATEGORY TEXT,
                $COL_F_DATE TEXT,
                $COL_F_NOTE TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE $TABLE_SPP_TARIF (
                $COL_S_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_S_JENJANG TEXT UNIQUE,
                $COL_S_AMOUNT INTEGER
            )
        """)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USERS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ATTENDANCE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_FINANCE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SPP_TARIF")
        onCreate(db)
    }

    // ================== USER ==================
    fun insertUser(user: User): Long {
        val cv = ContentValues().apply {
            put(COL_U_NAME, user.name)
            put(COL_U_email, user.email)
            put(COL_U_PHONE, user.phone)
            put(COL_U_ROLE, user.role)
            put(COL_U_JENJANG, user.jenjang)
            put(COL_U_KELAS, user.kelas)
            put(COL_U_STATUS, user.status)
            put(COL_U_NOTIF, if (user.notifEnabled) 1 else 0)
        }
        return writableDatabase.insert(TABLE_USERS, null, cv)
    }

    fun getAllUsers(): List<User> {
        val list = mutableListOf<User>()
        val cursor = readableDatabase.query(
            TABLE_USERS, null, null, null, null, null, "$COL_U_NAME ASC"
        )

        while (cursor.moveToNext()) {
            list.add(
                User(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_U_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COL_U_NAME)),
                    email = cursor.getString(cursor.getColumnIndexOrThrow(COL_U_email)) ?: "",
                    phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_U_PHONE)) ?: "",
                    role = cursor.getString(cursor.getColumnIndexOrThrow(COL_U_ROLE)) ?: "",
                    jenjang = cursor.getString(cursor.getColumnIndexOrThrow(COL_U_JENJANG)) ?: "",
                    kelas = cursor.getString(cursor.getColumnIndexOrThrow(COL_U_KELAS)) ?: "",
                    status = cursor.getString(cursor.getColumnIndexOrThrow(COL_U_STATUS)) ?: "Aktif",
                    notifEnabled = cursor.getInt(cursor.getColumnIndexOrThrow(COL_U_NOTIF)) == 1
                )
            )
        }
        cursor.close()
        return list
    }

    fun updateUser(user: User): Int {
        val cv = ContentValues().apply {
            put(COL_U_NAME, user.name)
            put(COL_U_email, user.email)
            put(COL_U_PHONE, user.phone)
            put(COL_U_ROLE, user.role)
            put(COL_U_JENJANG, user.jenjang)
            put(COL_U_KELAS, user.kelas)
            put(COL_U_STATUS, user.status)
            put(COL_U_NOTIF, if (user.notifEnabled) 1 else 0)
        }
        return writableDatabase.update(TABLE_USERS, cv, "$COL_U_ID=?", arrayOf(user.id.toString()))
    }

    fun deleteUser(id: Int): Int {
        return writableDatabase.delete(TABLE_USERS, "$COL_U_ID=?", arrayOf(id.toString()))
    }

    // ================== ATTENDANCE ==================
    fun insertAttendance(attendance: Attendance): Long {
        val cv = ContentValues().apply {
            put(COL_A_USER, attendance.userName)
            put(COL_A_DATE, attendance.date)
            put(COL_A_IN, attendance.checkIn)
            put(COL_A_OUT, attendance.checkOut)
            put(COL_A_STATUS, attendance.status)
        }
        return writableDatabase.insert(TABLE_ATTENDANCE, null, cv)
    }

    fun getAllAttendance(): List<Attendance> {
        val list = mutableListOf<Attendance>()
        val cursor = readableDatabase.query(
            TABLE_ATTENDANCE, null, null, null, null, null, "$COL_A_DATE DESC"
        )

        while (cursor.moveToNext()) {
            list.add(
                Attendance(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_A_ID)),
                    userName = cursor.getString(cursor.getColumnIndexOrThrow(COL_A_USER)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COL_A_DATE)),
                    checkIn = cursor.getString(cursor.getColumnIndexOrThrow(COL_A_IN)),
                    checkOut = cursor.getString(cursor.getColumnIndexOrThrow(COL_A_OUT)) ?: "-",
                    status = cursor.getString(cursor.getColumnIndexOrThrow(COL_A_STATUS))
                )
            )
        }
        cursor.close()
        return list
    }

    fun deleteAttendance(id: Int): Int {
        return writableDatabase.delete(TABLE_ATTENDANCE, "$COL_A_ID=?", arrayOf(id.toString()))
    }

    // ================== FINANCE ==================
    fun insertFinance(finance: Finance): Long {
        val cv = ContentValues().apply {
            put(COL_F_TITLE, finance.title)
            put(COL_F_AMOUNT, finance.amount)
            put(COL_F_TYPE, finance.type)
            put(COL_F_CATEGORY, finance.category)
            put(COL_F_DATE, finance.date)
            put(COL_F_NOTE, finance.note)
        }
        return writableDatabase.insert(TABLE_FINANCE, null, cv)
    }

    fun getAllFinance(): List<Finance> {
        val list = mutableListOf<Finance>()
        val cursor = readableDatabase.query(
            TABLE_FINANCE, null, null, null, null, null, "$COL_F_DATE DESC"
        )

        while (cursor.moveToNext()) {
            list.add(
                Finance(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_F_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COL_F_TITLE)),
                    amount = cursor.getLong(cursor.getColumnIndexOrThrow(COL_F_AMOUNT)),
                    type = cursor.getString(cursor.getColumnIndexOrThrow(COL_F_TYPE)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COL_F_CATEGORY)),
                    date = cursor.getString(cursor.getColumnIndexOrThrow(COL_F_DATE)),
                    note = cursor.getString(cursor.getColumnIndexOrThrow(COL_F_NOTE)) ?: ""
                )
            )
        }
        cursor.close()
        return list
    }

    fun deleteFinance(id: Int): Int {
        return writableDatabase.delete(TABLE_FINANCE, "$COL_F_ID=?", arrayOf(id.toString()))
    }

    // ================== SPP TARIF ==================
    fun insertOrUpdateSppTarif(jenjang: String, amount: Long) {
        val cv = ContentValues().apply {
            put(COL_S_JENJANG, jenjang)
            put(COL_S_AMOUNT, amount)
        }
        writableDatabase.insertWithOnConflict(TABLE_SPP_TARIF, null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getSppTarif(jenjang: String): Long {
        val cursor = readableDatabase.query(
            TABLE_SPP_TARIF, arrayOf(COL_S_AMOUNT),
            "$COL_S_JENJANG=?", arrayOf(jenjang), null, null, null
        )
        val amount = if (cursor.moveToFirst()) cursor.getLong(0) else 0L
        cursor.close()
        return amount
    }

    fun generateSppInvoices(monthYear: String): Int {
        val students = getAllUsers().filter { it.role == "Siswa" && it.jenjang.isNotEmpty() }
        var count = 0

        for (student in students) {
            val tarif = getSppTarif(student.jenjang)
            if (tarif > 0) {
                val finance = Finance(
                    title = "SPP ${student.jenjang} - $monthYear - ${student.name}",
                    amount = tarif,
                    type = "Pemasukan",
                    category = "SPP",
                    date = monthYear,
                    note = "Tagihan otomatis"
                )
                insertFinance(finance)
                count++
            }
        }
        return count
    }
}