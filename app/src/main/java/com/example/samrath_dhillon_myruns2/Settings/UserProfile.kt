package com.example.samrath_dhillon_myruns2.Settings

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import com.example.samrath_dhillon_myruns2.R
import com.example.samrath_dhillon_myruns2.Util
import java.io.File

class UserProfile : AppCompatActivity() {
    private var name:String? = ""
    private var email:String? = ""
    private var phone:String? = ""
    private var gender:Int  = -1
    private var classNum: Int = -1
    private var major: String? = ""
    private val NAME_KEY = "name_key"
    private val EMAIL_KEY = "email_key"
    private val PHONE_KEY = "phone_key"
    private val GENDER_KEY = "gender_key"
    private val CLASS_KEY = "class_key"
    private val MAJOR_KEY = "major_key"
    private val tempImgFileName = "profile.jpg"
    private val saveImgFileName = "newProfile.jpg"
    private lateinit var saveUri: Uri
    private lateinit var tempUri: Uri
    private lateinit var cameraResult : ActivityResultLauncher<Intent>
    private lateinit var galleryResult : ActivityResultLauncher<Intent>
    private lateinit var profileViewModel: ProfileViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)
//       Views
        val nameView: EditText = findViewById(R.id.name)
        val emailView: EditText = findViewById(R.id.email)
        val phoneView: EditText = findViewById(R.id.phone)
        val genderView: RadioGroup = findViewById(R.id.gender)
        val classView: EditText = findViewById(R.id.classNum)
        val majorView: EditText = findViewById(R.id.major)
        val imageView: ImageView = findViewById(R.id.imageView)


//        Files
        val tempImgFile = File(getExternalFilesDir(null),
            tempImgFileName)
        val saveImgFile = File(getExternalFilesDir(null), saveImgFileName)

//        URI's
        tempUri = FileProvider.getUriForFile(this,"com.example.samrath_dhillon_myruns2", tempImgFile)
        saveUri = FileProvider.getUriForFile(this,"com.example.samrath_dhillon_myruns2", saveImgFile)

        profileViewModel = ViewModelProvider(this).get(ProfileViewModel::class.java)

//        Load User Profile
        loadProfile(nameView,emailView,phoneView,classView,majorView,imageView,saveUri)
//        Change Button
        val changeButton : Button = findViewById(R.id.change)
        changeButton.setOnClickListener {
            val options = arrayOf("Take Photo", "Choose from Gallery")
            // Create and show the dialog
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Select an option")
            // Set the options and their respective click handlers
            builder.setItems(options) { dialog, which ->
                when (which) {
                    0 -> {
                        // User chose to take a photo
                        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                        intent.putExtra(MediaStore.EXTRA_OUTPUT, tempUri)
                        cameraResult.launch(intent)
                    }
                    1 -> {
                        // User chose to pick an image from gallery
                        val intent = Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                        intent.type = "image/*"
                        galleryResult.launch(intent)
                    }
                }
            }
            // Show the dialog
            builder.show()
        }

        cameraResult = registerForActivityResult(StartActivityForResult())
        { result: ActivityResult ->
            if(result.resultCode == Activity.RESULT_OK){
                val bitmap = Util.getBitmap(this, tempUri)
                profileViewModel.tempImage.value = bitmap
            }
        }

        galleryResult = registerForActivityResult(StartActivityForResult())
        { result: ActivityResult ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val imageUri: Uri? = result.data?.data
                if (imageUri != null) {
                    val bitmap = Util.getBitmap(this, imageUri)
                    profileViewModel.tempImage.value = bitmap
//                    Call the helper function
                    saveImageToTempUri(imageUri,tempUri)
                }
            }
        }

        profileViewModel.tempImage.observe(this){
                img : Bitmap ->
            imageView.setImageBitmap(img)
        }
        profileViewModel.profileImage.observe(this){
                img: Bitmap ->
            imageView.setImageBitmap(img)
        }
//        Event Listener on radio buttons
        genderView.setOnCheckedChangeListener{ group, checkedID->
            gender = checkedID
        }

        val saveButton : Button = findViewById(R.id.saveButton)
        saveButton.setOnClickListener{
//          Get the input values
            name = nameView.text.toString()
            email = emailView.text.toString()
            phone = phoneView.text.toString()
            classNum = if(classView.text.toString().isNotEmpty()){
                classView.text.toString().toInt()
            }else{
                -1
            }
            major = majorView.text.toString()
//            Save the user data
            saveProfile(name,email,phone,gender,classNum,major)
            Toast.makeText(this, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }
        val cancelButton : Button = findViewById(R.id.cancelButton)
        cancelButton.setOnClickListener{
            val tempImgFile = File(getExternalFilesDir(null), tempImgFileName)
            if (tempImgFile.exists()) {
                tempImgFile.delete()  //Delete the temp profile image
            }
            finish()
        }

    }

//    Helper function to store the Image selected from gallery
private fun saveImageToTempUri(imageUri: Uri, tempUri: Uri) {
    val inputStream = contentResolver.openInputStream(imageUri)
    val outputStream = contentResolver.openOutputStream(tempUri)

    // Check if both streams are not null
    if (inputStream != null && outputStream != null) {
        inputStream.copyTo(outputStream)
    }
    // Close streams
    inputStream?.close()
    outputStream?.close()
}


    //    Helper function to save user data
    private fun saveProfile(name:String?, email:String?, phone:String?,
                            gender:Int, classNum:Int, major:String?){
        val sharedPref = getPreferences(Context.MODE_PRIVATE)?: return
        with(sharedPref.edit()) {
            putString(NAME_KEY, name)
            putString(EMAIL_KEY,email)
            putString(PHONE_KEY,phone)
            putInt(GENDER_KEY,gender)
            putInt(CLASS_KEY,classNum)
            putString(MAJOR_KEY,major)
            apply()
        }
        val tempImgFile = File(getExternalFilesDir(null), tempImgFileName)

        val savedImgFile = File(getExternalFilesDir(null), saveImgFileName)

        if (tempImgFile.exists()) {
            tempImgFile.copyTo(savedImgFile, overwrite = true) // Copy temp image to saved location
            tempImgFile.delete()  //Delete the temp profile image
        }
    }
    //    Helper function to get and set the user data
    private fun loadProfile(nameView: EditText?, emailView: EditText?,
                            phoneView: EditText?, classView: EditText?, majorView: EditText?,
                            imageView: ImageView?, saveUri: Uri
    ){
        val sharedPref = getPreferences(Context.MODE_PRIVATE)
        nameView?.setText(sharedPref.getString(NAME_KEY,null))
        emailView?.setText(sharedPref.getString(EMAIL_KEY,null))
        phoneView?.setText(sharedPref.getString(PHONE_KEY,null))
        majorView?.setText(sharedPref.getString(MAJOR_KEY,null))
        val classNum:Int = sharedPref.getInt(CLASS_KEY,-1)
        if(classNum !=-1){
            classView?.setText(classNum.toString())
        }
        var savedGenderId: Int = sharedPref.getInt(GENDER_KEY,-1)
        if(savedGenderId != -1){
            var savedButton: RadioButton? = findViewById(savedGenderId)
            savedButton?.isChecked = true
            gender = savedGenderId
        }
        val saveImgFile = File(getExternalFilesDir(null), saveImgFileName)
        if(saveImgFile.exists()){
            val bitmap = Util.getBitmap(this, saveUri)
            imageView?.setImageBitmap(bitmap)
        }
        else{
            imageView?.setImageResource(R.drawable.baseline_person_24)
        }
    }
}