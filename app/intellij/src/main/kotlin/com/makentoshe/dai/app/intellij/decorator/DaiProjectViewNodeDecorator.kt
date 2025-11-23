package com.makentoshe.dai.app.intellij.decorator

import com.intellij.icons.AllIcons
import com.intellij.ide.projectView.PresentationData
import com.intellij.ide.projectView.ProjectViewNode
import com.intellij.ide.projectView.ProjectViewNodeDecorator
import com.intellij.psi.PsiFile
import com.intellij.ui.JBColor
import com.intellij.ui.SimpleTextAttributes

class ApksFileDaiProjectViewNodeDecorator : DaiProjectViewNodeDecorator(extension = "apks")

class ApkFileDaiProjectViewNodeDecorator : DaiProjectViewNodeDecorator(extension = "apk")

class ApkmFileDaiProjectViewNodeDecorator : DaiProjectViewNodeDecorator(extension = "apkm")

class XapkFileDaiProjectViewNodeDecorator : DaiProjectViewNodeDecorator(extension = "xapk")

abstract class DaiProjectViewNodeDecorator(private val extension: String) : ProjectViewNodeDecorator {

    override fun decorate(node: ProjectViewNode<*>, presentation: PresentationData) {
        val file = node.value

        if (file !is PsiFile || file.virtualFile.extension != extension) return

        decorate(file, presentation)
    }

    open fun decorate(file: PsiFile, presentation: PresentationData) {
        presentation.setIcon(AllIcons.FileTypes.Archive)
        presentation.addText(file.virtualFile.name, SimpleTextAttributes(SimpleTextAttributes.STYLE_PLAIN, JBColor.foreground()))
    }
}