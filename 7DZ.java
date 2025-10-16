import java.util.*;

interface Command {
    void execute();
    void undo();
}

class Light {
    private String location;
    private boolean on = false;
    public Light(String location) { this.location = location; }
    public void on() { on = true; System.out.println(location + " light is ON"); }
    public void off() { on = false; System.out.println(location + " light is OFF"); }
    public boolean isOn() { return on; }
}

class Door {
    private String name;
    private boolean open = false;
    public Door(String name) { this.name = name; }
    public void open() { open = true; System.out.println(name + " is OPEN"); }
    public void close() { open = false; System.out.println(name + " is CLOSED"); }
    public boolean isOpen() { return open; }
}

class Thermostat {
    private double temperature;
    public Thermostat(double initial) { this.temperature = initial; }
    public void increase(double delta) { temperature += delta; System.out.println("Thermostat increased to " + temperature); }
    public void decrease(double delta) { temperature -= delta; System.out.println("Thermostat decreased to " + temperature); }
    public double getTemperature() { return temperature; }
}

class LightOnCommand implements Command {
    private Light light;
    public LightOnCommand(Light light) { this.light = light; }
    public void execute() { light.on(); }
    public void undo() { light.off(); }
}

class LightOffCommand implements Command {
    private Light light;
    public LightOffCommand(Light light) { this.light = light; }
    public void execute() { light.off(); }
    public void undo() { light.on(); }
}

class DoorOpenCommand implements Command {
    private Door door;
    public DoorOpenCommand(Door door) { this.door = door; }
    public void execute() { door.open(); }
    public void undo() { door.close(); }
}

class DoorCloseCommand implements Command {
    private Door door;
    public DoorCloseCommand(Door door) { this.door = door; }
    public void execute() { door.close(); }
    public void undo() { door.open(); }
}

class TempIncreaseCommand implements Command {
    private Thermostat thermostat;
    private double delta;
    public TempIncreaseCommand(Thermostat t, double delta) { this.thermostat = t; this.delta = delta; }
    public void execute() { thermostat.increase(delta); }
    public void undo() { thermostat.decrease(delta); }
}

class TempDecreaseCommand implements Command {
    private Thermostat thermostat;
    private double delta;
    public TempDecreaseCommand(Thermostat t, double delta) { this.thermostat = t; this.delta = delta; }
    public void execute() { thermostat.decrease(delta); }
    public void undo() { thermostat.increase(delta); }
}

class TV {
    private boolean on = false;
    public void turnOn() { on = true; System.out.println("TV turned ON"); }
    public void turnOff() { on = false; System.out.println("TV turned OFF"); }
    public boolean isOn() { return on; }
}

class TVOnCommand implements Command {
    private TV tv;
    public TVOnCommand(TV tv) { this.tv = tv; }
    public void execute() { tv.turnOn(); }
    public void undo() { tv.turnOff(); }
}

class TVOffCommand implements Command {
    private TV tv;
    public TVOffCommand(TV tv) { this.tv = tv; }
    public void execute() { tv.turnOff(); }
    public void undo() { tv.turnOn(); }
}

class Invoker {
    private Deque<Command> history = new ArrayDeque<>();
    public void executeCommand(Command cmd) {
        cmd.execute();
        history.push(cmd);
    }
    public void undoLast() {
        if (history.isEmpty()) {
            System.out.println("No commands to undo");
            return;
        }
        Command cmd = history.pop();
        cmd.undo();
    }
    public void undoAll() {
        while (!history.isEmpty()) {
            history.pop().undo();
        }
    }
}

abstract class Beverage {
    public final void prepareRecipe() {
        boilWater();
        brew();
        pourInCup();
        if (customerWantsCondiments()) addCondiments();
    }
    protected void boilWater() { System.out.println("Boiling water"); }
    protected abstract void brew();
    protected void pourInCup() { System.out.println("Pouring into cup"); }
    protected abstract void addCondiments();
    protected boolean customerWantsCondiments() { return true; }
}

class Tea extends Beverage {
    protected void brew() { System.out.println("Steeping the tea"); }
    protected void addCondiments() { System.out.println("Adding lemon"); }
    protected boolean customerWantsCondiments() {
        return true;
    }
}

class Coffee extends Beverage {
    private boolean wantsCondiments;
    public Coffee(boolean wantsCondiments) { this.wantsCondiments = wantsCondiments; }
    protected void brew() { System.out.println("Dripping coffee through filter"); }
    protected void addCondiments() { System.out.println("Adding sugar and milk"); }
    protected boolean customerWantsCondiments() { return wantsCondiments; }
}

interface IMediator {
    void sendMessage(String from, String message);
    void sendPrivateMessage(String from, String to, String message);
    void addUser(User user);
    void removeUser(User user);
}

class ChatRoom implements IMediator {
    private Map<String, User> users = new HashMap<>();
    public void sendMessage(String from, String message) {
        for (User u : users.values()) {
            if (!u.getName().equals(from)) u.receive(from, message);
        }
    }
    public void sendPrivateMessage(String from, String to, String message) {
        User receiver = users.get(to);
        if (receiver != null && !receiver.getName().equals(from)) receiver.receivePrivate(from, message);
    }
    public void addUser(User user) {
        users.put(user.getName(), user);
        broadcastSystem(user.getName() + " joined the chat");
    }
    public void removeUser(User user) {
        users.remove(user.getName());
        broadcastSystem(user.getName() + " left the chat");
    }
    private void broadcastSystem(String msg) {
        for (User u : users.values()) u.receive("System", msg);
    }
}

class User {
    private String name;
    private IMediator mediator;
    public User(String name, IMediator mediator) { this.name = name; this.mediator = mediator; }
    public String getName() { return name; }
    public void send(String message) { mediator.sendMessage(name, message); }
    public void sendPrivate(String to, String message) { mediator.sendPrivateMessage(name, to, message); }
    public void receive(String from, String message) { System.out.println("[" + name + "] " + from + ": " + message); }
    public void receivePrivate(String from, String message) { System.out.println("[" + name + "] (private) " + from + ": " + message); }
    public void join() { mediator.addUser(this); }
    public void leave() { mediator.removeUser(this); }
}

public class Main {
    public static void main(String[] args) {
        Invoker inv = new Invoker();
        Light living = new Light("LivingRoom");
        Light kitchen = new Light("Kitchen");
        Door front = new Door("FrontDoor");
        Thermostat thermostat = new Thermostat(22.0);
        TV tv = new TV();
        inv.executeCommand(new LightOnCommand(living));
        inv.executeCommand(new LightOnCommand(kitchen));
        inv.executeCommand(new DoorOpenCommand(front));
        inv.executeCommand(new TempIncreaseCommand(thermostat, 2.0));
        inv.executeCommand(new TVOnCommand(tv));
        inv.undoLast();
        inv.undoLast();
        inv.executeCommand(new TVOnCommand(tv));
        inv.executeCommand(new TVOffCommand(tv));
        inv.undoLast();
        System.out.println("---- Template Method Demo ----");
        Beverage tea = new Tea();
        tea.prepareRecipe();
        Beverage coffeeWith = new Coffee(true);
        coffeeWith.prepareRecipe();
        Beverage coffeeWithout = new Coffee(false);
        coffeeWithout.prepareRecipe();
        System.out.println("---- Mediator Chat Demo ----");
        ChatRoom room = new ChatRoom();
        User alice = new User("Alice", room);
        User bob = new User("Bob", room);
        User carol = new User("Carol", room);
        alice.join();
        bob.join();
        carol.join();
        alice.send("Hello everyone!");
        bob.send("Hi Alice!");
        carol.sendPrivate("Alice", "Hey Alice, private message");
        bob.leave();
        alice.send("Bob left?");
    }
}