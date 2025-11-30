package com.makentoshe.dai.app.intellij.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.util.io.createDirectories
import com.intellij.util.io.createParentDirectories
import org.apache.commons.compress.archivers.zip.ZipFile
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.pathString

fun Project.getDefaultUnzipService(): DefaultUnzipService {
    return getService(DefaultUnzipService::class.java)
}

@Service(Service.Level.PROJECT)
class DefaultUnzipService {

    private val virtualFileManager = VirtualFileManager.getInstance()

    private val zipFileBuilder = ZipFile.builder()

    operator fun invoke(apksPath: Path, output: Path) {
        output.createDirectories()

        zipFileBuilder.setPath(apksPath).get().use { zip ->
            zip.entries.asSequence().forEach { entry ->
                val outputPath = output.resolve(entry.name)

                if (entry.isDirectory) {
                    outputPath.createDirectories()
                } else {
                    outputPath.createParentDirectories()
                    zip.getInputStream(entry).use { input -> Files.copy(input, outputPath) }
                }

                val outFileUrl = "file://${outputPath.pathString.replace("\\", "/")}"
                virtualFileManager.refreshAndFindFileByUrl(outFileUrl)?.refresh(true, false)
            }
        }
    }
}
