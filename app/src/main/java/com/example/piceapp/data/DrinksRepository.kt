package com.example.piceapp.data

import com.example.piceapp.model.CategoryType
import com.example.piceapp.model.Drink
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class DrinksRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val col get() = db.collection("drinks")

    fun drinksBy(category: CategoryType): Flow<Result<List<Drink>>> = callbackFlow {
        val listener = col
            .whereEqualTo("category", category.name) // "SOKOVI", "PIVA", "VINA", "ALKOHOLNA"
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(Result.failure(err))
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { d ->
                    val name = d.getString("name") ?: return@mapNotNull null
                    val volume = d.getString("volume") ?: ""
                    val price = (d.getDouble("priceEur") ?: d.getLong("priceEur")?.toDouble() ?: 0.0)
                    Drink(
                        id = d.id,
                        name = name,
                        volume = volume,
                        priceEur = price
                    )
                }.orEmpty()
                trySend(Result.success(list))
            }
        awaitClose { listener.remove() }
    }
    suspend fun addDrink(category: CategoryType, name: String, volume: String, priceEur: Double): Result<Unit> = try {
        val data = hashMapOf(
            "name" to name,
            "volume" to volume,
            "priceEur" to priceEur,
            "category" to category.name
        )
        col.add(data).await()
        Result.success(Unit)
    } catch (t: Throwable) {
        Result.failure(t)
    }

}
