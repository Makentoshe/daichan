package com.makentoshe.dai.app.intellij.editor.apks

import com.intellij.openapi.fileEditor.FileEditor
import com.intellij.openapi.fileEditor.FileEditorPolicy
import com.intellij.openapi.fileEditor.FileEditorProvider
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile

class AndroidArchiveFileEditorProvider : FileEditorProvider {

    private val supportedFiles = setOf("apks", "apk", "apkm", "xapk")

    override fun accept(project: Project, file: VirtualFile): Boolean {
        return supportedFiles.contains(file.extension)
    }

    override fun createEditor(project: Project, file: VirtualFile): FileEditor {
        return ApksFileEditor(project, file)
    }

    override fun getEditorTypeId(): String = "DaiFileEditor"
    override fun getPolicy(): FileEditorPolicy = FileEditorPolicy.HIDE_DEFAULT_EDITOR
}