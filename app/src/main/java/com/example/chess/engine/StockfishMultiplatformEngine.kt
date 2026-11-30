package com.example.chess.engine

import com.example.chess.domain.BotDifficulty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/*
 * Adapter boundary for fr.axl-lvy:stockfish-multiplatform.
 * The library's published README documents getStockfish(), setPosition(fen),
 * search(depth), bestMove, stop() and close(). The package/facade name is not
 * exposed consistently in its README, so this adapter resolves the facade
 * reflectively. If resolution fails, BotEngineFactory selects the fallback.
 */
class StockfishMultiplatformEngine : StockfishEngine {
    private var delegate: Any? = null
    private var setPositionMethod: java.lang.reflect.Method? = null
    private var searchMethod: java.lang.reflect.Method? = null
    private var stopMethod: java.lang.reflect.Method? = null
    private var closeMethod: java.lang.reflect.Method? = null
    override val displayName = "Stockfish 18"
    override val isAvailable get() = delegate != null

    override suspend fun initialize() = withContext(Dispatchers.IO) {
        val loader = Thread.currentThread().contextClassLoader
        val candidates = listOf("fr.axl.stockfish.StockfishKt", "fr.axl.stockfish.StockfishMultiplatformKt", "fr.axl.stockfish.MainKt")
        var instance: Any? = null
        for (name in candidates) {
            val clazz = runCatching { loader.loadClass(name) }.getOrNull() ?: continue
            val factory = clazz.methods.firstOrNull { it.name == "getStockfish" } ?: continue
            instance = if (factory.parameterCount == 0) factory.invoke(null) else null
            if (instance != null) break
        }
        requireNotNull(instance) { "Stockfish factory was not found" }
        delegate = instance
        val type = instance.javaClass
        setPositionMethod = type.methods.firstOrNull { it.name == "setPosition" && it.parameterCount >= 1 }
        searchMethod = type.methods.firstOrNull { it.name == "search" && it.parameterCount >= 1 }
        stopMethod = type.methods.firstOrNull { it.name == "stop" }
        closeMethod = type.methods.firstOrNull { it.name == "close" }
        require(setPositionMethod != null && searchMethod != null) { "Stockfish API methods were not found" }
    }

    override suspend fun bestMove(fen: String, legalMoves: List<String>, difficulty: BotDifficulty): String? = withContext(Dispatchers.IO) {
        val obj = delegate ?: return@withContext null
        val set = setPositionMethod ?: return@withContext null
        val search = searchMethod ?: return@withContext null
        // The reflection adapter is intentionally fail-closed: named-argument Kotlin APIs
        // may compile to different JVM signatures. Factory then chooses the legal fallback.
        try {
            if (set.parameterCount == 1) set.invoke(obj, fen) else error("Unsupported setPosition signature")
            val result = if (search.parameterCount == 1) search.invoke(obj, difficulty.stockfishDepth) else error("Unsupported search signature")
            val best = result?.javaClass?.methods?.firstOrNull { it.name == "getBestMove" }?.invoke(result)?.toString()
            best?.lowercase()?.takeIf { it in legalMoves }
        } catch (t: Throwable) { throw IllegalStateException("Stockfish invocation failed", t) }
    }
    override fun stop() { runCatching { stopMethod?.invoke(delegate) } }
    override fun close() { runCatching { closeMethod?.invoke(delegate) }; delegate=null }
}
