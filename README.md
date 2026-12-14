# Distance Tracker

A simple Android app, written in Java, that measures how many kilometers you walk using satellite positioning.

## Features

- Distance shown in kilometers
- Start, Stop and Reset buttons
- Keeps tracking with the screen locked
- Saves the distance between app launches
- English and Russian interface

## Install

1. Download the APK from the **Releases** page.
2. Open it on your phone and allow installing from unknown sources.
3. Press **Start** and allow precise location.

## Build from source

Open the project in Android Studio, let Gradle sync, and run it on a real phone.

## Accuracy tips

- Use it outdoors. Satellite signal is weak or missing indoors.
- Wait until the app shows "Tracking" before you start walking.
- If tracking stops with the screen off, turn off battery optimization for the app.

## Limitations

The distance is an estimate. Small movements under 8 m are added only once you have moved farther, winding paths may read short, and travel by car or bus is counted too.

## Permissions

- **Location:** measures the distance
- **Foreground service:** keeps tracking while the phone is locked