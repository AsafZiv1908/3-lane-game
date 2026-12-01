
package com.example.assignment1

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.example.assignment1.utilities.SignalManager

class MainActivity : AppCompatActivity() {

    private lateinit var gameManager: GameManager

    private lateinit var main_BTN_left: MaterialButton
    private lateinit var main_BTN_right: MaterialButton

    private lateinit var main_IMG_hearts: Array<AppCompatImageView>
    private lateinit var main_IMG_playerCells: Array<AppCompatImageView>
    private lateinit var main_IMG_obstacleCells: Array<Array<AppCompatImageView>>

    private val handler = Handler(Looper.getMainLooper())

    private val gameDelay = 800L
    private val gameOverDelay = 2000L

    private var isRestarting = false

    private val runnable = object : Runnable {
        override fun run() {

            isRestarting = false

            val event = gameManager.updateGame()

            refreshUI()
            handleGameEvent(event)

            if (!isRestarting) {
                handler.postDelayed(this, gameDelay)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        gameManager = GameManager()

        findViews()
        initViews()
    }

    private fun findViews() {

        main_BTN_left = findViewById(R.id.main_BTN_left)
        main_BTN_right = findViewById(R.id.main_BTN_right)

        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )

        main_IMG_playerCells = arrayOf(
            findViewById(R.id.main_IMG_cell60),
            findViewById(R.id.main_IMG_cell61),
            findViewById(R.id.main_IMG_cell62)
        )

        main_IMG_obstacleCells = arrayOf(
            arrayOf(
                findViewById(R.id.main_IMG_cell00),
                findViewById(R.id.main_IMG_cell01),
                findViewById(R.id.main_IMG_cell02)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell10),
                findViewById(R.id.main_IMG_cell11),
                findViewById(R.id.main_IMG_cell12)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell20),
                findViewById(R.id.main_IMG_cell21),
                findViewById(R.id.main_IMG_cell22)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell30),
                findViewById(R.id.main_IMG_cell31),
                findViewById(R.id.main_IMG_cell32)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell40),
                findViewById(R.id.main_IMG_cell41),
                findViewById(R.id.main_IMG_cell42)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell50),
                findViewById(R.id.main_IMG_cell51),
                findViewById(R.id.main_IMG_cell52)
            )
        )
    }

    private fun initViews() {

        main_BTN_left.setOnClickListener {
            moveCar(-1)
        }

        main_BTN_right.setOnClickListener {
            moveCar(1)
        }

        refreshUI()
    }

    private fun moveCar(direction: Int) {

        if (isRestarting) {
            return
        }

        val event = gameManager.moveCar(direction)

        refreshUI()
        handleGameEvent(event)
    }

    private fun handleGameEvent(event: GameManager.GameEvent) {

        when (event) {

            GameManager.GameEvent.CRASH -> {
                showCrash()
            }

            GameManager.GameEvent.GAME_OVER -> {

                isRestarting = true

                handler.removeCallbacks(runnable)

                SignalManager
                    .getInstance()
                    .toast(
                        getString(R.string.toast_restart),
                        SignalManager.ToastLength.SHORT
                    )

                SignalManager
                    .getInstance()
                    .vibrate()

                handler.postDelayed(runnable, gameOverDelay)
            }

            GameManager.GameEvent.NONE -> {}
        }
    }

    private fun showCrash() {

        SignalManager
            .getInstance()
            .toast(
                getString(R.string.toast_hit, gameManager.lives),
                SignalManager.ToastLength.SHORT
            )

        SignalManager
            .getInstance()
            .vibrate()
    }

    private fun refreshUI() {

        for (row in main_IMG_obstacleCells.indices) {
            for (lane in main_IMG_obstacleCells[row].indices) {

                val imageView = main_IMG_obstacleCells[row][lane]

                if (gameManager.hasObstacle(row, lane)) {
                    imageView.setImageResource(
                        R.drawable.ic_draft_order
                    )
                } else {
                    imageView.setImageDrawable(null)
                }
            }
        }

        main_IMG_playerCells.forEachIndexed { lane, imageView ->

            when {
                lane == gameManager.carLane -> {
                    imageView.setImageResource(
                        R.drawable.ic_haredi_face
                    )
                }

                gameManager.hasObstacle(6, lane) -> {
                    imageView.setImageResource(
                        R.drawable.ic_draft_order
                    )
                }

                else -> {
                    imageView.setImageDrawable(null)
                }
            }
        }

        main_IMG_hearts.forEachIndexed { index, heart ->

            heart.visibility = if (index < gameManager.lives) {
                View.VISIBLE
            } else {
                View.INVISIBLE
            }
        }
    }

    override fun onStart() {
        super.onStart()

        handler.removeCallbacks(runnable)

        val delay = if (isRestarting) {
            gameOverDelay
        } else {
            gameDelay
        }

        handler.postDelayed(runnable, delay)
    }

    override fun onStop() {
        super.onStop()
        handler.removeCallbacks(runnable)
    }
}