# Development

## Architecture

The project is structured into three Gradle modules:

```text
drone/
├── core/     # Protocol library (:core)
├── bridge/   # USB AOA host and UDP network bridge (:bridge)
└── mirror/   # Telemetry and video viewer (:mirror)
```

1. **`:core`**:
   - Implements DUML v1 (DJI Universal Markup Language) packet framing, parsing,
     validation, and serialization.
   - Demultiplexes DJI's Android Open Accessory (AOA) envelope into DUML
     telemetry and H.264 video streams.
   - Implements the UDP packetization and discovery protocol over port `5600`.

2. **`:bridge`**:
   - Runs on the Android device connected to the `S01A` remote controller via
     USB.
   - Uses Android's `UsbManager` AOA 2.0 interface to stream control packets and
     incoming video.
   - Advertises the bridge service on the local network via mDNS
     (`_drone-bridge._udp.`).
   - Actively polls the aircraft BMS (Battery Management System) at 1 Hz for
     state-of-charge percentage.
   - Runs an Android foreground service (`BridgeForegroundService`) with CPU and
     Wi-Fi locks to maintain low-latency streaming even when the phone screen is
     turned off.

3. **`:mirror`**:
   - Runs on another Android device (e.g. Meta Quest VR headset).
   - Discovers the bridge automatically over the local Wi-Fi via mDNS and
     transmits 1 Hz keepalive heartbeats to port `5600`.
   - Decodes H.264 video using hardware `MediaCodec` and renders it onto a
     Compose/Surface texture.
   - Renders live drone telemetry (e.g. battery state, altitude/attitude, GPS
     visibility state, etc.)

## Building and Testing

### Prerequisites

- Android Studio Ladybug or newer.
- JDK 17 (or bundled Android Studio JBR).
- Android SDK with platform API 34+ (compile SDK 37).

### Build Commands

Run all unit tests and static analysis:

```bash
./gradlew check
```

Assemble debug APKs:

```bash
./gradlew assembleDebug
```

Generated APKs:

- Bridge App: `bridge/build/outputs/apk/debug/bridge-debug.apk`
- Mirror App: `mirror/build/outputs/apk/debug/mirror-debug.apk`
