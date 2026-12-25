package com.kavelmotion.editor.model

import android.content.Context
import org.json.JSONArray
import java.io.File

class ProjectStorage(private val context: Context) {
    private val storeFile: File
        get() = File(context.filesDir, "kavel_projects_0_3_5.json")

    fun loadProjects(): MutableList<ProjectItem> {
        if (!storeFile.exists()) return mutableListOf()
        return try {
            val raw = storeFile.readText(Charsets.UTF_8)
            val arr = JSONArray(raw)
            val list = mutableListOf<ProjectItem>()
            for (i in 0 until arr.length()) {
                list.add(ProjectItem.fromJson(arr.getJSONObject(i)))
            }
            list
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    fun saveProjects(projects: List<ProjectItem>) {
        val arr = JSONArray()
        projects.forEach { arr.put(it.toJson()) }
        storeFile.writeText(arr.toString(), Charsets.UTF_8)
    }

    fun upsertProject(project: ProjectItem) {
        val list = loadProjects()
        val idx = list.indexOfFirst { it.id == project.id }
        if (idx >= 0) {
            list[idx] = project
        } else {
            list.add(0, project)
        }
        saveProjects(list)
    }

    fun deleteProject(projectId: String) {
        val list = loadProjects().filterNot { it.id == projectId }
        saveProjects(list)
    }
}
