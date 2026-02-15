# YatraCare - Quick Reference Guide

## 🚀 Quick Start

### Build the Project
```bash
# Open in Android Studio
# File → Open → Select C:\new\YatraCare

# Or build from command line (if gradlew is available)
./gradlew build
./gradlew installDebug
```

### Required Permissions
When you first run the app, grant these permissions:
- ✅ Location (Fine & Coarse)
- ✅ SMS
- ✅ Notifications
- ✅ System Alert Window (for crash dialog)

---

## 📱 Main Features

### 1. Dashboard Cards
- **Navigate** → Opens Google Maps
- **Contacts** → Manage emergency contacts
- **Hospitals** → Search nearby hospitals
- **First Aid** → View safety tips

### 2. Safety Monitor (Green Button)
**Demo Mode: Shake Detection**
- Click "Start Safety Monitor"
- Shake phone vigorously
- Alarm rings + vibrates
- "Are you safe?" popup appears
- 15-second countdown
- SMS sent if no response

### 3. Service Booking (Red Button)
**Pricing:**
- Puncture: ₹120 + ₹10/km
- Mechanic: ₹200 + ₹10/km
- Fuel: ₹50 + ₹10/km
- Tire: ₹1200 (MRF) or ₹1100 (CEAT) + ₹100 fitting + ₹10/km

**Flow:**
1. Select service
2. View price breakdown
3. Click "Book Now"
4. Wait 3 seconds
5. Mechanic details appear (Raju Repair Center, OTP: 4921)

### 4. Mechanic Dashboard
- Initial balance: ₹500
- 10% commission per job
- Cannot go online if balance < 0

---

## 🎯 Demo Script (5 Minutes)

**Minute 1: UI Tour**
- Show professional header and dashboard grid
- Click First Aid → Show tips
- Click Hospitals → Opens Maps

**Minute 2-3: Safety Monitor**
- Add emergency contact
- Start safety monitor
- Shake phone → Alarm triggers
- Show "Are you safe?" dialog
- Demonstrate countdown or "I'm Safe" button

**Minute 4: Service Booking**
- Click "Need Help?"
- Select Puncture
- Show pricing
- Book service
- Show mechanic found dialog

**Minute 5: Wrap Up**
- Explain demo mode vs production
- Mention Android 14 compatibility
- Highlight technical features

---

## 📂 Key Files

**Main Logic:**
- `MainActivity.kt` - Dashboard
- `SafetyService.kt` - Crash detection
- `ServiceBottomSheet.kt` - Booking
- `ContactsActivity.kt` - Emergency contacts
- `MechanicDashboardActivity.kt` - Wallet

**Layouts:**
- `activity_main.xml` - Main screen
- `bottom_sheet_service.xml` - Service selection
- `dialog_safety_check.xml` - Crash popup

**Data:**
- `PreferencesManager.kt` - Storage
- `EmergencyContact.kt` - Model

---

## ⚙️ Configuration

### Change Emergency Number
In `SafetyService.kt`, line ~204:
```kotlin
val emergencyNumber = "112" // Change to your number
```

### Adjust G-Force Threshold
In `SafetyService.kt`, line ~38:
```kotlin
private const val G_FORCE_THRESHOLD = 2.0f // Increase for less sensitivity
```

### Modify Countdown Time
In `SafetyService.kt`, line ~39:
```kotlin
private const val COUNTDOWN_SECONDS = 15 // Change to desired seconds
```

---

## 🐛 Troubleshooting

**Alarm not playing?**
- Check phone is not in Do Not Disturb mode
- Verify VIBRATE permission granted

**SMS not sending?**
- Add emergency contacts first
- Grant SMS permission
- Check SIM card is active

**Shake not detected?**
- Shake more vigorously
- Check SafetyService is running (notification should show)
- Lower G_FORCE_THRESHOLD if needed

**Dialog not showing?**
- Grant SYSTEM_ALERT_WINDOW permission
- On some devices, go to Settings → Apps → YatraCare → Display over other apps

---

## 📊 Technical Stack

- **Language:** Kotlin
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 34 (Android 14)
- **Architecture:** MVVM-lite
- **UI:** Material Design 3
- **Storage:** SharedPreferences + Gson
- **Services:** Foreground Service
- **Sensors:** Accelerometer
- **Location:** FusedLocationProviderClient

---

## ✨ Production Enhancements

To make this production-ready:

1. **Re-enable speed check** in SafetyService
2. **Add real mechanic database** (Firebase/Room)
3. **Implement payment gateway**
4. **Add user authentication**
5. **Real-time mechanic tracking**
6. **Push notifications**
7. **Rating system**
8. **Job history**

---

## 📞 Support

For questions or issues:
- Review [walkthrough.md](file:///C:/Users/HP/.gemini/antigravity/brain/d184eadd-fafe-49f1-adee-143b29ef783a/walkthrough.md) for detailed documentation
- Check [implementation_plan.md](file:///C:/Users/HP/.gemini/antigravity/brain/d184eadd-fafe-49f1-adee-143b29ef783a/implementation_plan.md) for architecture details
- Review source code comments for inline documentation

---

**Built with ❤️ for your classroom demonstration**
