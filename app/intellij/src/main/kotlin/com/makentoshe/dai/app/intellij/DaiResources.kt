package com.makentoshe.dai.app.intellij

import com.intellij.openapi.vfs.VirtualFile
import java.io.File

val types = setOf("apk", "apks", "apkm", "xapk")

object DaiResources {
    const val projectWizardId = "DeepAndroidInspectionProjectWizardId"
    const val projectRootModuleId = "DeepAndroidInspectionProjectRootModuleId"

    const val projectModuleId = "DeepAndroidInspectionProjectModuleId"
    const val projectOtherModuleId = "DeepAndroidInspectionProjectOtherModuleId"
    const val projectBaseModuleId = "DeepAndroidInspectionProjectBaseModuleId"
    const val projectSplitModuleId = "DeepAndroidInspectionProjectSplitModuleId"
    const val projectSplitConfigModuleId = "DeepAndroidInspectionProjectSplitConfigModuleId"
}

val VirtualFile.asJavaFile: File get() = File(path)