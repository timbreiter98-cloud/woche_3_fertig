package de.hsbi.lockgame.logic;

import de.hsbi.lockgame.model.CellType;
import de.hsbi.lockgame.model.Direction;
import de.hsbi.lockgame.model.Level;
import de.hsbi.lockgame.model.Pin;
import de.hsbi.lockgame.model.Position;
import de.hsbi.lockgame.model.Snake;

import java.util.List;
import java.util.Optional;

public final class GameState {
    private final Level level;
    private final Snake snake;
    private final List<Pin> pins;
    private final Status status;
    private final Direction pendingDirection;

    public GameState(
        Level level,
        Snake snake,
        List<Pin> pins,
        Status status,
        Direction pendingDirection) {
        this.level = level;
        this.snake = snake;
        this.pins = List.copyOf(pins);
        this.status = status;
        this.pendingDirection = pendingDirection;
    }

    public Level level() {
        return level;
    }

    public Snake snake() {
        return snake;
    }

    public List<Pin> pins() {
        return pins;
    }

    public Status status() {
        return status;
    }

    public Direction pendingDirection() {
        return pendingDirection;
    }

    public GameState withPendingDirection(Direction direction) {
        if (!status.isRunning()) {
            return this;
        }

        if (direction == null || direction == Direction.NONE) {
            return this;
        }

        return new GameState(level, snake, pins, status, direction);
    }

    public GameState tick() {
        if (!status.isRunning() || pendingDirection == Direction.NONE) {
            return this;
        }

        Position nextHead = snake.nextHead(pendingDirection);

        if (!level.isInside(nextHead)) {
            return new GameState(
                level,
                snake,
                pins,
                Status.LOST_OUT_OF_BOUNDS,
                Direction.NONE);
        }

        if (level.cellAt(nextHead) == CellType.WALL) {
            return blocked();
        }

        if (snake.occupies(nextHead)) {
            return new GameState(
                level,
                snake,
                pins,
                Status.LOST_SELF_COLLISION,
                Direction.NONE);
        }

        Optional<Pin> pinAtNextPosition = findPinAt(nextHead);

        if (pinAtNextPosition.isPresent()) {
            Pin pin = pinAtNextPosition.get();

            if (pin.state().isSet()
                || pin.activationDirection() != pendingDirection) {
                return blocked();
            }

            List<Pin> updatedPins = pins.stream()
                .map(p -> p.position().equals(pin.position())
                    ? p.withState(Pin.State.HIGH)
                    : p)
                .toList();

            Status newStatus = updatedPins.stream()
                .map(Pin::state)
                .allMatch(Pin.State::isSet)
                ? Status.WON
                : Status.RUNNING;

            return new GameState(
                level,
                snake,
                updatedPins,
                newStatus,
                Direction.NONE);
        }

        Snake movedSnake = snake.grow(pendingDirection);

        return new GameState(
            level,
            movedSnake,
            pins,
            status,
            pendingDirection);
    }

    private Optional<Pin> findPinAt(Position position) {
        return pins.stream()
            .filter(pin -> pin.position().equals(position))
            .findFirst();
    }

    private GameState blocked() {
        return new GameState(
            level,
            snake,
            pins,
            status,
            Direction.NONE);
    }

    public enum Status {
        RUNNING,
        WON,
        LOST_SELF_COLLISION,
        LOST_OUT_OF_BOUNDS;

        public boolean isRunning() {
            return this == RUNNING;
        }
    }
}
