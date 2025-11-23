package com.makentoshe.dai.app.intellij.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.progress.currentThreadCoroutineScope
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.util.io.createParentDirectories
import com.makentoshe.dai.app.common.vfs.AndroidArchive
import com.makentoshe.dai.app.intellij.DaiResources
import com.makentoshe.dai.app.intellij.project.getAndroidArchiveUnzipService
import com.makentoshe.dai.app.intellij.project.registerPathAsModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path
import kotlin.collections.contains
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.Path
import kotlin.io.path.extension
import kotlin.io.path.isDirectory
import kotlin.io.path.name
import kotlin.io.path.pathString

@Service(Service.Level.PROJECT)
class DaiProjectCreateModuleService(private val project: Project) {

    private val virtualFileManager = VirtualFileManager.getInstance()

    private val Path.buildPath: Path
        get() = resolve("build")

    private val Path.buildIntermediatePath: Path
        get() = buildPath.resolve("intermediate")

    private val Path.buildIntermediateUnzipPath: Path
        get() = buildIntermediatePath.resolve("unzip")

    private val Path.srcPath: Path
        get() = resolve("src")

    @OptIn(ExperimentalPathApi::class)
    @Suppress("UnstableApiUsage")
    suspend operator fun invoke(androidArchive: AndroidArchive, path: Path) = withContext(Dispatchers.IO) {
        project.registerPathAsModule(path, DaiResources.projectBaseModuleId) {
            val contentEntry = it.addContentEntry(path.toUrl())
            contentEntry.addExcludeFolder(path.buildPath.toUrl())
        }

        currentThreadCoroutineScope().launch {
            project.getAndroidArchiveUnzipService()(androidArchive, path.buildIntermediateUnzipPath)
        }.join()

        val resources = mutableListOf<Path>()
        val sources = mutableListOf<Path>()
        val others = mutableListOf<Path>()
        val manifest = mutableListOf<Path>()
        val certificate = mutableListOf<Path>()
        val table = mutableListOf<Path>()
        path.buildIntermediateUnzipPath.walkTopDown().forEach {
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
            val relativeTarget = path.buildIntermediateUnzipPath.relativize(it)
            val target = path.srcPath.resolve(relativeTarget).createParentDirectories()
            Files.move(it, target).vfsRefresh()
        }

        val srcOtherPath = path.srcPath.resolve("other")
        others.forEach {
            val relativeTarget = path.buildIntermediateUnzipPath.relativize(it)
            val target = srcOtherPath.resolve(relativeTarget).createParentDirectories()
            Files.move(it, target).vfsRefresh()
        }

        val srcResPath = path.srcPath.resolve("res")
        resources.forEach {
            val relativeTarget = path.buildIntermediateUnzipPath.relativize(it)
            val target = path.srcPath.resolve(relativeTarget).createParentDirectories()
            Files.move(it, target).vfsRefresh()
        }
        table.forEach {
            val relativeTarget = path.buildIntermediateUnzipPath.relativize(it)
            val target = srcResPath.resolve(relativeTarget).createParentDirectories()
            Files.move(it, target).vfsRefresh()
        }

        val srcDexPath = path.srcPath.resolve("dex")
        sources.forEach {
            val relativeTarget = path.buildIntermediateUnzipPath.relativize(it)
            val target = srcDexPath.resolve(relativeTarget).createParentDirectories()
            Files.move(it, target).vfsRefresh()
        }
    }

    private fun Path.toUrl() = "file://${pathString.replace("\\", "/")}"

    private fun Path.walkTopDown(): Sequence<Path> {
        return toFile().walkTopDown().asSequence().map { it.toPath() }.filterNot { it.isDirectory() }
    }

    private fun Path.vfsRefresh() {
        virtualFileManager.refreshAndFindFileByUrl(toUrl())?.refresh(true, true)
    }
}