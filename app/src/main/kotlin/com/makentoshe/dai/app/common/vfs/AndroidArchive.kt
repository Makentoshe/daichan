package com.makentoshe.dai.app.common.vfs

import java.io.File
import java.nio.file.Path


interface AndroidArchiveSplit : AndroidArchive

interface AndroidArchiveSingle : AndroidArchive

interface AndroidArchive {
    val file: File

    val path: Path
}

data class ApksAndroidArchive(
    override val file: File,
) : AndroidArchiveSplit {
    override val path: Path
        get() = file.toPath()
}

data class ApkAndroidArchive(
    override val file: File,
) : AndroidArchiveSingle {
    override val path: Path
        get() = file.toPath()
}

data class ApkmAndroidArchive(
    override val file: File,
) : AndroidArchiveSplit {
    override val path: Path
        get() = file.toPath()
}

data class XapkAndroidArchive(
    override val file: File,
) : AndroidArchiveSplit {
    override val path: Path
        get() = file.toPath()
}

val File.asAndroidArchiveOrNull: AndroidArchive?
    get() = when (extension) {
        "apks" -> {
            ApksAndroidArchive(file = this)
        }

        "apk" -> {
            ApkAndroidArchive(file = this)
        }

        "apkm" -> {
            ApkmAndroidArchive(file = this)
        }

        "xapk" -> {
            XapkAndroidArchive(file = this)
        }

        else -> null
    }