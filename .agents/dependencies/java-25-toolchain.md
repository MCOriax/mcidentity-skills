---
name: Java 25 Toolchain
description: Java 25 toolchain provisioning and the language level this repository targets.
---

# Dependencies: Java 25 Toolchain

* Every module declares `JavaLanguageVersion.of(25)`. The Foojay resolver plugin
  in `settings.gradle` downloads a matching JDK, so contributors need no local
  Java 25 install.
* Write modern Java: records for immutable model types, sealed hierarchies where
  a closed set of outcomes is intended, pattern matching for `instanceof`,
  switch expressions, and text blocks.
* Do not lower the language level to accommodate an older server jar. The
  supported Minecraft API line already requires a modern JDK.
