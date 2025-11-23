package com.makentoshe.dai.app.intellij.project

import com.intellij.openapi.project.Project
import com.makentoshe.dai.app.intellij.service.AndroidArchiveUnzipService
import com.makentoshe.dai.app.intellij.service.DaiProjectCreateModuleService
import com.makentoshe.dai.app.intellij.service.DaiProjectSettingsService

fun Project.getProjectSettingsService(): DaiProjectSettingsService {
    return getService(DaiProjectSettingsService::class.java)
}

fun Project.getAndroidArchiveUnzipService(): AndroidArchiveUnzipService {
    return getService(AndroidArchiveUnzipService::class.java)
}

fun Project.getProjectCreateModuleService(): DaiProjectCreateModuleService {
    return getService(DaiProjectCreateModuleService::class.java)
}
