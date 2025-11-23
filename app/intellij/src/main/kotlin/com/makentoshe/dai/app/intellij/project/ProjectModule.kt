package com.makentoshe.dai.app.intellij.project

import com.intellij.openapi.application.writeAction
import com.intellij.openapi.module.Module
import com.intellij.openapi.module.ModuleManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.ModifiableRootModel
import com.intellij.openapi.roots.ModuleRootModificationUtil
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.backend.workspace.WorkspaceModel
import com.makentoshe.dai.app.intellij.asJavaFile
import java.io.File
import java.nio.file.Path
import kotlin.io.path.isDirectory
import kotlin.io.path.name

fun Project.getModuleManager() = ModuleManager.getInstance(this)

fun Project.getWorkspaceModel() = WorkspaceModel.getInstance(this)

suspend fun Project.registerDirectoryAsModule(directory: VirtualFile, moduleId: String, block: Module.(ModifiableRootModel) -> Unit): Module? {
    if (!directory.isDirectory) return null

    val moduleFilePath = File(directory.asJavaFile, directory.name).absolutePath

    return writeAction {
        getModuleManager().newModule(moduleFilePath, moduleId)
    }.apply { ModuleRootModificationUtil.updateModel(this) { this.block(it) } }
}

suspend fun Project.registerPathAsModule(path: Path, moduleId: String, block: Module.(ModifiableRootModel) -> Unit): Module? {
    if (!path.isDirectory()) return null

    return writeAction {
        getModuleManager().newModule(path.resolve(path.name), moduleId)
    }.apply { ModuleRootModificationUtil.updateModel(this) { this.block(it) } }
}
