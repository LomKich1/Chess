package com.example.chess.ui

import android.app.Application
import android.os.SystemClock
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.chess.data.*
import com.example.chess.domain.BotDifficulty
import com.example.chess.engine.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ChessViewModel(app: Application) : AndroidViewModel(app) {
    private val settings = SettingsRepository(app)
    private var repo = ChessRepository()
    private var engine: BotEngine = FallbackBotEngine()
    private val _state = MutableStateFlow(ChessUiState(flipped=settings.flipped, difficulty=settings.difficulty))
    val state: StateFlow<ChessUiState> = _state
    private var botJob: Job? = null
    private var clockJob: Job? = null
    private var gameId = 0
    private var whiteMs = 600_000L
    private var blackMs = 600_000L
    private var lastTick = SystemClock.elapsedRealtime()
    private var started = false
    private var moveCounter = 0

    init { initialize() }
    fun initialize() {
        if (started) return
        started=true
        viewModelScope.launch {
            engine=BotEngineFactory.create()
            _state.value=_state.value.copy(engineName=engine.displayName)
            refresh(); startClock()
        }
    }
    private fun snapshot(): Map<String,String> = buildMap { for (r in 1..8) for (f in 'a'..'h') { val s="$f$r"; val p=repo.pieceAt(s); if (p!="NONE") put(s,p) } }
    fun refresh() {
        val result=repo.result()
        _state.value=_state.value.copy(fen=repo.fen, board=snapshot(), selectedSquare=null, legalTargets=emptySet(), gameResult=result,
            statusText=when(result){GameResult.PLAYING->if(repo.isWhiteToMove) "Ваш ход" else "Ход соперника"; GameResult.WHITE_WINS->"Победа белых"; GameResult.BLACK_WINS->"Победа чёрных"; GameResult.DRAW->"Ничья"})
        if(result!=GameResult.PLAYING) stopClock()
        else if(!repo.isWhiteToMove) scheduleBot()
    }
    fun onSquareTap(square: String) {
        val s=square.lowercase(); val st=_state.value
        if(st.gameResult!=GameResult.PLAYING || st.isThinking || !repo.isWhiteToMove) return
        val selected=st.selectedSquare
        if(selected==null) {
            if(!repo.pieceAt(s).startsWith("WHITE_")) return
            _state.value=st.copy(selectedSquare=s, legalTargets=repo.legalMovesFrom(s).map{it.to}.toSet()); return
        }
        val candidates=repo.legalMoves().filter{it.from==selected && it.to==s}
        if(candidates.isEmpty()) {
            if(repo.pieceAt(s).startsWith("WHITE_")) { _state.value=st.copy(selectedSquare=null,legalTargets=emptySet()); onSquareTap(s) }
            else _state.value=st.copy(selectedSquare=null,legalTargets=emptySet())
            return
        }
        if(candidates.any{it.promotion!=null}) { _state.value=st.copy(promotionPending=true,promotionFrom=selected,promotionTo=s); return }
        playHuman(candidates.first().uci)
    }
    fun choosePromotion(c: Char) {
        val st=_state.value; val m=repo.legalMoves().firstOrNull{it.from==st.promotionFrom && it.to==st.promotionTo && it.promotion==c}
        _state.value=st.copy(promotionPending=false,promotionFrom=null,promotionTo=null)
        m?.let{playHuman(it.uci)}
    }
    fun dismissPromotion() { _state.value=_state.value.copy(promotionPending=false,promotionFrom=null,promotionTo=null) }
    private fun applyMove(uci:String):Boolean {
        if(!repo.makeMove(uci)) return false
        _state.value=_state.value.copy(lastMove=LastMove(uci.substring(0,2),uci.substring(2,4),++moveCounter))
        return true
    }
    private fun playHuman(uci:String) { if(applyMove(uci)) refresh() }
    private fun scheduleBot() {
        if(botJob?.isActive==true || repo.isWhiteToMove || repo.result()!=GameResult.PLAYING) return
        val id=gameId; val fen=repo.fen; val legal=repo.legalMoves().map{it.uci}
        _state.value=_state.value.copy(isThinking=true,statusText="Соперник думает…")
        botJob=viewModelScope.launch {
            try {
                val move=withContext(Dispatchers.IO){ engine.bestMove(fen,legal,_state.value.difficulty) }
                if(id!=gameId) return@launch
                (move?.takeIf{it in legal} ?: legal.randomOrNull())?.let{applyMove(it)}
                refresh()
            } catch(t:CancellationException){ throw t }
            catch(t:Throwable){ Log.e("ChessViewModel","Bot failed",t); runCatching{engine.close()}; engine=FallbackBotEngine(); _state.value=_state.value.copy(engineName=engine.displayName); legal.randomOrNull()?.let{applyMove(it)}; refresh() }
            finally { _state.value=_state.value.copy(isThinking=false) }
        }
    }
    fun undo() { viewModelScope.launch { gameId++; val job=botJob; botJob=null; launch(Dispatchers.IO){runCatching{engine.stop()}}; job?.cancelAndJoin(); repo.undoMoves(if(repo.isWhiteToMove) 2 else 1); _state.value=_state.value.copy(lastMove=null); refresh(); startClock() } }
    fun newGame(fen:String?=null) { viewModelScope.launch { gameId++; val job=botJob; botJob=null; launch(Dispatchers.IO){runCatching{engine.stop()}}; job?.cancelAndJoin(); if(runCatching{repo.reset(fen)}.isFailure) repo.reset(); whiteMs=600_000; blackMs=600_000; lastTick=SystemClock.elapsedRealtime(); _state.value=_state.value.copy(whiteSeconds=600,blackSeconds=600,isThinking=false,lastMove=null); refresh(); startClock() } }
    fun setFlipped(v:Boolean){settings.flipped=v;_state.value=_state.value.copy(flipped=v)}
    fun setDifficulty(v:BotDifficulty){settings.difficulty=v;_state.value=_state.value.copy(difficulty=v)}
    private fun startClock(){ if(clockJob?.isActive==true)return; lastTick=SystemClock.elapsedRealtime(); clockJob=viewModelScope.launch { while(isActive){delay(200);val now=SystemClock.elapsedRealtime();val elapsed=(now-lastTick).coerceAtLeast(0);lastTick=now;if(_state.value.gameResult!=GameResult.PLAYING)continue;if(repo.isWhiteToMove)whiteMs=(whiteMs-elapsed).coerceAtLeast(0) else blackMs=(blackMs-elapsed).coerceAtLeast(0);if(whiteMs==0L||blackMs==0L){gameId++;botJob?.cancel();_state.value=_state.value.copy(gameResult=if(whiteMs==0L)GameResult.BLACK_WINS else GameResult.WHITE_WINS,statusText="Время вышло");stopClock()};_state.value=_state.value.copy(whiteSeconds=whiteMs/1000,blackSeconds=blackMs/1000)} } }
    private fun stopClock(){clockJob?.cancel();clockJob=null}
    override fun onCleared(){gameId++;botJob?.cancel();stopClock();runCatching{engine.stop()};runCatching{engine.close()};super.onCleared()}
    companion object { fun factory(app:Application):ViewModelProvider.Factory=object:ViewModelProvider.Factory { @Suppress("UNCHECKED_CAST") override fun <T:ViewModel> create(c:Class<T>):T { if(c.isAssignableFrom(ChessViewModel::class.java))return ChessViewModel(app) as T; error("Unknown ViewModel") } } }
}
