package karimah.zakkiyah.projectaubii

data class Absensi(
    val id: Int = 0,
    val id_guru: Int,
    val tanggal: String,
    val jam_masuk: String,
    val jam_keluar: String,
    val status: String
)