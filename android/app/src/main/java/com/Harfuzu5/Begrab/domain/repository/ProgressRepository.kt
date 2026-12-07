package com.Harfuzu5.Begrab.domain.repository

import com.Harfuzu5.Begrab.domain.model.Progress

interface ProgressRepository {

    fun load(): Progress

    fun record(levelIndex: Int, stars: Int, adjustmentsUsed: Int, cleared: Boolean): Progress

    fun clear(): Progress
}
