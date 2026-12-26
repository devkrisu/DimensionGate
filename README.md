# DimensionGate

[![Build](https://github.com/devkrisu/DimensionGate/actions/workflows/build.yml/badge.svg)](https://github.com/devkrisu/DimensionGate/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

Lightweight, event-driven dimension progression control for modern **PaperMC** servers (Minecraft 1.21+, Java 21).

DimensionGate lets server administrators lock, unlock, or schedule access to the **Nether** and **The End** without installing a heavy world-management suite. It handles portal travel, optional portal ignition blocking, and cross-dimension teleport checks with built-in chat-spam throttling and MiniMessage formatting.

## Features

- **Per-dimension gating:** Independently lock or unlock the Nether and The End.
- **Scheduled auto-unlocks:** Set ISO-8601 UTC timestamps in `config.yml` so dimensions open automatically on seasonal SMPs without manual restarts.
- **Exploit-resistant listeners:** Intercepts portal entry, optional Nether portal ignition (`PortalCreateEvent`), and cross-dimension teleports.
- **Zero-spam feedback:** Per-player message cooldown prevents chat flooding while standing inside an active portal frame.
- **Modern Paper API:** Uses Adventure MiniMessage formatting and targets Java 21 with zero third-party runtime dependencies.

## Requirements

- **Server:** Paper 1.21.4+ (or Paper-compatible forks)
- **Java:** Java 21+

## Installation

1. Download the latest `DimensionGate-x.y.z.jar` from the [Releases](https://github.com/devkrisu/DimensionGate/releases) page (or build from source).
2. Drop the JAR into your server's `plugins/` folder.
3. Start or restart the server to generate `plugins/DimensionGate/config.yml`.
4. Edit `config.yml` or toggle gates in-game using `/dgate`.

## Commands & Permissions

| Command | Description | Permission | Default |
| :--- | :--- | :--- | :--- |
| `/dgate status` | View current lock status and unlock countdowns | `dimensiongate.status` | `true` |
| `/dgate lock <nether\|end>` | Lock a dimension immediately | `dimensiongate.admin` | `op` |
| `/dgate unlock <nether\|end>` | Unlock a dimension immediately | `dimensiongate.admin` | `op` |
| `/dgate reload` | Reload `config.yml` from disk | `dimensiongate.admin` | `op` |

**Bypass permission:** Players with `dimensiongate.bypass` (default: `op`) can enter locked dimensions and ignite blocked portals.

## Configuration

```yaml
prefix: "<dark_gray>[<gold>DimensionGate</gold>]</dark_gray> "
bypass-permission: "dimensiongate.bypass"
block-cross-dimension-teleports: true
message-cooldown-seconds: 3

dimensions:
  nether:
    locked: true
    # Optional ISO-8601 UTC timestamp for automatic unlock, e.g. "2026-07-01T18:00:00Z"
    unlock-at: ""
    block-portal-creation: true
    deny-message: "<red>The Nether is currently locked.</red> <gray>{remaining}</gray>"

  the_end:
    locked: true
    unlock-at: ""
    block-portal-creation: false
    deny-message: "<red>The End is currently locked.</red> <gray>{remaining}</gray>"
```

## Building from Source

Requires **JDK 21** and **Gradle 8.10+**:

```bash
git clone https://github.com/devkrisu/DimensionGate.git
cd DimensionGate
gradle test build
```

The compiled plugin JAR will be output to `build/libs/`.

## Contributing

Bug reports, performance suggestions, and pull requests are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

## License

Released under the [MIT License](LICENSE).
