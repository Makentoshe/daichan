package com.makentoshe.dai.app.intellij.filetype

import com.intellij.icons.AllIcons
import com.intellij.openapi.fileTypes.LanguageFileType
import com.intellij.openapi.fileTypes.PlainTextLanguage

object AndroidArchiveApkFileType : LanguageFileType(PlainTextLanguage.ANY) {

    override fun getName() = "Apk File"

    override fun getDescription() = "Android Package file"

    override fun getDefaultExtension() = "apk"

    override fun getIcon() = AllIcons.FileTypes.Archive
}
