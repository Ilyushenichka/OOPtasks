package org.example

fun main() {

    println("Фитнес трекер")

	val tracker = FitnessTracker()
	val workout1 = Workout(listOf(
		Exercise("Бег", 300),
		Exercise("Отжимания", 100),
		Exercise("Приседания", 120)
	))

	val workout2 = Workout(listOf(
		Exercise("Плавание", 350),
		Exercise("Планка", 60)
	))

	tracker.addWorkout(workout1)
	tracker.addWorkout(workout2)

	println("Всего сожжено калорий: ${tracker.totalCalories()}")
	println("История тренировок: ")
	tracker.history().forEachIndexed { index, w ->
		println("${index + 1}. ${w}")
	}
	println("Рекомендация: ${tracker.recommendation()}")

    println("")
    println("Онлайн голосование")

    val start = System.currentTimeMillis()
    val end = start + 60_000
    val poll = Poll("Ваш любимый язык?", listOf("Kotlin", "Java", "Python"), start, end)
    val system = VotingSystem(poll)

    system.vote("user1", 0)
    system.vote("user1", 1)
    system.vote("user2", 2)

    println(system.results())
    println(system.totalVotes())
    println(poll.isActive())
    println(system.remainingMillis())
}

data class Exercise(val name: String, val calories: Int)

data class Workout(val exercises: List<Exercise>) {
	fun totalCalories(): Int = exercises.sumOf { it.calories }
	override fun toString(): String = exercises.joinToString(
		separator = ", ",
		prefix = "[", postfix = "]"
	) { "${it.name}:${it.calories}ккал" }
}

class FitnessTracker {
	private val workouts = mutableListOf<Workout>()

	fun addWorkout(workout: Workout) {
		workouts += workout
	}

	fun totalCalories(): Int = workouts.sumOf { it.totalCalories() }

	fun history(): List<Workout> = workouts.toList()

	fun recommendation(): String {
		if (workouts.isEmpty()) return "Начните с разминки: 10 минут ходьбы"
		val last = workouts.last().totalCalories()
		return when {
			last < 150 -> "Увеличьте интенсивность тренировки"
			last in 150..350 -> "Отличный темп! Поддерживайте регулярность тренировок"
			else -> "Достаточный уровень нагрузки!"
		}
	}
}

data class Poll(
    val question: String,
    val options: List<String>,
    val startAtMillis: Long,
    val endAtMillis: Long
) {
    init {
        require(options.isNotEmpty()) { "Options must not be empty" }
        require(endAtMillis > startAtMillis) { "End time must be after start time" }
    }

    fun isActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
        nowMillis in startAtMillis..endAtMillis
}

data class Vote(val userId: String, val optionIndex: Int)

class VotingSystem(private val poll: Poll) {
    private val userIdToVote = mutableMapOf<String, Vote>()

    fun vote(userId: String, optionIndex: Int, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!poll.isActive(nowMillis)) return false
        if (optionIndex !in poll.options.indices) return false
        if (userIdToVote.containsKey(userId)) return false
        userIdToVote[userId] = Vote(userId, optionIndex)
        return true
    }

    fun results(): Map<String, Int> {
        val counts = IntArray(poll.options.size)
        userIdToVote.values.forEach { counts[it.optionIndex]++ }
        return poll.options.indices.associate { idx -> poll.options[idx] to counts[idx] }
    }

    fun totalVotes(): Int = userIdToVote.size

    fun hasVoted(userId: String): Boolean = userIdToVote.containsKey(userId)

    fun remainingMillis(nowMillis: Long = System.currentTimeMillis()): Long =
        (poll.endAtMillis - nowMillis).coerceAtLeast(0)
}