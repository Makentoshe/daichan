# Project Wizard Architecture

This document describes the structure of the **Deep Android Inspection Project Wizard** - the IntelliJ Platform plugin component that guides users through creating new projects from APK files.

## Overview

The project wizard will appear in IntelliJ IDEA's "New Project" dialog, allowing users to:
- Choose between local file or ADB device as APK source
- Select an APK source file (`.apk`, `.apks`, `.apkm`, `.xapk`) or retrieve from device
- Copy the source file to the project root
- Set up the project structure for Android inspection

The wizard will integrate with IntelliJ's modern `GeneratorNewProjectWizard` API, providing a step-by-step flow that collects user input and configures the new project.

## Architecture

### Component Structure

```
NewProjectWizardChainStep
└── RootNewProjectWizardStep (project location & name)
    └── NewProjectWizardBaseStep (base settings)
        └── SourceSelectionDaiProjectWizardStep (File or ADB selection)
            ├── FileSourceDaiProjectWizardStep (APK file selection)
            └── AdbSourceDaiProjectWizardStep (ADB device & package selection)
```

**Note**: `FileSourceDaiProjectWizardStep` and `AdbSourceDaiProjectWizardStep` are mutually exclusive - only one is displayed based on the selection in `SourceSelectionDaiProjectWizardStep`.

## Components

### DaiProjectWizard

**Purpose**: Main wizard entry point that defines the wizard's appearance and step flow.

**Responsibilities**:
- Provides wizard metadata (name, icon, ID)
- Chains wizard steps together
- Returns the first step in the sequence

### SourceSelectionDaiProjectWizardStep

**Purpose**: Allows users to choose between local file or ADB device as the APK source.

**UI**: Radio buttons for "Local File" and "ADB Device" options

**Source Types**:
- `FILE` - APK from local filesystem
- `ADB` - APK from connected Android device

### FileSourceDaiProjectWizardStep

**Purpose**: Collects the source APK file path from the user (shown only when FILE source is selected).

**UI**: File path text field with browse button

**Supported File Types**:
- `.apk` - Single APK file
- `.apks` - APK set (bundle)
- `.apkm` - APK multi (split APKs)
- `.xapk` - XAPK format

**Functionality**:
- File chooser with validation
- Copies APK to project root during setup

### AdbSourceDaiProjectWizardStep

**Purpose**: Retrieves APK from connected Android device via ADB (shown only when ADB source is selected).

**UI**:
- Device selection combo box
- Package selection combo box
- Refresh buttons

**Functionality**:
- Lists available ADB devices
- Lists installed packages on selected device
- Pulls APK from device to project root

## Data Flow

```
User selects "Deep Android Inspection"
    ↓
DaiProjectWizard.createStep()
    ↓
RootNewProjectWizardStep (project name/location)
    ↓
NewProjectWizardBaseStep (base config)
    ↓
SourceSelectionDaiProjectWizardStep (source type selection)
    ├── setupUI() - Renders radio buttons
    └── User selects FILE or ADB
    ↓
┌─────────────────────────────────────┐
│ Conditional Step Display            │
└─────────────────────────────────────┘
    │
    ├─→ FILE selected
    │       ↓
    │   FileSourceDaiProjectWizardStep
    │       ├── setupUI() - Renders file chooser
    │       ├── User selects APK file
    │       └── setupProject() - Copies file to project root
    │
    └─→ ADB selected
            ↓
        AdbSourceDaiProjectWizardStep
            ├── setupUI() - Renders device & package selectors
            ├── User selects device → Loads packages
            ├── User selects package
            └── setupProject() - Pulls APK from device
    ↓
Project created with APK in root
```

## Conditional Step Display

The wizard uses mutually exclusive steps for File and ADB sources. Implementation will use `AbstractNewProjectWizardMultiStep` pattern as described in [IntelliJ Platform documentation](https://plugins.jetbrains.com/docs/intellij/new-project-wizard.html#steps-forking-the-wizard-flow):

- `SourceSelectionDaiProjectWizardStep` extends `AbstractNewProjectWizardMultiStep`
- Registers `FileSourceDaiProjectWizardStep` and `AdbSourceDaiProjectWizardStep` as factory extensions
- Only the selected step's UI and setup methods are called

## Integration Points

### ADB Tool Integration

`AdbSourceDaiProjectWizardStep` will use the `AdbTool` class from `tool:adb` module for ADB command execution.

### Project Structure

The wizard works with the project structure defined in `project-structure-apk.md`:
- APK files are placed in project root (read-only)
- Decompiled content goes to `/base/` and `/splits/` directories
- Build output goes to `/build/` directory

## Considerations

- File validation (existence, extension matching)
- ADB device connectivity and error handling
- Async operations for ADB commands to avoid UI blocking
- User feedback during file copy and ADB pull operations

