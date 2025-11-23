package com.makentoshe.dai.app.intellij.wizard.step

import com.intellij.ide.wizard.NewProjectWizardStep
import com.intellij.openapi.fileChooser.FileChooserDescriptor
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.Key
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.MutableProperty
import com.intellij.ui.dsl.builder.Panel
import com.intellij.ui.dsl.builder.bindText
import com.makentoshe.dai.app.intellij.project.getProjectSettingsService
import com.makentoshe.dai.app.intellij.types
import java.io.File


class FileSourceDaiProjectWizardStep(
    parentStep: NewProjectWizardStep,
) : AbstractDaiProjectWizardStep(parentStep) {

    private val sourceApkPropertyKey = Key.create<String>("SourceApk")
    private val sourceApkProperty = MutableProperty({
        context.getUserData(sourceApkPropertyKey) ?: "C:/Users/Makentoshe/trafi.apkm"
    }, {
        context.putUserData(sourceApkPropertyKey, it)
    })

    override fun setupUI(builder: Panel) {
        builder.separator()

        builder.twoColumnsRow(
            column1 = {
                label("Source:")
            },
            column2 = {
                textFieldWithBrowseButton(
                    browseDialogTitle = "Dai dialog title",
                    fileChooserDescriptor = FileChooserDescriptor(true, false, false, false, false, false),
                    fileChosen = { file -> return@textFieldWithBrowseButton file.path },
                ).resizableColumn().align(AlignX.FILL).comment(comment = "Supported types: ${types.joinToString(", ")}")
                    .addValidationRule(
                        message = "Apk file wasn't selected",
                        condition = { component -> component.text.isEmpty() },
                    )
                    .addValidationRule(
                        message = "File doesn't exists",
                        condition = { component -> !File(component.text).exists() },
                    )
                    .addValidationRule(
                        message = "Selected file is wrong type",
                        condition = { component -> types.none { it == File(component.text).extension } },
                    ).bindText(sourceApkProperty)
            },
        ).resizableRow()
    }

    override fun setupProject(project: Project) {
        val sourceApkFile = File(sourceApkProperty.get())
        if (!sourceApkFile.exists()) return showErrorDialog(project) {
            "Source file not found:\n${sourceApkFile.absolutePath}"
        }

        val projectRootDirectory = project.basePath
        if (projectRootDirectory == null) return showErrorDialog(project) {
            "Could not define project root directory"
        }

        // Copy an apk file
        val destinationApkFile = File(projectRootDirectory, sourceApkFile.name)
        sourceApkFile.inputStream().use { input ->
            destinationApkFile.outputStream().use { output -> input.copyTo(output) }
        }

        // Refresh IDE view
        val destinationApkVirtualFile = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(destinationApkFile)
        destinationApkVirtualFile?.refresh(false, false)

        // Update project settings service
        project.getProjectSettingsService().update {
            androidArchivePath = destinationApkFile.absolutePath
        }
    }
}
