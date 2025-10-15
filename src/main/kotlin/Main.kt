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

    println("Вопрос: ${poll.question}")
    println("Варианты ответа:")
    poll.options.forEachIndexed { i, opt -> println("${i + 1}) ${opt}") }

    system.vote("user1", 0)
    system.vote("user1", 1)
    system.vote("user2", 2)

    val res = system.results()
    val total = system.totalVotes()
    println("Результаты опроса:")
    res.forEach { (opt, count) ->
        val percent = if (total == 0) 0.0 else (count * 1000.0 / total).toInt() / 10.0
        println("- ${opt}: ${count} (${percent}%)")
    }
    println("Всего голосов: ${total}")
    println("Статус опроса: ${if (poll.isActive()) "активен" else "завершён"}")
    println("Оставшееся время: ${system.remainingMillis() / 1000} с")

	println("")
	println("Музыкальный плеер")
	val playlist = Playlist(
		listOf(
			Song("Time", "Pink Floyd", 413),
			Song("Paranoid Android", "Radiohead", 386),
			Song("Sultans of Swing", "Dire Straits", 349)
		)
	)
	val player = MusicPlayer(playlist)
	player.play()
	player.next()
	player.pause()
	player.play()
	player.previous()
	player.toggleShuffle(true)
	player.next()
    println("Текущая песня: ${player.currentSongInfo()}")
    println("Статистика прослушиваний:")
    player.playCounts().forEach { (name, cnt) -> println("- ${name}: ${cnt}") }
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
        require(options.isNotEmpty()) { "Список вариантов не должен быть пустым" }
        require(endAtMillis > startAtMillis) { "Время окончания должно быть позже времени начала" }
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

data class Song(val title: String, val artist: String, val durationSeconds: Int)

data class Playlist(val songs: List<Song>) {
    init { require(songs.isNotEmpty()) { "Плейлист должен содержать хотя бы одну песню" } }
}

class MusicPlayer(private val playlist: Playlist) {
	private var isPlaying = false
	private var currentIndex = 0
	private var shuffledOrder: MutableList<Int>? = null
	private val songIdToCount = mutableMapOf<Int, Int>()

	fun play() {
		isPlaying = true
		incrementPlayCount(currentIndex)
	}

	fun pause() { isPlaying = false }

	fun next() {
		currentIndex = nextIndex()
		if (isPlaying) incrementPlayCount(currentIndex)
	}

	fun previous() {
		currentIndex = previousIndex()
		if (isPlaying) incrementPlayCount(currentIndex)
	}

	fun toggleShuffle(enabled: Boolean) {
		shuffledOrder = if (enabled) {
			playlist.songs.indices.shuffled().toMutableList()
		} else null
		currentIndex = 0
	}

    fun currentSongInfo(): String {
		val s = playlist.songs[indexToReal(currentIndex)]
        return "${s.title} — ${s.artist} (${s.durationSeconds} с)"
	}

	fun playCounts(): Map<String, Int> = buildMap {
		playlist.songs.forEachIndexed { idx, s ->
			put("${s.title} — ${s.artist}", songIdToCount[idx] ?: 0)
		}
	}

	private fun nextIndex(): Int {
		val size = playlist.songs.size
		val next = (currentIndex + 1) % size
		return next
	}

	private fun previousIndex(): Int {
		val size = playlist.songs.size
		val prev = if (currentIndex - 1 < 0) size - 1 else currentIndex - 1
		return prev
	}

	private fun incrementPlayCount(virtualIndex: Int) {
		val real = indexToReal(virtualIndex)
		songIdToCount[real] = (songIdToCount[real] ?: 0) + 1
	}

	private fun indexToReal(virtualIndex: Int): Int =
		shuffledOrder?.getOrNull(virtualIndex) ?: virtualIndex
}