package com.makentoshe.dai.app.intellij.project

import com.intellij.openapi.project.Project
import com.makentoshe.dai.app.intellij.service.DaiProjectSettingsService

fun Project.getProjectSettingsService(): DaiProjectSettingsService {
    return getService(DaiProjectSettingsService::class.java)
}
