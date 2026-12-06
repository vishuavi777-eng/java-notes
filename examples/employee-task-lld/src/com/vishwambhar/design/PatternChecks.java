package com.vishwambhar.design;

import java.util.*;
import java.util.function.*;

// Small executable demonstrations for the original thirteen high-priority patterns.
public class PatternChecks {
    private static int passed;
    static void check(boolean condition){ if(!condition) throw new AssertionError(); }
    static void test(String name,Runnable run){ run.run();passed++;System.out.println("PASS "+name); }
    enum Settings { INSTANCE }
    interface Sender { String send(String body); }
    abstract static class Job {
        protected abstract Sender createSender();
        final String run(String text){ return createSender().send(text); }
    }
    static final class EmailJob extends Job {
        protected Sender createSender(){ return text->"email:"+text; }
    }
    record Request(String title,List<String> tags){
        Request { if(title.isBlank())throw new IllegalArgumentException();tags=List.copyOf(tags); }
        static class Builder {
            final String title;final List<String> tags=new ArrayList<>();
            Builder(String title){this.title=title;}
            Builder tag(String tag){tags.add(tag);return this;}
            Request build(){return new Request(title,tags);}
        }
    }
    static final class Publisher {
        final List<Consumer<String>> listeners;
        Publisher(List<Consumer<String>> listeners){this.listeners=List.copyOf(listeners);}
        void publish(String text){for(var listener:listeners)listener.accept(text);}
    }
    static final class Decorated implements Sender {
        final Sender delegate;final String label;
        Decorated(Sender delegate,String label){this.delegate=delegate;this.label=label;}
        public String send(String text){return label+"("+delegate.send(text)+")";}
    }
    interface Legacy { boolean deliver(String text,String phone); }
    interface SMS { boolean send(String phone,String text); }
    static final class Adapter implements SMS {
        final Legacy legacy;
        Adapter(Legacy legacy){this.legacy=legacy;}
        public boolean send(String phone,String text){return legacy.deliver(text,phone);}
    }
    static final class Facade {
        final Supplier<String> load;final UnaryOperator<String> format;
        Facade(Supplier<String> load,UnaryOperator<String> format){this.load=load;this.format=format;}
        String report(){return format.apply(load.get());}
    }
    static final class ProtectionProxy implements Sender {
        final Sender delegate;final boolean allowed;
        ProtectionProxy(Sender delegate,boolean allowed){this.delegate=delegate;this.allowed=allowed;}
        public String send(String text){if(!allowed)throw new SecurityException();return delegate.send(text);}
    }
    abstract static class Report {
        final List<String> trace=new ArrayList<>();
        final String run(){trace.add("load");String result=transform("record");trace.add("save");return result;}
        protected abstract String transform(String input);
    }
    static final class CsvReport extends Report {
        protected String transform(String input){trace.add("transform");return "csv:"+input;}
    }
    interface Handler { void check(String value); }
    static final class Chain {
        final List<Handler> handlers;
        Chain(List<Handler> handlers){this.handlers=List.copyOf(handlers);}
        void validate(String value){for(Handler handler:handlers)handler.check(value);}
    }
    interface Command { void execute(); }
    record AddCommand(List<String> receiver,String value) implements Command {
        public void execute(){receiver.add(value);}
    }
    interface State { State start();State finish(); }
    static final class Assigned implements State {
        public State start(){return new Started();}
        public State finish(){throw new IllegalStateException();}
    }
    static final class Started implements State {
        public State start(){throw new IllegalStateException();}
        public State finish(){return new Finished();}
    }
    static final class Finished implements State {
        public State start(){throw new IllegalStateException();}
        public State finish(){throw new IllegalStateException();}
    }
    static void rejects(Class<? extends Throwable> expected,Runnable body){
        try{body.run();}catch(Throwable e){if(expected.isInstance(e))return;throw new AssertionError(e);}
        throw new AssertionError("Expected rejection");
    }
    public static void main(String[] args){
        test("Singleton enum",()->check(Settings.INSTANCE==Settings.valueOf("INSTANCE")));
        test("Factory Method subclass creation hook",()->check(new EmailJob().run("task").equals("email:task")));
        test("Builder defensive copy",()->{
            var builder=new Request.Builder("task").tag("a");var result=builder.build();builder.tag("b");
            check(result.tags().equals(List.of("a")));rejects(UnsupportedOperationException.class,()->result.tags().add("x"));
        });
        test("Strategy interchangeable selection",()->{
            var a=new TaskDesign.Employee(1,true,2,0,1);var b=new TaskDesign.Employee(2,true,2,1,9);
            check(new TaskDesign.LeastLoaded().choose(List.of(a,b)).equals(a));
            check(new TaskDesign.HighestSkill().choose(List.of(a,b)).equals(b));
        });
        test("Observer independent subscribers",()->{
            List<String> seen=new ArrayList<>();new Publisher(List.of(x->seen.add("a:"+x),x->seen.add("b:"+x))).publish("task");
            check(seen.equals(List.of("a:task","b:task")));
        });
        test("Decorator wrapper order",()->check(new Decorated(new Decorated(x->x,"inner"),"outer").send("task").equals("outer(inner(task))")));
        test("Adapter translates arguments",()->check(new Adapter((text,phone)->text.equals("hi")&&phone.equals("123")).send("123","hi")));
        test("Facade coordinates subsystem",()->check(new Facade(()->"data",x->"report:"+x).report().equals("report:data")));
        test("Proxy denies before delegation",()->{
            List<String> effects=new ArrayList<>();Sender target=x->{effects.add(x);return x;};
            rejects(SecurityException.class,()->new ProtectionProxy(target,false).send("task"));check(effects.isEmpty());
            check(new ProtectionProxy(target,true).send("task").equals("task"));
        });
        test("Template Method fixed sequence",()->{
            var report=new CsvReport();check(report.run().equals("csv:record"));check(report.trace.equals(List.of("load","transform","save")));
        });
        test("Chain short circuits",()->{
            List<String> trace=new ArrayList<>();var chain=new Chain(List.of(x->{throw new IllegalArgumentException();},trace::add));
            rejects(IllegalArgumentException.class,()->chain.validate("bad"));check(trace.isEmpty());
        });
        test("Command deferred action",()->{
            List<String> state=new ArrayList<>();Command c=new AddCommand(state,"task");check(state.isEmpty());c.execute();check(state.equals(List.of("task")));
        });
        test("State delegates legal transitions",()->{
            State state=new Assigned();rejects(IllegalStateException.class,state::finish);
            var completed=state.start().finish();rejects(IllegalStateException.class,completed::start);
        });
        System.out.println(passed+" Java pattern checks passed");
    }
}
