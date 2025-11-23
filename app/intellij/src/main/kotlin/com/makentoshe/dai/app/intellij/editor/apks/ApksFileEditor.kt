package com.makentoshe.dai.app.intellij.editor.apks

import com.intellij.openapi.fileEditor.FileEditorState
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Key
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.Panel
import com.makentoshe.dai.app.intellij.editor.DaiFileEditor
import java.beans.PropertyChangeListener
import javax.swing.JProgressBar

class ApksFileEditor(
    private val project: Project,
    private val file: VirtualFile,
) : DaiFileEditor<ApksFileEditorState>() {

    override fun Panel.setContent(state: ApksFileEditorState) {
        when(state) {
            is ApksFileEditorState.Initial -> setContentInitial(state)
        }
    }

    private fun Panel.setContentInitial(state: ApksFileEditorState.Initial) {
        row {
            cell(JProgressBar().apply {
                isIndeterminate = true
                string = "Parsing APK..."
                isStringPainted = true
            }).align(AlignX.FILL)
        }

        row {
            label("🔍 APK Inspector").bold()
        }

        group("File Information") {
//            row("File:") { label(file.name).align(AlignX.FILL) }
//            row("Size:") { label("${file.length / 1024} KB") }
//            row("Package ID:") { label("Parsing…") }
        }
    }

    init {
        apply(ApksFileEditorState.Initial)

        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "Parsing ${file.name}") {
            override fun run(indicator: ProgressIndicator) {
                indicator.isIndeterminate = true

                Thread.sleep(5000)

                apply(ApksFileEditorState.Initial)
            }
        })
    }

    override fun getName(): String = "Apks Inspector"

    override fun setState(state: FileEditorState) = Unit
    override fun isModified(): Boolean = false
    override fun isValid(): Boolean = file.isValid
    override fun addPropertyChangeListener(listener: PropertyChangeListener) = Unit
    override fun removePropertyChangeListener(listener: PropertyChangeListener) = Unit
    override fun dispose() = Unit

    override fun <T : Any?> getUserData(key: Key<T?>): T? = project.getUserData(key)
    override fun <T : Any?> putUserData(key: Key<T?>, value: T?) = project.putUserData(key, value)
}