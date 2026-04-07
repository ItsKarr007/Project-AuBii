package karimah.zakkiyah.projectaubii

data class Pembayaran(
    val id: Int = 0,
    val id_siswa: Int,
    val jenis: String,
    val nominal: Int,
    val status: String,
    val tanggal: String,
    val via: String
)
