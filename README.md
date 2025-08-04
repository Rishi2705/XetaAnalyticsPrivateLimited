# AR Placement App for Android

A minimal Augmented Reality application that allows users to select drilling equipment and place virtual drill markers on detected ground planes using ARCore.

## Features ✨

### Core Functionality
- **Drill Selection Interface**: Choose from multiple drill types with detailed information
- **AR Plane Detection**: Automatic horizontal surface detection using ARCore
- **Tap-to-Place**: Simple tap interaction to place drill markers in 3D space
- **Single Object Placement**: Only one drill marker active at a time for focused operation

### User Interface
1. **Drill Selection Page**
   - Dropdown/List of available drills (Drill 1, Drill 2, Drill 3)
   - Individual drill detail pages with:
     - Display image
     - Description
     - Usage tips
   - "Start AR Drill" button

2. **AR Scene View**
   - Live camera feed with real-time plane detection
   - Visual indicators for detected surfaces
   - Tap-to-place drill markers (3D objects)
   - Clear instructions and feedback

## Technical Specifications 🔧

- **Platform**: Android (API Level 26+)
- **AR Framework**: Google ARCore
- **3D Rendering**: OpenGL ES 
- **Language**: Kotlin

## Prerequisites 📋

### Device Requirements
- Android device with ARCore support
- Android 10.0 (API level 26) or higher
- Camera permission
- Adequate lighting for plane detection

### Development Requirements
- Android Studio 4.0+
- ARCore SDK
- Android SDK 26+

## Installation & Setup 🚀

### For End Users (APK Installation)
1. **Enable Unknown Sources**:
   - Go to Settings > Security
   - Enable "Install from Unknown Sources" or "Allow from this source"

2. **Install APK**:
   - Download the provided APK file
   - Tap to install and follow prompts
   - Grant camera permissions when requested

3. **First Launch**:
   - Ensure good lighting conditions
   - Allow camera access
   - Move device slowly to help ARCore detect surfaces

## Usage Instructions 📱

### Step 1: Select Drill
1. Launch the app
2. Browse available drills in the selection interface
3. Tap on any drill to view detailed information
4. Click "Start AR Drill" to enter AR mode

### Step 2: AR Placement
1. Point camera at floor or flat surface
2. Wait for plane detection (surfaces will be highlighted)
3. Tap on detected plane to place drill marker
4. View placed object from different angles by moving around

### Tips for Best Experience
- **Lighting**: Use in well-lit environments
- **Surface**: Point at textured, flat surfaces for better detection
- **Movement**: Move device slowly during initial plane detection
- **Distance**: Maintain 1-3 feet from target surface


## Troubleshooting 🔧

### Common Issues

**"ARCore not supported"**
- Verify device compatibility at: https://developers.google.com/ar/devices
- Update Google Play Services

**"Plane detection not working"**
- Improve lighting conditions
- Try different surfaces with more texture
- Move device more slowly
- Ensure camera lens is clean

**"App crashes on launch"**
- Check camera permissions
- Restart app and grant all permissions
- Ensure sufficient device storage

### Performance Tips
- Close other camera-using apps
- Restart device if AR performance is poor
- Clear app cache if experiencing issues

## Known Limitations ⚠️

- Requires ARCore-compatible Android device
- Performance depends on device specifications
- Plane detection requires adequate lighting
- Single drill marker placement at a time

