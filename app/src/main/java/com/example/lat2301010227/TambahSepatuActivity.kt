package com.example.lat2301010227

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.lat2301010227.databinding.ActivityTambahSepatuBinding
import com.example.lat2301010227.network.ApiClient
import com.example.lat2301010227.ui.theme.Sepatu
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import org.json.JSONObject

class TambahSepatuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahSepatuBinding
    private var isEdit = false
    private var sepatuEdit: Sepatu? = null
    private var selectedImageUri: Uri? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                binding.imgTemporaryPreview.visibility = android.view.View.VISIBLE
                Log.d("GambarSepatu", "URI Gambar Dipilih: $uri")
                Glide.with(this)
                    .load(uri)
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .into(binding.imgTemporaryPreview)
                Glide.with(this)
                    .load(uri)
                    .placeholder(android.R.drawable.ic_menu_report_image)
                    .into(binding.imgPreview)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahSepatuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- Tambahkan kode ini di sini ---
        binding.btnBackTambahSepatu.setOnClickListener {
            onBackPressedDispatcher.onBackPressed() // Recommended way to handle back press
        }
        // ----------------------------------

        sepatuEdit = intent.getSerializableExtra("data") as? Sepatu
        if (sepatuEdit != null) {
            isEdit = true
            binding.edtId.setText(sepatuEdit!!.id_produk)
            binding.edtNama.setText(sepatuEdit!!.nama_produk)
            binding.edtKategori.setText(sepatuEdit!!.kategori)
            binding.edtDeskripsi.setText(sepatuEdit!!.deskripsi)
            binding.edtHarga.setText(sepatuEdit!!.harga.toString())
            binding.edtStok.setText(sepatuEdit!!.stok.toString())
            binding.edtId.isEnabled = false
            binding.btnSimpan.text = "Update Sepatu"

            val imageUrl = "http://10.0.2.2/api_sepatu/images/${sepatuEdit!!.gambar}"
            Log.d("GambarSepatu", "URL Gambar Mode Edit: $imageUrl")
            Glide.with(this)
                .load(imageUrl)
                .placeholder(android.R.drawable.ic_menu_report_image)
                .into(binding.imgPreview)
        }

        binding.btnPilihGambar.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            pickImage.launch(intent)
        }

        binding.btnSimpan.setOnClickListener {
            val id = binding.edtId.text.toString()
            val nama = binding.edtNama.text.toString()
            val kategori = binding.edtKategori.text.toString()
            val deskripsi = binding.edtDeskripsi.text.toString()
            val stok = binding.edtStok.text.toString().toIntOrNull() ?: 0
            val harga = binding.edtHarga.text.toString().toLongOrNull() ?: 0L

            if (id.isEmpty() || nama.isEmpty()) {
                Toast.makeText(this, "ID dan Nama harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!isEdit && selectedImageUri == null) {
                Toast.makeText(this, "Silakan pilih gambar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isEdit && selectedImageUri == null) {
                val existingImageName = sepatuEdit?.gambar ?: ""
                updateSepatuWithoutImageUpload(id, nama, kategori, harga, existingImageName, deskripsi, stok)
            } else {
                val imageFile: File? = selectedImageUri?.let { uri ->
                    getFileFromUri(uri)
                }

                if (imageFile != null) {
                    val requestFile = imageFile.asRequestBody("image/*".toMediaTypeOrNull())
                    val imagePart = MultipartBody.Part.createFormData("gambar", imageFile.name, requestFile)

                    if (isEdit) {
                        uploadImageThenUpdateSepatu(id, nama, kategori, harga, deskripsi, stok, imagePart)
                    } else {
                        uploadImageThenInsertSepatu(id, nama, kategori, deskripsi, stok, harga, imagePart)
                    }
                } else {
                    Toast.makeText(this, "Gagal: File gambar tidak dapat disiapkan.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun uploadImageThenInsertSepatu(
        id: String,
        nama: String,
        kategori: String,
        deskripsi: String,
        stok: Int,
        harga: Long,
        imagePart: MultipartBody.Part
    ) {
        ApiClient.getService().uploadImage(imagePart).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    val responseBodyString = response.body()?.string()
                    Log.d("UploadResponseDebug", "Respons dari upload_image.php: $responseBodyString")

                    var uploadedFileName: String? = null
                    try {
                        val jsonObject = JSONObject(responseBodyString)
                        if (jsonObject.getString("status") == "success") {
                            uploadedFileName = jsonObject.getString("filename")
                        }
                    } catch (e: Exception) {
                        Log.e("UploadResponseParse", "Gagal mengurai JSON respons: ${e.message}")
                    }

                    if (uploadedFileName != null) {
                        Log.d("NamaFileDatabase", "Nama file yang akan disimpan ke DB: $uploadedFileName")
                        ApiClient.getService()
                            .insertSepatu(id, nama, kategori, deskripsi, uploadedFileName, stok, harga)
                            .enqueue(object : Callback<ResponseBody> {
                                override fun onResponse(
                                    call: Call<ResponseBody>,
                                    response: Response<ResponseBody>
                                ) {
                                    if (response.isSuccessful) {
                                        Toast.makeText(
                                            this@TambahSepatuActivity,
                                            "Berhasil tambah (dengan gambar)",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        finish()
                                    } else {
                                        Toast.makeText(
                                            this@TambahSepatuActivity,
                                            "Gagal tambah sepatu: ${response.errorBody()?.string()}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        Log.e("INSERT", "Error response: ${response.errorBody()?.string()}")
                                    }
                                }

                                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                                    Toast.makeText(
                                        this@TambahSepatuActivity,
                                        "Error tambah sepatu: ${t.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            })
                    } else {
                        Toast.makeText(this@TambahSepatuActivity, "Gagal mendapatkan nama file dari server", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorBodyString = response.errorBody()?.string()
                    Toast.makeText(this@TambahSepatuActivity, "Gagal upload gambar: $errorBodyString", Toast.LENGTH_LONG).show()
                    Log.e("UPLOAD_IMAGE", "Error response: $errorBodyString")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                Toast.makeText(this@TambahSepatuActivity, "Error upload gambar: ${t.message}", Toast.LENGTH_SHORT).show()
                Log.e("UPLOAD_IMAGE", "Failure: ${t.message}", t)
            }
        })
    }

    private fun uploadImageThenUpdateSepatu(
        id: String,
        nama: String,
        kategori: String,
        harga: Long,
        deskripsi: String,
        stok: Int,
        imagePart: MultipartBody.Part
    ) {
        ApiClient.getService().uploadImage(imagePart).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                if (response.isSuccessful) {
                    val responseBodyString = response.body()?.string()
                    Log.d("UploadResponseDebug", "Respons dari upload_image.php: $responseBodyString")

                    var uploadedFileName: String? = null
                    try {
                        val jsonObject = JSONObject(responseBodyString)
                        if (jsonObject.getString("status") == "success") {
                            uploadedFileName = jsonObject.getString("filename")
                        }
                    } catch (e: Exception) {
                        Log.e("UploadResponseParse", "Gagal mengurai JSON respons: ${e.message}")
                    }

                    if (uploadedFileName != null) {
                        Log.d("NamaFileDatabase", "Nama file yang akan disimpan ke DB: $uploadedFileName")
                        ApiClient.getService().updateSepatu(
                            id, nama, kategori, harga, uploadedFileName, deskripsi, stok
                        ).enqueue(object : Callback<ResponseBody> {
                            override fun onResponse(
                                call: Call<ResponseBody>,
                                response: Response<ResponseBody>
                            ) {
                                if (response.isSuccessful) {
                                    Toast.makeText(
                                        this@TambahSepatuActivity,
                                        "Berhasil diubah (dengan gambar baru)",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    finish()
                                } else {
                                    Toast.makeText(
                                        this@TambahSepatuActivity,
                                        "Gagal update sepatu: ${response.errorBody()?.string()}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    Log.e("UPDATE", "Error response: ${response.errorBody()?.string()}")
                                }
                            }

                            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                                Toast.makeText(
                                    this@TambahSepatuActivity,
                                    "Error update sepatu: ${t.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        })
                    } else {
                        Toast.makeText(this@TambahSepatuActivity, "Gagal mendapatkan nama file dari server", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorBodyString = response.errorBody()?.string()
                    Toast.makeText(this@TambahSepatuActivity, "Gagal upload gambar: $errorBodyString", Toast.LENGTH_LONG).show()
                    Log.e("UPLOAD_IMAGE", "Error response: $errorBodyString")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                Toast.makeText(this@TambahSepatuActivity, "Error upload gambar: ${t.message}", Toast.LENGTH_SHORT).show()
                Log.e("UPLOAD_IMAGE", "Failure: ${t.message}", t)
            }
        })
    }


    private fun updateSepatuWithoutImageUpload(
        id: String,
        nama: String,
        kategori: String,
        harga: Long,
        existingImageName: String,
        deskripsi: String,
        stok: Int
    ) {
        ApiClient.getService().updateSepatu(
            id, nama, kategori, harga, existingImageName, deskripsi, stok
        ).enqueue(object : Callback<ResponseBody> {
            override fun onResponse(
                call: Call<ResponseBody>,
                response: Response<ResponseBody>
            ) {
                if (response.isSuccessful) {
                    Toast.makeText(
                        this@TambahSepatuActivity,
                        "Berhasil diubah",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@TambahSepatuActivity,
                        "Gagal update sepatu: ${response.errorBody()?.string()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    Log.e("UPDATE", "Error response: ${response.errorBody()?.string()}")
                }
            }

            override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                Toast.makeText(
                    this@TambahSepatuActivity,
                    "Error update sepatu: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun getFileFromUri(uri: Uri): File? {
        val contentResolver = applicationContext.contentResolver
        val fileName = getFileName(uri) ?: return null
        val file = File(cacheDir, fileName)
        try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(file).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            return file
        } catch (e: Exception) {
            Log.e("getFileFromUri", "Error creating file from URI: ${e.message}")
            return null
        }
    }

    private fun getFileName(uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val columnIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (columnIndex != -1) {
                        result = it.getString(columnIndex)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != -1) {
                result = result?.substring(cut!! + 1)
            }
        }
        return result
    }
}