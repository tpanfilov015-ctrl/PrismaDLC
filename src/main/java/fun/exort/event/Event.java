package fun.exort.event;

public class Event {
    public enum Type {
        PRE,
        POST
    }

    private Type type = Type.PRE;
    private boolean cancelled;

    public Event() {}

    public Event(Type type) {
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}