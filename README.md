# SecureVault

SecureVault is a Core Java desktop mini- project from Thapar Institute of Engineering & Technology, Patiala. It stores account credentials in a local encrypted file. Use the dashboard to add, edit, search, categorize, and favorite accounts.

![SecureVault dashboard](app_screen_dashboard.png)

## Run on Java 17 or later

On Windows, double-click `run.bat`. The launcher checks `JAVA_HOME`, `PATH`, and Gradle’s local JDK folder. On any desktop with Java on its PATH, run this command from the project folder.

```sh
java -jar SecureVault.jar
```

On first launch, create a vault with a master password. The app creates `vault.dat` in the working directory. To open an existing vault at a different location, pass its file path.

```sh
java -jar SecureVault.jar "/path/to/vault.dat"
```

Place an existing `vault.dat` in the project folder to keep using it with the launcher.

## Build from source

Use a JDK 17 or later. On macOS or Linux:

```sh
mkdir -p bin
javac --release 17 -encoding UTF-8 -d bin $(find src -name '*.java')
jar cfm SecureVault.jar MANIFEST.MF -C bin .
```

In Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force bin | Out-Null
$sourceFiles = (Get-ChildItem src -Recurse -Filter *.java).FullName
javac --release 17 -encoding UTF-8 -d bin $sourceFiles
jar cfm SecureVault.jar MANIFEST.MF -C bin .
```

## Course scope

| Syllabus topic | Where it appears |
| --- | --- |
| Core Java, classes, packages, and access modifiers | Separate application, model, storage, and UI classes |
| Collections and generics | Typed account lists, category set, search and filtering |
| Exception handling and logging | Messages for validation and file errors, with diagnostic logging |
| File I/O and serialization | Account data serialized into a local binary vault using Java streams |
| AWT, Swing, and event handling | Dialogs, buttons, keyboard navigation, layout managers, and Swing icons |

File-based encryption is the project-specific exception to the syllabus scope. The app uses the JDK's existing AES-GCM and PBKDF2 implementation and retains the original vault format. The mini-project uses the file-persistence option and the Swing GUI option from the supplied syllabus.

The roadmap PDF and mini-project report document the earlier prototype. They also describe prototype features outside this course build.

## Team

- Rahul Singh (1024170067)
- Krrish Dhaneja (1024170080)
- Rhythmpreet Singh (1024170301)

Faculty guide: Divij Mishra, Assistant Professor, TIET.
