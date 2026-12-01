package com.example.assignment1

import kotlin.random.Random
class GameManager {

    companion object {
        const val LANES = 3
        const val OBSTACLE_ROWS = 7
        const val MAX_LIVES = 3
    }

    enum class GameEvent {
        NONE,
        CRASH,
        GAME_OVER
    }

    var carLane: Int = 1
        private set

    var lives: Int = MAX_LIVES
        private set

    private var tickCount: Int = 0

    private val obstacles = Array(OBSTACLE_ROWS) {
        BooleanArray(LANES)
    }

    fun moveCar(direction: Int): GameEvent {
        carLane = (carLane + direction).coerceIn(0, LANES - 1)
        return checkCollision()
    }

    fun hasObstacle(row: Int, lane: Int): Boolean {
        return obstacles[row][lane]
    }

    fun updateGame(): GameEvent {

        for (row in OBSTACLE_ROWS - 1 downTo 1) {
            for (lane in 0 until LANES) {
                obstacles[row][lane] = obstacles[row - 1][lane]
            }
        }

        for (lane in 0 until LANES) {
            obstacles[0][lane] = false
        }

        if (tickCount % 2 == 1) {
            val randomLane = Random.nextInt(LANES)
            obstacles[0][randomLane] = true
        }

        tickCount++

        return checkCollision()
    }

    private fun checkCollision(): GameEvent {

        if (!obstacles[OBSTACLE_ROWS - 1][carLane]) {
            return GameEvent.NONE
        }

        obstacles[OBSTACLE_ROWS - 1][carLane] = false

        lives--

        if (lives == 0) {
            resetGame()
            return GameEvent.GAME_OVER
        }

        return GameEvent.CRASH
    }

    private fun resetGame() {
        carLane = 1
        lives = MAX_LIVES
        tickCount = 0

        for (row in 0 until OBSTACLE_ROWS) {
            for (lane in 0 until LANES) {
                obstacles[row][lane] = false
            }
        }
    }
}
