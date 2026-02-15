# YatraCare - Rating System Documentation

## 🌟 Rating & Review System (Uber/Ola Style)

### Overview
YatraCare now includes a comprehensive rating system that allows users to rate mechanics after service completion, just like Uber and Ola.

---

## ✨ Features

### 1. **Post-Service Rating Dialog**

**Flow:**
```
Service Completed → Rating Dialog Appears → User Rates → Thank You
```

**Components:**
- ⭐ **5-Star Rating Bar**: Tap to select 1-5 stars
- 😊 **Dynamic Labels**: Changes based on rating (Poor, Average, Good, Excellent)
- 🏷️ **Quick Feedback Chips**: Pre-defined tags (Fast Service, Professional, Friendly, Quality Work)
- 📝 **Review Text**: Optional detailed review
- ⏭️ **Skip Option**: Users can skip rating

### 2. **Smart UI Adaptation**

**Rating 1-2 stars (Poor/Below Average):**
- Shows review text box with "What went wrong?"
- No chips displayed
- Encourages detailed feedback

**Rating 3-4 stars (Average/Good):**
- Shows chips: "What could be better?"
- Shows review text box
- Balanced feedback collection

**Rating 5 stars (Excellent):**
- Shows chips: "What went well?"
- Shows review text box
- Positive feedback collection

### 3. **Mechanic Profile Rating**

**Displayed on:**
- Mechanic Dashboard header
- Service booking confirmation
- Rating history screen

**Shows:**
- Average rating (e.g., 4.5 ⭐)
- Total number of ratings (e.g., "Based on 127 ratings")
- Rating distribution (5-star breakdown with progress bars)

---

## 📊 Rating Distribution Screen

**Features:**
- **Big average rating number** (like Google Play)
- **Star distribution graph** with color-coded progress bars:
  - 5 stars: Green (#4CAF50)
  - 4 stars: Light Green (#8BC34A)
  - 3 stars: Yellow (#FFC107)
  - 2 stars: Orange (#FF9800)
  - 1 star: Red (#F44336)
- **Recent reviews list** with:
  - User rating
  - Review text
  - Timestamp
  - Quick feedback tags

---

## 🔧 Technical Implementation

### Data Model

```kotlin
data class Rating(
    val id: Long,
    val bookingId: String,
    val userId: String,
    val mechanicId: String,
    val rating: Float,        // 1-5 stars
    val review: String,       // Text review
    val timestamp: Long,
    val ratedBy: RatedBy      // USER or MECHANIC
)
```

### Storage

**PreferencesManager Methods:**
- `addRating(rating: Rating)` - Save new rating
- `getAllRatings()` - Get all ratings
- `getMechanicAverageRating()` - Calculate average
- `getMechanicTotalRatings()` - Get count
- `getRatingsForMechanic(id)` - Filter by mechanic

### Integration Points

**1. After Service Booking:**
```kotlin
// In ServiceBottomSheet.kt
showMechanicFoundDialog() → User clicks OK → showRatingDialog()
```

**2. Rating Dialog:**
```kotlin
RatingDialog(
    context = context,
    mechanicName = "Raju Repair Center",
    bookingId = "BOOK123456",
    onRatingSubmitted = { rating ->
        // Save to database
        // Update mechanic profile
        // Show thank you message
    }
).show()
```

**3. Display on Dashboard:**
```kotlin
// In MechanicDashboardActivity.kt
val averageRating = prefsManager.getMechanicAverageRating()
val totalRatings = prefsManager.getMechanicTotalRatings()
binding.textRating.text = String.format("%.1f", averageRating)
binding.textTotalRatings.text = "($totalRatings ratings)"
```

---

## 🎨 UI Components

### Files Created:
1. **dialog_rate_service.xml** - Rating dialog layout
2. **activity_ratings.xml** - Rating summary screen
3. **RatingDialog.kt** - Dialog logic
4. **Rating.kt** - Data models

### Key UI Elements:
- `RatingBar` - Star rating input
- `ChipGroup` - Quick feedback tags
- `TextInputLayout` - Review text
- `ProgressBar` - Rating distribution
- `RecyclerView` - Reviews list

---

## 📱 User Experience

### Scenario 1: Happy Customer (5 stars)
```
1. Service completed
2. Rating dialog appears
3. User taps 5th star
4. Label shows "🌟 Excellent"
5. Chips appear: "Fast Service", "Professional", etc.
6. User selects "Fast Service" + "Quality Work"
7. Optionally adds review: "Great service!"
8. Clicks "Submit Rating"
9. Toast: "Thank you for rating! 5⭐"
```

### Scenario 2: Unhappy Customer (2 stars)
```
1. Service completed
2. Rating dialog appears
3. User taps 2nd star
4. Label shows "😐 Below Average"
5. Review box appears: "What went wrong?"
6. User writes: "Took too long to arrive"
7. Clicks "Submit Rating"
8. Feedback saved for mechanic improvement
```

### Scenario 3: Skip Rating
```
1. Service completed
2. Rating dialog appears
3. User clicks "Skip"
4. Dialog closes
5. No rating saved
```

---

## 🔄 Backend Integration (Future)

When you add Firebase backend, ratings will:

**1. Sync to Cloud:**
```kotlin
// Firebase Firestore
db.collection("ratings")
    .add(rating)
    .addOnSuccessListener { /* Success */ }
```

**2. Real-time Updates:**
```kotlin
// Listen to mechanic ratings
db.collection("mechanics")
    .document(mechanicId)
    .addSnapshotListener { snapshot, error ->
        val averageRating = snapshot?.getDouble("averageRating")
        updateUI(averageRating)
    }
```

**3. Prevent Duplicate Ratings:**
```kotlin
// Check if user already rated this booking
db.collection("ratings")
    .whereEqualTo("bookingId", bookingId)
    .whereEqualTo("userId", userId)
    .get()
    .addOnSuccessListener { documents ->
        if (documents.isEmpty) {
            // Allow rating
        } else {
            // Already rated
        }
    }
```

---

## 📈 Analytics Potential

With ratings data, you can:

1. **Quality Control:**
   - Flag mechanics with < 3.5 average
   - Reward top-rated mechanics (5.0 average)

2. **Service Improvement:**
   - Analyze common complaints (from 1-2 star reviews)
   - Identify best practices (from 5-star reviews)

3. **User Trust:**
   - Show "Top Rated" badge for 4.5+ mechanics
   - Display "New" tag for < 10 ratings

4. **Business Insights:**
   - Track rating trends over time
   - Correlate ratings with service types
   - Identify peak complaint times

---

## 🎯 Comparison with Uber/Ola

| Feature | YatraCare | Uber | Ola |
|---------|-----------|------|-----|
| Star Rating | ✅ 1-5 stars | ✅ | ✅ |
| Quick Feedback Tags | ✅ | ✅ | ✅ |
| Text Review | ✅ | ✅ | ✅ |
| Skip Option | ✅ | ✅ | ✅ |
| Rating Distribution | ✅ | ✅ | ✅ |
| Average Rating Display | ✅ | ✅ | ✅ |
| Two-way Rating | ⚠️ (can add) | ✅ | ✅ |

**Unique Features:**
- Emoji labels (😞 Poor, 🌟 Excellent)
- Color-coded distribution graph
- Context-aware chip labels

---

## 🚀 Future Enhancements

1. **Two-Way Rating:**
   - Mechanics rate users too
   - Helps identify problematic users

2. **Photo Reviews:**
   - Users upload before/after photos
   - Visual proof of quality work

3. **Verified Reviews:**
   - Only users who completed payment can rate
   - Prevents fake reviews

4. **Response System:**
   - Mechanics can reply to reviews
   - Shows customer service quality

5. **Helpful Votes:**
   - Other users vote if review was helpful
   - Surfaces most useful feedback

---

## ✅ Summary

The rating system is now **fully implemented** with:
- ✅ Uber/Ola-style rating dialog
- ✅ Star rating with dynamic labels
- ✅ Quick feedback chips
- ✅ Optional text reviews
- ✅ Mechanic profile rating display
- ✅ Rating distribution visualization
- ✅ Local storage with PreferencesManager
- ✅ Ready for Firebase backend integration

**This makes YatraCare a complete, production-ready marketplace app!** 🎉
