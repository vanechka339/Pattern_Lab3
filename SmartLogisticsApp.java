import java.util.*;

// STRATEGY
interface DeliveryStrategy { void deliver(String item); }
class TruckDelivery implements DeliveryStrategy {
    public void deliver(String item) { System.out.println("[Strategy] Доставка фурою: " + item); }
}
class PlaneDelivery implements DeliveryStrategy {
    public void deliver(String item) { System.out.println("[Strategy] Авіадоставка (терміново): " + item); }
}

// STATE
interface OrderState { void next(OrderContext ctx); }
class ProcessingState implements OrderState {
    public void next(OrderContext ctx) { ctx.setState(new InTransitState()); }
    public String toString() { return "Обробка"; }
}
class InTransitState implements OrderState {
    public void next(OrderContext ctx) { System.out.println("Замовлення вже в дорозі."); }
    public String toString() { return "В дорозі"; }
}





class OrderContext {
    private OrderState state = new ProcessingState();
    public void setState(OrderState state) { this.state = state; }
    public void nextState() { state.next(this); }
    public String getStatus() { return state.toString(); }
}

// TEMPLATE METHOD (Шаблонний метод)
abstract class ParcelPacking {
    public final void pack() {
        prepareBox();
        wrapItem();
        sealBox();
    }
    private void prepareBox() { System.out.println("[Template] Підготовка коробки..."); }
    protected abstract void wrapItem();
    private void sealBox() { System.out.println("[Template] Наклеювання адреси та штрих-коду."); }
}
class FragileParcel extends ParcelPacking {
    protected void wrapItem() { System.out.println("[Template] Використання пухирчастої плівки для крихкого товару."); }
}

// COMMAND
interface Command { void execute(); }
class ShipCommand implements Command {
    private String parcelId;
    public ShipCommand(String id) { this.parcelId = id; }
    public void execute() { System.out.println("[Command] Виконано відвантаження посилки: " + parcelId); }
}


// OBSERVER (Спостерігач)
interface Observer { void update(String status); }
class Customer implements Observer {
    private String name;
    public Customer(String name) { this.name = name; }
    public void update(String status) { System.out.println("[Observer] Клієнт " + name + " отримав SMS: Ваша посилка - " + status); }
}

// CHAIN OF RESPONSIBILITY (Ланцюжок)
abstract class SortHandler {
    protected SortHandler next;
    public void setNext(SortHandler next) { this.next = next; }
    public abstract void handle(int weight);
}
class LightParcelHandler extends SortHandler {
    public void handle(int weight) {
        if (weight < 5) System.out.println("[Chain] Легка посилка (" + weight + "кг) направлена на конвеєр А.");
        else if (next != null) next.handle(weight);
    }
}
class HeavyParcelHandler extends SortHandler {
    public void handle(int weight) {
        System.out.println("[Chain] Важка посилка (" + weight + "кг) направлена на вантажопідйомник Б.");
    }
}

// MEDIATOR
class WarehouseMediator {
    public void coordinate(String worker, String task) {
        System.out.println("[Mediator] Диспетчер призначив " + worker + " завдання: " + task);
    }
}

// ITERATOR
class Inventory {
    private List<String> items = Arrays.asList("Ноутбук", "Мишка", "Монітор");
    public Iterator<String> getIterator() { return items.iterator(); }
}


//VISITOR
interface Element { void accept(Visitor v); }
class Electronics implements Element {
    public double price = 1000.0;
    public void accept(Visitor v) { v.visit(this); }
}
interface Visitor { void visit(Electronics e); }
class TaxVisitor implements Visitor {
    public void visit(Electronics e) { System.out.println("[Visitor] Митний збір на електроніку (10%): $" + (e.price * 0.1)); }
}

// MEMENTO

class AddressMemento {
    private final String address;
    public AddressMemento(String addr) { this.address = addr; }
    public String getSavedAddress() { return address; }
}

//Main
public class SmartLogisticsApp {
    public static void main(String[] args) {
        System.out.println("=== СИСТЕМА УПРАВЛІННЯ СКЛАДОМ ===\n");


        WarehouseMediator dispatcher = new WarehouseMediator();
        dispatcher.coordinate("Вантажник Іван", "Розвантаження фури №102");


        Inventory inv = new Inventory();
        System.out.print("[Iterator] Товари в замовленні: ");
        Iterator<String> it = inv.getIterator();
        while(it.hasNext()) System.out.print(it.next() + " | ");
        System.out.println();


        ParcelPacking packing = new FragileParcel();
        packing.pack();


        SortHandler s1 = new LightParcelHandler();
        SortHandler s2 = new HeavyParcelHandler();
        s1.setNext(s2);
        s1.handle(2);  // Легка
        s1.handle(15); // Важка


        OrderContext order = new OrderContext();
        Customer customer = new Customer("Олексій");
        customer.update(order.getStatus()); // Обробка
        order.nextState();
        customer.update(order.getStatus()); // В дорозі


        DeliveryStrategy strategy = new PlaneDelivery();
        strategy.deliver("iPhone 15");


        Command ship = new ShipCommand("TRK-9988");
        ship.execute();


        Electronics laptop = new Electronics();
        laptop.accept(new TaxVisitor());


        String address = "Київ, вул. Полева 1";
        AddressMemento memento = new AddressMemento(address);
        System.out.println("[Memento] Адресу '" + address + "' збережено для історії.");

    }
}