package com.ihorvoloshyn.mathadventure

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import java.util.Locale
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.graphics.drawable.GradientDrawable
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.mathadventure.core.adaptive.AdaptiveCandidate
import com.mathadventure.core.adaptive.AdaptivePolicy
import com.mathadventure.core.adaptive.AdaptivePriority
import com.mathadventure.core.adaptive.RuleBasedAdaptiveEngine
import com.mathadventure.core.combat.CombatEngine
import com.mathadventure.core.combat.CombatResolution
import com.mathadventure.core.combat.CombatState
import com.mathadventure.core.curriculum.Curriculum
import com.mathadventure.core.flow.CoreLearningFlow
import com.mathadventure.core.gameprogression.CoreGameProgressionFlow
import com.mathadventure.core.gameprogression.GameProgressionLootCoordinator
import com.mathadventure.core.gameprogression.GameEventType
import com.mathadventure.core.gameprogression.GameProgressionEvent
import com.mathadventure.core.gameprogression.DefaultRpgLevelPolicy
import com.mathadventure.core.gameprogression.PrototypeGameRewardPolicy
import com.mathadventure.core.gameprogression.PrototypeGameUnlockPolicy
import com.mathadventure.core.gameprogression.ProgressionCommit
import com.mathadventure.core.gameprogression.QuestProgressionCoordinator
import com.mathadventure.core.gameprogression.QuestProgressionEventMapper
import com.mathadventure.core.quest.FirstQuestChain
import com.mathadventure.core.quest.QuestEngine
import com.mathadventure.core.quest.QuestState
import com.mathadventure.core.generator.DeterministicTaskGenerator
import com.mathadventure.core.mastery.ApprovedMasteryPolicy
import com.mathadventure.core.mastery.MasteryStateStore
import com.mathadventure.core.mastery.PolicyDrivenMasterySystem
import com.mathadventure.core.math.BasicMathEngine
import com.mathadventure.core.model.InputType
import com.mathadventure.core.model.SkillState
import com.mathadventure.core.model.TaskMode
import com.mathadventure.core.validation.LogicalTaskValidator
import com.mathadventure.core.validation.MathematicalTaskValidator
import com.mathadventure.core.validation.StructuralTaskValidator
import com.mathadventure.core.validation.TaskValidationPipeline
import com.ihorvoloshyn.mathadventure.ui.flow.MathBattleFlowCoordinator
import com.ihorvoloshyn.mathadventure.ui.math.MathTaskUiState

class MainActivity : Activity() {
    private enum class Stage { HOME, VILLAGE, FOREST, COMBAT }
    private val playerId = "prototype-player"
    private val mathEngine = BasicMathEngine()
    private val combatEngine = CombatEngine()
    private lateinit var masteryStore: MasteryStateStore
    private lateinit var masterySystem: PolicyDrivenMasterySystem
    private lateinit var flow: CoreLearningFlow
    private lateinit var flowCoordinator: MathBattleFlowCoordinator
    private lateinit var progressStore: PrototypeProgressStore
    private lateinit var gameProgression: CoreGameProgressionFlow
    private lateinit var gameProgressionStore: AndroidGameProgressionInventoryStore
    private lateinit var gameProgressionLoot: GameProgressionLootCoordinator
    private lateinit var questStore: AndroidQuestStore
    private lateinit var questEngine: QuestEngine

    private var stage = Stage.HOME
    private var generated: com.mathadventure.core.flow.GeneratedTask? = null
    private var combatState: CombatState? = null
    private var combatTaskIndex = 0
    private var combatInputLocked = false
    private val disabledCombatAnswers = mutableSetOf<String>()
    private var combatOriginStage = Stage.FOREST

    private lateinit var renderer: AdventureRenderer
    private lateinit var title: TextView
    private lateinit var message: TextView
    private lateinit var action: Button
    private lateinit var backAction: Button
    private lateinit var answers: LinearLayout
    private lateinit var taskPanel: LinearLayout
    private lateinit var taskText: TextView
    private lateinit var heartsText: TextView
    private lateinit var languageAction: Button
    private lateinit var resetProgressAction: Button

    private fun t(key: String, vararg args: Any?): String = LocalizationManager.text(key, *args)

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocale.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LocalizationManager.initialize(applicationContext)
        progressStore = PrototypeProgressStore(this)
        gameProgressionStore = AndroidGameProgressionInventoryStore(this, PrototypeItemCatalog.definitions)
        gameProgression = CoreGameProgressionFlow(
            rewardPolicy = PrototypeGameRewardPolicy(),
            levelPolicy = DefaultRpgLevelPolicy(),
            unlockPolicy = PrototypeGameUnlockPolicy(),
            store = gameProgressionStore
        )
        gameProgressionLoot = GameProgressionLootCoordinator(
            progression = gameProgression,
            store = gameProgressionStore,
            lootFactory = com.mathadventure.core.items.DeterministicLootItemFactory(PrototypeItemCatalog.definitions)
        )
        questStore = AndroidQuestStore(this)
        questEngine = QuestEngine(
            definitions = FirstQuestChain.definitions.associateBy { it.id },
            store = questStore,
            prerequisiteChecker = questStore
        )
        masteryStore = AndroidMasteryStateStore(this)
        masterySystem = PolicyDrivenMasterySystem(masteryStore, ApprovedMasteryPolicy())
        flow = CoreLearningFlow(
            adaptive = RuleBasedAdaptiveEngine(Curriculum.mvp(), adaptivePolicy()),
            generator = DeterministicTaskGenerator(),
            validation = TaskValidationPipeline(
                StructuralTaskValidator(),
                LogicalTaskValidator(),
                MathematicalTaskValidator(mathEngine)
            ),
            mathEngine = mathEngine,
            mastery = masterySystem
        )
        flowCoordinator = MathBattleFlowCoordinator(flow, combatEngine)

        val root = FrameLayout(this)
        renderer = AdventureRenderer(this)
        root.addView(renderer)

        val hud = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 18, 24, 12)
            background = panelBackground(0xB81B2638.toInt(), 24f)
        }
        title = textView(24f).apply { setTypeface(typeface, android.graphics.Typeface.BOLD) }
        message = textView(16f).apply { setPadding(0, 8, 0, 4) }
        val hudHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        hudHeader.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        languageAction = gameButton().apply {
            setTextSize(12f)
            setOnClickListener { showLanguagePicker() }
            setOnLongClickListener {
                if (BuildConfig.DEBUG) {
                    AlertDialog.Builder(this@MainActivity)
                        .setTitle(t("ui.localization_diagnostics_title"))
                        .setMessage(LocalizationManager.diagnosticsSummary())
                        .setPositiveButton(t("ui.copy")) { _, _ ->
                            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            clipboard.setPrimaryClip(android.content.ClipData.newPlainText(
                                "Math Adventure localization diagnostics",
                                LocalizationManager.diagnosticsSummary()
                            ))
                        }
                        .setNegativeButton(t("ui.close"), null)
                        .show()
                    true
                } else false
            }
        }
        resetProgressAction = gameButton().apply {
            setTextSize(11f)
            setOnClickListener { showResetProgressConfirmation() }
        }
        hudHeader.addView(resetProgressAction, LinearLayout.LayoutParams(-2, 42).apply {
            marginEnd = 6
        })
        hudHeader.addView(languageAction, LinearLayout.LayoutParams(-2, 42))
        hud.addView(hudHeader)
        hud.addView(message)

        val bottom = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(18, 8, 18, 18)
            background = panelBackground(0xCC101722.toInt(), 26f)
        }
        action = gameButton().apply { setOnClickListener { onPrimaryAction() } }
        bottom.addView(action, LinearLayout.LayoutParams(-1, 56).apply { bottomMargin = 8 })
        backAction = gameButton().apply { setOnClickListener { onBackAction() } }
        bottom.addView(backAction, LinearLayout.LayoutParams(-1, 48).apply { bottomMargin = 4 })
        answers = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            visibility = View.GONE
        }
        root.addView(hud, FrameLayout.LayoutParams(-1, -2))
        taskPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(14, 12, 14, 12)
            background = panelBackground(0xD9162034.toInt(), 22f)
            visibility = View.GONE
        }
        heartsText = textView(17f).apply {
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(8, 2, 8, 6)
        }
        taskText = textView(30f).apply {
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(8, 2, 8, 12)
        }
        heartsText.setPadding(16, 8, 16, 8)
        heartsText.background = panelBackground(0xD91B2638.toInt(), 22f)
        heartsText.visibility = View.GONE
        // HUD layout rule: combat hearts stay inside the task panel, never in the language-selector corner.
        // Keep battle hearts inside the task panel. A floating top-right HUD
        // overlaps the language selector on compact screens and in translations.
        taskPanel.addView(heartsText, LinearLayout.LayoutParams(-1, -2))
        taskPanel.addView(taskText, LinearLayout.LayoutParams(-1, -2))
        // Let the answer grid measure its own two rows; a fixed height can
        // clip buttons when font scale or localized task text changes.
        taskPanel.addView(answers, LinearLayout.LayoutParams(-1, -2))
        val taskParams = FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM).apply {
            setMargins(18, 0, 18, 132)
        }
        root.addView(taskPanel, taskParams)
        root.addView(bottom, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
        setContentView(root)
        renderStage()
    }

    private fun showLanguagePicker() {
        val languages = AppLocale.available(this)
        val labels = languages.map { it.displayName }.toTypedArray()
        val selected = languages.indexOfFirst { it.code == AppLocale.currentCode(this) }
        AlertDialog.Builder(this)
            .setTitle(t("ui.language_picker_title"))
            .setSingleChoiceItems(labels, selected) { dialog, which ->
                AppLocale.setLanguage(this, languages[which].code)
                dialog.dismiss()
                // All game UI is rendered from LocalizationManager; refresh in place so the
                // current location, active battle and generated task remain untouched.
                renderStage()
            }
            .setNegativeButton(t("ui.cancel"), null)
            .show()
    }

    private fun showResetProgressConfirmation() {
        AlertDialog.Builder(this)
            .setTitle(t("ui.reset_progress_title"))
            .setMessage(t("ui.reset_progress_message"))
            .setPositiveButton(t("ui.reset_progress_confirm")) { _, _ ->
                resetGameProgress()
            }
            .setNegativeButton(t("ui.cancel"), null)
            .show()
    }

    private fun resetGameProgress() {
        // Clear only game-state stores. Keep language selection and localization diagnostics.
        val progressStores = listOf(
            "math_adventure_progress",
            "math_adventure_mastery",
            "math_adventure_quests",
            "math_adventure_game_progression",
            "math_adventure_quest_progression_outbox"
        )
        progressStores.forEach { name ->
            check(getSharedPreferences(name, Context.MODE_PRIVATE).edit().clear().commit()) {
                "Failed to clear game progress store: $name"
            }
        }

        stage = Stage.HOME
        generated = null
        combatState = null
        combatTaskIndex = 0
        combatInputLocked = false
        disabledCombatAnswers.clear()
        combatOriginStage = Stage.FOREST
        recreate()
    }

    private fun updateLanguageButton() {
        val current = AppLocale.available(this).firstOrNull { it.code == AppLocale.currentCode(this) }
        languageAction.text = t("ui.language_button", current?.displayName ?: "English")
        resetProgressAction.text = t("ui.reset_progress_button")
    }

    private fun ensureQuestStarted(questId: String) {
        if (questEngine.availability(playerId, questId) != QuestState.AVAILABLE) return
        questEngine.start(
            playerId = playerId,
            questId = questId,
            sessionId = "quest-session-" + questId + "-" + System.currentTimeMillis(),
            nowEpochMillis = System.currentTimeMillis()
        )
    }

    private fun recordQuestObjective(questId: String, objectiveId: String): Boolean {
        val current = questStore.get(playerId, questId)
        if (current?.state != QuestState.ACTIVE) return false
        val updated = questEngine.recordObjectiveProgress(
            playerId = playerId,
            questId = questId,
            objectiveId = objectiveId,
            nowEpochMillis = System.currentTimeMillis()
        )
        return updated.state == QuestState.COMPLETED
    }

    private fun adaptivePolicy(): AdaptivePolicy = object : AdaptivePolicy {
        override fun priority(candidate: AdaptiveCandidate): AdaptivePriority? =
            when {
                !candidate.requiredPrerequisitesSatisfied -> AdaptivePriority.REQUIRED_PREREQUISITE
                candidate.state.consecutiveErrors >= 2 -> AdaptivePriority.RECENT_ERROR_RECOVERY
                candidate.state.reviewState == "REVIEW" -> AdaptivePriority.DUE_REVIEW
                candidate.state.mastery < 4 -> AdaptivePriority.REINFORCE
                else -> AdaptivePriority.ADVANCE
            }

        override fun mode(candidate: AdaptiveCandidate): TaskMode = TaskMode.DIRECT

        override fun difficulty(candidate: AdaptiveCandidate): Int =
            when {
                candidate.state.consecutiveErrors >= 2 -> 1
                candidate.state.mastery <= 1 -> 1
                candidate.state.mastery == 2 -> 2
                else -> 3
            }

        override fun contextType(candidate: AdaptiveCandidate): String = "BATTLE"
    }

    private fun skillStates(): List<SkillState> =
        listOf("ADD_BASIC", "ADD_CROSS_TEN").map { masterySystem.getSkillState(playerId, it) }

    private fun startCombat() {
        if (questEngine.availability(playerId, "story_first_battle") == QuestState.COMPLETED) {
            renderStage()
            return
        }
        combatState = combatEngine.start("forest-encounter-01")
        combatTaskIndex = 0
        combatInputLocked = false
        disabledCombatAnswers.clear()
        combatOriginStage = stage
        stage = Stage.COMBAT
        renderer.setVictory(false)
        flowCoordinator.startCombat(combatState!!)
        generateMathTask()
        renderStage()
    }

    private fun generateMathTask() {
        generated = flow.generateNext(
            playerId = playerId,
            skillStates = skillStates(),
            availableSkills = setOf("ADD_BASIC", "ADD_CROSS_TEN"),
            inputType = InputType.NUMERIC,
            generationContext = mapOf("taskIndex" to combatTaskIndex.toString())
        )
        flowCoordinator.presentTask(generated!!, combatTaskIndex + 1, 0)
        showAnswerOptions(generated!!.task.answerSpec, disabledCombatAnswers)
        taskText.text = generated!!.task.prompt
        updateCombatHud(combatState!!)
        taskPanel.visibility = View.VISIBLE
        combatInputLocked = false
        combatTaskIndex++
    }

    private fun showAnswerOptions(answerSpec: String, disabledValues: Set<String> = emptySet()) {
        answers.removeAllViews()
        val correct = answerSpec.toIntOrNull() ?: return
        // Every battle always has exactly six answer choices.
        val offsets = listOf(-10, -1, 0, 1, 2, 10)
        val values = offsets.map { correct + it }.distinct()
        val ordered = when (correct % 6) {
            0 -> values
            1 -> values.reversed()
            2 -> listOf(values[2], values[0], values[4], values[1], values[5], values[3])
            3 -> listOf(values[3], values[5], values[1], values[4], values[0], values[2])
            4 -> listOf(values[4], values[1], values[3], values[0], values[5], values[2])
            else -> listOf(values[5], values[2], values[0], values[4], values[1], values[3])
        }
        ordered.chunked(3).forEach { rowValues ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            rowValues.forEach { value ->
                row.addView(gameButton().apply {
                    text = value.toString()
                    isEnabled = value.toString() !in disabledValues
                    alpha = if (isEnabled) 1f else 0.38f
                    setTextSize(19f)
                    minWidth = 0
                    maxLines = 1
                    typeface = android.graphics.Typeface.DEFAULT_BOLD
                    background = panelBackground(0xF03B4B63.toInt(), 18f)
                    setOnClickListener {
                        if (combatInputLocked) return@setOnClickListener
                        combatInputLocked = true
                        isEnabled = false
                        alpha = 0.38f
                        animate().scaleX(0.94f).scaleY(0.94f).setDuration(70L).withEndAction {
                            submitAnswer(value.toString())
                        }.start()
                    }
                }, LinearLayout.LayoutParams(0, 54, 1f).apply {
                    marginStart = 4
                    marginEnd = 4
                })
            }
            answers.addView(row, LinearLayout.LayoutParams(-1, 58).apply {
                topMargin = 2
                bottomMargin = 2
            })
        }
    }

    private fun showIncorrectFeedback() {
        val state = combatState ?: return
        title.text = t("ui.feedback_try_again")
        message.text = t("ui.feedback_incorrect", state.heroHearts)
        heartsText.animate()
            .scaleX(1.18f)
            .scaleY(1.18f)
            .setDuration(110L)
            .withEndAction {
                heartsText.animate().scaleX(1f).scaleY(1f).setDuration(150L).start()
            }
            .start()
        taskPanel.animate()
            .translationX(10f)
            .setDuration(45L)
            .withEndAction {
                taskPanel.animate()
                    .translationX(-10f)
                    .setDuration(45L)
                    .withEndAction {
                        taskPanel.animate().translationX(0f).setDuration(45L).start()
                    }
                    .start()
            }
            .start()
    }

    private fun updateCombatHud(state: CombatState) {
        val hearts = buildString {
            repeat(state.heroHearts) { append("♥ ") }
            repeat(state.maxHeroHearts - state.heroHearts) { append("♡ ") }
        }.trim()
        heartsText.text = t("ui.hearts", hearts)
        title.text = t("ui.clearing_title")
    }

    private fun textView(size: Float) = TextView(this).apply {
        textSize = size
        setTextColor(Color.WHITE)
        setShadowLayer(5f, 2f, 2f, Color.BLACK)
    }

    private fun panelBackground(color: Int, radius: Float) =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }

    private fun gameButton() = Button(this).apply {
        setTextColor(Color.WHITE)
        textSize = 15f
        isAllCaps = false
        minHeight = 0
        minimumHeight = 0
        setPadding(10, 0, 10, 0)
        background = panelBackground(0xE52D3A4A.toInt(), 22f)
        stateListAnimator = null
    }

    private fun submitAnswer(value: String) {
        if (stage != Stage.COMBAT || combatState?.active != true) {
            combatInputLocked = false
            return
        }
        val current = generated ?: run { combatInputLocked = false; return }
        val resolution = flowCoordinator.evaluate(
            playerId = playerId,
            generated = current,
            attemptId = "attempt-" + System.currentTimeMillis(),
            answer = value,
            timestampEpochMillis = System.currentTimeMillis(),
            evidenceMetadata = mapOf(
                "difficultyBand" to if (current.task.difficulty <= 1) "INTRO" else "NORMAL",
                "evidenceDiverse" to "false"
            )
        )
        combatState = flowCoordinator.battleState?.combat
        when (resolution) {
            CombatResolution.VICTORY, CombatResolution.CORRECT -> {
                progressStore.recordCorrect()
                finishResolvedAnswer(CombatResolution.VICTORY)
            }
            CombatResolution.INCORRECT -> {
                progressStore.recordIncorrect()
                disabledCombatAnswers.add(value)
                combatInputLocked = false
                showAnswerOptions(current.task.answerSpec, disabledCombatAnswers)
                updateCombatHud(combatState!!)
                showIncorrectFeedback()
            }
            CombatResolution.DEFEAT -> {
                progressStore.recordIncorrect()
                finishResolvedAnswer(resolution)
            }
        }
    }

    private fun finishResolvedAnswer(resolution: CombatResolution) {
        combatState = flowCoordinator.battleState?.combat
        when (resolution) {
            CombatResolution.VICTORY, CombatResolution.CORRECT -> {
                renderer.setVictory(true)
                recordQuestObjective("story_first_battle", "win_first_battle")
                val attempts = combatState!!.attemptsUsed + 1
                val masteryLabel = when (attempts) {
                    1 -> t("ui.mastery_maximum")
                    2 -> t("ui.mastery_medium")
                    else -> t("ui.mastery_minimum")
                }
                answers.visibility = View.GONE
                taskPanel.visibility = View.VISIBLE
                taskPanel.alpha = 0f
                taskPanel.scaleX = 0.88f
                taskPanel.scaleY = 0.88f
                heartsText.text = t("ui.hearts", buildString {
                    repeat(combatState!!.heroHearts) { append("♥ ") }
                    repeat(combatState!!.maxHeroHearts - combatState!!.heroHearts) { append("♡ ") }
                }.trim())
                taskText.text = when (attempts) {
                    1 -> t("ui.task_solved_maximum")
                    2 -> t("ui.task_solved_medium")
                    else -> t("ui.task_solved_minimum")
                }
                title.text = t("ui.victory_title")
                message.text = t("ui.victory_message", attempts, masteryLabel)
                action.text = t("ui.return_to_location")
                backAction.visibility = View.GONE
                taskPanel.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(220L)
                    .start()
                stage = combatOriginStage
                renderStage()

            }
            CombatResolution.DEFEAT -> {
                // Defeat returns to the exact location from which the battle was entered.
                // The quest remains active, so the battle transition is still available.
                stage = combatOriginStage
                answers.visibility = View.GONE
                taskPanel.visibility = View.GONE
                taskPanel.alpha = 1f
                taskPanel.scaleX = 1f
                taskPanel.scaleY = 1f
                title.text = t("ui.defeat_title")
                message.text = t("ui.defeat_message")
                renderStage()
            }
            CombatResolution.INCORRECT -> Unit
        }
    }

    private fun onPrimaryAction() {
        when (stage) {
            Stage.HOME -> {
                stage = Stage.VILLAGE
                renderStage()
            }
            Stage.VILLAGE -> {
                stage = Stage.FOREST
                ensureQuestStarted("story_first_battle")
                renderStage()
            }
            Stage.FOREST -> {
                if (questEngine.availability(playerId, "story_first_battle") == QuestState.COMPLETED) {
                    renderStage()
                } else {
                    ensureQuestStarted("story_first_battle")
                    startCombat()
                }
            }
            Stage.COMBAT -> Unit
        }
    }

    private fun onBackAction() {
        when (stage) {
            Stage.HOME -> Unit
            Stage.VILLAGE -> {
                stage = Stage.HOME
                renderStage()
            }
            Stage.FOREST -> {
                stage = Stage.VILLAGE
                renderStage()
            }
            Stage.COMBAT -> Unit
        }
    }

    private fun renderStage() {
        renderer.setStage(stage.ordinal)
        taskPanel.visibility = if (stage == Stage.COMBAT) View.VISIBLE else View.GONE
        heartsText.visibility = if (stage == Stage.COMBAT) View.VISIBLE else View.GONE
        action.visibility = View.VISIBLE
        backAction.visibility = if (stage == Stage.COMBAT || stage == Stage.HOME) View.GONE else View.VISIBLE
        updateLanguageButton()

        when (stage) {
            Stage.HOME -> {
                action.visibility = View.VISIBLE
                title.text = t("ui.location_home")
                message.text = t("ui.home_description")
                action.text = t("ui.go_village")
                answers.visibility = View.GONE
            }
            Stage.VILLAGE -> {
                action.visibility = View.VISIBLE
                title.text = t("ui.location_village")
                message.text = t("ui.village_description")
                action.text = t("ui.go_forest")
                backAction.text = t("ui.back_home")
                answers.visibility = View.GONE
            }
            Stage.FOREST -> {
                title.text = t("ui.location_forest")
                val defeated = questEngine.availability(playerId, "story_first_battle") == QuestState.COMPLETED
                if (defeated) {
                    message.text = t("ui.forest_cleared")
                    action.visibility = View.GONE
                } else {
                    action.visibility = View.VISIBLE
                    message.text = t("ui.forest_description")
                    action.text = t("ui.go_clearing")
                }
                backAction.text = t("ui.back_village")
                answers.visibility = View.GONE
            }
            Stage.COMBAT -> {
                val state = combatState ?: return
                updateCombatHud(state)
                message.text = t("ui.forest_description")
                action.text = ""
                backAction.visibility = View.GONE
                answers.visibility = View.VISIBLE
            }
        }
    }
}

