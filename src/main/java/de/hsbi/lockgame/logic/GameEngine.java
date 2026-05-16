package de.hsbi.lockgame.logic;

import de.hsbi.lockgame.model.Direction;
import de.hsbi.lockgame.model.Level;
import de.hsbi.lockgame.model.Snake;
import de.hsbi.lockgame.ui.GamePanel;

import java.util.ArrayList;
import java.util.List;

public final class GameEngine implements GameObserver<Direction> {
    private GameState state;
    private final List<GameObserver<GameState>> stateObservers = new ArrayList<>();

    public GameEngine(Level level) {
        this.state = new GameState(
            level,
            new Snake(List.of(level.snakeStart())),
            level.pins(),
            GameState.Status.RUNNING,
            Direction.NONE);
    }

    public GameState state() {
        return state;
    }

    public void setGamePanel(GamePanel panel) {
        addStateObserver(panel::update);
    }

    public void addStateObserver(GameObserver<GameState> observer) {
        stateObservers.add(observer);
    }

    @Override
    public void update(Direction direction) {
        state = state.withPendingDirection(direction);
        notifyStateObservers();
    }

    public void tick() {
        state = state.tick();
        notifyStateObservers();
    }

    private void notifyStateObservers() {
        stateObservers.forEach(observer -> observer.update(state));
    }
}
