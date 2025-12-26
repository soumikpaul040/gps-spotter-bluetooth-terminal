# 🛰️ Spotter GPS - Bluetooth Terminal

<div align="center">

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/java-%23ED8B00.svg?style=for-the-badge&logo=openjdk&logoColor=white)
![Bluetooth](https://img.shields.io/badge/Bluetooth-0082FC?style=for-the-badge&logo=bluetooth&logoColor=white)
![Material Design](https://img.shields.io/badge/Material%20Design-757575?style=for-the-badge&logo=material-design&logoColor=white)

**A futuristic Android application for GPS device communication via Bluetooth**

</div>

## 📋 Table of Contents
- [🎯 Overview](#-overview)
- [👨‍💻 Author](#-author)
- [✨ Features](#-features)
- [🎨 UI/UX](#-uiux)
- [🔧 Technologies](#-technologies)
- [⚡ Quick Start](#-quick-start)
- [📱 Installation](#-installation)
- [🚀 Usage](#-usage)
- [⚙️ Development](#-development)
- [📁 Project Structure](#-project-structure)
- [🔍 Gradle vs Maven](#-gradle-vs-maven)
- [🔧 Troubleshooting](#-troubleshooting)
- [📝 License](#-license)

## 🎯 Overview

Spotter GPS is a modern Android application designed for seamless communication with GPS tracking devices via Bluetooth. Built with a futuristic glass-themed interface, it provides real-time data exchange with GPS devices implementing the Bluetooth Serial Port Profile (SPP).

### Key Capabilities
- 📡 **GPS Device Communication**: Connect to GPS trackers and navigation devices
- 💬 **Real-time Messaging**: WhatsApp-like chat interface for data exchange
- 🔗 **Bluetooth SPP Support**: Uses standard Bluetooth Serial Port Profile (UUID: 00001101-0000-1000-8000-00805F9B34FB)
- 🎨 **Futuristic Theme**: Modern glass UI with navy blue and neon accents
- 📱 **Android 5.0+**: Compatible with API 18+ (Android 4.3) to API 34

## 👨‍💻 Author

**Author:** Soumik Paul

---

## ✨ Features

### 🔗 Bluetooth Connectivity
- **Device Discovery**: Automatic scanning and pairing with GPS devices
- **Connection Management**: Easy connect/disconnect with status indicators
- **Service Binding**: Background service for persistent connections
- **Permission Handling**: Modern Android 12+ Bluetooth permissions

### 💬 Communication Interface
- **Chat-Style UI**: WhatsApp-inspired messaging interface
- **Message Types**: 
  - 📤 **Sent Messages**: Your commands (right side, blue bubbles)
  - 📥 **Received Messages**: Device responses (left side, gray bubbles)
  - ℹ️ **Status Messages**: Connection events (center, green bubbles)
- **Real-time Updates**: Live message streaming
- **Message History**: Persistent chat history during session

### 🎨 Modern UI Features
- **Glass Theme**: Translucent backgrounds with blur effects
- **Futuristic Colors**: Navy blue, electric blue, neon accents
- **Material Design**: Following Google's Material Design guidelines
- **Responsive Layout**: Optimized for phones and tablets
- **Dark Mode Ready**: Built-in dark theme support

### ⚙️ Advanced Features
- **Background Notifications**: Alerts when app is minimized
- **HEX Mode**: View raw hexadecimal data
- **Newline Options**: Configurable line endings
- **Data Logging**: Message history and debugging
- **Crash Recovery**: Built-in error handling and recovery

## 🎨 UI/UX

### Color Scheme
```xml
Primary: Navy Blue (#1A237E)
Secondary: Electric Blue (#2196F3) 
Accent: Neon Blue (#00E5FF)
Success: Cyber Green (#4CAF50)
Glass Effect: Semi-transparent overlays
```

### Message Layout
```
┌─ Device Messages (Left) ──┐    ┌─ Your Messages (Right) ──┐
│ Gray bubble with timestamp │    │ Blue bubble with timestamp │
│ From GPS device            │    │ Commands you send         │
└───────────────────────────┘    └──────────────────────────┘
```

## 🔧 Technologies

### Frontend (Android)
- **Language**: Java
- **Framework**: Android SDK
- **UI Framework**: Android Views + Material Components
- **Minimum SDK**: API 18 (Android 4.3)
- **Target SDK**: API 34 (Android 14)

### Architecture
- **Pattern**: Fragment-based architecture
- **Service**: Background Bluetooth service
- **Data Binding**: View binding for type-safe UI
- **Threading**: Background services for Bluetooth communication

### Dependencies
```gradle
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'androidx.coordinatorlayout:coordinatorlayout:1.2.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
implementation 'androidx.fragment:fragment:1.6.2'
```

## ⚡ Quick Start

### 🎯 If App Shows "Loading" Screen
Run the automated fix:
```cmd
diagnose_and_fix.bat
```

### 🚀 Normal Installation
```cmd
# Clean and build
gradlew clean build

# Install to device
install_app.bat
```

## 📱 Installation

### Prerequisites
- **Android Studio** (latest version recommended)
- **Android SDK** API 18-34
- **Java 8+** (OpenJDK recommended)
- **Android device** with Bluetooth capability
- **USB Debugging** enabled on device

### Method 1: Android Studio (Recommended)
1. **Clone/Download** the project
2. **Open** in Android Studio
3. **Wait** for Gradle sync to complete
4. **Connect** your Android device via USB
5. **Click Run** ▶️ button

### Method 2: Command Line
```cmd
# Navigate to project directory
cd "D:\TECHTOGREEN\SPOTTER_GPS\SimpleBluetoothTerminal"

# Clean previous builds
gradlew clean

# Build debug APK
gradlew assembleDebug

# Install to connected device
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Method 3: Batch Scripts (Windows)
```cmd
# Fix any issues and build
diagnose_and_fix.bat

# Install to device
install_app.bat
```

## 🚀 Usage

### 1. First Launch
1. **Open** Spotter GPS app
2. **Grant** Bluetooth permissions when prompted
3. **Allow** location access for Bluetooth scanning

### 2. Connect to GPS Device
1. **Tap** menu (⋮) → **REFRESH**
2. **Select** your GPS device from the list
3. **Tap** device to connect
4. **Wait** for "Connected" status

### 3. Communicate with Device
1. **Type** commands in the text input box
2. **Tap** send button (📤) to transmit
3. **View** responses in chat bubbles:
   - **Your messages**: Right side (blue)
   - **Device responses**: Left side (gray)

### 4. Menu Options
- **Connect/Disconnect**: Manual connection control
- **Clear**: Clear message history
- **HEX Mode**: Toggle hexadecimal display
- **Newline**: Configure line endings
- **Notifications**: Background alerts

## ⚙️ Development

### Setting up Development Environment
```cmd
# Install Android Studio
# Download from: https://developer.android.com/studio

# Clone the repository
git clone <repository-url>
cd SimpleBluetoothTerminal

# Open in Android Studio
# File > Open > Select project folder

# Sync Gradle
# Android Studio will prompt automatically
```

### Build Variants
- **Debug**: Development builds with logging
- **Release**: Production-ready optimized builds

### Key Components
- **MainActivity.java**: App entry point and fragment container
- **DevicesFragment.java**: Bluetooth device discovery and connection
- **TerminalFragment.java**: Chat interface and message handling
- **SerialService.java**: Background Bluetooth communication service
- **ChatAdapter.java**: RecyclerView adapter for message display

### Testing
```cmd
# Run unit tests
gradlew test

# Run instrumentation tests
gradlew connectedAndroidTest

# Generate test report
gradlew jacocoTestReport
```

## 📁 Project Structure

```
SimpleBluetoothTerminal/
├── 📱 app/
│   ├── 🏗️ build.gradle                 # App-level build config
│   ├── 📋 src/main/
│   │   ├── 📄 AndroidManifest.xml      # App permissions & components
│   │   ├── ☕ java/paul/soumik/SpotterGPS/
│   │   │   ├── 🏠 MainActivity.java    # Main activity
│   │   │   ├── 📱 DevicesFragment.java # Device list screen
│   │   │   ├── 💬 TerminalFragment.java# Chat interface
│   │   │   ├── 🔧 SerialService.java   # Bluetooth service
│   │   │   ├── 💬 ChatAdapter.java     # Message list adapter
│   │   │   └── 📝 ChatMessage.java     # Message data model
│   │   └── 🎨 res/
│   │       ├── 🎨 layout/              # XML layouts
│   │       ├── 🎨 values/              # Colors, strings, styles
│   │       ├── 🎨 drawable/            # Images and vectors
│   │       └── 📋 menu/                # App menus
├── 🏗️ build.gradle                     # Project-level build config
├── ⚙️ gradle.properties                # Gradle settings
├── 📜 settings.gradle                  # Module settings
├── 🛠️ gradlew / gradlew.bat           # Gradle wrapper
├── 📖 README.md                        # This file
├── 🚀 QUICK_START.md                   # Quick setup guide
├── 🎨 FUTURISTIC_THEME_README.md       # Theme documentation
├── 🔧 TROUBLESHOOTING.md               # Common issues
└── 📝 LICENSE.txt                      # MIT License
```

## 🔍 Gradle vs Maven

### This Project Uses: **Gradle** ✅

**Gradle** is the modern build system for Android development:

| Aspect | Gradle | Maven |
|--------|--------|--------|
| **Configuration** | `build.gradle` (Groovy/Kotlin) | `pom.xml` (XML) |
| **Android Support** | ✅ Native Android support | ❌ Requires plugins |
| **Build Speed** | ⚡ Fast incremental builds | 🐌 Slower builds |
| **Flexibility** | 🔧 Highly customizable | 📋 More rigid structure |
| **Google Support** | ✅ Official Android tool | ❌ Community maintained |

### Why Gradle for Android?
1. **Official Support**: Google's recommended build system
2. **Android-First**: Built specifically for Android development
3. **Performance**: Faster builds with incremental compilation
4. **Flexibility**: Easy to customize build variants and flavors
5. **Modern Syntax**: Groovy/Kotlin DSL vs verbose XML

### Project Build Files:
- `build.gradle` (Project): Global build settings
- `app/build.gradle` (Module): App-specific configuration
- `gradle.properties`: Build optimization settings
- `settings.gradle`: Module inclusion settings

## 🔧 Troubleshooting

### 🚨 Common Issues

#### 1. "Loading" Screen Stuck
**Problem**: App shows "Spotter GPS - Loading" indefinitely
**Solution**:
```cmd
diagnose_and_fix.bat
```
This cleans build cache and rebuilds the app.

#### 2. Bluetooth Permissions Denied
**Problem**: Cannot scan for devices
**Solution**: 
- Go to Settings > Apps > Spotter GPS > Permissions
- Enable "Nearby devices" (Android 12+) or "Location" (older)

#### 3. Device Not Found
**Problem**: GPS device not appearing in list
**Solution**:
- Ensure GPS device is in pairing mode
- Check device is SPP compatible
- Tap menu → REFRESH to rescan

#### 4. Connection Failed
**Problem**: Cannot connect to GPS device
**Solution**:
- Unpair device from system Bluetooth settings
- Re-pair through the app
- Check device isn't connected to another app

#### 5. Build Errors
**Problem**: Gradle build fails
**Solution**:
```cmd
# Clean and rebuild
clean_rebuild.bat

# Or manually:
gradlew clean
gradlew build
```

### 📋 Debug Information

#### Enable Developer Options:
1. Settings > About Phone
2. Tap "Build Number" 7 times
3. Developer Options > USB Debugging ✅

#### View App Logs:
```cmd
# View real-time logs
adb logcat -s SpotterGPS

# Save logs to file
view_logs.bat
```

#### Check Device Connection:
```cmd
# List connected devices
adb devices

# Check if device is authorized
adb get-state
```

### 🆘 Getting Help

If you're still having issues:

1. **Check** the troubleshooting files:
   - `TROUBLESHOOTING.md`
   - `CRASH_FIXES.md`
   - `SOLUTION_SUMMARY.md`

2. **Run** diagnostic scripts:
   - `crash_diagnosis.bat`
   - `diagnose_and_fix.bat`

3. **Gather** debug information:
   - App logs via `view_logs.bat`
   - Build output
   - Device information

## 📝 License

```
MIT License

Copyright (c) 2025 Soumik Paul

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

<div align="center">

**🛰️ Built with ❤️ for GPS tracking and Bluetooth communication**

[📚 Documentation](QUICK_START.md) • [🎨 Theme Guide](FUTURISTIC_THEME_README.md) • [🔧 Troubleshooting](TROUBLESHOOTING.md)

</div>
