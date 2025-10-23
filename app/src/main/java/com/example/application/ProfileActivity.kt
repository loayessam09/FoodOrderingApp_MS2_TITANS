package com.example.application.buyer

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.amazonaws.auth.BasicAWSCredentials
import com.amazonaws.mobileconnectors.s3.transferutility.TransferListener
import com.amazonaws.mobileconnectors.s3.transferutility.TransferState
import com.amazonaws.mobileconnectors.s3.transferutility.TransferUtility
import com.amazonaws.regions.Regions
import com.amazonaws.services.s3.AmazonS3Client
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.io.File

class ProfileActivity : AppCompatActivity() {

    private lateinit var ivProfilePic: ImageView
    private lateinit var btnSaveProfile: Button
    private lateinit var etProfileName: EditText
    private lateinit var etProfileEmail: EditText
    private lateinit var etProfilePhone: EditText
    private lateinit var ivBack: ImageView
    private lateinit var btnChangePhoto: Button

    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference

    // 🔐 AWS S3 Configuration (for testing only)
    private val awsAccessKey = "AKIA6GUTHW7WVI6PAE43"
    private val awsSecretKey = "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"
    private val bucketName = "titansbkt"
    private val region = Regions.EU_NORTH_1

    // Image picker for selecting profile photo
    private val imagePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val imageUri = result.data!!.data
            imageUri?.let { uploadImageToS3(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Match layout elements
        ivProfilePic = findViewById(R.id.ivProfilePic)
        btnSaveProfile = findViewById(R.id.btnSaveProfile)
        etProfileName = findViewById(R.id.etProfileName)
        etProfileEmail = findViewById(R.id.etProfileEmail)
        etProfilePhone = findViewById(R.id.etProfilePhone)
        ivBack = findViewById(R.id.ivBack)
        btnChangePhoto = findViewById(R.id.btnChangePhoto)

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().getReference("Users")

        loadUserInfo()

        // Handle back press
        ivBack.setOnClickListener { finish() }

        // Handle image change
        btnChangePhoto.setOnClickListener { openGallery() }

        // Handle saving profile edits
        btnSaveProfile.setOnClickListener { saveProfileEdits() }
    }

    private fun loadUserInfo() {
        val uid = auth.currentUser?.uid ?: return
        database.child(uid).get().addOnSuccessListener { snapshot ->
            etProfileName.setText(snapshot.child("name").value?.toString() ?: "")
            etProfileEmail.setText(snapshot.child("email").value?.toString() ?: "")
            etProfilePhone.setText(snapshot.child("phone").value?.toString() ?: "")

            val photoUrl = snapshot.child("photoUrl").value?.toString()
            if (!photoUrl.isNullOrEmpty()) {
                Glide.with(this).load(photoUrl).into(ivProfilePic)
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to load user info", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "image/*"
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        imagePicker.launch(Intent.createChooser(intent, "Select Picture"))
    }

    private fun uploadImageToS3(uri: Uri) {
        val credentials = BasicAWSCredentials(awsAccessKey, awsSecretKey)
        val s3Client = AmazonS3Client(credentials)
        s3Client.setRegion(com.amazonaws.regions.Region.getRegion(region))

        com.amazonaws.mobileconnectors.s3.transferutility.TransferNetworkLossHandler.getInstance(applicationContext)

        val transferUtility = TransferUtility.builder()
            .context(this)
            .s3Client(s3Client)
            .build()

        val fileName = "profile_${auth.currentUser?.uid}.jpg"
        val file = FileUtils.getFile(this, uri)

        val uploadObserver = transferUtility.upload(bucketName, fileName, file)

        uploadObserver.setTransferListener(object : TransferListener {
            override fun onStateChanged(id: Int, state: TransferState?) {
                if (state == TransferState.COMPLETED) {
                    val imageUrl = "https://${bucketName}.s3.${region.getName()}.amazonaws.com/${fileName}"
                    saveImageUrlToFirebase(imageUrl)
                    Glide.with(this@ProfileActivity).load(imageUrl).into(ivProfilePic)
                    Toast.makeText(this@ProfileActivity, "✅ Photo uploaded!", Toast.LENGTH_SHORT).show()
                } else if (state == TransferState.FAILED) {
                    Toast.makeText(this@ProfileActivity, "❌ Upload failed", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onProgressChanged(id: Int, current: Long, total: Long) {
                val progress = (current.toDouble() / total * 100).toInt()
                println("Upload progress: $progress%")
            }

            override fun onError(id: Int, ex: Exception?) {
                Toast.makeText(this@ProfileActivity, "⚠️ Error: ${ex?.message}", Toast.LENGTH_LONG).show()
                ex?.printStackTrace()
            }
        })
    }

    private fun saveImageUrlToFirebase(url: String) {
        val uid = auth.currentUser?.uid ?: return
        database.child(uid).child("photoUrl").setValue(url)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile photo updated!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update Firebase", Toast.LENGTH_SHORT).show()
            }
    }

    private fun saveProfileEdits() {
        val uid = auth.currentUser?.uid ?: return
        val updatedUser = mapOf(
            "name" to etProfileName.text.toString().trim(),
            "phone" to etProfilePhone.text.toString().trim()
        )

        database.child(uid).updateChildren(updatedUser)
            .addOnSuccessListener {
                Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Failed to update profile", Toast.LENGTH_SHORT).show()
            }
    }
}
