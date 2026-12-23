package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.engine.ChessEngine
import com.example.engine.ChessState
import com.example.engine.PieceColor
import com.example.engine.PieceType
import com.example.i18n.LocalizedStrings
import com.example.model.BoardTheme
import com.example.model.MoveArrow
import com.example.model.MoveBadge
import com.example.ui.theme.SuggestionArrowColor
import com.example.ui.theme.ThreatArrowColor
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun InteractiveChessBoard(
    state: ChessState,
    boardTheme: BoardTheme,
    flipped: Boolean,
    selectedSquare: Int?,
    legalTargets: Set<Int>,
    lastMove: Pair<Int, Int>?,
    moveBadge: Pair<Int, MoveBadge>?,
    showMoveBadge: Boolean,
    arrows: List<MoveArrow>,
    onSquareTap: (Int) -> Unit,
    onPieceDragMove: (from: Int, to: Int) -> Unit = { _, _ -> },
    playerColor: PieceColor = state.sideToMove,
    canInteract: Boolean = true,
    modifier: Modifier = Modifier
) {
    val lightSq = Color(boardTheme.lightSquareHex)
    val darkSq = Color(boardTheme.darkSquareHex)
    val lastLight = Color(boardTheme.lastMoveLightHex)
    val lastDark = Color(boardTheme.lastMoveDarkHex)
    val borderCol = Color(boardTheme.borderHex)
    val checkKingSq = if (ChessEngine.isInCheck(state, state.sideToMove)) ChessEngine.findKing(state.board, state.sideToMove) else -1

    // Drag-and-drop visual state
    var draggingFromSq by remember { mutableIntStateOf(-1) }
    var dragFingerOffset by remember { mutableStateOf(Offset.Zero) }
    var dragHoverSq by remember { mutableIntStateOf(-1) }
    var dragLegalTargets by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var isDragActive by remember { mutableStateOf(false) }

    val currentState by rememberUpdatedState(state)
    val currentFlipped by rememberUpdatedState(flipped)
    val currentPlayerColor by rememberUpdatedState(playerColor)
    val currentCanInteract by rememberUpdatedState(canInteract)
    val currentOnSquareTap by rememberUpdatedState(onSquareTap)
    val currentOnPieceDragMove by rememberUpdatedState(onPieceDragMove)

    val activeLegalTargets = if (draggingFromSq != -1) dragLegalTargets else legalTargets
    val activeSelectedSq = if (draggingFromSq != -1) draggingFromSq else selectedSquare

    fun offsetToSquare(offset: Offset, boardSize: Float, isFlipped: Boolean): Int {
        if (offset.x < 0f || offset.y < 0f || offset.x >= boardSize || offset.y >= boardSize) return -1
        val cell = boardSize / 8f
        val vc = (offset.x / cell).toInt().coerceIn(0, 7)
        val vr = (offset.y / cell).toInt().coerceIn(0, 7)
        return ChessEngine.indexOf(if (isFlipped) 7 - vr else vr, if (isFlipped) 7 - vc else vc)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("chess_board")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .border(2.5.dp, borderCol, RoundedCornerShape(10.dp))
                .pointerInput(Unit) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val boardSize = size.width.toFloat()
                        val st = currentState
                        val fl = currentFlipped
                        val downSq = offsetToSquare(down.position, boardSize, fl)
                        val canLift = currentCanInteract &&
                            downSq in 0..63 &&
                            st.sideToMove == currentPlayerColor &&
                            st.board[downSq] != 0 &&
                            st.colorAt(downSq) == currentPlayerColor

                        if (canLift) {
                            val movesFromDown = ChessEngine.legalMovesFrom(st, downSq).map { it.to }.toSet()
                            draggingFromSq = downSq
                            dragFingerOffset = down.position
                            dragHoverSq = downSq
                            dragLegalTargets = movesFromDown
                            isDragActive = false
                        }

                        val startPos = down.position
                        var movedBeyondSlop = false
                        var lastPos = down.position

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            lastPos = change.position
                            if (canLift) {
                                val dist = hypot((change.position.x - startPos.x).toDouble(), (change.position.y - startPos.y).toDouble())
                                if (dist > touchSlop) {
                                    movedBeyondSlop = true
                                    isDragActive = true
                                }
                                dragFingerOffset = change.position
                                dragHoverSq = offsetToSquare(change.position, boardSize, fl)
                                change.consume()
                            }
                            if (!change.pressed) break
                        }

                        val dropSq = offsetToSquare(lastPos, boardSize, fl)
                        val legalSet = dragLegalTargets

                        if (canLift) {
                            draggingFromSq = -1
                            dragHoverSq = -1
                            dragLegalTargets = emptySet()
                            isDragActive = false
                            if (!movedBeyondSlop) {
                                // Short press / tap -> keep tap-to-move intact
                                currentOnSquareTap(downSq)
                            } else if (dropSq in legalSet) {
                                // Legal drag drop -> execute move immediately
                                currentOnPieceDragMove(downSq, dropSq)
                            }
                            // Illegal drag drop -> snaps back to origin square; player's turn stays active!
                        } else if (downSq in 0..63 && dropSq == downSq) {
                            currentOnSquareTap(downSq)
                        }
                    }
                }
        ) {
            val cell = size.width / 8f
            for (vr in 0..7) {
                for (vc in 0..7) {
                    val row = if (flipped) 7 - vr else vr
                    val col = if (flipped) 7 - vc else vc
                    val sq = ChessEngine.indexOf(row, col)
                    val isLight = (row + col) % 2 == 0
                    val isLast = lastMove != null && (sq == lastMove.first || sq == lastMove.second)
                    val baseColor = when {
                        isLast && isLight -> lastLight
                        isLast && !isLight -> lastDark
                        isLight -> lightSq
                        else -> darkSq
                    }
                    val topLeft = Offset(vc * cell, vr * cell)
                    drawRect(baseColor, topLeft, Size(cell, cell))
                    if (activeSelectedSq == sq) drawRect(Color(0x6638BDF8), topLeft, Size(cell, cell))
                    if (draggingFromSq != -1 && dragHoverSq == sq) {
                        val hoverTint = if (sq in activeLegalTargets) Color(0x554ADE80) else Color(0x44FFFFFF)
                        drawRect(hoverTint, topLeft, Size(cell, cell))
                        drawRect(Color(0xAAFFFFFF), topLeft, Size(cell, cell), style = Stroke(cell * 0.06f))
                    }
                    if (checkKingSq == sq) {
                        drawRect(
                            Brush.radialGradient(listOf(Color(0xDDFF2E2E), Color(0x00FF2E2E)), Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f), cell * 0.65f),
                            topLeft, Size(cell, cell)
                        )
                    }
                    val coordColor = if (isLight) darkSq else lightSq
                    if (vc == 0) {
                        drawContext.canvas.nativeCanvas.drawText("${'8' - row}", topLeft.x + cell * 0.08f, topLeft.y + cell * 0.25f,
                            android.graphics.Paint().apply {
                                color = android.graphics.Color.argb(210, (coordColor.red * 255).toInt(), (coordColor.green * 255).toInt(), (coordColor.blue * 255).toInt())
                                textSize = cell * 0.21f; isFakeBoldText = true; isAntiAlias = true
                            })
                    }
                    if (vr == 7) {
                        drawContext.canvas.nativeCanvas.drawText("${'a' + col}", topLeft.x + cell * 0.78f, topLeft.y + cell * 0.92f,
                            android.graphics.Paint().apply {
                                color = android.graphics.Color.argb(210, (coordColor.red * 255).toInt(), (coordColor.green * 255).toInt(), (coordColor.blue * 255).toInt())
                                textSize = cell * 0.21f; isFakeBoldText = true; isAntiAlias = true
                            })
                    }
                }
            }

            // Draw stationary pieces (leave origin empty/ghosted if actively lifted/dragged)
            for (sq in 0..63) {
                val piece = state.board[sq]
                if (piece == 0) continue
                if (draggingFromSq == sq) continue
                val vr = if (flipped) 7 - ChessEngine.rowOf(sq) else ChessEngine.rowOf(sq)
                val vc = if (flipped) 7 - ChessEngine.colOf(sq) else ChessEngine.colOf(sq)
                drawChessPiece(PieceType.fromCode(piece) ?: continue, piece > 0, Offset(vc * cell, vr * cell), cell)
            }

            // Legal move hints
            for (target in activeLegalTargets) {
                val vr = if (flipped) 7 - ChessEngine.rowOf(target) else ChessEngine.rowOf(target)
                val vc = if (flipped) 7 - ChessEngine.colOf(target) else ChessEngine.colOf(target)
                val center = Offset((vc + 0.5f) * cell, (vr + 0.5f) * cell)
                if (state.board[target] != 0) drawCircle(Color(0x66000000), cell * 0.42f, center, style = Stroke(cell * 0.08f))
                else drawCircle(Color(0x52000000), cell * 0.16f, center)
            }

            // Suggestion & Threat arrows
            for (arrow in arrows) {
                val start = Offset(((if (flipped) 7 - ChessEngine.colOf(arrow.fromSquare) else ChessEngine.colOf(arrow.fromSquare)) + 0.5f) * cell, ((if (flipped) 7 - ChessEngine.rowOf(arrow.fromSquare) else ChessEngine.rowOf(arrow.fromSquare)) + 0.5f) * cell)
                val end = Offset(((if (flipped) 7 - ChessEngine.colOf(arrow.toSquare) else ChessEngine.colOf(arrow.toSquare)) + 0.5f) * cell, ((if (flipped) 7 - ChessEngine.rowOf(arrow.toSquare) else ChessEngine.rowOf(arrow.toSquare)) + 0.5f) * cell)
                drawBoardArrow(start, end, if (arrow.isThreat) ThreatArrowColor else SuggestionArrowColor, cell)
            }

            // Move quality badge
            if (showMoveBadge && moveBadge != null) {
                val (sq, badge) = moveBadge
                val vr = if (flipped) 7 - ChessEngine.rowOf(sq) else ChessEngine.rowOf(sq)
                val vc = if (flipped) 7 - ChessEngine.colOf(sq) else ChessEngine.colOf(sq)
                val bx = (vc + 0.80f) * cell; val by = (vr + 0.20f) * cell; val radius = cell * 0.23f
                drawCircle(Color.White, radius + cell * 0.025f, Offset(bx, by))
                drawCircle(Color(badge.badgeColorHex), radius, Offset(bx, by))
                if (badge == MoveBadge.BOOK) {
                    val bw = radius * 1.15f; val bh = radius * 0.82f
                    drawPath(Path().apply { moveTo(bx, by - bh * 0.36f); lineTo(bx - bw * 0.48f, by - bh * 0.46f); lineTo(bx - bw * 0.48f, by + bh * 0.38f); lineTo(bx, by + bh * 0.48f); close() }, Color.White)
                    drawPath(Path().apply { moveTo(bx, by - bh * 0.36f); lineTo(bx + bw * 0.48f, by - bh * 0.46f); lineTo(bx + bw * 0.48f, by + bh * 0.38f); lineTo(bx, by + bh * 0.48f); close() }, Color.White)
                    drawLine(Color(badge.badgeColorHex), Offset(bx, by - bh * 0.38f), Offset(bx, by + bh * 0.50f), cell * 0.028f)
                } else {
                    val paint = android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE; textAlign = android.graphics.Paint.Align.CENTER
                        textSize = if (badge.symbol.length >= 2) cell * 0.23f else cell * 0.28f
                        isFakeBoldText = true; isAntiAlias = true
                    }
                    val fm = paint.fontMetrics
                    drawContext.canvas.nativeCanvas.drawText(badge.symbol, bx, by - (fm.ascent + fm.descent) / 2f, paint)
                }
            }
        }

        // Floating enlarged piece overlay drawn ABOVE the board borders so it never clips!
        if (draggingFromSq in 0..63) {
            val draggedCode = state.board[draggingFromSq]
            val draggedType = PieceType.fromCode(draggedCode)
            if (draggedCode != 0 && draggedType != null) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cell = size.width / 8f
                    val liftedScale = if (isDragActive) 1.32f else 1.24f
                    val liftedSize = cell * liftedScale
                    val liftYOffset = if (isDragActive) cell * 0.14f else cell * 0.06f
                    val drawOrigin = Offset(
                        x = dragFingerOffset.x - liftedSize / 2f,
                        y = dragFingerOffset.y - liftedSize / 2f - liftYOffset
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.Black.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(dragFingerOffset.x, dragFingerOffset.y + cell * 0.08f),
                            radius = liftedSize * 0.48f
                        ),
                        radius = liftedSize * 0.48f,
                        center = Offset(dragFingerOffset.x, dragFingerOffset.y + cell * 0.08f)
                    )
                    drawChessPiece(draggedType, draggedCode > 0, drawOrigin, liftedSize)
                }
            }
        }
    }
}

private fun DrawScope.drawBoardArrow(start: Offset, end: Offset, color: Color, cell: Float) {
    val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
    val headLen = cell * 0.36f; val headHalfW = cell * 0.21f
    val shaftEnd = Offset((end.x - cos(angle) * headLen * 0.72f).toFloat(), (end.y - sin(angle) * headLen * 0.72f).toFloat())
    drawLine(color, start, shaftEnd, cell * 0.14f, StrokeCap.Round)
    val left = Offset((end.x - cos(angle) * headLen + cos(angle + PI / 2) * headHalfW).toFloat(), (end.y - sin(angle) * headLen + sin(angle + PI / 2) * headHalfW).toFloat())
    val right = Offset((end.x - cos(angle) * headLen - cos(angle + PI / 2) * headHalfW).toFloat(), (end.y - sin(angle) * headLen - sin(angle + PI / 2) * headHalfW).toFloat())
    drawPath(Path().apply { moveTo(end.x, end.y); lineTo(left.x, left.y); lineTo(right.x, right.y); close() }, color)
}

private fun DrawScope.drawChessPiece(type: PieceType, isWhite: Boolean, origin: Offset, cell: Float) {
    val fill = if (isWhite) Color(0xFFFFFFFF) else Color(0xFF33302D)
    val shade = if (isWhite) Color(0xFFE3E0D8) else Color(0xFF23211F)
    val outerStroke = if (isWhite) Color(0xFF262421) else Color(0xFF141312)
    val innerLine = if (isWhite) Color(0xFF262421) else Color(0xFFD8D5CE)
    val ox = origin.x
    val oy = origin.y
    val scale = cell / 45f

    fun px(x: Float) = ox + x * scale
    fun py(y: Float) = oy + y * scale

    val mainStroke = Stroke(width = 1.55f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val thinStroke = Stroke(width = 1.25f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Subtle grounded contact shadow (Chess.com Neo feel)
    drawOval(
        color = Color.Black.copy(alpha = 0.16f),
        topLeft = Offset(px(9f), py(37.5f)),
        size = Size(27f * scale, 4.4f * scale)
    )

    when (type) {
        PieceType.PAWN -> {
            val body = Path().apply {
                moveTo(px(22.5f), py(9f))
                cubicTo(px(20.29f), py(9f), px(18.5f), py(10.79f), px(18.5f), py(13f))
                cubicTo(px(18.5f), py(13.89f), px(18.79f), py(14.71f), px(19.28f), py(15.38f))
                cubicTo(px(17.33f), py(16.5f), px(16f), py(18.59f), px(16f), py(21f))
                cubicTo(px(16f), py(23.03f), px(16.94f), py(24.84f), px(18.41f), py(26.03f))
                cubicTo(px(15.41f), py(27.09f), px(11f), py(31.58f), px(11f), py(39.5f))
                lineTo(px(34f), py(39.5f))
                cubicTo(px(34f), py(31.58f), px(29.59f), py(27.09f), px(26.59f), py(26.03f))
                cubicTo(px(28.06f), py(24.84f), px(29f), py(23.03f), px(29f), py(21f))
                cubicTo(px(29f), py(18.59f), px(27.67f), py(16.5f), px(25.72f), py(15.38f))
                cubicTo(px(26.21f), py(14.71f), px(26.5f), py(13.89f), px(26.5f), py(13f))
                cubicTo(px(26.5f), py(10.79f), px(24.71f), py(9f), px(22.5f), py(9f))
                close()
            }
            drawPath(body, fill)
            // Soft bottom bevel shade
            val baseBand = Path().apply {
                moveTo(px(11.3f), py(37f))
                lineTo(px(33.7f), py(37f))
                lineTo(px(34f), py(39.5f))
                lineTo(px(11f), py(39.5f))
                close()
            }
            drawPath(baseBand, shade)
            drawPath(body, outerStroke, style = mainStroke)
            if (isWhite) {
                drawLine(innerLine, Offset(px(18.5f), py(26f)), Offset(px(26.5f), py(26f)), 1.2f * scale, StrokeCap.Round)
                drawLine(innerLine, Offset(px(19.3f), py(15.4f)), Offset(px(25.7f), py(15.4f)), 1.1f * scale, StrokeCap.Round)
            } else {
                drawLine(innerLine, Offset(px(18.8f), py(26f)), Offset(px(26.2f), py(26f)), 1.1f * scale, StrokeCap.Round)
                drawLine(innerLine, Offset(px(13.2f), py(36.8f)), Offset(px(31.8f), py(36.8f)), 1.0f * scale, StrokeCap.Round)
            }
        }

        PieceType.ROOK -> {
            val top = Path().apply {
                moveTo(px(9f), py(39f))
                lineTo(px(36f), py(39f))
                lineTo(px(36f), py(36f))
                lineTo(px(9f), py(36f))
                close()
            }
            val base = Path().apply {
                moveTo(px(12f), py(36f))
                lineTo(px(12f), py(32f))
                lineTo(px(33f), py(32f))
                lineTo(px(33f), py(36f))
                close()
            }
            val shaft = Path().apply {
                moveTo(px(14f), py(29.5f))
                lineTo(px(14f), py(16.5f))
                lineTo(px(31f), py(16.5f))
                lineTo(px(31f), py(29.5f))
                close()
            }
            val neck = Path().apply {
                moveTo(px(14f), py(16.5f))
                lineTo(px(11f), py(14f))
                lineTo(px(34f), py(14f))
                lineTo(px(31f), py(16.5f))
                close()
            }
            val crown = Path().apply {
                moveTo(px(11f), py(14f))
                lineTo(px(11f), py(9f))
                lineTo(px(15f), py(9f))
                lineTo(px(15f), py(11f))
                lineTo(px(20f), py(11f))
                lineTo(px(20f), py(9f))
                lineTo(px(25f), py(9f))
                lineTo(px(25f), py(11f))
                lineTo(px(30f), py(11f))
                lineTo(px(30f), py(9f))
                lineTo(px(34f), py(9f))
                lineTo(px(34f), py(14f))
                close()
            }
            val collar = Path().apply {
                moveTo(px(12f), py(32f))
                lineTo(px(14f), py(29.5f))
                lineTo(px(31f), py(29.5f))
                lineTo(px(33f), py(32f))
                close()
            }
            drawPath(shaft, fill)
            drawPath(neck, shade)
            drawPath(crown, fill)
            drawPath(collar, fill)
            drawPath(base, fill)
            drawPath(top, shade)

            drawPath(shaft, outerStroke, style = mainStroke)
            drawPath(neck, outerStroke, style = mainStroke)
            drawPath(crown, outerStroke, style = mainStroke)
            drawPath(collar, outerStroke, style = mainStroke)
            drawPath(base, outerStroke, style = mainStroke)
            drawPath(top, outerStroke, style = mainStroke)

            if (!isWhite) {
                drawLine(innerLine, Offset(px(12f), py(35.5f)), Offset(px(33f), py(35.5f)), 1.05f * scale, StrokeCap.Round)
                drawLine(innerLine, Offset(px(13f), py(31.5f)), Offset(px(32f), py(31.5f)), 1.05f * scale, StrokeCap.Round)
                drawLine(innerLine, Offset(px(14.5f), py(29.2f)), Offset(px(30.5f), py(29.2f)), 1.05f * scale, StrokeCap.Round)
                drawLine(innerLine, Offset(px(14.5f), py(16.7f)), Offset(px(30.5f), py(16.7f)), 1.05f * scale, StrokeCap.Round)
                drawLine(innerLine, Offset(px(11.8f), py(14f)), Offset(px(33.2f), py(14f)), 1.05f * scale, StrokeCap.Round)
            }
        }

        PieceType.KNIGHT -> {
            val head = Path().apply {
                moveTo(px(22f), py(10f))
                cubicTo(px(32.5f), py(11f), px(38.5f), py(18f), px(38f), py(39f))
                lineTo(px(15f), py(39f))
                cubicTo(px(15f), py(30f), px(25f), py(32.5f), px(23f), py(18f))
                close()
            }
            val snout = Path().apply {
                moveTo(px(24f), py(18f))
                cubicTo(px(24.38f), py(20.91f), px(18.45f), py(25.37f), px(16f), py(27f))
                cubicTo(px(13f), py(29f), px(13.18f), py(31.34f), px(11f), py(31f))
                cubicTo(px(9.96f), py(30.06f), px(12.41f), py(27.96f), px(11f), py(28f))
                cubicTo(px(10f), py(28f), px(11.19f), py(29.23f), px(10f), py(30f))
                cubicTo(px(9f), py(30f), px(5.997f), py(31f), px(6f), py(26f))
                cubicTo(px(6f), py(24f), px(12f), py(14f), px(12f), py(14f))
                cubicTo(px(12f), py(14f), px(13.89f), py(12.1f), px(14f), py(10.5f))
                cubicTo(px(13.27f), py(9.51f), px(13.5f), py(8.5f), px(13.5f), py(7.5f))
                cubicTo(px(14.5f), py(6.5f), px(16.5f), py(10f), px(16.5f), py(10f))
                lineTo(px(18.5f), py(10f))
                cubicTo(px(18.5f), py(10f), px(19.28f), py(8.01f), px(21f), py(7f))
                cubicTo(px(22f), py(7f), px(22f), py(10f), px(22f), py(10f))
                close()
            }
            drawPath(head, fill)
            drawPath(snout, fill)
            // Grounded base stripe
            drawLine(shade, Offset(px(15.5f), py(37.6f)), Offset(px(37.5f), py(37.6f)), 2.2f * scale, StrokeCap.Butt)
            drawPath(head, outerStroke, style = mainStroke)
            drawPath(snout, outerStroke, style = mainStroke)
            // Mane accent & ear/eye/nostril
            if (isWhite) {
                drawCircle(outerStroke, 0.85f * scale, Offset(px(9.1f), py(25.4f)))
                val eye = Path().apply {
                    moveTo(px(14.93f), py(15.76f))
                    cubicTo(px(14.37f), py(16.7f), px(14.5f), py(17.75f), px(15.2f), py(18.1f))
                    cubicTo(px(15.9f), py(18.45f), px(16.8f), py(17.95f), px(17.3f), py(17f))
                    cubicTo(px(17.8f), py(16.05f), px(17.6f), py(15f), px(16.9f), py(14.65f))
                    cubicTo(px(16.2f), py(14.3f), px(15.4f), py(14.8f), px(14.93f), py(15.76f))
                    close()
                }
                drawPath(eye, outerStroke)
            } else {
                val mane = Path().apply {
                    moveTo(px(24.55f), py(10.4f))
                    lineTo(px(24.1f), py(11.85f))
                    cubicTo(px(29.8f), py(13.5f), px(35.8f), py(18.7f), px(36f), py(37.5f))
                    lineTo(px(37.4f), py(37.5f))
                    cubicTo(px(37.4f), py(17.8f), px(31.2f), py(12.2f), px(24.55f), py(10.4f))
                    close()
                }
                drawPath(mane, innerLine)
                drawCircle(innerLine, 1.05f * scale, Offset(px(9.2f), py(25.3f)))
                val eye = Path().apply {
                    moveTo(px(14.8f), py(15.7f))
                    cubicTo(px(14.3f), py(16.6f), px(14.5f), py(17.6f), px(15.2f), py(17.95f))
                    cubicTo(px(15.9f), py(18.3f), px(16.8f), py(17.85f), px(17.2f), py(16.95f))
                    cubicTo(px(17.7f), py(16.0f), px(17.5f), py(15.05f), px(16.8f), py(14.7f))
                    cubicTo(px(16.1f), py(14.35f), px(15.3f), py(14.85f), px(14.8f), py(15.7f))
                    close()
                }
                drawPath(eye, innerLine)
            }
        }

        PieceType.BISHOP -> {
            val baseRibbons = Path().apply {
                moveTo(px(9f), py(36f))
                cubicTo(px(12.39f), py(35.03f), px(19.11f), py(36.43f), px(22.5f), py(34f))
                cubicTo(px(25.89f), py(36.43f), px(32.61f), py(35.03f), px(36f), py(36f))
                cubicTo(px(36f), py(36f), px(37.65f), py(36.54f), px(39f), py(38f))
                cubicTo(px(38.32f), py(38.97f), px(37.35f), py(38.99f), px(36f), py(38.5f))
                cubicTo(px(32.61f), py(37.53f), px(25.89f), py(38.96f), px(22.5f), py(37.5f))
                cubicTo(px(19.11f), py(38.96f), px(12.39f), py(37.53f), px(9f), py(38.5f))
                cubicTo(px(7.65f), py(38.99f), px(6.68f), py(38.97f), px(6f), py(38f))
                cubicTo(px(7.35f), py(36.06f), px(9f), py(36f), px(9f), py(36f))
                close()
            }
            val mitre = Path().apply {
                moveTo(px(15f), py(32f))
                cubicTo(px(17.5f), py(34.5f), px(27.5f), py(34.5f), px(30f), py(32f))
                cubicTo(px(30.5f), py(30.5f), px(30f), py(30f), px(30f), py(30f))
                cubicTo(px(30f), py(27.5f), px(27.5f), py(26f), px(27.5f), py(26f))
                cubicTo(px(33f), py(24.5f), px(33.5f), py(14.5f), px(22.5f), py(10.5f))
                cubicTo(px(11.5f), py(14.5f), px(12f), py(24.5f), px(17.5f), py(26f))
                cubicTo(px(17.5f), py(26f), px(15f), py(27.5f), px(15f), py(30f))
                cubicTo(px(15f), py(30f), px(14.5f), py(30.5f), px(15f), py(32f))
                close()
            }
            drawPath(baseRibbons, fill)
            drawPath(mitre, fill)
            drawCircle(fill, 2.5f * scale, Offset(px(22.5f), py(8f)))
            drawPath(baseRibbons, outerStroke, style = mainStroke)
            drawPath(mitre, outerStroke, style = mainStroke)
            drawCircle(outerStroke, 2.5f * scale, Offset(px(22.5f), py(8f)), style = mainStroke)

            // Cross inside mitre + collar arcs
            drawLine(innerLine, Offset(px(17.5f), py(26f)), Offset(px(27.5f), py(26f)), 1.25f * scale, StrokeCap.Round)
            drawLine(innerLine, Offset(px(15.2f), py(30f)), Offset(px(29.8f), py(30f)), 1.25f * scale, StrokeCap.Round)
            drawLine(innerLine, Offset(px(22.5f), py(15.5f)), Offset(px(22.5f), py(20.5f)), 1.35f * scale, StrokeCap.Round)
            drawLine(innerLine, Offset(px(20f), py(18f)), Offset(px(25f), py(18f)), 1.35f * scale, StrokeCap.Round)
        }

        PieceType.QUEEN -> {
            val crown = Path().apply {
                moveTo(px(9f), py(26f))
                cubicTo(px(17.5f), py(24.5f), px(30f), py(24.5f), px(36f), py(26f))
                lineTo(px(38.5f), py(13.5f))
                lineTo(px(31f), py(25f))
                lineTo(px(30.7f), py(10.9f))
                lineTo(px(25.5f), py(24.5f))
                lineTo(px(22.5f), py(10f))
                lineTo(px(19.5f), py(24.5f))
                lineTo(px(14.3f), py(10.9f))
                lineTo(px(14f), py(25f))
                lineTo(px(6.5f), py(13.5f))
                close()
            }
            val skirt = Path().apply {
                moveTo(px(9f), py(26f))
                cubicTo(px(9f), py(28f), px(10.5f), py(28f), px(11.5f), py(30f))
                cubicTo(px(12.5f), py(31.5f), px(12.5f), py(31f), px(12f), py(33.5f))
                cubicTo(px(10.5f), py(34.5f), px(10.5f), py(36f), px(10.5f), py(36f))
                cubicTo(px(9f), py(37.5f), px(11f), py(38.5f), px(11f), py(38.5f))
                cubicTo(px(17.5f), py(39.5f), px(27.5f), py(39.5f), px(34f), py(38.5f))
                cubicTo(px(34f), py(38.5f), px(35.5f), py(37.5f), px(34f), py(36f))
                cubicTo(px(34f), py(36f), px(34.5f), py(34.5f), px(33f), py(33.5f))
                cubicTo(px(32.5f), py(31f), px(32.5f), py(31.5f), px(33.5f), py(30f))
                cubicTo(px(34.5f), py(28f), px(36f), py(28f), px(36f), py(26f))
                cubicTo(px(27.5f), py(24.5f), px(17.5f), py(24.5f), px(9f), py(26f))
                close()
            }
            val balls = listOf(
                Offset(px(6f), py(12f)),
                Offset(px(14f), py(9f)),
                Offset(px(22.5f), py(8f)),
                Offset(px(31f), py(9f)),
                Offset(px(39f), py(12f))
            )
            drawPath(crown, fill)
            drawPath(skirt, fill)
            balls.forEach { drawCircle(fill, 2.0f * scale, it) }

            drawPath(crown, outerStroke, style = mainStroke)
            drawPath(skirt, outerStroke, style = mainStroke)
            balls.forEach { drawCircle(outerStroke, 2.0f * scale, it, style = mainStroke) }

            // Inner collar arcs
            val arc1 = Path().apply { moveTo(px(11.5f), py(30f)); cubicTo(px(15f), py(29f), px(30f), py(29f), px(33.5f), py(30f)) }
            val arc2 = Path().apply { moveTo(px(12f), py(33.5f)); cubicTo(px(18f), py(32.5f), px(27f), py(32.5f), px(33f), py(33.5f)) }
            val arc3 = Path().apply { moveTo(px(10.5f), py(36f)); cubicTo(px(17.5f), py(35f), px(27.5f), py(35f), px(34f), py(36f)) }
            drawPath(arc1, innerLine, style = thinStroke)
            drawPath(arc2, innerLine, style = thinStroke)
            drawPath(arc3, innerLine, style = thinStroke)
        }

        PieceType.KING -> {
            // Cross at top
            drawLine(outerStroke, Offset(px(22.5f), py(11.6f)), Offset(px(22.5f), py(6f)), 1.9f * scale, StrokeCap.Round)
            drawLine(outerStroke, Offset(px(20f), py(8f)), Offset(px(25f), py(8f)), 1.9f * scale, StrokeCap.Round)
            val topOrb = Path().apply {
                moveTo(px(22.5f), py(25f))
                cubicTo(px(22.5f), py(25f), px(27f), py(17.5f), px(25.5f), py(14.5f))
                cubicTo(px(25.5f), py(14.5f), px(24.5f), py(12f), px(22.5f), py(12f))
                cubicTo(px(20.5f), py(12f), px(19.5f), py(14.5f), px(19.5f), py(14.5f))
                cubicTo(px(18f), py(17.5f), px(22.5f), py(25f), px(22.5f), py(25f))
                close()
            }
            val lobes = Path().apply {
                moveTo(px(12.5f), py(37f))
                cubicTo(px(18f), py(40.5f), px(27f), py(40.5f), px(32.5f), py(37f))
                lineTo(px(32.5f), py(30f))
                cubicTo(px(32.5f), py(30f), px(41.5f), py(25.5f), px(38.5f), py(19.5f))
                cubicTo(px(34.5f), py(13f), px(25f), py(16f), px(22.5f), py(23.5f))
                lineTo(px(22.5f), py(27f))
                lineTo(px(22.5f), py(23.5f))
                cubicTo(px(20f), py(16f), px(10.5f), py(13f), px(6.5f), py(19.5f))
                cubicTo(px(3.5f), py(25.5f), px(12.5f), py(30f), px(12.5f), py(30f))
                close()
            }
            drawPath(topOrb, fill)
            drawPath(lobes, fill)
            drawPath(topOrb, outerStroke, style = mainStroke)
            drawPath(lobes, outerStroke, style = mainStroke)

            // Inner crown collars
            val c1 = Path().apply { moveTo(px(12.5f), py(30f)); cubicTo(px(18f), py(27f), px(27f), py(27f), px(32.5f), py(30f)) }
            val c2 = Path().apply { moveTo(px(12.5f), py(33.5f)); cubicTo(px(18f), py(30.5f), px(27f), py(30.5f), px(32.5f), py(33.5f)) }
            val c3 = Path().apply { moveTo(px(12.5f), py(37f)); cubicTo(px(18f), py(34f), px(27f), py(34f), px(32.5f), py(37f)) }
            drawPath(c1, innerLine, style = thinStroke)
            drawPath(c2, innerLine, style = thinStroke)
            drawPath(c3, innerLine, style = thinStroke)
            if (!isWhite) {
                drawLine(innerLine, Offset(px(22.5f), py(24f)), Offset(px(22.5f), py(15.5f)), 1.0f * scale, StrokeCap.Round)
            }
        }
    }
}

@Composable
fun MiniBoardPreview(theme: BoardTheme, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(56.dp).clip(RoundedCornerShape(8.dp)).border(1.5.dp, Color(theme.borderHex), RoundedCornerShape(8.dp))) {
        val cell = size.width / 4f
        for (r in 0..3) for (c in 0..3) drawRect(Color(if ((r + c) % 2 == 0) theme.lightSquareHex else theme.darkSquareHex), Offset(c * cell, r * cell), Size(cell, cell))
    }
}

@Composable
fun PromotionPickerDialog(color: PieceColor, strings: LocalizedStrings, onSelect: (PieceType) -> Unit) {
    Dialog(onDismissRequest = { onSelect(PieceType.QUEEN) }) {
        Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
            Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(strings.promotePawnTitle, style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT).forEach { type ->
                        Box(modifier = Modifier.size(58.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant).clickable { onSelect(type) }, contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(48.dp)) { drawChessPiece(type, color == PieceColor.WHITE, Offset.Zero, size.width) }
                        }
                    }
                }
            }
        }
    }
}
