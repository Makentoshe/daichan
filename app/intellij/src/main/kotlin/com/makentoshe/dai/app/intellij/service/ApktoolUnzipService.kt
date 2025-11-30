package com.makentoshe.dai.app.intellij.service

import com.intellij.openapi.components.Service
import com.intellij.openapi.project.Project
import java.nio.file.Path
import kotlin.io.path.absolutePathString

fun Project.getApktoolUnzipService(): ApktoolUnzipService {
    return getService(ApktoolUnzipService::class.java)
}

@Service(Service.Level.PROJECT)
class ApktoolUnzipService {

    private val apktool = "P:\\project\\makentoshe-daichan\\app\\intellij\\src\\main\\resources\\apktool.jar"

    operator fun invoke(apkPath: Path, output: Path) {
        val process = ProcessBuilder(
            "java",
            "-jar",
            apktool,
            "d",
            apkPath.absolutePathString(),
            "-s",
            "-r",
            "-o",
            output.absolutePathString()
        ).redirectErrorStream(true).start()

        val output = process.inputStream.bufferedReader().readText()
        process.waitFor()
        println("Output:\n$output")
    }
}