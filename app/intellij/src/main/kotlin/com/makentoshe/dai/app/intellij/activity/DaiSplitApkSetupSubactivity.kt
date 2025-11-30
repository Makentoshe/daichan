package com.makentoshe.dai.app.intellij.activity

import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.util.io.toNioPathOrNull
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.platform.ide.progress.withBackgroundProgress
import com.makentoshe.dai.app.intellij.DaiResources
import com.makentoshe.dai.app.intellij.project.getProjectPath
import com.makentoshe.dai.app.intellij.project.getProjectSettingsService
import com.makentoshe.dai.app.intellij.project.registerPathAsModule
import com.makentoshe.dai.app.intellij.service.getApktoolUnzipService
import com.makentoshe.dai.app.intellij.service.getDefaultUnzipService
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.*

class DaiSplitApkSetupSubactivity : ProjectActivity {

    private val virtualFileManager = VirtualFileManager.getInstance()

    override suspend fun execute(project: Project) {
        val projectSettingsState = project.getProjectSettingsService().state
        val apkPath = projectSettingsState.androidArchivePath.toNioPathOrNull() ?: error("")

        withBackgroundProgress(project, "Building project from ${apkPath.name}") {
            val unzipPath = project.getProjectPath().resolve("build/intermediate/unzip")
            project.getDefaultUnzipService()(apkPath, unzipPath)

            val moduleOtherPath = project.getProjectPath().resolve("other").createDirectories()
            project.registerPathAsModule(moduleOtherPath, DaiResources.projectOtherModuleId) {
                it.addContentEntry(moduleOtherPath.toUrl())
            }

            val moduleSplitPath = project.getProjectPath().resolve("split").createDirectories()
            project.registerPathAsModule(moduleSplitPath, DaiResources.projectSplitModuleId) {
                it.addContentEntry(moduleSplitPath.toUrl())
            }

            unzipPath.listDirectoryEntries().filter { it.extension != "apk" }.forEach { file ->
                val target = moduleOtherPath.resolve(unzipPath.relativize(file)).createParentDirectories()
                Files.move(file, target)
            }

            unzipPath.listDirectoryEntries().filter { it.extension == "apk" }.forEach { file ->
                if (file.name.contains("base")) {
                    return@forEach withBackgroundProgress(project, "Create module: base") {
                        executeProjectSetupWithBaseApk(project, file)
                    }
                }

                if (file.name.contains("split_config")) {
                    return@forEach withBackgroundProgress(project, "Create module: base") {
                        executeProjectSetupWithSplitConfigApk(project, file)
                    }
                }
            }
        }
    }

    private suspend fun executeProjectSetupWithSplitConfigApk(project: Project, apkPath: Path) {
        val modulePath = project.getProjectPath().resolve("split")
            .resolve(apkPath.nameWithoutExtension.replace("split_config.", "")).createDirectories()
        project.registerPathAsModule(modulePath, DaiResources.projectBaseModuleId) {
            val contentEntry = it.addContentEntry(modulePath.toUrl())
            contentEntry.addExcludeFolder(modulePath.resolve("build").toUrl())
        }

        val unzipPath = modulePath.resolve("build/intermediate/unzip")
        project.getApktoolUnzipService().invoke(apkPath, unzipPath)

        executeProjectSetupApkContent(modulePath, unzipPath)
    }

    private fun executeProjectSetupApkContent(modulePath: Path, contentPath: Path) {
        val resources = mutableListOf<Path>()
        val sources = mutableListOf<Path>()
        val others = mutableListOf<Path>()
        val manifest = mutableListOf<Path>()
        val certificate = mutableListOf<Path>()
        val table = mutableListOf<Path>()
        contentPath.walkTopDown().forEach {
            when {
                it.name == "stamp-cert-sha256" -> {
                    certificate.add(it)
                }

                it.name == "resources.arsc" -> {
                    table.add(it)
                }

                it.name == "AndroidManifest.xml" -> {
                    manifest.add(it)
                }

                it.extension == "dex" -> {
                    sources.add(it)
                }

                it.contains(Path("res")) -> {
                    resources.add(it)
                }

                else -> others.add(it)
            }
        }

        (certificate + manifest).forEach {
            val relativeTarget = contentPath.relativize(it)
            val target = modulePath.resolve("src").resolve(relativeTarget).createParentDirectories()
            Files.move(it, target)
        }

        val srcOtherPath = modulePath.resolve("src/other")
        others.forEach {
            val relativeTarget = contentPath.relativize(it)
            val target = srcOtherPath.resolve(relativeTarget).createParentDirectories()
            Files.move(it, target)
        }

        val srcResPath = modulePath.resolve("src/res")
        resources.forEach {
            val relativeTarget = contentPath.relativize(it)
            val target = modulePath.resolve("src").resolve(relativeTarget).createParentDirectories()
            Files.move(it, target)
        }
        table.forEach {
            val relativeTarget = contentPath.relativize(it)
            val target = srcResPath.resolve(relativeTarget).createParentDirectories()
            Files.move(it, target)
        }

        val srcDexPath = modulePath.resolve("src/dex")
        sources.forEach {
            val relativeTarget = contentPath.relativize(it)
            val target = srcDexPath.resolve(relativeTarget).createParentDirectories()
            Files.move(it, target)
        }

        modulePath.vfsRefresh()
    }

    private suspend fun executeProjectSetupWithBaseApk(project: Project, apkPath: Path) {
        val modulePath = project.getProjectPath().resolve("base").createDirectories()
        project.registerPathAsModule(modulePath, DaiResources.projectBaseModuleId) {
            val contentEntry = it.addContentEntry(modulePath.toUrl())
            contentEntry.addExcludeFolder(modulePath.resolve("build").toUrl())
        }

        val unzipPath = modulePath.resolve("build/intermediate/unzip")
        project.getApktoolUnzipService().invoke(apkPath, unzipPath)

        executeProjectSetupApkContent(modulePath, unzipPath)
    }

    private fun Path.toUrl(): String {
        return "file://${pathString.replace("\\", "/")}"
    }

    private fun Path.walkTopDown(): Sequence<Path> {
        return toFile().walkTopDown().asSequence().map { it.toPath() }.filterNot { it.isDirectory() }
    }

    private fun Path.vfsRefresh() {
        virtualFileManager.refreshAndFindFileByUrl(toUrl())?.refresh(true, true)
    }
}