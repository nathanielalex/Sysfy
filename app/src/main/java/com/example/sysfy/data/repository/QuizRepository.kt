package com.example.sysfy.data.repository

import com.example.sysfy.data.model.Quiz
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class QuizRepository {

    private val topics = listOf(
        "Kotlin Coroutines" to "Asynchronous programming",
        "Jetpack Compose" to "Modern declarative UI toolkit",
        "World War II History" to "Key events of the global conflict",
        "Solar System Astronomy" to "Planets, stars, and celestial orbits",
        "Ancient Greek Mythology" to "Gods, heroes, and mythological creatures",
        "Basic Calculus & Limits" to "Mathematical derivatives and integration",
        "Famous World Leaders" to "Historical figures who shaped nations",
        "Organic Chemistry" to "Carbon structures, covalent bonds, and reactions",
        "World Capitals" to "Geographical capital cities around the globe",
        "Human Anatomy" to "Systems of the human body and functions",
        "Classic World Literature" to "Masterpieces of poetry and prose",
        "Computer Networking" to "Protocols, TCP/IP stack, and routing basics",
        "Cybersecurity Basics" to "Cryptography, firewalls, and threats",
        "Renaissance Art" to "Masterpieces by Da Vinci, Michelangelo, and Raphael",
        "Oceanography" to "Marine biology, currents, and ocean depths",
        "Macroeconomics" to "Supply and demand, inflation, and fiscal policies",
        "Roman Empire History" to "Rise, consolidation, and fall of Rome",
        "Quantum Physics" to "Subatomic particles and quantum state superpositions",
        "General Zoology" to "Animal kingdoms, behaviors, and classification",
        "SQL & Databases" to "Relational models, queries, joins, and indexing",
        "Environmental Science" to "Ecosystems, sustainability, and climate change",
        "Rivers & Lakes" to "Geographical waterways across the continents",
        "Famous Mountain Ranges" to "Highest peaks and geographical tectonic formations",
        "Music Theory" to "Scales, chords, compositions, and famous composers",
        "Modern Web Technologies" to "HTML5, CSS3 layout engines, and JavaScript",
        "Artificial Intelligence" to "Machine learning, neural networks, and heuristics",
        "Game Design Principles" to "Mechanics, level design, and player psychology",
        "Operating Systems" to "Process scheduling, virtual memory, and file systems",
        "Cryptography & Blockchain" to "Hash functions, public keys, and ledgers",
        "Mobile App Security" to "Sandboxing, permissions, and threat modeling",
        "Android SDK & Debugging" to "ADB, profilers, memory leak analysis, and Logcat",
        "Software Design Patterns" to "Creational, structural, and behavioral patterns",
        "Data Structures" to "Trees, graphs, heaps, hash maps, and arrays",
        "Space Exploration" to "Apollo missions, Voyager probes, and future Mars projects",
        "World Architecture" to "Pyramids, cathedrals, modern high-rises, and columns",
        "Ancient Egypt" to "Pharaohs, pyramids, hieroglyphs, and religion",
        "Linear Algebra" to "Vectors, matrices, linear equations, and spaces",
        "Discrete Mathematics" to "Graph theory, combinatorics, and logic systems",
        "Genetics & DNA" to "Heredity, DNA transcription, translation, and mutations",
        "Thermodynamics" to "Laws of heat, entropy, enthalpy, and thermal engines",
        "Plate Tectonics & Geology" to "Continental drift, earthquakes, rocks, and minerals",
        "Shakespearean Plays" to "Tragedies, comedies, sonnets, and historical plays",
        "French Revolution" to "Jacobins, storming of the Bastille, and Reign of Terror",
        "The Cold War Era" to "Superpower proxy conflicts, space race, and iron curtain",
        "Database Indexing" to "B-Trees, Hash indices, optimization, and execution plans",
        "Compiler Design" to "Lexical analysis, parsing, semantic checks, and code gen",
        "Intro to Psychology" to "Cognitive science, behaviorism, and neural responses",
        "Nutrition & Metabolism" to "Macronutrients, vitamins, cellular energy cycles",
        "Norse & Egyptian Myth" to "Valhalla, Osiris, Anubis, and Odin legends",
        "Black Holes & Nebulae" to "Singularities, event horizons, and star lifecycles"
    )

    private val dummyQuizzes = (1..50).map { index ->
        val topicPair = topics[(index - 1) % topics.size]
        val questionsCount = 5 + (index * 3) % 21 // Questions range from 5 to 25
        val hasAttempt = index % 3 != 0
        // Calculate a mock score if attempted
        val scoreOffset = (index * 7) % (questionsCount + 1)
        val latestScore = if (hasAttempt) scoreOffset else null

        Quiz(
            id = index.toLong(),
            title = topicPair.first,
            description = "Test your knowledge on ${topicPair.second.lowercase()} with this quick quiz.",
            questionsCount = questionsCount,
            latestScore = latestScore,
            latestTotalQuestions = if (hasAttempt) questionsCount else null
        )
    }

    /**
     * Simulates fetching a paginated list of quizzes from a local database,
     * filtering by search query on the title and optionally showing only unattempted quizzes.
     * Emits the current slice of quizzes after a loading delay of 500ms.
     */
    fun getQuizzesPage(query: String, onlyShowUnattempted: Boolean, limit: Int): Flow<List<Quiz>> = flow {
        // Simulate local DB load/rendering delay
        delay(500)
        var filtered = if (query.isBlank()) {
            dummyQuizzes
        } else {
            dummyQuizzes.filter { it.title.contains(query, ignoreCase = true) }
        }
        if (onlyShowUnattempted) {
            filtered = filtered.filter { it.latestScore == null }
        }
        emit(filtered.take(limit))
    }
}
