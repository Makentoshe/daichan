package com.makentoshe.dai.app.intellij.project

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.findOrCreateDirectory
import com.intellij.openapi.vfs.toNioPathOrNull
import com.makentoshe.dai.app.intellij.asJavaFile
import java.io.File
import java.nio.file.Path

class ProjectDirectory(val rootVirtualDirectory: VirtualFile) {

    val tempDirectory: File
        get() = File(rootVirtualDirectory.asJavaFile, "build${File.separator}temp")

    val toolDirectory: VirtualFile
        get() = rootVirtualDirectory.findOrCreateDirectory("build${File.separator}tool")
}

val ProjectDirectory.contentSplitDirectory: File
    get() = File(rootVirtualDirectory.asJavaFile, "split")

val ProjectDirectory.contentSplitVirtualDirectory: VirtualFile
    get() = rootVirtualDirectory.findOrCreateDirectory("split")

val ProjectDirectory.contentBaseDirectory: File
    get() = File(rootVirtualDirectory.asJavaFile, "base")

val ProjectDirectory.contentBaseVirtualDirectory: VirtualFile
    get() = rootVirtualDirectory.findOrCreateDirectory("base")

val ProjectDirectory.contentOtherDirectory: File
    get() = File(rootVirtualDirectory.asJavaFile, "other")

val ProjectDirectory.contentOtherVirtualDirectory: VirtualFile
    get() = rootVirtualDirectory.findOrCreateDirectory("other")

val ProjectDirectory.buildVirtualDirectory: VirtualFile
    get() = rootVirtualDirectory.findOrCreateDirectory("build")

val ProjectDirectory.buildDirectory: File
    get() = File(rootVirtualDirectory.asJavaFile, "build")
val ProjectDirectory.buildIntermediateVirtualDirectory: VirtualFile
    get() = buildVirtualDirectory.findOrCreateDirectory("intermediate")

val ProjectDirectory.buildIntermediateUnzipVirtualDirectory: VirtualFile
    get() = buildIntermediateVirtualDirectory.findOrCreateDirectory("unzip")

val ProjectDirectory.buildIntermediateDecompileVirtualDirectory: VirtualFile
    get() = buildIntermediateVirtualDirectory.findOrCreateDirectory("decompile")


fun Project.getProjectDirectory(): ProjectDirectory {
    val projectDirectory = File(getProjectSettingsService().state.projectPath)
    val projectVirtualDirectory = LocalFileSystem.getInstance().findFileByIoFile(projectDirectory)
    return ProjectDirectory(projectVirtualDirectory ?: error("Could not find project root"))
}

fun Project.getProjectPath(): Path {
    val projectDirectory = File(getProjectSettingsService().state.projectPath)
    val projectVirtualDirectory = LocalFileSystem.getInstance().findFileByIoFile(projectDirectory)
    return projectVirtualDirectory?.toNioPathOrNull() ?: error("Could not find project root")
}
