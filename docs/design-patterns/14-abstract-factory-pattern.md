# Abstract Factory Pattern

**Intent:** create a related family of products without exposing platform-specific concrete classes. Factory Method creates one product through subclass override; Abstract Factory groups creation operations.

~~~java
interface ChannelSender { void send(String text); }
interface ChannelFormatter { String format(String title); }
interface NotificationFamily {
    ChannelSender sender();
    ChannelFormatter formatter();
}
final class EmailFamily implements NotificationFamily {
    public ChannelSender sender() { return System.out::println; }
    public ChannelFormatter formatter() { return title -> "Subject: " + title; }
}
~~~

A client uses the family to create compatible formatter and sender. Add another family without changing the client; adding a new product operation requires changing each family. Do not create a complex hierarchy when a single factory/constructor suffices.

**Interview answer:** Abstract Factory creates a compatible product family; Factory Method defers one creation operation, and Strategy varies an algorithm.
