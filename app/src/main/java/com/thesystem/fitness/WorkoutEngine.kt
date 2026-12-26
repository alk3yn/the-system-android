package com.thesystem.fitness

/** Offline, deterministic progression rules. No network or remote model is used. */
data class Exercise(
    val id: String,
    val name: String,
    val focus: String,
    val sets: Int,
    val target: String,
    val restSeconds: Int,
    val instructions: String,
    val easier: String,
    val next: String
)

data class Workout(val id: String, val name: String, val emphasis: String, val warmup: List<String>, val exercises: List<Exercise>, val cooldown: List<String>)

object WorkoutEngine {
    val workouts = listOf(
        Workout("A", "FOUNDATION", "Full body · foundational strength", listOf("March in place · 60 sec", "Arm circles · 15 each direction", "Cat-cow · 8 reps", "Hip circles · 10 each direction", "Bodyweight squat · 8 reps", "Wall scapular push-up · 8 reps"), listOf(
            Exercise("a_push", "Incline push-up", "Chest · shoulders · triceps", 2, "6–10 reps", 90, "Hands on a sturdy, immovable counter. Brace your abs and glutes, keep a straight line from shoulders to ankles, lower your chest with elbows 30–45° from your torso, then press away. Use a higher surface if needed.", "Wall push-up", "Lower the hand support gradually; aim for 3 × 12 before moving to a harder variation."),
            Exercise("a_scap", "Scapular pull-up", "Lats · upper back", 2, "5–8 reps", 90, "Hang only if your bar is securely mounted and shoulders tolerate it. Keep elbows straight; draw shoulder blades down so your body rises slightly, then release slowly. Use foot support if needed.", "Foot-supported scapular pull", "Build to 3 × 10 controlled reps, then practise short active hangs."),
            Exercise("a_squat", "Bodyweight squat", "Quads · glutes", 2, "10–12 reps", 75, "Feet about shoulder-width, toes slightly out. Sit hips down between your feet, keep heels grounded and knees tracking over toes, then stand smoothly. Use a comfortable depth.", "Supported squat", "Build to 3 × 15, then progress to reverse lunges."),
            Exercise("a_bridge", "Glute bridge", "Glutes · hamstrings", 2, "12–15 reps", 60, "Lie on your back with knees bent and feet flat. Brace gently, push through heels, lift hips until torso and thighs align, squeeze glutes for 2 seconds, then lower without arching your back.", "Short-range glute bridge", "Build to 3 × 15 with a 2-second squeeze, then try long-lever bridges."),
            Exercise("a_deadbug", "Dead bug", "Core stability", 2, "6 each side", 45, "Lie on your back, arms up and knees over hips. Keep lower back gently against mat. Slowly extend opposite arm and leg, return, and alternate. Shorten the range if your back arches.", "Heel taps", "Build to 3 × 10 each side with a still lower back."),
            Exercise("a_w", "Prone W raise", "Rear shoulders · posture", 2, "10 reps", 45, "Lie face down with elbows bent in a W. Gently draw shoulder blades together and down, lift hands and elbows a little, pause 2 seconds, then lower. Keep neck relaxed.", "Small-range shoulder blade squeeze", "Build to 3 × 12 controlled reps; progress to Y-T-W raises.")
        ), listOf("Child's pose · 30 sec", "Hip-flexor stretch · 30 sec each side", "Gentle chest stretch · 30 sec")),
        Workout("B", "UPPER & UNILATERAL", "Shoulders · back · arms · single-leg strength", listOf("March in place · 60 sec", "Arm swings · 20 reps", "Wrist circles · 20 sec", "Cat-cow · 8 reps", "Hip hinge · 10 reps", "Reverse lunge · 5 each side"), listOf(
            Exercise("b_pike", "Elevated pike push-up", "Shoulders · triceps", 2, "5–8 reps", 90, "Place hands on a stable raised surface and walk feet in until hips form an inverted V. Bend elbows and lower head between hands, then press away. Keep range comfortable; do not use an unstable chair.", "Wall-supported shoulder press pattern", "Build to 3 × 10, then lower the hand support and progress toward floor pike push-ups."),
            Exercise("b_chin", "Foot-assisted chin-up practice", "Lats · biceps", 2, "3–5 reps", 120, "Use a stable foot support only if it cannot slip and the bar is rated for your weight. Start with arms long, assist with legs, pull smoothly, then lower under control. If setup is unsafe, do supported active hangs instead.", "Supported active hang / scapular pull", "Reduce leg assistance gradually; later add slow 3–5 second negatives."),
            Exercise("b_lunge", "Reverse lunge", "Quads · glutes · balance", 2, "8 each leg", 75, "Stand tall, step one foot backwards, bend both knees while keeping front knee aligned with toes, then push through front foot to stand. Hold a wall lightly for balance.", "Supported shallow reverse lunge", "Build to 3 × 10 each leg, then progress to split squats."),
            Exercise("b_curl", "Self-resisted biceps curl", "Biceps", 2, "8–12 each arm", 45, "Hold one wrist with the opposite hand. Curl against steady resistance over 3 seconds, then resist the lowering for 3 seconds. Keep elbow near your side and torso still. Resistance is subjective; a band is a useful later upgrade.", "Gentle isometric curl", "Increase controlled resistance and time; add a resistance band when available for measurable loading."),
            Exercise("b_bird", "Bird dog", "Core · spinal stability", 2, "8 each side", 45, "On hands and knees, extend opposite arm and leg without rotating hips. Pause 2 seconds, return slowly and alternate. Keep ribs down and pelvis level.", "Single-limb reach with toes on floor", "Build to 3 × 10 each side with steady hips."),
            Exercise("b_snow", "Reverse snow angel", "Rear shoulders · upper back", 2, "8–10 reps", 45, "Lie face down, arms overhead. Sweep arms out toward hips in a controlled arc, keeping shoulders away from ears. Use a small range and avoid neck strain.", "Prone shoulder blade squeeze", "Build to 3 × 12, then add Y-T-W raises.")
        ), listOf("Lat stretch · 30 sec each side", "Quadriceps stretch · 30 sec each side", "Gentle chest stretch · 30 sec")),
        Workout("C", "FULL BODY", "Muscle endurance · core · posterior chain", listOf("March in place · 60 sec", "Arm circles · 15 each way", "Cat-cow · 8 reps", "Bodyweight squat · 8 reps", "Incline push-up · 5 reps", "Glute bridge · 8 reps"), listOf(
            Exercise("c_push", "Incline push-up", "Chest · triceps · shoulders", 2, "8–12 reps", 90, "Use the same stable surface and technique as Workout A. Keep your body straight, lower under control, and stop before form breaks. Record the surface height so progress is comparable.", "Wall push-up", "Build to 3 × 12 with 2 reps in reserve, then lower the hand support."),
            Exercise("c_hang", "Dead hang / active hang", "Grip · shoulders · back", 3, "5–15 seconds", 90, "Use only a properly installed, rated bar. Grip securely and keep the body quiet. Start with feet lightly supported if needed. Stop if shoulders hurt, numbness occurs or grip slips.", "Foot-supported hang", "Build to 3 × 20 seconds, then add 5–8 scapular pulls."),
            Exercise("c_split", "Supported split squat", "Quads · glutes", 2, "8 each leg", 75, "Stand in a split stance with feet hip-width apart. Hold a wall lightly, lower both knees under control, then push through the front foot. Keep torso steady and front knee tracking over toes.", "Shallow supported split squat", "Build to 3 × 12 each side, then progress to Bulgarian split squats only with a stable rear-foot support."),
            Exercise("c_bridge", "Single-leg glute bridge", "Glutes · hamstrings", 2, "8 each leg", 60, "Lie on your back, one foot planted and other leg raised. Lift hips using the planted heel while keeping pelvis level. If hips twist or cramp, use two-leg glute bridges.", "Two-leg glute bridge", "Build to 3 × 12 each side; later add sliding hamstring curls on a suitable floor."),
            Exercise("c_side", "Bent-knee side plank", "Obliques · core", 2, "15–25 sec each side", 45, "Lie on your side with knees bent and elbow under shoulder. Lift hips until shoulder, hip and knee align. Breathe normally and keep hips from rolling forward.", "Short-lever side plank with shorter hold", "Build to 3 × 30 seconds each side, then use straight legs."),
            Exercise("c_ytw", "Prone Y-T-W raises", "Rear shoulders · traps · posture", 2, "6 each position", 45, "Lie face down. Raise arms in a Y, then T, then W shape, lifting only a little. Pause briefly and lower. Keep forehead supported and neck neutral.", "Prone W raise", "Build to 3 rounds of 8 each shape with slow control.")
        ), listOf("Child's pose · 30 sec", "Hamstring stretch · 30 sec each side", "Hip-flexor stretch · 30 sec each side"))
    )

    fun levelForXp(xp: Int): Int = 1 + (xp.coerceAtLeast(0) / 100)
    fun xpIntoLevel(xp: Int): Int = xp.coerceAtLeast(0) % 100
    fun rankForLevel(level: Int): String = when {
        level >= 50 -> "S"; level >= 35 -> "A"; level >= 25 -> "B"; level >= 15 -> "C"; level >= 7 -> "D"; else -> "E"
    }
    fun recommendedNext(currentReps: Int, targetMax: Int, consecutiveSuccessfulSessions: Int): String =
        if (currentReps >= targetMax && consecutiveSuccessfulSessions >= 2) "Eligible to try the next progression" else "Keep this variation and build clean reps"
}
