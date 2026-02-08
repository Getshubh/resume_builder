package com.shubh.resumebuilder

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Environment
import android.util.Base64
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.itextpdf.kernel.colors.DeviceRgb
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfWriter
import com.itextpdf.layout.Document
import com.itextpdf.layout.element.Paragraph
import com.itextpdf.layout.properties.TextAlignment
import java.io.File

class ResumePreviewActivity : AppCompatActivity() {
    
    private lateinit var viewModel: ResumeViewModel
    
    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) generatePDF()
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_resume_preview)
        
        viewModel = ViewModelProvider(this)[ResumeViewModel::class.java]
        
        displayResume()
        
        findViewById<Button>(R.id.btn_download).setOnClickListener {
            checkAndDownload()
        }
        
        findViewById<Button>(R.id.btn_edit).setOnClickListener {
            finish()
        }
        
        findViewById<Button>(R.id.btn_change_template).setOnClickListener {
            finish()
        }
    }
    
    private fun displayResume() {
        findViewById<TextView>(R.id.tv_name).text = viewModel.name
        findViewById<TextView>(R.id.tv_email).text = viewModel.email
        findViewById<TextView>(R.id.tv_phone).text = viewModel.phone
        findViewById<TextView>(R.id.tv_headline).text = viewModel.headline ?: ""
        findViewById<TextView>(R.id.tv_summary).text = viewModel.summary ?: ""
        findViewById<TextView>(R.id.tv_location).text = viewModel.location ?: ""
        
        viewModel.photo?.let { base64 ->
            try {
                val bytes = Base64.decode(base64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                findViewById<ImageView>(R.id.iv_photo).setImageBitmap(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        viewModel.education?.let {
            val parts = it.split("|")
            if (parts.size >= 4) {
                findViewById<TextView>(R.id.tv_education).text = 
                    "${parts[1]} in ${parts[2]}\n${parts[0]}\n${parts[3]}"
            }
        }
        
        viewModel.experience?.let {
            val parts = it.split("|")
            if (parts.size >= 4) {
                findViewById<TextView>(R.id.tv_experience).text =
                    "${parts[1]}\n${parts[0]}\n${parts[2]}\n${parts[3]}"
            }
        }
        
        findViewById<TextView>(R.id.tv_projects).text = viewModel.projects ?: ""
        findViewById<TextView>(R.id.tv_skills).text = viewModel.skills ?: ""
        findViewById<TextView>(R.id.tv_hobbies).text = viewModel.hobbies ?: ""
        
        var links = ""
        if (!viewModel.linkedin.isNullOrEmpty()) links += "LinkedIn: ${viewModel.linkedin}\n"
        if (!viewModel.github.isNullOrEmpty()) links += "GitHub: ${viewModel.github}\n"
        if (!viewModel.portfolio.isNullOrEmpty()) links += "Portfolio: ${viewModel.portfolio}"
        findViewById<TextView>(R.id.tv_links).text = links
    }
    
    private fun checkAndDownload() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) 
                == PackageManager.PERMISSION_GRANTED -> {
                generatePDF()
            }
            else -> {
                requestPermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }
    
    private fun generatePDF() {
        try {
            val fileName = "${viewModel.name.replace(" ", "_")}_Resume.pdf"
            val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            
            val writer = PdfWriter(file)
            val pdfDoc = PdfDocument(writer)
            val document = Document(pdfDoc)
            
            val template = viewModel.getSelectedTemplate()
            val color = DeviceRgb(
                android.graphics.Color.red(template.primaryColor),
                android.graphics.Color.green(template.primaryColor),
                android.graphics.Color.blue(template.primaryColor)
            )
            
            // Header
            document.add(
                Paragraph(viewModel.name)
                    .setFontSize(24f)
                    .setBold()
                    .setFontColor(color)
                    .setTextAlignment(TextAlignment.CENTER)
            )
            
            document.add(
                Paragraph("${viewModel.email} | ${viewModel.phone}")
                    .setFontSize(10f)
                    .setTextAlignment(TextAlignment.CENTER)
            )
            
            viewModel.headline?.let {
                document.add(
                    Paragraph(it)
                        .setFontSize(12f)
                        .setItalic()
                        .setTextAlignment(TextAlignment.CENTER)
                )
            }
            
            document.add(Paragraph("\n"))
            
            // Summary
            viewModel.summary?.let {
                document.add(Paragraph("PROFESSIONAL SUMMARY").setBold().setFontSize(14f).setFontColor(color))
                document.add(Paragraph(it).setFontSize(11f))
                document.add(Paragraph("\n"))
            }
            
            // Education
            viewModel.education?.let {
                val parts = it.split("|")
                if (parts.size >= 4) {
                    document.add(Paragraph("EDUCATION").setBold().setFontSize(14f).setFontColor(color))
                    document.add(Paragraph(parts[0]).setBold().setFontSize(12f))
                    document.add(Paragraph("${parts[1]} in ${parts[2]} - ${parts[3]}").setFontSize(11f))
                    document.add(Paragraph("\n"))
                }
            }
            
            // Experience
            viewModel.experience?.let {
                val parts = it.split("|")
                if (parts.size >= 4) {
                    document.add(Paragraph("EXPERIENCE").setBold().setFontSize(14f).setFontColor(color))
                    document.add(Paragraph(parts[1]).setBold().setFontSize(12f))
                    document.add(Paragraph("${parts[0]} | ${parts[2]}").setFontSize(10f).setItalic())
                    document.add(Paragraph(parts[3]).setFontSize(11f))
                    document.add(Paragraph("\n"))
                }
            }
            
            // Projects
            viewModel.projects?.let {
                if (it.isNotEmpty()) {
                    document.add(Paragraph("PROJECTS").setBold().setFontSize(14f).setFontColor(color))
                    document.add(Paragraph(it).setFontSize(11f))
                    document.add(Paragraph("\n"))
                }
            }
            
            // Skills
            viewModel.skills?.let {
                if (it.isNotEmpty()) {
                    document.add(Paragraph("SKILLS").setBold().setFontSize(14f).setFontColor(color))
                    document.add(Paragraph(it).setFontSize(11f))
                    document.add(Paragraph("\n"))
                }
            }
            
            // Hobbies
            viewModel.hobbies?.let {
                if (it.isNotEmpty()) {
                    document.add(Paragraph("INTERESTS").setBold().setFontSize(14f).setFontColor(color))
                    document.add(Paragraph(it).setFontSize(11f))
                }
            }
            
            document.close()
            
            Toast.makeText(this, "Resume saved: ${file.absolutePath}", Toast.LENGTH_LONG).show()
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}
