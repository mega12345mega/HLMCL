# Getting Started

## Building

```
git clone https://github.com/mega12345mega/HLMCL.git
gradlew shadowJar
```

The built file is `build/libs/HLMCL-<version>-all.jar`

## Running

Install Java 25 or later, and then run:

```
java -jar HLMCL-<version>-all.jar --help
```

You should see what arguments the compiler accepts, including a list of potential options. If successful, continue on to the [Hello World](hello_world) tutorial. There are next and previous page buttons on the bottom of every page.

## java.lang.UnsupportedClassVersionError

If you get an error something like this:

```
Error: LinkageError occurred while loading main class com.luneruniverse.minecraft.hlmcl.HLMCL
        java.lang.UnsupportedClassVersionError: com/luneruniverse/minecraft/hlmcl/HLMCL has been compiled by a more recent version of the Java Runtime (class file version 69.0), this version of the Java Runtime only recognizes class file versions up to 61.0
```

Then an outdated version of Java was used. You may need to install Java 25. If it is already installed, you may have multiple versions installed and the wrong one was picked. In this case, either put the full path to your Java installation or update your environment variables.

Here is what a full path might look like: (You probably have something slightly different; check `C:\Program Files\Java` if you are on Windows for the exact folder name)

```
"C:\Program Files\Java\jdk-25.0.3\bin\java.exe" -jar HLMCL-<version>-all.jar
```

To check what version of Java you are using, run this:

```
java --version
```
