package com.makentoshe.dai.app.intellij.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.util.io.createDirectories
import com.intellij.util.io.createParentDirectories
import com.makentoshe.dai.app.common.vfs.AndroidArchive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.commons.compress.archivers.zip.ZipFile
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.pathString

@Service(Service.Level.PROJECT)
class AndroidArchiveUnzipService {

    private val virtualFileManager = VirtualFileManager.getInstance()

    private val zipFileBuilder = ZipFile.builder()

    operator fun invoke(androidArchive: AndroidArchive, output: Path) {
        zipFileBuilder.setPath(androidArchive.path).get().use { zip ->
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