package com.makentoshe.dai.app.intellij.editor

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.FileEditor
import com.intellij.ui.dsl.builder.Panel
import com.intellij.ui.dsl.builder.panel
import java.awt.BorderLayout
import javax.swing.BorderFactory
import javax.swing.JComponent
import javax.swing.SwingUtilities

abstract class DaiFileEditor<State : Any> : FileEditor {

    protected val root = panel { }.apply {
        border = BorderFactory.createEmptyBorder(16, 16, 16, 16)
    }

    abstract fun Panel.setContent(state: State)

    private fun getContent(state: State) = panel { setContent(state) }

    protected fun apply(state: State) {
        ApplicationManager.getApplication().invokeLater {
            SwingUtilities.invokeLater {
                root.removeAll()
                root.layout = BorderLayout(16, 16)
                root.add(getContent(state), BorderLayout.CENTER)
                root.revalidate()
                root.repaint()
            }
        }
    }

    override fun getComponent(): JComponent = root

    override fun getPreferredFocusedComponent(): JComponent? = root
}