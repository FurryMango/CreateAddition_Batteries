# Create Crafts & Additions: Batteries

An unofficial NeoForge add-on for Minecraft 1.21.1. It adds two multiblock batteries and adjusts the capacity of the original Modular Accumulator.

| Battery | Capacity per block | Charge display |
| --- | ---: | --- |
| Flow Battery | 2,000,000 FE | Liquid level |
| Modular Accumulator | 4,000,000 FE | Original gauge |
| High-Density Accumulator | 32,000,000 FE | Horizontal bar |

If upgrading from a version before 1.3.4, use or transfer any charge above the new bank capacity first. When a bank loads, it keeps its stored FE up to the new limit and discards the excess.

## Playing

Install the same version of this add-on on the client and server, along with [Create](https://modrinth.com/mod/create/version/UjX6dr61) and [Create Crafts & Additions](https://modrinth.com/mod/createaddition/version/hsjVajlP). The new blocks appear in the Create Crafts & Additions creative tab.

Place a matching battery on the top or bottom of a formed 2×2 or 3×3 bank to fill a layer. You need enough batteries in your hand to fill the remaining spaces. Sneak to place a single block. The original accumulator capacity override takes precedence over the base mod's capacity setting.

A charged High-Density Accumulator can explode when destroyed by something other than mining. The blast scales with charge, up to the strength of one TNT block at full charge.

### Capacitors

Version 1.4.0 includes capacitor discharge in single-player and multiplayer. Remove the standalone CapShock JAR when upgrading. Existing capacitors keep their charge. Older items with the `capshock_fe` field migrate to the native charge format in the player's inventory or on use.

Capacitors with equal charge stack up to 64. Each item holds its own charge. The action bar shows how much FE moved.

| Action | Result |
| --- | --- |
| Sneak and right-click an energy source | Charge the held capacitors. |
| Right-click a battery or machine | Transfer FE from the held capacitors into the block. |
| Right-click a living target | Discharge the entire stack in one shock. Server PvP and team rules apply. |

A single capacitor can transfer a partial charge. When holding a stack, capacitors that finish charging or discharging separate from the rest.

Each capacitor deals 1, 2 or 3 damage points starting at 25%, 50% or 75% charge, respectively. Full charge still deals 3 points per capacitor, so a full stack can deal 192 points. Below 25%, a charged capacitor only knocks the target back. Empty capacitors have no effect. Shocks bypass armor, enchantments, Resistance and the damage cooldown.

### Goggles and Jade

Both custom batteries use the original accumulator goggles layout and show the full bank capacity, including values above 2,147,483,647 FE.

With Jade 15.11.0 installed, the server supplies the full 64-bit charge and capacity to Jade for both custom batteries. Jade remains optional. Its FE bar and the goggles use different display precision. The standard NeoForge energy capability still reports a proportional value for banks above the 32-bit limit.

### Wire throughput

Start the server once to generate `config/createaddition_batteries-server.toml`. Stop the server before editing and restart it to apply the setting.

```toml
wireTransferMultiplier = 4.0
```

The multiplier accepts values from 0.01 through 256.0. Set it to 1.0 for the original rates. It scales both input and output for small, lighted and large connectors using the rates in `createaddition-common.toml`. Positive rates round to the nearest whole FE/t with a minimum of 1. At 4.0 the standard small and large connectors allow 4,000 and 20,000 FE/t respectively. The network buffer ceiling grows above 1.0. Machines and batteries retain their own limits.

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

For a capacitor check, use the default 5,000 FE capacity in a disposable world without CapShock. Discharge two full capacitors into an empty Flow Battery and confirm it gains 10,000 FE. Sneak and right-click to take all 10,000 FE back. Right-click a healthy cow and confirm it loses 6 health points, the stack still contains two capacitors and both are empty. With one capacitor, the damage thresholds are 1,250, 2,500 and 3,750 FE. Check each threshold and the value 1 FE below it.

## Credits and AI disclosure

The author directed the gameplay design and visual revisions. OpenAI Codex generated substantial portions of the Java implementation, resource-generation tools, tests and documentation. The mod runs locally without an AI service. This project is independent of the Create and Create Crafts & Additions teams.
