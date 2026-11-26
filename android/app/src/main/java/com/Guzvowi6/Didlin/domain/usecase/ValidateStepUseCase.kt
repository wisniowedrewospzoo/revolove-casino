package com.Guzvowi6.Didlin.domain.usecase

import com.Guzvowi6.Didlin.domain.model.Board
import com.Guzvowi6.Didlin.domain.model.RouteDraft
import com.Guzvowi6.Didlin.domain.model.TileType

enum class StepVerdict { EXTENDED, UNDONE, MISROUTE, IGNORED }

class ValidateStepUseCase {

    operator fun invoke(board: Board, draft: RouteDraft, target: Int): StepVerdict {
        if (draft.length == 0) return StepVerdict.IGNORED
        val head = draft.head()
        if (target == head) return if (draft.length > 1) StepVerdict.UNDONE else StepVerdict.IGNORED
        if (!board.isAdjacent(head, target)) return StepVerdict.MISROUTE
        if (board.tile(target).type == TileType.BLOCKED) return StepVerdict.MISROUTE
        if (draft.holds(target)) return StepVerdict.MISROUTE
        if (board.tile(head).type == TileType.HUB) return StepVerdict.MISROUTE
        return StepVerdict.EXTENDED
    }
}
