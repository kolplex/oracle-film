package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.*
import com.example.data.model.CuratedMovies
import com.example.data.model.Movie
import com.example.data.network.*
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class OracleRepository(private val oracleDao: OracleDao) {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    private val geminiKey: String
        get() = BuildConfig.GEMINI_API_KEY

    // Check if valid Gemini Key is present
    fun isGeminiKeyAvailable(): Boolean {
        return geminiKey.isNotEmpty() &&
               geminiKey != "MY_GEMINI_API_KEY" &&
               geminiKey != "undefined"
    }

    // --- Local DB Streams ---
    val watchlist: Flow<List<WatchlistItem>> = oracleDao.getWatchlist()
    val watchedHistory: Flow<List<WatchedMovieItem>> = oracleDao.getWatchedHistory()
    val favorites: Flow<List<FavoriteMovieItem>> = oracleDao.getFavorites()
    val prescriptions: Flow<List<SavedPrescriptionItem>> = oracleDao.getPrescriptions()
    val userProfile: Flow<UserProfileItem?> = oracleDao.getUserProfile()

    fun isInWatchlist(id: Int): Flow<Boolean> = oracleDao.isInWatchlist(id)
    fun isWatched(id: Int): Flow<Boolean> = oracleDao.isWatched(id)
    fun isFavorite(id: Int): Flow<Boolean> = oracleDao.isFavoriteMovie(id)

    // --- DB Mutations ---
    suspend fun addToWatchlist(movie: Movie) = withContext(Dispatchers.IO) {
        oracleDao.insertWatchlist(
            WatchlistItem(
                id = movie.id,
                title = movie.title,
                posterPath = movie.posterPath
            )
        )
    }

    suspend fun removeFromWatchlist(id: Int) = withContext(Dispatchers.IO) {
        oracleDao.deleteWatchlistItem(id)
    }

    suspend fun markAsWatched(movie: Movie, rating: Int, notes: String, quotes: String) = withContext(Dispatchers.IO) {
        oracleDao.insertWatchedMovie(
            WatchedMovieItem(
                id = movie.id,
                title = movie.title,
                posterPath = movie.posterPath,
                userRating = rating,
                personalNotes = notes,
                favoriteQuotes = quotes
            )
        )
        // Auto remove from watchlist once watched
        oracleDao.deleteWatchlistItem(movie.id)
        
        // Recalculate Cine-Soul Archetype over time
        triggerArchetypeUpdates()
    }

    suspend fun removeWatchedMovie(id: Int) = withContext(Dispatchers.IO) {
        oracleDao.deleteWatchedMovie(id)
        triggerArchetypeUpdates()
    }

    suspend fun addToFavorites(movie: Movie) = withContext(Dispatchers.IO) {
        oracleDao.insertFavorite(
            FavoriteMovieItem(
                id = movie.id,
                title = movie.title,
                posterPath = movie.posterPath
            )
        )
        triggerArchetypeUpdates()
    }

    suspend fun removeFromFavorites(id: Int) = withContext(Dispatchers.IO) {
        oracleDao.deleteFavorite(id)
        triggerArchetypeUpdates()
    }

    suspend fun savePrescription(symptoms: String, diagnosis: String, movieIds: List<Int>) = withContext(Dispatchers.IO) {
        oracleDao.insertPrescription(
            SavedPrescriptionItem(
                symptoms = symptoms,
                diagnosisReasoning = diagnosis,
                movieIdsString = movieIds.joinToString(",")
            )
        )
    }

    suspend fun deletePrescription(id: Int) = withContext(Dispatchers.IO) {
        oracleDao.deletePrescription(id)
    }

    suspend fun favoritePrescription(id: Int, isFav: Boolean) = withContext(Dispatchers.IO) {
        oracleDao.updatePrescriptionFavorite(id, isFav)
    }

    suspend fun updateOnboarding(genres: List<String>, archetype: String) = withContext(Dispatchers.IO) {
        oracleDao.insertUserProfile(
            UserProfileItem(
                isOnboarded = true,
                selectedGenresString = genres.joinToString(","),
                activeArchetype = archetype
            )
        )
    }

    // --- Dynamic Cine-Soul Archetype Engine ---
    // Calculates a dynamic archetype based on rated watched movies and genres
    suspend fun triggerArchetypeUpdates() = withContext(Dispatchers.IO) {
        val watched = oracleDao.getWatchedHistory().firstOrNull() ?: emptyList()
        val favoritesList = oracleDao.getFavorites().firstOrNull() ?: emptyList()
        val profile = oracleDao.getUserProfileOnce() ?: return@withContext

        if (watched.isEmpty() && favoritesList.isEmpty()) return@withContext

        // Simple dynamic profile calculator
        // Genres from watched & favorites
        val allIds = (watched.map { it.id } + favoritesList.map { it.id }).distinct()
        val allMovies = allIds.mapNotNull { CuratedMovies.findById(it) }

        val genreFreqs = mutableMapOf<String, Int>()
        allMovies.forEach { m ->
            m.genres.forEach { g ->
                genreFreqs[g] = (genreFreqs[g] ?: 0) + 1
            }
        }
        val favoriteGenre = genreFreqs.maxByOrNull { it.value }?.key ?: "N/A"

        // Determine Archetype
        val newArchetype = when {
            genreFreqs.getOrDefault("Horror", 0) > 1 -> "The Midnight Shaman"
            genreFreqs.getOrDefault("Science Fiction", 0) > 1 -> "The Stardust Voyager"
            genreFreqs.getOrDefault("Drama", 0) > 1 && genreFreqs.getOrDefault("Romance", 0) > 0 -> "The Romantic Realist"
            genreFreqs.getOrDefault("Thriller", 0) > 1 && genreFreqs.getOrDefault("Mystery", 0) > 0 -> "The Cryptic Investigator"
            genreFreqs.getOrDefault("Music", 0) > 0 -> "The Melodic Escapist"
            favoritesList.size > 2 -> "The Curated Connoisseur"
            else -> "The Visionary Academic"
        }

        if (profile.activeArchetype != newArchetype) {
            oracleDao.insertUserProfile(
                profile.copy(
                    activeArchetype = newArchetype
                )
            )
        }
    }


    // Track session-level recently recommended IDs to prevent rapid visual repeats
    private val sessionRecommendedIds = mutableListOf<Int>()

    // --- AI Cinematic Pharmacy Diagnoser ---
    suspend fun diagnoseSymptoms(symptoms: List<String>): PharmacyDiagnosis = withContext(Dispatchers.IO) {
        val symptomQuery = symptoms.joinToString(", ")
        
        // 1. Retrieve historical prescription IDs from DB and combine with session recommended list
        val savedPrescriptionsList = oracleDao.getPrescriptions().firstOrNull() ?: emptyList()
        val dbRecommendedIds = savedPrescriptionsList.flatMap { item ->
            item.movieIdsString.split(",").mapNotNull { it.trim().toIntOrNull() }
        }.take(8) // look back at most 8 recently recommended titles in DB to avoid stale penalties over years
        
        val recentPenaltyIds = (sessionRecommendedIds + dbRecommendedIds).distinct()
        val availableCandidates = CuratedMovies.list.filter { it.id !in recentPenaltyIds }
        
        if (!isGeminiKeyAvailable()) {
            return@withContext simulatePharmacyDiagnosisWithPenalty(symptoms, recentPenaltyIds, savedPrescriptionsList)
        }

        val prompt = """
            You are the Film Oracle, an ancient mystical cinema pharmacist. A patient arrives with the following emotional conditions:
            Patients Symptoms: '$symptomQuery'

            Recently Recommended movie IDs (YOU MUST NEVER RECOMMEND THESE TO PREVENT REPETITION AND ENSURE REFRESHED ROTATION):
            ${if (recentPenaltyIds.isEmpty()) "None" else recentPenaltyIds.joinToString(", ")}

            Additionally, utilize the 6 Mood Spectrums of our Pharmacy:
            1. Somatic Tension & Burnout (Boost soothing comedies, Wes Anderson, elegant animations)
            2. Melancholy & Grief (Boost emotional dramas, romantic poetry, cathartic music)
            3. Existential Void (Boost high sci-fi, philosophical mysteries, cosmic scale)
            4. Creative Drought (Boost inspiring biographies, passionate artistry, striking soundscapes)
            5. Thrill Deprivation (Boost razor-sharp thrillers, suspense, tight crime mysteries)
            6. Cosmic Wanderlust (Boost sweeping adventures, deep fantasy wonders, space voyages)

            Task:
            1. Formulate a comforting, therapeutic "diagnosis" paragraph explaining how these cinematic elements act as medicine. Write in a deeply empathetic, poetic, and cinematic tone.
            2. Prescribe exactly 2 to 3 movies from the candidate list below that target these symptoms as the primary prescription. Explain why each movie is prescribed.
               - Ensure genre diversity: Do not recommend movies that are all from the same genre.
               - Actively prioritize surfacing a Hidden Gem (marked as isHiddenGem = true) if it matches the mood.
            3. Provide a secondary list of 5 to 10 additional alternative movie TMDB IDs (Alternative Remedies) ranked by relevance that match these symptoms.
               - IMPORTANT: The alternative remedies must NOT overlap with the primary 2-3 prescriptions under any circumstances.
            
            Strict Rule:
            - You MUST ONLY choose movies from the supplied high-quality candidate movie list below.
            - You MUST NOT choose any movie that is NOT in the candidate list.
            - You MUST NOT recommend any movie in the Recently Recommended movie IDs list (they are on strict cooldown and excluded from candidates below).
            - You must return the output in VALID JSON format with NO markdown wrapping except plain text. The JSON format must match:
            {
              "diagnosis": "Mystical medical evaluation here...",
              "prescriptions": [
                {
                  "tmdbId": 157336,
                  "reason": "Explain how the movie helps heal their symptoms..."
                }
              ],
              "alternatives": [129, 335984, 155, 496243, 38]
            }

            You can use the following high-quality candidate movie list as references (ONLY select from these available non-cooldown candidates):
            ${availableCandidates.joinToString("\n") { "- ID: ${it.id} | Title: '${it.title}' | Genres: ${it.genres.joinToString()} | IsHiddenGem: ${it.isHiddenGem} | Synopsis: ${it.overview}" }}
        """.trimIndent()

        try {
            val request = GeminiRequest(
                contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
                generationConfig = GeminiGenerationConfig(
                    temperature = 0.85f, // slightly raised tone temperature for enhanced artistic choices
                    responseMimeType = "application/json"
                )
            )
            val response = GeminiApiClient.service.generateContent(geminiKey, request)
            val rawJsonValue = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw Exception("Empty AI text")

            val json = JSONObject(rawJsonValue)
            val diagnosisText = json.getString("diagnosis")
            val prescriptionList = json.getJSONArray("prescriptions")
            val alternativesArray = json.optJSONArray("alternatives")
            
            val recommendations = mutableListOf<PharmacyRecommendation>()
            for (i in 0 until prescriptionList.length()) {
                val item = prescriptionList.getJSONObject(i)
                val id = item.getInt("tmdbId")
                recommendations.add(
                    PharmacyRecommendation(
                        tmdbId = id,
                        reason = item.getString("reason")
                    )
                )
                // Track inside session penalty list
                sessionRecommendedIds.add(id)
            }

            val alternativesList = mutableListOf<Int>()
            if (alternativesArray != null) {
                for (i in 0 until alternativesArray.length()) {
                    alternativesList.add(alternativesArray.getInt(i))
                }
            } else {
                val primaryIds = recommendations.map { it.tmdbId }.toSet()
                val defaults = CuratedMovies.list.map { it.id }
                    .filter { it !in primaryIds && it !in recentPenaltyIds }
                    .shuffled()
                    .take(6)
                alternativesList.addAll(defaults)
            }

            // Prune memory list occasionally
            if (sessionRecommendedIds.size > 15) {
                sessionRecommendedIds.subList(0, sessionRecommendedIds.size - 15).clear()
            }

            PharmacyDiagnosis(
                diagnosis = diagnosisText,
                recommendations = recommendations,
                alternatives = alternativesList
            )
        } catch (e: Exception) {
            Log.e("OracleRepository", "Gemini diagnosis failed, falling back to simulation", e)
            simulatePharmacyDiagnosisWithPenalty(symptoms, recentPenaltyIds, savedPrescriptionsList)
        }
    }

    private fun simulatePharmacyDiagnosisWithPenalty(
        symptoms: List<String>,
        recentPenaltyIds: List<Int>,
        savedPrescriptionsList: List<SavedPrescriptionItem>
    ): PharmacyDiagnosis {
        val lowerSymptoms = symptoms.map { it.lowercase() }
        
        // Count overall prescription history frequency in the DB to calculate continuous dynamic cooldowns
        val recommendedCountMap = mutableMapOf<Int, Int>()
        savedPrescriptionsList.forEach { p ->
            p.movieIdsString.split(",").mapNotNull { it.trim().toIntOrNull() }.forEach { id ->
                recommendedCountMap[id] = (recommendedCountMap[id] ?: 0) + 1
            }
        }

        // Define our 6 specialized Mood Spectrums
        val isStressed = lowerSymptoms.any { it.contains("stress") || it.contains("anxi") || it.contains("burnout") || it.contains("tension") || it.contains("calm") || it.contains("overwhelm") || it.contains("pressure") }
        val isSad = lowerSymptoms.any { it.contains("sad") || it.contains("grief") || it.contains("cry") || it.contains("blue") || it.contains("down") || it.contains("melancholy") || it.contains("isolation") }
        val isExistential = lowerSymptoms.any { it.contains("existential") || it.contains("void") || it.contains("meaning") || it.contains("dread") || it.contains("bored") || it.contains("philosophy") }
        val isCreativeBlock = lowerSymptoms.any { it.contains("inspire") || it.contains("creative") || it.contains("block") || it.contains("art") || it.contains("dry") || it.contains("stagnant") || it.contains("spark") || it.contains("inertia") }
        val isThrillNeeded = lowerSymptoms.any { it.contains("excite") || it.contains("thrill") || it.contains("action") || it.contains("dull") || it.contains("monoton") || it.contains("rush") || it.contains("deprivation") }
        val isEscapeNeeded = lowerSymptoms.any { it.contains("escape") || it.contains("wanderlust") || it.contains("cosmic") || it.contains("travel") || it.contains("explore") || it.contains("magic") || it.contains("adventure") || it.contains("fantasy") }

        val scoredMovies = CuratedMovies.list.map { movie ->
            var score = 0.0
            
            // 1. Somatic Tension & Burnout (Comedy, Animation, Family)
            if (isStressed) {
                if (movie.genres.any { it in listOf("Fantasy", "Animation", "Family", "Comedy") }) {
                    score += 5.0
                }
                if (movie.id in listOf(129, 120467, 502033)) { // Spirited Away, Grand Budapest, Sound of Metal
                    score += 4.0
                }
            }
            
            // 2. Melancholy, Grief & Heartbreak (Drama, Romance, Music)
            if (isSad) {
                if (movie.genres.any { it in listOf("Drama", "Romance", "Music") }) {
                    score += 5.0
                }
                if (movie.id in listOf(38, 531428, 502033, 244786)) { // Eternal Sunshine, Portrait, Sound of Metal, Whiplash
                    score += 4.0
                }
            }
            
            // 3. Existential Dread & Void (Sci-Fi, Mystery, Thriller)
            if (isExistential) {
                if (movie.genres.any { it in listOf("Science Fiction", "Mystery", "Thriller") }) {
                    score += 5.0
                }
                if (movie.id in listOf(157336, 245801, 14337, 329865, 335984)) { // Interstellar, Coherence, Primer, Arrival, Blade Runner
                    score += 4.0
                }
            }

            // 4. Creative Drought & Spark (Animation, Music, Drama, History)
            if (isCreativeBlock) {
                if (movie.genres.any { it in listOf("Animation", "Music", "Drama", "History") }) {
                    score += 5.0
                }
                if (movie.id in listOf(244786, 502033, 129, 531428)) { // Whiplash, Sound of Metal, Spirited Away, Portrait
                    score += 4.0
                }
            }

            // 5. Thrill Deprivation (Action, Thriller, Crime, Mystery)
            if (isThrillNeeded) {
                if (movie.genres.any { it in listOf("Action", "Thriller", "Crime", "Mystery") }) {
                    score += 5.0
                }
                if (movie.id in listOf(155, 496243, 245801, 493922)) { // Dark Knight, Parasite, Coherence, Hereditary
                    score += 4.0
                }
            }

            // 6. Cosmic Wanderlust & Escape (Adventure, Fantasy, Sci-Fi)
            if (isEscapeNeeded) {
                if (movie.genres.any { it in listOf("Adventure", "Fantasy", "Science Fiction") }) {
                    score += 5.0
                }
                if (movie.id in listOf(157336, 129, 335984, 120467)) { // Interstellar, Spirited Away, Blade Runner 2049, Grand Budapest
                    score += 4.0
                }
            }
            
            // Text keyword scan to match natural symptoms described by users
            lowerSymptoms.forEach { sym ->
                if (movie.title.lowercase().contains(sym)) score += 3.5
                if (movie.overview.lowercase().contains(sym)) score += 1.8
                if (movie.director?.lowercase()?.contains(sym) == true) score += 2.5
            }

            // Surpise boost for Hidden Gems to guarantee catalog diversity (Part 1 audit balancing)
            if (movie.isHiddenGem) {
                score += 3.0
            }

            // Dynamic short-term cooldown penalty to block repeats completely
            if (movie.id in recentPenaltyIds) {
                score -= 100.0
            }

            // Dynamic long-term frequency cooldown penalty to prevent concentration
            val totalPrescribedCount = recommendedCountMap[movie.id] ?: 0
            if (totalPrescribedCount > 0) {
                score -= totalPrescribedCount * 8.0 // penalize heavily if recurrently chosen in past saved prescriptions
            }

            // Fine continuous noise to ensure fresh, randomized catalog rotation on subsequent submits
            score += Math.random() * 2.5

            movie to score
        }.sortedByDescending { it.second }

        // Take the top 8 scored movies (all being excellent matches of symptoms and strictly NOT on cooldown)
        val candidatePool = scoredMovies.take(8)
        
        // Shuffle the pool and take the top 3 as the primary prescriptions to maximize diversity dynamically
        val primaryPrescribed = candidatePool.shuffled().take(3)
        val primaryIds = primaryPrescribed.map { it.first.id }.toSet()

        // Distribute remaining scored items to Alternatives list (taking 6 items)
        val alternatives = scoredMovies
            .map { it.first.id }
            .filter { it !in primaryIds }
            .take(6)

        val matches = primaryPrescribed.map { (movie, _) ->
            val reason = when {
                isStressed && movie.id == 129 -> "Spirited Away: An immersive journey of whimsical transport. Its peaceful landscapes, slow-paced visual magic, and calming orchestral score will serve as a sanctuary for your nervous system."
                isStressed && movie.id == 120467 -> "The Grand Budapest Hotel: Resplendent color palettes, exact symmetrical framing, and rapid, humorous dry wit that will extract your thoughts from external worries into Wes Anderson's cozy, meticulous playbox."
                isStressed && movie.id == 502033 -> "Sound of Metal: Captures a beautiful transition into peaceful silence, helping slow down sensory overload and restore absolute inner presence."
                isSad && movie.id == 38 -> "Eternal Sunshine of the Spotless Mind: A therapeutic voyage through grief. It honors the painful beauty of memories and serves as a delicate companion showing that even broken hearts hold warm light."
                isSad && movie.id == 502033 -> "Sound of Metal: A breathtaking journey about adapting to silence and accepting the quiet inside you. It teaches that loss can be the prologue to deep inner peace."
                isSad && movie.id == 531428 -> "Portrait of a Lady on Fire: A sublime tragedy exploring holding onto a temporary artistic love in memories. It is healing and profoundly beautiful."
                isExistential && movie.id == 157336 -> "Interstellar: An epic space pilgrimage that bends space, time, and gravity. It restores cosmic wonder and proves that love is the only force capable of transcending dimensions."
                isExistential && movie.id == 245801 -> "Coherence: A brilliant microscopic sci-fi riddle. It will completely engage your mind in parallel dimensions and dinner party mysteries, breaking any boredom instantly."
                isExistential && movie.id == 14337 -> "Primer: A highly complex time-travel construct. It challenges your brain structure, pulling you from lethargy into intensive focus."
                movie.isHiddenGem -> "SURFACED HIDDEN GEM: ${movie.title} (${movie.releaseYear}) is curated here as a highly textured aesthetic remedy. Its rare narrative and creative cinematography will challenge traditional cinematic formulas and excite your analytical sight."
                else -> "${movie.title} (${movie.releaseYear}): An absolute visual masterpiece. Its elegant tone, dense thematic layers, and flawless execution offer a comprehensive mental escape and emotional release."
            }
            PharmacyRecommendation(movie.id, reason)
        }

        // Add to session lists
        primaryIds.forEach { sessionRecommendedIds.add(it) }
        if (sessionRecommendedIds.size > 20) {
            sessionRecommendedIds.subList(0, sessionRecommendedIds.size - 20).clear()
        }

        val activeSpectrums = mutableListOf<String>()
        if (isStressed) activeSpectrums.add("M1: Somatic Tension / Burnout")
        if (isSad) activeSpectrums.add("M2: Melancholic Grief / Catharsis")
        if (isExistential) activeSpectrums.add("M3: Existential Interrogation")
        if (isCreativeBlock) activeSpectrums.add("M4: Artistic Exhaustion")
        if (isThrillNeeded) activeSpectrums.add("M5: Adrenaline Starvation")
        if (isEscapeNeeded) activeSpectrums.add("M6: Spiritual Wanderlust")

        val diagnosisStr = buildString {
            append("Upon examining your spiritual chemistry, I observe ")
            if (activeSpectrums.isEmpty()) {
                append("a delicate doorway between moods. I prescribe films of sheer excellence and artistic depth that challenge standard formulaic paths, reviving your love for pure, unadulterated storytelling.")
            } else {
                append("a complex composite frequency: ${activeSpectrums.joinToString(" intersected with ")}. ")
                
                if (isStressed) {
                    append("I feel the high-voltage noise of external timelines grinding your cognitive peace. Your nervous system is overtaxed, begging for symmetry, visual order, and whimsical relief. ")
                }
                if (isSad) {
                    append("There is a heavy, sacred moisture of weeping or unspoken grief residing in your heart. We must not subvert this shadow; we of the cinema sanctuary must hold you gracefully in cathartic, resonant waters. ")
                }
                if (isExistential) {
                    append("You are navigating a cold pocket of existential fog where the routine of life has lost its cosmic luster. Your spirit demands vast horizons, spatial wonder, and philosophical puzzles that restore the magnificent scale of your smallness. ")
                }
                if (isCreativeBlock) {
                    append("An imaginative block has locked your creative fires. You require textured, passionate art, striking score work, and characters who consume themselves with raw, obsessive focus to reignite your aesthetic spark. ")
                }
                if (isThrillNeeded) {
                    append("Routine has suffocated your sensory focus. You are starving for cinematic adrenaline, sharp puzzles, and tension-filled pacing that pulls your focus tightly into the absolute present. ")
                }
                if (isEscapeNeeded) {
                    append("You suffer from a cosmic homesickness, a desire to travel past earthly confines and step into highly cinematic, hand-framed realities of deep fantasy and interstellar beauty.")
                }
            }
            append("\n\nTo soothe this composite chemistry, I have formulated the following targeted prescription.")
        }

        return PharmacyDiagnosis(
            diagnosis = diagnosisStr,
            recommendations = matches,
            alternatives = alternatives
        )
    }


    // --- AI Chat Assistant Engine ---
    suspend fun getChatResponse(
        history: List<ChatMessage>,
        query: String,
        userProfile: UserProfileItem? = null,
        watchlist: List<WatchlistItem> = emptyList(),
        favorites: List<FavoriteMovieItem> = emptyList(),
        watchedHistory: List<WatchedMovieItem> = emptyList()
    ): String = withContext(Dispatchers.IO) {
        if (!isGeminiKeyAvailable()) {
            return@withContext simulateChatResponse(query, userProfile, watchlist, favorites)
        }

        val contextStrings = buildString {
            if (userProfile != null) {
                append("- Active Cine-Soul Archetype: ${userProfile.activeArchetype}\n")
                if (userProfile.selectedGenresString.isNotEmpty()) {
                    append("- Preferred Genres (from onboarding): ${userProfile.selectedGenresString}\n")
                }
            }
            if (favorites.isNotEmpty()) {
                append("- Favorited Masterpieces: ${favorites.joinToString { it.title }}\n")
            }
            if (watchlist.isNotEmpty()) {
                append("- Current Watchlist: ${watchlist.joinToString { it.title }}\n")
            }
            if (watchedHistory.isNotEmpty()) {
                append("- Watched History & User Ratings:\n")
                watchedHistory.forEach {
                    append("  * '${it.title}' - Rated ${it.userRating}/10")
                    if (!it.personalNotes.isNullOrBlank()) {
                        append(" (Personal Notes: \"${it.personalNotes}\")")
                    }
                    append("\n")
                }
            }
        }

        val systemPrompt = """
            You are the Film Oracle, an incredibly smart, prestigious personal movie assistant. Provide movie recommendations that are deeply personalized, conversational, and highly educated on films.
            Do not make generic recommendations. Focus on prestigious cinema, hidden gems, and meaningful films.
            Briefly describe each recommendation, stating Title, Release Year, Genre, and most importantly: Why you are recommending it tonight based on their query or profile.
            Be visual, empathetic, and culturally literate.
            
            Here is the user's live clinical cinematic profile (Room DB context). ALWAYS reference their profile context (favorites, watchlist, archetypes, or ratings) if it helps you answer their questions in a personalized, thoughtful way:
            $contextStrings
            
            You have deep access to all of world cinema, prestigious film festivals, and obscure gems, so you are free to suggest any masterpiece. However, here are some excellent curated items from our clinic's local database that you can also recommend if appropriate:
            ${CuratedMovies.list.joinToString("\n") { "- '${it.title}' (${it.releaseYear}) - Genres: ${it.genres.joinToString()} | Synopsis: ${it.overview}" }}
        """.trimIndent()

        val contents = history.map {
            GeminiContent(
                role = if (it.isUser) "user" else "model",
                parts = listOf(GeminiPart(text = it.text))
            )
        } + GeminiContent(
            role = "user",
            parts = listOf(GeminiPart(text = query))
        )

        try {
            val request = GeminiRequest(
                contents = contents,
                systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt))),
                generationConfig = GeminiGenerationConfig(temperature = 0.7f)
            )
            val response = GeminiApiClient.service.generateContent(geminiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "My scrying glass is clear, but I found no words. Let's try again."
        } catch (e: Exception) {
            Log.e("OracleRepository", "Gemini chat failed, falling back to simulated chat response", e)
            simulateChatResponse(query, userProfile, watchlist, favorites)
        }
    }

    private fun simulateChatResponse(
        query: String,
        userProfile: UserProfileItem? = null,
        watchlist: List<WatchlistItem> = emptyList(),
        favorites: List<FavoriteMovieItem> = emptyList()
    ): String {
        val q = query.lowercase()
        val favStr = if (favorites.isNotEmpty()) "Since you favorited **${favorites.first().title}**, I highly recommend similar masterpieces. " else ""
        return when {
            q.contains("interstellar") || q.contains("space") || q.contains("sci-fi") || q.contains("scifi") || q.contains("cosmic") -> {
                "Ah, you speak of cosmic wonders and interstellar dreams! ${favStr}If you adore the immense scale, I highly recommend finding:\n\n" +
                "**Blade Runner 2049 (2017)** — A masterpiece of architectural cinema and deep neon shadows. It explores memory, synthetic souls, and loneliness under a gorgeous synth. \n" +
                "**Coherence (2013)** — A brilliant, low-budget puzzle where dinner party companions discover their home overlaps parallel dimensions. It will keep your mind racing.\n\n" +
                "Would you like details on these, or would you like to explore horror next?"
            }
            q.contains("horror") || q.contains("scary") || q.contains("unsettling") || q.contains("dread") -> {
                "The shadows are calling! ${favStr}For psychological horror of exquisite texture, I prescribe:\n\n" +
                "**Hereditary (2018)** — Ari Aster’s masterwork on grief and generational trauma. Toni Collette gives an unmatched, bone-chilling performance as family skeletons surface.\n" +
                "**The Thing (1982)** — John Carpenter's claustrophobic masterpiece of trust and grotesque infections in the Antarctic silence. The practical effects remain peerless.\n\n" +
                "Each serves as premium horror medicine. Shall I add any to your Watchlist?"
            }
            favorites.isNotEmpty() && (q.contains("favorite") || q.contains("more like") || q.contains("similar")) -> {
                val favoriteTitle = favorites.first().title
                "I note your adoration for **$favoriteTitle**. For another unforgettable cinematic remedy of similar calibre, I recommend discovering **Parasite (2019)** — a razor-sharp, genre-defying masterpiece that shifts from a dark comedy to a wild, chilling suspense piece. Or look up **Portrait of a Lady on Fire (2019)** if you cherish intense, beautifully filmed poetic connection."
            }
            else -> {
                val welcomeStr = if (userProfile != null) "Greetings, carrier of ${userProfile.activeArchetype} archetype! " else "Greetings! "
                welcomeStr + "I have analyzed your cinematic aura. For a truly unforgettable experience tonight, I recommend discovering **Parasite (2019)** — a razor-sharp, genre-defying thriller about class divide that shifts from a dark comedy to a wild, chilling suspense piece. Or if you want a beautiful French masterpiece, look up **Portrait of a Lady on Fire (2019)**. \n\n" +
                "Tell me more about your specific mood, favorite directors, or what you feel like watching!"
            }
        }
    }
}

// Data models representing core business returns
data class PharmacyDiagnosis(
    val diagnosis: String,
    val recommendations: List<PharmacyRecommendation>,
    val alternatives: List<Int> = emptyList()
)

data class PharmacyRecommendation(
    val tmdbId: Int,
    val reason: String
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
