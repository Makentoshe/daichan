package com.makentoshe.dai.app.intellij.activity

import com.intellij.openapi.application.writeAction
import com.intellij.openapi.module.ModuleManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.openapi.vfs.findOrCreateDirectory
import com.intellij.platform.ide.progress.withBackgroundProgress
import com.makentoshe.dai.app.common.vfs.AndroidArchive
import com.makentoshe.dai.app.common.vfs.AndroidArchiveSingle
import com.makentoshe.dai.app.common.vfs.AndroidArchiveSplit
import com.makentoshe.dai.app.common.vfs.asAndroidArchiveOrNull
import com.makentoshe.dai.app.intellij.DaiResources
import com.makentoshe.dai.app.intellij.asJavaFile
import com.makentoshe.dai.app.intellij.project.*
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.*

class DaiProjectSetupActivity : ProjectActivity {

    private val virtualFileManager = VirtualFileManager.getInstance()

    private suspend fun executeProjectSetup(project: Project) {
        val projectDirectory = project.getProjectDirectory()

        val buildDirectory = writeAction { projectDirectory.buildVirtualDirectory }
        project.registerDirectoryAsModule(projectDirectory.rootVirtualDirectory, DaiResources.projectRootModuleId) {
            val contentEntry = it.addContentEntry(projectDirectory.rootVirtualDirectory)
            contentEntry.addExcludeFolder(buildDirectory)
        }

        val projectSettingsState = project.getProjectSettingsService().state
        val androidArchive = File(projectSettingsState.androidArchivePath).asAndroidArchiveOrNull

        when (androidArchive) {
            is AndroidArchiveSingle -> {
                println("Single archive: ${androidArchive.file}")
            }

            is AndroidArchiveSplit -> {
                executeProjectSetupWithSplitApk(project, androidArchive)
            }

            else -> {
                error("Android archive error")
            }
        }
    }

    private suspend fun executeProjectSetupWithSplitApk(project: Project, androidArchive: AndroidArchiveSplit) {
        val projectDirectory = project.getProjectDirectory()
        val unzipDirectory = writeAction { projectDirectory.buildIntermediateUnzipVirtualDirectory.asJavaFile }

        withBackgroundProgress(project, "Unzipping ${androidArchive.file.name}") {
            project.getAndroidArchiveUnzipService()(androidArchive, unzipDirectory.toPath())
        }

        withBackgroundProgress(project, "Create module: other") {
            println("Create module: other")
            val contentOtherDirectory = writeAction { projectDirectory.contentOtherVirtualDirectory }
            project.registerDirectoryAsModule(contentOtherDirectory, DaiResources.projectOtherModuleId) {
                it.addContentEntry(contentOtherDirectory)
            }

            unzipDirectory.listFiles().filter { it.extension != "apk" }.forEach { file ->
                val path = file.toPath().relativeTo(unzipDirectory.toPath())
                val target = File(contentOtherDirectory.asJavaFile, path.toString())
                try {
                    Files.move(file.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
                } catch (e: NoSuchFileException) {
                    // do nothing
                }
            }
        }

        val files = unzipDirectory.listFiles { it.extension == "apk" }.partition { it.name.contains("split_") }

        withBackgroundProgress(project, "Create module: base") {
            println("Create module: base")
            val baseAndroidArchive = files.second.firstOrNull() ?: return@withBackgroundProgress
            val contentBaseDirectory = writeAction { projectDirectory.contentBaseVirtualDirectory }

            project.getProjectCreateModuleService()(
                baseAndroidArchive.asAndroidArchiveOrNull!!,
                contentBaseDirectory.toNioPath()
            )
        }

        val contentSplitDirectory = writeAction { projectDirectory.contentSplitVirtualDirectory }
        project.registerDirectoryAsModule(contentSplitDirectory, DaiResources.projectSplitModuleId) {
            it.addContentEntry(contentSplitDirectory)
        }

        files.first.mapNotNull { it.asAndroidArchiveOrNull }.forEach { splitAndroidArchive ->
            withBackgroundProgress(project, "Create module: ${splitAndroidArchive.path.name}") {
                println("Create module: ${splitAndroidArchive.path.name}")

                val moduleName = splitAndroidArchive.path.nameWithoutExtension.replace("split_", "")
                val contentDirectory = writeAction { contentSplitDirectory.findOrCreateDirectory(moduleName) }

                project.getProjectCreateModuleService()(splitAndroidArchive, contentDirectory.toNioPath())
            }
        }
    }

    override suspend fun execute(project: Project) {
        val moduleManager = ModuleManager.getInstance(project)
        val rootModule = moduleManager.modules.firstOrNull()

        if (moduleManager.modules.any { it.moduleTypeName == DaiResources.projectRootModuleId }) {
            // Reopened project
            return println("RootModule: $rootModule")
        }

        executeProjectSetup(project)
    }

    @OptIn(ExperimentalPathApi::class)
    private suspend fun Project.sasModule(androidArchive: AndroidArchive, modulePath: Path) {
        getProjectCreateModuleService()(androidArchive, modulePath)
//        val buildPath = modulePath.resolve("build")
//        val buildIntermediatePath = buildPath.resolve("intermediate")
//        val buildIntermediateUnzipPath = buildIntermediatePath.resolve("unzip")
//
//        registerPathAsModule(modulePath, DaiResources.projectBaseModuleId) {
//            val contentEntry = it.addContentEntry(modulePath.toUrl())
//            contentEntry.addExcludeFolder(buildPath.toUrl())
//        }
//
//        currentThreadCoroutineScope().launch {
//            getAndroidArchiveUnzipService()(androidArchive, buildIntermediateUnzipPath)
//        }.join()

//        val srcPath = modulePath.resolve("src").createDirectories()
//        buildIntermediateUnzipPath.toFile().listFiles().map { it.toPath() }.forEach {
//            val name = if (it.isDirectory()) it.name.lowercase() else it.name
//            Files.copy(it, srcPath.resolve(name), )
//        }
//
//        val resourcesDecoder = ResourcesDecoder(ApkInfo(ExtFile(androidArchive.file)), Config("2.14"))
//        currentThreadCoroutineScope().launch {
//            srcPath.resolve("res").deleteRecursively()
//            srcPath.resolve("AndroidManifest.xml").delete()
//            resourcesDecoder.decodeResources(srcPath.toFile())
//            resourcesDecoder.decodeManifest(srcPath.toFile())
//        }.join()

        virtualFileManager.refreshAndFindFileByUrl(modulePath.toUrl())?.refresh(true, true)
    }

    private fun Path.toUrl() = "file://${pathString.replace("\\", "/")}"
}

