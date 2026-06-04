# Smart Parking System

A smart parking prototype with an Arduino sensor node, a Java TCP server, and an Android Kotlin client.

The system was built as a course project. The available code covers the parking sensor pipeline and Android client. A self-driving car component was also part of the full project, but that code is not included in this repository yet.

## System Overview

```text
Arduino sensor node -> Java TCP server -> Android client
```

- The Arduino reads photoresistors to detect occupied parking spaces.
- The Java server receives parking status data and forwards it to the phone client.
- The Android app connects over TCP and displays live parking availability.
- The Android app also includes a drive screen for sending movement commands.

## Repository Structure

```text
android-client/
  app/
  gradle/
  build.gradle.kts
  settings.gradle.kts

java-server/
  src/
    Main.java
    Server.java
    Client.java

arduino-sensor-node/
  parking_sensor_node/
    parking_sensor_node.ino
```

## Android Client

The Android client is written in Kotlin using Jetpack Compose. It connects to the TCP server, receives parking spot status updates, and displays whether each spot is occupied or available.

Key technologies:

- Kotlin
- Jetpack Compose
- Android ViewModel
- TCP sockets
- Gson

To build:

```bash
cd android-client
./gradlew :app:assembleDebug
```

## Java Server

The Java server accepts socket connections from the Arduino sensor node and the Android client. It receives parking status messages from the Arduino and forwards them to the phone.

To compile:

```bash
cd java-server
javac -d out src/*.java
```

To run:

```bash
java -cp out Main
```

Default port:

```text
8887
```

## Arduino Sensor Node

The Arduino sketch reads four photoresistors and sends parking spot status messages to the Java server over Ethernet.

Each message uses a simple JSON-style format:

```json
{"id": 1,"isOccupied": true}
```

Before running, update the server IP in:

```text
arduino-sensor-node/parking_sensor_node/parking_sensor_node.ino
```

## Notes

- The Android client default server IP should be changed to match the machine running the Java server.
- The Arduino sketch also contains a static IP and server IP that must match the local network.
- This repository intentionally excludes generated build folders, IDE metadata, local properties, and old zip/document files.

## Status

Educational prototype focused on system integration between sensors, a TCP server, and an Android client.
