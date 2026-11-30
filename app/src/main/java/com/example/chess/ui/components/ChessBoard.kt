package com.example.chess.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ui.theme.*

@Composable fun ChessBoard(pieces:Map<String,String>,selectedSquare:String?,legalTargets:Set<String>,flipped:Boolean,onSquareClick:(String)->Unit,modifier:Modifier=Modifier){
 val fs=if(flipped)"hgfedcba" else "abcdefgh"; val rs=if(flipped)"12345678" else "87654321"
 Column(modifier.fillMaxWidth().aspectRatio(1f).padding(2.dp)){rs.forEachIndexed{ri,r->Row(Modifier.weight(1f)){fs.forEachIndexed{fi,f->val sq="$f$r";val light=("abcdefgh".indexOf(f)+"87654321".indexOf(r))%2==0;val bg=when{selectedSquare==sq->BoardSelected;sq in legalTargets->BoardTarget;light->BoardLightSquare;else->BoardDarkSquare}
 Box(Modifier.weight(1f).fillMaxHeight().background(bg).clickable{onSquareClick(sq)},contentAlignment=Alignment.Center){val p=pieces[sq];if(p!=null)Text(symbol(p),fontSize=34.sp,fontWeight=FontWeight.Normal,color=if(p.startsWith("WHITE_"))Color(0xFFFFFEF7)else Color(0xFF252329)) else if(sq in legalTargets) Box(Modifier.fillMaxWidth(.2f).aspectRatio(1f).background(Color(0x88000000),CircleShape));if(fi==0)Text(r.toString(),Modifier.align(Alignment.TopStart).padding(2.dp),fontSize=9.sp);if(ri==7)Text(f.toString(),Modifier.align(Alignment.BottomEnd).padding(2.dp),fontSize=9.sp)}
 }}}}
private fun symbol(p:String)=when(p){"WHITE_KING"->"♔";"WHITE_QUEEN"->"♕";"WHITE_ROOK"->"♖";"WHITE_BISHOP"->"♗";"WHITE_KNIGHT"->"♘";"WHITE_PAWN"->"♙";"BLACK_KING"->"♚";"BLACK_QUEEN"->"♛";"BLACK_ROOK"->"♜";"BLACK_BISHOP"->"♝";"BLACK_KNIGHT"->"♞";"BLACK_PAWN"->"♟";else->""}
