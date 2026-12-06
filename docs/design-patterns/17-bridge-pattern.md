# Bridge Pattern

**Intent:** decouple an abstraction from its implementation so two independently varying dimensions do not create a subclass for every combination.

~~~java
interface Delivery { void deliver(String body); }
abstract class Notification {
    protected final Delivery delivery;
    Notification(Delivery delivery) { this.delivery = delivery; }
    abstract void notifyUser(String detail);
}
final class TaskReminder extends Notification {
    TaskReminder(Delivery delivery) { super(delivery); }
    void notifyUser(String detail) { delivery.deliver("Reminder: " + detail); }
}
~~~

Reminder/report/assignment types vary independently from email/SMS/push transport. A bridge is designed around independent dimensions; Adapter usually fits an existing incompatible API. Strategy has similar composition but focuses on interchangeable algorithm behavior.

**Interview answer:** Bridge uses composition to let abstraction and implementation evolve independently, avoiding a cross-product of subclasses.
