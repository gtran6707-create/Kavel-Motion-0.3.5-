package com.kavelmotion.editor.ui

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.kavelmotion.editor.R
import com.kavelmotion.editor.model.ProjectItem

class ProjectAdapter(
    private val items: MutableList<ProjectItem>,
    private val onOpenProject: (ProjectItem) -> Unit,
    private val onMoreClick: (View, ProjectItem) -> Unit
) : RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder>() {

    class ProjectViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivThumb: ImageView = view.findViewById(R.id.ivProjectThumb)
        val tvName: TextView = view.findViewById(R.id.tvProjectName)
        val btnMore: ImageButton = view.findViewById(R.id.btnProjectMore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProjectViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_project, parent, false)
        return ProjectViewHolder(v)
    }

    override fun onBindViewHolder(holder: ProjectViewHolder, position: Int) {
        val project = items[position]
        holder.tvName.text = project.name
        if (!project.thumbnailUri.isNullOrEmpty()) {
            try {
                holder.ivThumb.setImageURI(Uri.parse(project.thumbnailUri))
            } catch (_: Exception) {
                holder.ivThumb.setImageResource(R.drawable.ic_app_logo)
            }
        } else {
            holder.ivThumb.setImageResource(R.drawable.ic_app_logo)
        }
        holder.itemView.setOnClickListener { onOpenProject(project) }
        holder.btnMore.setOnClickListener { onMoreClick(it, project) }
    }

    override fun getItemCount(): Int = items.size

    fun replaceAll(newItems: List<ProjectItem>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
