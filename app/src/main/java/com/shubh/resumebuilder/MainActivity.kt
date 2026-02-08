package com.shubh.resumebuilder

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {
    
    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout
    lateinit var viewModel: ResumeViewModel
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        viewModel = ViewModelProvider(this)[ResumeViewModel::class.java]
        
        viewPager = findViewById(R.id.view_pager)
        tabLayout = findViewById(R.id.tab_layout)
        
        setupViewPager()
    }
    
    private fun setupViewPager() {
        val fragments = listOf(
            RegistrationFragment(),
            TemplateFragment(),
            BasicInfoFragment(),
            EducationFragment(),
            ExperienceFragment(),
            ProjectsFragment(),
            FinalFragment()
        )
        
        viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = fragments.size
            override fun createFragment(position: Int) = fragments[position]
        }
        
        viewPager.isUserInputEnabled = false
        
        val titles = listOf("Register", "Template", "Basic", "Education", "Experience", "Projects", "Final")
        
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = titles[position]
        }.attach()
    }
    
    fun nextStep() {
        if (viewPager.currentItem < 6) {
            viewPager.currentItem += 1
        }
    }
    
    fun previousStep() {
        if (viewPager.currentItem > 0) {
            viewPager.currentItem -= 1
        }
    }
    
    fun goToPreview() {
        startActivity(Intent(this, ResumePreviewActivity::class.java))
    }
}
