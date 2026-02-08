package com.shubh.resumebuilder

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.io.ByteArrayOutputStream

// Registration Fragment
class RegistrationFragment : Fragment() {
    
    private lateinit var viewModel: ResumeViewModel
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_registration, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (activity as MainActivity).viewModel
        
        val etName = view.findViewById<TextInputEditText>(R.id.et_name)
        val etEmail = view.findViewById<TextInputEditText>(R.id.et_email)
        val etPhone = view.findViewById<TextInputEditText>(R.id.et_phone)
        val btnContinue = view.findViewById<MaterialButton>(R.id.btn_continue)
        
        etName.setText(viewModel.name)
        etEmail.setText(viewModel.email)
        etPhone.setText(viewModel.phone)
        
        btnContinue.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            viewModel.name = name
            viewModel.email = email
            viewModel.phone = phone
            (activity as MainActivity).nextStep()
        }
    }
}

// Template Fragment
class TemplateFragment : Fragment() {
    
    private lateinit var viewModel: ResumeViewModel
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_template, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (activity as MainActivity).viewModel
        
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_view)
        val btnBack = view.findViewById<Button>(R.id.btn_back)
        
        recyclerView.layoutManager = GridLayoutManager(context, 2)
        recyclerView.adapter = TemplateAdapter(viewModel.getTemplates()) { template ->
            viewModel.selectedTemplateId = template.id
            (activity as MainActivity).nextStep()
        }
        
        btnBack.setOnClickListener {
            (activity as MainActivity).previousStep()
        }
    }
}

class TemplateAdapter(
    private val templates: List<ResumeTemplate>,
    private val onClick: (ResumeTemplate) -> Unit
) : RecyclerView.Adapter<TemplateAdapter.ViewHolder>() {
    
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view.findViewById(R.id.card_view)
        val name: TextView = view.findViewById(R.id.tv_template_name)
        val desc: TextView = view.findViewById(R.id.tv_template_desc)
        val number: TextView = view.findViewById(R.id.tv_template_number)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_template, parent, false)
        return ViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val template = templates[position]
        holder.name.text = template.name
        holder.desc.text = template.description
        holder.number.text = "#${template.id}"
        holder.card.setCardBackgroundColor(template.primaryColor)
        holder.itemView.setOnClickListener { onClick(template) }
    }
    
    override fun getItemCount() = templates.size
}

// Basic Info Fragment
class BasicInfoFragment : Fragment() {
    
    private lateinit var viewModel: ResumeViewModel
    private var ivPhoto: ImageView? = null
    
    private val pickImage = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                try {
                    val bitmap = MediaStore.Images.Media.getBitmap(requireContext().contentResolver, uri)
                    ivPhoto?.setImageBitmap(bitmap)
                    viewModel.photo = bitmapToBase64(bitmap)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_basic_info, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (activity as MainActivity).viewModel
        
        ivPhoto = view.findViewById(R.id.iv_photo)
        val btnUpload = view.findViewById<Button>(R.id.btn_upload_photo)
        val etHeadline = view.findViewById<TextInputEditText>(R.id.et_headline)
        val etSummary = view.findViewById<TextInputEditText>(R.id.et_summary)
        val etLocation = view.findViewById<TextInputEditText>(R.id.et_location)
        val etLinkedin = view.findViewById<TextInputEditText>(R.id.et_linkedin)
        val btnNext = view.findViewById<Button>(R.id.btn_next)
        val btnBack = view.findViewById<Button>(R.id.btn_back)
        
        etHeadline.setText(viewModel.headline)
        etSummary.setText(viewModel.summary)
        etLocation.setText(viewModel.location)
        etLinkedin.setText(viewModel.linkedin)
        
        btnUpload.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImage.launch(intent)
        }
        
        btnNext.setOnClickListener {
            viewModel.headline = etHeadline.text.toString()
            viewModel.summary = etSummary.text.toString()
            viewModel.location = etLocation.text.toString()
            viewModel.linkedin = etLinkedin.text.toString()
            (activity as MainActivity).nextStep()
        }
        
        btnBack.setOnClickListener {
            (activity as MainActivity).previousStep()
        }
    }
    
    private fun bitmapToBase64(bitmap: Bitmap): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, stream)
        return Base64.encodeToString(stream.toByteArray(), Base64.DEFAULT)
    }
}

// Education Fragment
class EducationFragment : Fragment() {
    
    private lateinit var viewModel: ResumeViewModel
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_education, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (activity as MainActivity).viewModel
        
        val etSchool = view.findViewById<TextInputEditText>(R.id.et_school)
        val etDegree = view.findViewById<TextInputEditText>(R.id.et_degree)
        val etField = view.findViewById<TextInputEditText>(R.id.et_field)
        val etYear = view.findViewById<TextInputEditText>(R.id.et_year)
        val btnNext = view.findViewById<Button>(R.id.btn_next)
        val btnBack = view.findViewById<Button>(R.id.btn_back)
        
        viewModel.education?.let {
            val parts = it.split("|")
            if (parts.size >= 4) {
                etSchool.setText(parts[0])
                etDegree.setText(parts[1])
                etField.setText(parts[2])
                etYear.setText(parts[3])
            }
        }
        
        btnNext.setOnClickListener {
            viewModel.education = "${etSchool.text}|${etDegree.text}|${etField.text}|${etYear.text}"
            (activity as MainActivity).nextStep()
        }
        
        btnBack.setOnClickListener {
            (activity as MainActivity).previousStep()
        }
    }
}

// Experience Fragment
class ExperienceFragment : Fragment() {
    
    private lateinit var viewModel: ResumeViewModel
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_experience, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (activity as MainActivity).viewModel
        
        val etCompany = view.findViewById<TextInputEditText>(R.id.et_company)
        val etPosition = view.findViewById<TextInputEditText>(R.id.et_position)
        val etDuration = view.findViewById<TextInputEditText>(R.id.et_duration)
        val etDesc = view.findViewById<TextInputEditText>(R.id.et_description)
        val btnNext = view.findViewById<Button>(R.id.btn_next)
        val btnBack = view.findViewById<Button>(R.id.btn_back)
        
        viewModel.experience?.let {
            val parts = it.split("|")
            if (parts.size >= 4) {
                etCompany.setText(parts[0])
                etPosition.setText(parts[1])
                etDuration.setText(parts[2])
                etDesc.setText(parts[3])
            }
        }
        
        btnNext.setOnClickListener {
            viewModel.experience = "${etCompany.text}|${etPosition.text}|${etDuration.text}|${etDesc.text}"
            (activity as MainActivity).nextStep()
        }
        
        btnBack.setOnClickListener {
            (activity as MainActivity).previousStep()
        }
    }
}

// Projects Fragment
class ProjectsFragment : Fragment() {
    
    private lateinit var viewModel: ResumeViewModel
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_projects, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (activity as MainActivity).viewModel
        
        val etProject = view.findViewById<TextInputEditText>(R.id.et_project)
        val etSkills = view.findViewById<TextInputEditText>(R.id.et_skills)
        val btnNext = view.findViewById<Button>(R.id.btn_next)
        val btnBack = view.findViewById<Button>(R.id.btn_back)
        
        etProject.setText(viewModel.projects)
        etSkills.setText(viewModel.skills)
        
        btnNext.setOnClickListener {
            viewModel.projects = etProject.text.toString()
            viewModel.skills = etSkills.text.toString()
            (activity as MainActivity).nextStep()
        }
        
        btnBack.setOnClickListener {
            (activity as MainActivity).previousStep()
        }
    }
}

// Final Fragment
class FinalFragment : Fragment() {
    
    private lateinit var viewModel: ResumeViewModel
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_final, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = (activity as MainActivity).viewModel
        
        val etHobbies = view.findViewById<TextInputEditText>(R.id.et_hobbies)
        val etGithub = view.findViewById<TextInputEditText>(R.id.et_github)
        val etPortfolio = view.findViewById<TextInputEditText>(R.id.et_portfolio)
        val btnGenerate = view.findViewById<Button>(R.id.btn_generate)
        val btnBack = view.findViewById<Button>(R.id.btn_back)
        val progressBar = view.findViewById<ProgressBar>(R.id.progress_bar)
        
        etHobbies.setText(viewModel.hobbies)
        etGithub.setText(viewModel.github)
        etPortfolio.setText(viewModel.portfolio)
        
        btnGenerate.setOnClickListener {
            viewModel.hobbies = etHobbies.text.toString()
            viewModel.github = etGithub.text.toString()
            viewModel.portfolio = etPortfolio.text.toString()
            
            progressBar.visibility = View.VISIBLE
            btnGenerate.isEnabled = false
            
            viewModel.saveResume { id ->
                progressBar.visibility = View.GONE
                btnGenerate.isEnabled = true
                
                if (id > 0) {
                    (activity as MainActivity).goToPreview()
                } else {
                    Toast.makeText(context, "Error saving resume", Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        btnBack.setOnClickListener {
            (activity as MainActivity).previousStep()
        }
    }
}
