package com.makentoshe.dai.app.intellij.wizard.step

import com.intellij.ide.wizard.AbstractNewProjectWizardStep
import com.intellij.ide.wizard.NewProjectWizardStep
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages

abstract class AbstractDaiProjectWizardStep(
    parentStep: NewProjectWizardStep,
) : AbstractNewProjectWizardStep(parentStep) {

    protected fun showErrorDialog(project: Project, message: () -> String) {
        Messages.showErrorDialog(project, message(), "Deep Android Inspection Project Setup Failed")
    }
}