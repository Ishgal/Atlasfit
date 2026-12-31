package com.atlasfit.app.data.ai

import com.atlasfit.app.BuildConfig
import com.atlasfit.app.data.local.entity.MedicalConditionEntity
import com.atlasfit.app.data.local.entity.GroceryItemEntity
import com.atlasfit.app.data.local.entity.UserProfileEntity
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.HttpException
import java.io.IOException
import java.util.concurrent.TimeUnit

class GeminiRepository {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val api: GeminiApi

    init {
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .callTimeout(130, TimeUnit.SECONDS)
            .build()
        api = Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApi::class.java)
    }

    suspend fun generatePlan(
        profile: UserProfileEntity,
        conditions: List<MedicalConditionEntity>,
        inventory: List<GroceryItemEntity>,
    ): AiPlan {
        val key = BuildConfig.GEMINI_API_KEY
        require(key.isNotBlank()) { "GEMINI_API_KEY no está configurada en local.properties." }

        val conditionText = conditions.joinToString(", ") {
            "${it.name}${it.notes?.let { note -> " ($note)" }.orEmpty()}"
        }.ifBlank { "Ninguna condición registrada." }
        val target = profile.targetWeightKg?.let { "$it kg" } ?: "No informado; evalúa un objetivo seguro."
        val available = inventory.filter { it.available }.joinToString(", ") {
            "${it.name}: ${it.quantity} ${it.unit}"
        }.ifBlank { "Sin artículos disponibles." }
        val prompt = """
            Actúa como entrenador de fitness y nutrición. Usa datos generales, no diagnóstico.
            Perfil:
            - Edad: ${profile.age}
            - Altura: ${profile.heightCm} cm
            - Peso: ${profile.weightKg} kg
            - Peso objetivo: $target
            - Condiciones: $conditionText
            - Mercado disponible por 15 días: $available

            Genera JSON válido, sin markdown, con:
            {
              "goalEvaluation": "evaluación breve del objetivo",
              "workoutGym": [{"name":"", "muscleGroup":"", "equipment":"", "instructions":"", "sets":3, "reps":"8-12", "restSeconds":60}],
              "workoutHome": [{"name":"", "muscleGroup":"", "equipment":"", "instructions":"", "sets":3, "reps":"8-12", "restSeconds":60}],
              "diet": [{"mealType":"Desayuno", "name":"", "notes":""}],
              "warnings": ["advertencias médicas"]
            }

            Reglas:
            - 4 ejercicios gym y 4 ejercicios casa.
            - Dieta con desayuno, almuerzo, merienda y cena.
            - Usa principalmente los artículos disponibles del mercado.
            - Respeta cantidades disponibles; no inventes productos que no estén disponibles.
            - Ajusta ejercicio/dieta a condiciones médicas.
            - Cardiovascular: evita esfuerzo máximo y recomienda autorización médica.
            - Diabetes/resistencia a insulina: prioriza carbohidratos complejos, fibra y control de porciones.
            - No cambies dosis de medicinas.
            - No diagnostiques.
            - Si hay dolor en pecho, mareo o falta de aire, detenerse y buscar atención.
            - Usa español.
        """.trimIndent()

        val response = generateWithRetry(key, prompt)
        val text = response.candidates
            ?.firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?.trim()
            ?.removePrefix("```json")
            ?.removePrefix("```")
            ?.removeSuffix("```")
            ?.trim()
            ?: throw IllegalStateException("Gemini no devolvió texto.")

        return parsePlan(text)
    }

    fun parsePlan(json: String): AiPlan {
        val adapter = moshi.adapter(AiPlan::class.java)
        return adapter.fromJson(json)
            ?: throw IllegalStateException("Gemini devolvió JSON inválido.")
    }

    fun toJson(plan: AiPlan): String =
        moshi.adapter(AiPlan::class.java).toJson(plan)

    private suspend fun generateWithRetry(key: String, prompt: String): GeminiResponse {
        repeat(2) { attempt ->
            try {
                return api.generate(
                    model = "gemini-3.5-flash",
                    apiKey = key,
                    request = GeminiRequest(
                        contents = listOf(GeminiContent(listOf(GeminiPart(prompt)))),
                        generationConfig = GeminiGenerationConfig(),
                    ),
                )
            } catch (error: HttpException) {
                if (error.code() != 503 || attempt == 1) throw error
            } catch (error: IOException) {
                if (attempt == 1) throw error
            }
        }
        throw IllegalStateException("Gemini no respondió.")
    }
}
