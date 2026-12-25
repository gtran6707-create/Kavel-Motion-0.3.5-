package com.kavelmotion.editor.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.navigation.NavigationView
import com.kavelmotion.editor.R
import com.kavelmotion.editor.model.ProjectItem
import com.kavelmotion.editor.model.ProjectStorage

class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var storage: ProjectStorage
    private lateinit var adapter: ProjectAdapter
    private lateinit var tvEmptyProjects: TextView
    private lateinit var rvProjects: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        storage = ProjectStorage(this)
        drawerLayout = findViewById(R.id.drawerLayout)
        val btnHamburger = findViewById<ImageButton>(R.id.btnHamburger)
        val navView = findViewById<NavigationView>(R.id.navView)
        val btnCreateProject = findViewById<Button>(R.id.btnCreateProject)
        tvEmptyProjects = findViewById(R.id.tvEmptyProjects)
        rvProjects = findViewById(R.id.rvProjects)

        btnHamburger.setOnClickListener {
            drawerLayout.open()
        }

        navView.setNavigationItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.menu_settings -> {
                    startActivity(Intent(this, SettingsActivity::class.java))
                    drawerLayout.close()
                    true
                }
                else -> false
            }
        }

        adapter = ProjectAdapter(
            items = mutableListOf(),
            onOpenProject = { project -> openEditor(project.id) },
            onMoreClick = { anchor, project -> showProjectMenu(anchor, project) }
        )
        rvProjects.layoutManager = LinearLayoutManager(this)
        rvProjects.adapter = adapter

        btnCreateProject.setOnClickListener {
            val nextIndex = storage.loadProjects().size + 1
            val newProject = ProjectItem(name = "Dự án $nextIndex")
            storage.upsertProject(newProject)
            refreshProjects()
            openEditor(newProject.id)
        }

        refreshProjects()
    }

    override fun onResume() {
        super.onResume()
        refreshProjects()
    }

    private fun refreshProjects() {
        val list = storage.loadProjects()
        adapter.replaceAll(list)
        if (list.isEmpty()) {
            tvEmptyProjects.visibility = View.VISIBLE
            rvProjects.visibility = View.GONE
        } else {
            tvEmptyProjects.visibility = View.GONE
            rvProjects.visibility = View.VISIBLE
        }
    }

    private fun openEditor(projectId: String) {
        val intent = Intent(this, EditorActivity::class.java)
        intent.putExtra("EXTRA_PROJECT_ID", projectId)
        startActivity(intent)
    }

    private fun showProjectMenu(anchor: View, project: ProjectItem) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add(0, 1, 0, getString(R.string.action_copy))
        popup.menu.add(0, 2, 1, getString(R.string.action_delete))
        popup.menu.add(0, 3, 2, getString(R.string.action_export))
        popup.menu.add(0, 4, 3, getString(R.string.action_rename))

        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> {
                    val copied = project.copyProject("${project.name} (Coppy)")
                    storage.upsertProject(copied)
                    refreshProjects()
                    true
                }
                2 -> {
                    storage.deleteProject(project.id)
                    refreshProjects()
                    true
                }
                3 -> {
                    Toast.makeText(
                        this,
                        "Xuất dự án '${project.name}' (${project.exportResolution}, ${project.exportFps}fps, ${project.exportFormat})",
                        Toast.LENGTH_SHORT
                    ).show()
                    true
                }
                4 -> {
                    showRenameDialog(project)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun showRenameDialog(project: ProjectItem) {
        val input = EditText(this).apply { setText(project.name) }
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.action_rename))
            .setView(input)
            .setPositiveButton("Lưu") { _, _ ->
                val updated = input.text.toString().trim()
                if (updated.isNotEmpty()) {
                    project.name = updated
                    storage.upsertProject(project)
                    refreshProjects()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
