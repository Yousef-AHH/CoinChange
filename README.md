# Coin Change Optimizer

Compares four ways of paying an amount with the fewest coins: Greedy, Dynamic Programming (2D),
Branch and Bound, and BFS (used to verify the others).

Needs **JDK 24** (or newer) and **Maven**. Run every command from the project root, so that `data/` and
`results/` are found.

## GUI (JavaFX)

- **NetBeans:** press the green Run button (it starts `GUI`).
- **Terminal:** `mvn javafx:run`

## CLI

```
mvn package
java -cp target/classes com.mycompany.coinchange.CoinChange
```

The CLI does not need JavaFX.

## If the commands don't work

"release version 24 not supported" or `UnsupportedClassVersionError` means the terminal uses an older Java.
Check with `java -version`, then point `JAVA_HOME` at JDK 24 for this terminal.

macOS:

```
export JAVA_HOME=$(/usr/libexec/java_home -v 24)
export PATH="$JAVA_HOME/bin:$PATH"
```

Windows (Command Prompt; adjust the folder to your JDK):

```
set "JAVA_HOME=C:\Program Files\Java\jdk-24"
set "PATH=%JAVA_HOME%\bin;%PATH%"
```

If `mvn` is not found, install Maven or use the copy inside NetBeans. On macOS:

```
"/Applications/Apache NetBeans.app/Contents/Resources/netbeans/java/maven/bin/mvn" javafx:run
```

On Windows it is `java\maven\bin\mvn.cmd` inside the NetBeans installation folder.

The "Unsupported JavaFX configuration" and `sun.misc.Unsafe` warnings are harmless.
