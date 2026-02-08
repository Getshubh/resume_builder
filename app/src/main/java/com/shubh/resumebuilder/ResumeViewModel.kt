package com.shubh.resumebuilder

import android.app.Application
import android.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class ResumeViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = ResumeDatabase.getDatabase(application)
    private val resumeDao = database.resumeDao()
    
    // Form data
    var name: String = ""
    var email: String = ""
    var phone: String = ""
    var selectedTemplateId: Int = 1
    var photo: String? = null
    var headline: String? = null
    var summary: String? = null
    var location: String? = null
    var linkedin: String? = null
    var github: String? = null
    var portfolio: String? = null
    var skills: String? = null
    var hobbies: String? = null
    var education: String? = null
    var experience: String? = null
    var projects: String? = null
    
    var currentResumeId: Long? = null
    
    fun getTemplates(): List<ResumeTemplate> {
        return listOf(
            ResumeTemplate(1, "Classic Professional", "Traditional and clean", Color.parseColor("#2563eb"), Color.parseColor("#1e40af")),
            ResumeTemplate(2, "Modern Minimalist", "Simple and elegant", Color.parseColor("#374151"), Color.parseColor("#1f2937")),
            ResumeTemplate(3, "Creative Bold", "Stand out", Color.parseColor("#9333ea"), Color.parseColor("#ec4899")),
            ResumeTemplate(4, "Corporate Elite", "Executive presence", Color.parseColor("#4f46e5"), Color.parseColor("#1e40af")),
            ResumeTemplate(5, "Tech Innovator", "For tech pros", Color.parseColor("#06b6d4"), Color.parseColor("#0891b2")),
            ResumeTemplate(6, "Artistic Flair", "Creative industries", Color.parseColor("#f97316"), Color.parseColor("#dc2626")),
            ResumeTemplate(7, "Academic Scholar", "Research focused", Color.parseColor("#16a34a"), Color.parseColor("#059669")),
            ResumeTemplate(8, "Executive Summary", "Senior positions", Color.parseColor("#475569"), Color.parseColor("#27272a")),
            ResumeTemplate(9, "Startup Dynamic", "Fast-paced", Color.parseColor("#8b5cf6"), Color.parseColor("#7c3aed")),
            ResumeTemplate(10, "Finance Pro", "Banking & finance", Color.parseColor("#1e3a8a"), Color.parseColor("#4338ca")),
            ResumeTemplate(11, "Healthcare Professional", "Medical field", Color.parseColor("#0d9488"), Color.parseColor("#0891b2")),
            ResumeTemplate(12, "Marketing Maven", "Brand & marketing", Color.parseColor("#ec4899"), Color.parseColor("#f43f5e")),
            ResumeTemplate(13, "Engineering Focus", "Technical roles", Color.parseColor("#d97706"), Color.parseColor("#ea580c")),
            ResumeTemplate(14, "Designer Portfolio", "Visual pros", Color.parseColor("#c026d3"), Color.parseColor("#9333ea")),
            ResumeTemplate(15, "Sales Champion", "Revenue drivers", Color.parseColor("#dc2626"), Color.parseColor("#ec4899"))
        )
    }
    
    fun saveResume(onComplete: (Long) -> Unit) {
        viewModelScope.launch {
            try {
                val resume = Resume(
                    id = currentResumeId ?: 0,
                    name = name,
                    email = email,
                    phone = phone,
                    templateId = selectedTemplateId,
                    photo = photo,
                    headline = headline,
                    summary = summary,
                    location = location,
                    linkedin = linkedin,
                    github = github,
                    portfolio = portfolio,
                    skills = skills,
                    hobbies = hobbies,
                    education = education,
                    experience = experience,
                    projects = projects
                )
                
                val id = resumeDao.insert(resume)
                currentResumeId = id
                onComplete(id)
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete(-1)
            }
        }
    }
    
    fun loadLatestResume(onComplete: () -> Unit) {
        viewModelScope.launch {
            try {
                val resume = resumeDao.getLatest()
                resume?.let {
                    name = it.name
                    email = it.email
                    phone = it.phone
                    selectedTemplateId = it.templateId
                    photo = it.photo
                    headline = it.headline
                    summary = it.summary
                    location = it.location
                    linkedin = it.linkedin
                    github = it.github
                    portfolio = it.portfolio
                    skills = it.skills
                    hobbies = it.hobbies
                    education = it.education
                    experience = it.experience
                    projects = it.projects
                    currentResumeId = it.id
                }
                onComplete()
            } catch (e: Exception) {
                e.printStackTrace()
                onComplete()
            }
        }
    }
    
    fun getSelectedTemplate(): ResumeTemplate {
        return getTemplates().find { it.id == selectedTemplateId } ?: getTemplates()[0]
    }
}
