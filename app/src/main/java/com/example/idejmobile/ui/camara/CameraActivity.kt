package com.example.idejmobile.ui.camara

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.idejmobile.R

class CameraActivity : AppCompatActivity() {

    private lateinit var imgPreview: ImageView
    private lateinit var btnTomarFoto: Button

    private val requestCameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                abrirCamara()
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
            }
        }

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data
                val bitmap = data?.extras?.get("data") as? Bitmap
                if (bitmap != null) {
                    imgPreview.setImageBitmap(bitmap)
                    guardarImagenEnGaleria(bitmap)
                } else {
                    Toast.makeText(this, "No se pudo obtener la foto", Toast.LENGTH_SHORT).show()
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)

        imgPreview = findViewById(R.id.imgPreview)
        btnTomarFoto = findViewById(R.id.btnTomarFoto)

        btnTomarFoto.setOnClickListener {
            verificarPermisoYTomarFoto()
        }
    }

    private fun verificarPermisoYTomarFoto() {
        val permiso = Manifest.permission.CAMERA

        if (ContextCompat.checkSelfPermission(this, permiso) == PackageManager.PERMISSION_GRANTED) {
            abrirCamara()
        } else {
            requestCameraPermission.launch(permiso)
        }
    }

    private fun abrirCamara() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(packageManager) != null) {
            takePicture.launch(intent)
        } else {
            Toast.makeText(this, "No hay app de cámara disponible", Toast.LENGTH_SHORT).show()
        }
    }

    private fun guardarImagenEnGaleria(bitmap: Bitmap) {
        val filename = "IDEJ_${System.currentTimeMillis()}.jpg"

        val fos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/IDEJMobile")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            contentResolver.openOutputStream(uri!!).also {
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, values, null, null)
            }
        } else {
            val imagesDir = android.os.Environment.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_PICTURES
            ).toString() + "/IDEJMobile"

            val dir = java.io.File(imagesDir)
            if (!dir.exists()) dir.mkdirs()

            val image = java.io.File(dir, filename)
            java.io.FileOutputStream(image)
        }

        fos?.let { output ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, output)
            output.close()
        }

        Toast.makeText(this, "Imagen guardada en la galería", Toast.LENGTH_LONG).show()
    }
}
