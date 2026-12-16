# Create Crafts & Additions: Batteries

An unofficial NeoForge add-on for Minecraft 1.21.1. It adds two multiblock batteries and sets the capacity of the original Modular Accumulator to 16 million FE per block.

| Battery | Capacity per block | Charge display |
| --- | ---: | --- |
| Flow Battery | 4,000,000 FE | Liquid level |
| Modular Accumulator | 16,000,000 FE | Original gauge |
| High-Density Accumulator | 128,000,000 FE | Horizontal bar |

## Playing

Install the same version of this add-on on the client and server, along with [Create](https://modrinth.com/mod/create/version/UjX6dr61) and [Create Crafts & Additions](https://modrinth.com/mod/createaddition/version/hsjVajlP). The new blocks appear in the Create Crafts & Additions creative tab.

Place a matching battery on the top or bottom of a formed 2×2 or 3×3 bank to fill a layer. You need enough batteries in your hand to fill the remaining spaces. Sneak to place a single block. The original accumulator capacity override takes precedence over the base mod's capacity setting.

A charged High-Density Accumulator can explode when destroyed by something other than mining. The blast scales with charge, up to the strength of one TNT block at full charge.

### Crafting

For a **Flow Battery**, use the following shaped recipe. The recipe consumes the water bucket, including the bucket itself.

| | | |
| --- | --- | --- |
| | Copper Wire | |
| Zinc Sheet | Andesite Casing | Copper Sheet |
| | Water Bucket | |

For a **High-Density Accumulator**, place an Electrum Rod in the center and fill all eight surrounding slots with Modular Accumulators.

## Development

Use a 64-bit JDK 21 and the included Gradle 8.8 wrapper. Set JAVA_HOME to the JDK root or put Java 21 on PATH. The first build needs internet access. Gradle resolves NeoForge 21.1.265, Minecraft 1.21.1, Create 6.0.10 and Create Crafts & Additions 1.7.2. No installed Minecraft instance, server directory or manually copied mod JARs are required.

From the project root on Windows, run these commands in PowerShell.

```powershell
.\gradlew.bat clean build
.\gradlew.bat runClient
```

On Linux or macOS, use `./gradlew clean build` and `./gradlew runClient`. The distributable JAR is in `build/libs/`. The development client uses `run/client/`. Its first launch also downloads game assets.

To use IntelliJ IDEA, open this directory as a Gradle project, select JDK 21 for the Gradle JVM, and reload the project. Launch `runClient` from the Gradle tool window. The optional `runServer` task uses `run/server/` and requires acceptance of the Minecraft EULA before the server can start.

ModDevGradle loads the main source set directly. Gradle extracts Registrate, Ponder and Flywheel from the downloaded Create release for compilation and IDE indexing. At runtime, NeoForge loads the libraries bundled with Create.

## Network troubleshooting

If Gradle cannot reach Maven repositories through a required HTTP proxy, configure the proxy in your Gradle user properties. Alternatively, put the following entries in a machine-local file named `gradle/proxy.properties` in this project. Replace the example host and port with your own. Existing JVM proxy properties take precedence. Omit the file for a direct connection. Keep it out of source distributions.

```properties
systemProp.http.proxyHost=proxy.example.org
systemProp.http.proxyPort=8080
systemProp.https.proxyHost=proxy.example.org
systemProp.https.proxyPort=8080
```

Reload the Gradle project after changing the proxy. These project settings apply to dependency resolution after the wrapper starts. The initial Gradle distribution download may require separate proxy settings in your Gradle user properties.

## Verification

`build` compiles the test tools and runs `verifyMod` to check the metadata, entry point and Mixin classes in the JAR. The in-game checks are separate.

Run `./gradlew layerProbe flowProbe` to generate two temporary test mods under `build/probes/`. Use them only on an isolated server with a disposable world. They modify blocks. Start with an empty test area for each run. Check the server log for 52 `LAYER_CHECK` entries, no `LAYER_FAIL` entries and a `FLOW_PROBE_RESULT` entry with `noRemainder=true`.

## Credits and AI disclosure

The author directed the gameplay design and visual revisions. OpenAI Codex generated substantial portions of the Java implementation, resource-generation tools, tests and documentation. The mod runs locally without an AI service. This project is independent of the Create and Create Crafts & Additions teams.
