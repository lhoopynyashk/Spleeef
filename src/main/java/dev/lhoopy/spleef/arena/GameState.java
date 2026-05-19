package dev.lhoopy.spleef.arena;

enum GameState {
    WAITING("Ожидание"),
    STARTING("Запуск"),
    RUNNING("Игра идет"),
    ENDING("Завершение");

    private final String displayName;

    GameState(String displayName) {
        this.displayName = displayName;
    }

    String getDisplayName() {
        return displayName;
    }
}
