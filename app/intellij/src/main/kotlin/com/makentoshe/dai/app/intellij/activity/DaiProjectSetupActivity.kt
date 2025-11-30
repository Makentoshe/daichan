package com.makentoshe.dai.app.intellij.activity

import com.intellij.openapi.module.ModuleManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.util.io.toNioPathOrNull
import com.makentoshe.dai.app.intellij.DaiResources
import com.makentoshe.dai.app.intellij.project.getProjectPath
import com.makentoshe.dai.app.intellij.project.getProjectSettingsService
import com.makentoshe.dai.app.intellij.project.registerPathAsModule
import java.nio.file.Path
import kotlin.io.path.*

class DaiProjectSetupActivity : ProjectActivity {

    private val singleApkSetupSubactivity = DaiSingleApkSetupSubactivity()
    private val splitApkSetupSubactivity = DaiSplitApkSetupSubactivity()

    override suspend fun execute(project: Project) {
        if (ModuleManager.getInstance(project).modules.any { it.moduleTypeName == DaiResources.projectRootModuleId }) return

        project.registerPathAsModule(project.getProjectPath(), DaiResources.projectRootModuleId) {
            val contentEntry = it.addContentEntry(project.getProjectPath().toUrl())
            contentEntry.addExcludeFolder(project.getProjectPath().resolve("build").toUrl())
        }

        val projectSettingsState = project.getProjectSettingsService().state
        val apkPath = projectSettingsState.androidArchivePath.toNioPathOrNull()
        when (apkPath?.extension) {
            "apk" -> singleApkSetupSubactivity.execute(project)
            "apks", "apkm", "xapk" -> splitApkSetupSubactivity.execute(project)
            else -> error("Selected file isn't supported android archive: $apkPath")
        }
    }

    private fun Path.toUrl(): String {
        return "file://${pathString.replace("\\", "/")}"
    }
}
