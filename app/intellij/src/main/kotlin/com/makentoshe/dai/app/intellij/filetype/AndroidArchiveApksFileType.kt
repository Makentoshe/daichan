package com.makentoshe.dai.app.intellij.filetype

import com.intellij.icons.AllIcons
import com.intellij.openapi.fileTypes.LanguageFileType
import com.intellij.openapi.fileTypes.PlainTextLanguage

object AndroidArchiveApksFileType : LanguageFileType(PlainTextLanguage.ANY) {

    override fun getName() = "Split Apk File"

    override fun getDescription() = "Split android package archive"

    override fun getDefaultExtension() = "apks"

    override fun getIcon() = AllIcons.FileTypes.Archive
}