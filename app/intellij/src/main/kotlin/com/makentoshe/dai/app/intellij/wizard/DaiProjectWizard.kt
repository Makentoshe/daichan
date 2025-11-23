@file:Suppress("UnstableApiUsage")

package com.makentoshe.dai.app.intellij.wizard

import com.intellij.ide.util.projectWizard.WizardContext
import com.intellij.ide.wizard.GeneratorNewProjectWizard
import com.intellij.ide.wizard.NewProjectWizardChainStep.Companion.nextStep
import com.intellij.ide.wizard.NewProjectWizardStep
import com.intellij.ide.wizard.RootNewProjectWizardStep
import com.intellij.openapi.module.EmptyModuleType
import com.makentoshe.dai.app.intellij.DaiResources
import com.makentoshe.dai.app.intellij.wizard.step.DaiNewProjectWizardStep
import com.makentoshe.dai.app.intellij.wizard.step.FileSourceDaiProjectWizardStep
import org.jetbrains.annotations.Nls
import org.jetbrains.annotations.NonNls
import javax.swing.Icon

class DaiProjectWizard : GeneratorNewProjectWizard {

    override val icon: Icon
        get() = EmptyModuleType().getNodeIcon(false)

    override val id: @NonNls String
        get() = DaiResources.projectWizardId

    override val name: @Nls(capitalization = Nls.Capitalization.Title) String
        get() = "Deep Android Inspection"

    override fun createStep(context: WizardContext): NewProjectWizardStep {
        return RootNewProjectWizardStep(context).nextStep { step ->
            return@nextStep DaiNewProjectWizardStep(step)
        }.nextStep { step ->
            return@nextStep FileSourceDaiProjectWizardStep(step)
        }
    }
}
