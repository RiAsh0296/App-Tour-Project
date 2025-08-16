package com.RiAsh.apptourlibrary

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.RiAsh.apptourlibrarymodule.managers.AppTourManager
import com.RiAsh.apptourlibrarymodule.models.HighlightShape

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar: Toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)


        AppTourManager.with(this)
            .addStep(findViewById(R.id.button), "Registered User Login", "If you have already registered on this app use this option to login", HighlightShape.RECTANGLE)
            .addStep(findViewById(R.id.searchBar), "Search Anything", "You can search using this field", HighlightShape.CIRCLE)
            .addStep(findViewById(R.id.leftButton), "Search Anything related to movies", "You can search using this field", HighlightShape.RECTANGLE)
            .addStep(findViewById(R.id.imageView), "Go to Profile", "View your details here", HighlightShape.RECTANGLE)
            .addStep(findViewById(R.id.searchBar1), "Search Anything related to movies", "View your details here", HighlightShape.CIRCLE)
            .addStep(findViewById(R.id.button1), "bottom side", "View your details here",HighlightShape.RECTANGLE)
            .start()

    }

}