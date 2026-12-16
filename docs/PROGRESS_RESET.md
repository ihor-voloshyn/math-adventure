# Reset game progress

The in-game Reset action clears game progress without reinstalling the app.

It clears these SharedPreferences stores:
- `math_adventure_progress` — answer statistics.
- `math_adventure_mastery` — skill mastery and learning history.
- `math_adventure_quests` — quest and location completion.
- `math_adventure_game_progression` — XP, coins, RPG level, unlocks, inventory and equipment.
- `math_adventure_quest_progression_outbox` — queued quest progression events.

It deliberately preserves:
- `math_adventure_settings` — selected language.
- `math_adventure_localization_diagnostics` — localization diagnostics.

The action requires explicit confirmation, then returns the game to Home.