package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class WeightUnit(val label: String) {
    KG("kg"),
    LBS("lbs");

    fun formatFromKg(kg: Float): String {
        val value = fromKg(kg)
        return if (value % 1f == 0f) "${value.toInt()} $label" else String.format(java.util.Locale.US, "%.1f %s", value, label)
    }

    fun fromKg(kg: Float): Float = if (this == KG) kg else kg * 2.20462f
    fun toKg(value: Float): Float = if (this == KG) value else value / 2.20462f
}

enum class FitnessLevel(val label: String, val subtitle: String, val calorieMultiplier: Float) {
    BEGINNER("Beginner", "Steady pace, joint-friendly cues", 0.9f),
    INTERMEDIATE("Intermediate", "Balanced cardio & core intervals", 1.0f),
    ADVANCED("Advanced", "Explosive fat-burn tempo", 1.15f),
}

enum class VerificationChannel(val label: String, val placeholder: String, val hint: String) {
    EMAIL("Email", "alex@example.com", "Simulated email OTP delivery"),
    SMS("SMS", "+1 555 019 2834", "Simulated SMS OTP delivery"),
    WHATSAPP("WhatsApp", "+1 555 019 2834", "Simulated WhatsApp OTP delivery"),
}

data class Exercise(
    val id: String,
    val name: String,
    val targetMuscle: String,
    val cueAlignment: String,
    val cueBreathing: String,
    val metValue: Float,
    val demoKey: String = inferDemoKey(name),
    val videoUrl: String? = null, // TODO: Drop in 3-5s muted looping .mp4 / .webp clip URL with zero refactor
    val isEasierVariant: Boolean = false,
    val swapLabel: String? = null,
    val swapVariantId: String? = null,
) {
    val resolvedDemoKey: String
        get() = demoKey

    val mediaUrl: String?
        get() = videoUrl
}

fun calculateMetCalories(met: Float, weightKg: Float, durationSeconds: Int): Float {
    val safeWeight = weightKg.coerceIn(30f, 250f)
    val minutes = durationSeconds.coerceAtLeast(0) / 60f
    return ((met * 3.5f * safeWeight) / 200f) * minutes
}

private fun inferDemoKey(name: String): String {
    val n = name.lowercase()
    return when {
        "knee push" in n -> "knee_push_up"
        "push-up" in n || "pushup" in n -> "push_up"
        "step jack" in n -> "step_jacks"
        "plank jack" in n -> "plank_jacks"
        "jumping jack" in n -> "jumping_jacks"
        "march" in n || "arm circle" in n -> "march"
        "high knee" in n || "knee drive" in n -> "high_knees"
        "butt kick" in n || "fast feet" in n -> "butt_kicks"
        "mountain climber" in n || "cross-body climber" in n -> "mountain_climber"
        "side plank" in n -> "side_plank"
        "modified plank" in n || "knee plank" in n -> "knee_plank"
        "shoulder tap" in n || "plank knee tap" in n || "plank" in n -> "plank"
        "jump squat" in n || "sumo squat" in n || "squat" in n -> "squat"
        "lunge" in n -> "lunge"
        "burpee" in n -> "burpee"
        "bridge" in n -> "bridge"
        "dead bug" in n -> "dead_bug"
        "bird dog" in n -> "bird_dog"
        "skater" in n || "lateral side step" in n || "broad jump" in n -> "skater"
        "good morning" in n || "stretch" in n -> "stretch"
        "twist" in n || "bicycle" in n || "crunch" in n -> "crunch"
        else -> "jumping_jacks"
    }
}

data class WorkoutPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val difficulty: String,
    val durationMinutes: Int,
    val estimatedCalories: Int,
    val isPro: Boolean,
    @param:DrawableRes val bannerRes: Int,
    val exercises: List<Exercise>,
    val isCustom: Boolean = false,
    val customDbId: Long? = null,
) {
    fun estimatedCaloriesForWeight(weightKg: Float, workSec: Int, restSec: Int): Int {
        val workTotal = exercises.sumOf { calculateMetCalories(it.metValue, weightKg, workSec).toDouble() }
        val restTotal = calculateMetCalories(1.8f, weightKg, (exercises.size - 1).coerceAtLeast(0) * restSec)
        return (workTotal + restTotal).toInt().coerceAtLeast(10)
    }
}

data class UserPreferences(
    val isOnboarded: Boolean = false,
    val isGuestMode: Boolean = false,
    val isSignedIn: Boolean = false,
    val userName: String = "Athlete",
    val contactValue: String = "",
    val verificationChannel: VerificationChannel = VerificationChannel.EMAIL,
    val isContactVerified: Boolean = false,
    val passwordHash: String = "",
    val twoFactorEnabled: Boolean = false,
    val backupCode: String = "",
    val biometricEnabled: Boolean = false,
    val currentWeightKg: Float = 74f,
    val goalWeightKg: Float = 66f,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val fitnessLevel: FitnessLevel = FitnessLevel.BEGINNER,
    val workDurationSec: Int = 40,
    val restDurationSec: Int = 15,
    val soundEnabled: Boolean = true,
    val voiceCoachEnabled: Boolean = true,
    val includeWarmUp: Boolean = true,
    val includeCoolDown: Boolean = true,
    val isProUnlocked: Boolean = false,
    val safetyAccepted: Boolean = false,
)

object ExerciseLibrary {
    val warmUpExercise = Exercise(
        id = "warmup_dynamic",
        name = "Dynamic Warm-Up",
        targetMuscle = "Full-Body Prep",
        cueAlignment = "March briskly while rolling shoulders and swinging arms wide.",
        cueBreathing = "Inhale deep through nose, exhale smoothly to raise heart rate.",
        metValue = 4.2f,
        demoKey = "march",
    )

    val coolDownExercise = Exercise(
        id = "cooldown_stretch",
        name = "Cool-Down Stretch",
        targetMuscle = "Mobility & Recovery",
        cueAlignment = "Reach tall overhead then gently hinge forward with soft knees.",
        cueBreathing = "Slow 4-second exhales to bring your heart rate smoothly down.",
        metValue = 2.3f,
        demoKey = "stretch",
    )

    val stepJacks = Exercise(
        id = "lib_step_jacks",
        name = "Step Jacks",
        targetMuscle = "Low-Impact Cardio",
        cueAlignment = "Step one foot out laterally with soft knees—zero jump impact.",
        cueBreathing = "Inhale raising arms overhead, exhale returning to center.",
        metValue = 5.0f,
        demoKey = "step_jacks",
        isEasierVariant = true,
        swapLabel = "Standard",
        swapVariantId = "lib_jumping_jacks",
    )

    val jumpingJacks = Exercise(
        id = "lib_jumping_jacks",
        name = "Jumping Jacks",
        targetMuscle = "Full Body Cardio",
        cueAlignment = "Land softly on balls of feet with soft, slightly bent knees.",
        cueBreathing = "Inhale arms overhead, exhale firmly as you return.",
        metValue = 8.0f,
        demoKey = "jumping_jacks",
        swapLabel = "Easier",
        swapVariantId = "lib_step_jacks",
    )

    val marchInPlace = Exercise(
        id = "lib_march",
        name = "Marching in Place",
        targetMuscle = "Low-Impact Cardio",
        cueAlignment = "Drive knees to waist height and pump relaxed arms smoothly.",
        cueBreathing = "Rhythmic nose-in, mouth-out breathing at an even tempo.",
        metValue = 4.0f,
        demoKey = "march",
        isEasierVariant = true,
        swapLabel = "Standard",
        swapVariantId = "lib_high_knees",
    )

    val highKnees = Exercise(
        id = "lib_high_knees",
        name = "High Knees",
        targetMuscle = "Cardio & Core",
        cueAlignment = "Lift knees toward hip height while keeping chest tall and proud.",
        cueBreathing = "Use brisk rhythmic exhales every two knee drives.",
        metValue = 9.5f,
        demoKey = "high_knees",
        swapLabel = "Easier",
        swapVariantId = "lib_march",
    )

    val kneePushUps = Exercise(
        id = "lib_knee_pushups",
        name = "Knee Push-Ups",
        targetMuscle = "Chest & Triceps",
        cueAlignment = "Keep a straight line from knees to head with elbows angled at 45°.",
        cueBreathing = "Inhale lowering chest smoothly, exhale pressing back up.",
        metValue = 4.8f,
        demoKey = "knee_push_up",
        isEasierVariant = true,
        swapLabel = "Standard",
        swapVariantId = "lib_pushups",
    )

    val pushUps = Exercise(
        id = "lib_pushups",
        name = "Push-Ups",
        targetMuscle = "Chest, Core & Arms",
        cueAlignment = "Brace glutes and core in one rigid line; track elbows at 45°.",
        cueBreathing = "Inhale lowering chest toward floor, exhale driving powerfully up.",
        metValue = 7.5f,
        demoKey = "push_up",
        swapLabel = "Easier",
        swapVariantId = "lib_knee_pushups",
    )

    val squats = Exercise(
        id = "lib_squats",
        name = "Bodyweight Squats",
        targetMuscle = "Quads & Glutes",
        cueAlignment = "Hinge hips back, track knees over toes, and keep heels planted.",
        cueBreathing = "Inhale steadily down, exhale strongly as you stand tall.",
        metValue = 5.5f,
        demoKey = "squat",
        swapLabel = "Harder",
        swapVariantId = "lib_jump_squats",
    )

    val jumpSquats = Exercise(
        id = "lib_jump_squats",
        name = "Jump Squats",
        targetMuscle = "Glutes & Power",
        cueAlignment = "Absorb landings smoothly into a soft squat before springing up.",
        cueBreathing = "Inhale sinking low, exhale powerfully on takeoff.",
        metValue = 9.8f,
        demoKey = "squat",
        swapLabel = "Easier",
        swapVariantId = "lib_squats",
    )

    val standingKneeDrives = Exercise(
        id = "lib_knee_drives",
        name = "Standing Knee Drives",
        targetMuscle = "Core & Cardio",
        cueAlignment = "Anchor front heel firmly while pulling back knee toward hands.",
        cueBreathing = "Exhale sharply on every knee tuck to fire lower abs.",
        metValue = 5.5f,
        demoKey = "high_knees",
        isEasierVariant = true,
        swapLabel = "Standard",
        swapVariantId = "lib_mountain_climbers",
    )

    val mountainClimbers = Exercise(
        id = "lib_mountain_climbers",
        name = "Mountain Climbers",
        targetMuscle = "Core & Shoulders",
        cueAlignment = "Stack shoulders directly over wrists with hips level and flat.",
        cueBreathing = "Exhale sharply as each knee drives toward your chest.",
        metValue = 9.0f,
        demoKey = "mountain_climber",
        swapLabel = "Easier",
        swapVariantId = "lib_knee_drives",
    )

    val kneePlank = Exercise(
        id = "lib_knee_plank",
        name = "Modified Knee Plank",
        targetMuscle = "Core Stability",
        cueAlignment = "Rest knees softly on mat, squeeze glutes, and keep spine straight.",
        cueBreathing = "Take slow, steady belly breaths without sagging hips.",
        metValue = 2.8f,
        demoKey = "knee_plank",
        isEasierVariant = true,
        swapLabel = "Standard",
        swapVariantId = "lib_plank",
    )

    val plankHold = Exercise(
        id = "lib_plank",
        name = "Plank Hold",
        targetMuscle = "Deep Core",
        cueAlignment = "Brace glutes and ribs in one straight line from head to heels.",
        cueBreathing = "Take slow, controlled belly breaths—never hold your breath.",
        metValue = 3.8f,
        demoKey = "plank",
        swapLabel = "Easier",
        swapVariantId = "lib_knee_plank",
    )

    val buttKicks = Exercise(
        id = "lib_butt_kicks",
        name = "Butt Kicks",
        targetMuscle = "Hamstrings & Cardio",
        cueAlignment = "Keep thighs vertical and snap heels swiftly toward glutes.",
        cueBreathing = "Breathe steadily through nose and mouth to hold tempo.",
        metValue = 8.2f,
        demoKey = "butt_kicks",
        swapLabel = "Easier",
        swapVariantId = "lib_march",
    )

    val lunges = Exercise(
        id = "lib_lunges",
        name = "Reverse Lunges",
        targetMuscle = "Legs & Balance",
        cueAlignment = "Step back softly so both knees drop cleanly to 90° angles.",
        cueBreathing = "Inhale while lowering back knee, exhale driving upright.",
        metValue = 6.0f,
        demoKey = "lunge",
        swapLabel = "Easier",
        swapVariantId = "lib_squats",
    )

    val gluteBridges = Exercise(
        id = "lib_bridges",
        name = "Glute Bridges",
        targetMuscle = "Posterior Chain",
        cueAlignment = "Drive through heels until knees, hips, and shoulders align.",
        cueBreathing = "Exhale pushing hips up, inhale lowering with control.",
        metValue = 4.2f,
        demoKey = "bridge",
    )

    val bicycleCrunches = Exercise(
        id = "lib_crunches",
        name = "Bicycle Crunches",
        targetMuscle = "Obliques",
        cueAlignment = "Lead with your shoulder blade rather than pulling your neck.",
        cueBreathing = "Exhale on every twist with controlled abdominal tension.",
        metValue = 5.8f,
        demoKey = "crunch",
    )

    val burpees = Exercise(
        id = "lib_burpees",
        name = "Half Burpees",
        targetMuscle = "Total Conditioning",
        cueAlignment = "Brace core tightly before hopping feet back into high plank.",
        cueBreathing = "Exhale jumping feet forward and driving tall overhead.",
        metValue = 10.5f,
        demoKey = "burpee",
        swapLabel = "Easier",
        swapVariantId = "lib_squats",
    )

    val skaterHops = Exercise(
        id = "lib_skaters",
        name = "Skater Hops",
        targetMuscle = "Power & Obliques",
        cueAlignment = "Land silently on bent outside knee with chest proud.",
        cueBreathing = "Exhale on every lateral push-off to stay rhythmic.",
        metValue = 8.8f,
        demoKey = "skater",
        swapLabel = "Easier",
        swapVariantId = "lib_step_jacks",
    )

    val birdDog = Exercise(
        id = "lib_bird_dog",
        name = "Bird Dog Holds",
        targetMuscle = "Core Stability",
        cueAlignment = "Reach opposite arm and heel long without arching lower back.",
        cueBreathing = "Exhale as limbs extend, inhale calmly back to all fours.",
        metValue = 3.2f,
        demoKey = "bird_dog",
    )

    val deadBug = Exercise(
        id = "lib_dead_bug",
        name = "Dead Bug Extensions",
        targetMuscle = "Deep Abs",
        cueAlignment = "Press lower back gently flat against the mat throughout.",
        cueBreathing = "Exhale extending opposite limbs away, inhale returning.",
        metValue = 3.5f,
        demoKey = "dead_bug",
    )

    val sidePlank = Exercise(
        id = "lib_side_plank",
        name = "Side Plank",
        targetMuscle = "Obliques",
        cueAlignment = "Stack elbow beneath shoulder and lift hips away from floor.",
        cueBreathing = "Breathe smoothly and deeply into the sides of your ribs.",
        metValue = 3.6f,
        demoKey = "side_plank",
    )

    val plankJacks = Exercise(
        id = "lib_plank_jacks",
        name = "Plank Jacks",
        targetMuscle = "Core & Shoulders",
        cueAlignment = "Hop feet wide and closed without letting hips bounce upward.",
        cueBreathing = "Exhale steadily as feet spring back together.",
        metValue = 8.6f,
        demoKey = "plank_jacks",
        swapLabel = "Easier",
        swapVariantId = "lib_plank",
    )

    val allLibrary: List<Exercise> = listOf(
        jumpingJacks, stepJacks, highKnees, marchInPlace,
        pushUps, kneePushUps, squats, jumpSquats,
        mountainClimbers, standingKneeDrives, plankHold, kneePlank,
        buttKicks, lunges, gluteBridges, bicycleCrunches,
        burpees, skaterHops, birdDog, deadBug, sidePlank, plankJacks,
    )

    private val byId = allLibrary.associateBy { it.id }

    fun findById(id: String?): Exercise? = id?.let { byId[it] }

    fun resolveSwap(exercise: Exercise): Exercise? =
        findById(exercise.swapVariantId)
}

object WorkoutCatalog {
    val allPlans: List<WorkoutPlan> = listOf(
        WorkoutPlan(
            id = "morning_fat_burn",
            title = "10-Min Morning Fat Burn",
            subtitle = "Wake up your metabolism with crisp full-body cardio.",
            category = "Free Plan",
            difficulty = "All Levels",
            durationMinutes = 10,
            estimatedCalories = 115,
            isPro = false,
            bannerRes = R.drawable.img_morning_burn_1797658026588,
            exercises = listOf(
                ExerciseLibrary.jumpingJacks,
                ExerciseLibrary.highKnees,
                ExerciseLibrary.squats,
                ExerciseLibrary.pushUps,
                ExerciseLibrary.mountainClimbers,
                ExerciseLibrary.buttKicks,
                ExerciseLibrary.lunges,
                ExerciseLibrary.plankHold,
            ),
        ),
        WorkoutPlan(
            id = "beginner_full_body",
            title = "Beginner Full-Body Cardio",
            subtitle = "Zero-equipment fat loss flow built for steady stamina.",
            category = "Free Plan",
            difficulty = "Beginner",
            durationMinutes = 12,
            estimatedCalories = 125,
            isPro = false,
            bannerRes = R.drawable.img_onboarding_hero_1797658025709,
            exercises = listOf(
                ExerciseLibrary.marchInPlace,
                ExerciseLibrary.stepJacks,
                ExerciseLibrary.kneePushUps,
                ExerciseLibrary.squats,
                ExerciseLibrary.standingKneeDrives,
                ExerciseLibrary.gluteBridges,
                ExerciseLibrary.kneePlank,
            ),
        ),
        WorkoutPlan(
            id = "low_impact_burn",
            title = "Low-Impact Joint-Friendly Burn",
            subtitle = "Apartment-quiet, knee-kind movement that torches calories.",
            category = "Free Plan",
            difficulty = "All Levels",
            durationMinutes = 9,
            estimatedCalories = 88,
            isPro = false,
            bannerRes = R.drawable.img_morning_burn_1797658026588,
            exercises = listOf(
                ExerciseLibrary.stepJacks,
                ExerciseLibrary.squats,
                ExerciseLibrary.birdDog,
                ExerciseLibrary.standingKneeDrives,
                ExerciseLibrary.gluteBridges,
                ExerciseLibrary.sidePlank,
            ),
        ),
        WorkoutPlan(
            id = "belly_core_shred",
            title = "30-Day Belly & Core Shred",
            subtitle = "Sculpt deep stabilizers and ignite midsection calorie burn.",
            category = "Pro Plan",
            difficulty = "Intermediate",
            durationMinutes = 14,
            estimatedCalories = 158,
            isPro = true,
            bannerRes = R.drawable.img_core_shred_1797658026754,
            exercises = listOf(
                ExerciseLibrary.mountainClimbers,
                ExerciseLibrary.bicycleCrunches,
                ExerciseLibrary.plankHold,
                ExerciseLibrary.deadBug,
                ExerciseLibrary.skaterHops,
                ExerciseLibrary.sidePlank,
                ExerciseLibrary.plankJacks,
                ExerciseLibrary.pushUps,
            ),
        ),
        WorkoutPlan(
            id = "hiit_torch",
            title = "High-Intensity HIIT Torch",
            subtitle = "Max metabolic afterburn with explosive interval bursts.",
            category = "Pro Plan",
            difficulty = "Advanced",
            durationMinutes = 16,
            estimatedCalories = 215,
            isPro = true,
            bannerRes = R.drawable.img_hiit_torch_1797658038359,
            exercises = listOf(
                ExerciseLibrary.jumpingJacks,
                ExerciseLibrary.burpees,
                ExerciseLibrary.jumpSquats,
                ExerciseLibrary.highKnees,
                ExerciseLibrary.lunges,
                ExerciseLibrary.mountainClimbers,
                ExerciseLibrary.pushUps,
                ExerciseLibrary.plankJacks,
            ),
        ),
    )

    fun getPlanById(id: String): WorkoutPlan =
        allPlans.firstOrNull { it.id == id } ?: allPlans.first()
}
