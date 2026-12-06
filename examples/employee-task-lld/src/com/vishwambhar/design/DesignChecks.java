package com.vishwambhar.design;

import static com.vishwambhar.design.TaskDesign.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.function.IntSupplier;

public class DesignChecks {
    private static int passed;
    static void check(boolean condition,String message) { if(!condition) throw new AssertionError(message); }
    static void test(String name,Runnable body) { body.run();passed++;System.out.println("PASS "+name); }
    static void expect(Class<? extends Throwable> type,Runnable body) {
        try { body.run(); } catch(Throwable t) { if(type.isInstance(t))return;throw new AssertionError(t); }
        throw new AssertionError("Expected "+type.getSimpleName());
    }
    static OperationKey key(String value) { return new OperationKey("manager",value); }
    static MemoryRepository repo() {
        var r=new MemoryRepository();
        r.addTask(Task.open(1,"Review"));r.addTask(Task.open(2,"Follow up"));
        r.addEmployee(new Employee(10,true,1,0,5));r.addEmployee(new Employee(20,true,2,0,9));
        r.addEmployee(new Employee(30,false,50,0,99)); return r;
    }
    static AssignmentService service(MemoryRepository r) {
        return new AssignmentService(r,Map.of("load",new LeastLoaded(),"skill",new HighestSkill(),"bad",x->new Employee(999,true,1,0,0)));
    }
    static int parallel(int n,IntSupplier operation) {
        ExecutorService pool=Executors.newFixedThreadPool(n);
        CountDownLatch start=new CountDownLatch(1);
        List<Future<Integer>> futures=new ArrayList<>();
        try {
            for(int i=0;i<n;i++) futures.add(pool.submit(()->{ start.await(); return operation.getAsInt(); }));
            start.countDown();
            int result=0;
            for(var f:futures) result+=f.get(5,TimeUnit.SECONDS);
            return result;
        } catch(Exception e) {throw new AssertionError(e);}
        finally {pool.shutdownNow();}
    }
    public static void main(String[] args) {
        test("least loaded deterministic tie",()->{
            var r=repo();var t=service(r).assign(key("a"),1,0,"load");
            check(t.employeeId()==10 && t.version()==1 && r.employee(10).openTasks()==1,"assignment");
        });
        test("highest skill ignores inactive",()->{
            var r=repo();check(service(r).assign(key("a"),1,0,"skill").employeeId()==20,"skill");
        });
        test("strategy contract invalid candidate",()->{
            var r=repo();expect(Conflict.class,()->service(r).assign(key("a"),1,0,"bad"));
            check(r.events().isEmpty() && r.find(1).orElseThrow().status()==Status.OPEN,"unchanged");
        });
        test("replay returns original result",()->{
            var r=repo();var s=service(r);var first=s.assign(key("a"),1,0,"load");
            s.transition(key("b"),1,1,Status.IN_PROGRESS);
            check(s.assign(key("a"),1,0,"load").equals(first) && r.events().size()==2,"replay");
        });
        test("idempotency conflict",()->{
            var r=repo();var s=service(r);s.assign(key("a"),1,0,"load");
            expect(Conflict.class,()->s.assign(key("a"),2,0,"load"));check(r.events().size()==1,"no extra event");
        });
        test("caller scoped keys",()->{
            var r=repo();var s=service(r);s.assign(key("a"),1,0,"load");
            s.assign(new OperationKey("manager2","a"),2,0,"load");check(r.events().size()==2,"scope");
        });
        test("stale version rejected",()->{
            var r=repo();var s=service(r);s.assign(key("a"),1,0,"load");
            expect(Conflict.class,()->s.transition(key("b"),1,0,Status.IN_PROGRESS));
        });
        test("invalid transition leaves unchanged",()->{
            var r=repo();expect(Conflict.class,()->service(r).transition(key("a"),1,0,Status.COMPLETED));
            check(r.events().isEmpty(),"no event");
        });
        test("complete releases exactly once",()->{
            var r=repo();var s=service(r);s.assign(key("a"),1,0,"load");
            s.transition(key("b"),1,1,Status.IN_PROGRESS);var closed=s.transition(key("c"),1,2,Status.COMPLETED);
            check(r.employee(10).openTasks()==0 && closed.version()==3,"release");
            check(s.transition(key("c"),1,2,Status.COMPLETED).equals(closed),"replay");
            expect(Conflict.class,()->s.transition(key("d"),1,3,Status.CANCELLED));
            check(r.employee(10).openTasks()==0 && r.events().size()==3,"terminal");
        });
        test("cancel assigned releases capacity",()->{
            var r=repo();var s=service(r);s.assign(key("a"),1,0,"load");
            s.transition(key("b"),1,1,Status.CANCELLED);
            check(r.employee(10).openTasks()==0,"released");
        });
        test("cancel open no reservation",()->{
            var r=repo();service(r).transition(key("a"),1,0,Status.CANCELLED);
            check(r.employee(10).openTasks()==0,"unchanged");
        });
        test("concurrent tasks compete for last slot",()->{
            var r=new MemoryRepository();r.addTask(Task.open(1,"A"));r.addTask(Task.open(2,"B"));
            r.addEmployee(new Employee(10,true,1,0,1));var s=service(r);
            AtomicInteger ids=new AtomicInteger();
            int successes=parallel(2,()->{int id=ids.incrementAndGet();try{s.assign(key("a"+id),id,0,"load");return 1;}catch(Conflict e){return 0;}});
            check(successes==1 && r.employee(10).openTasks()==1 && r.events().size()==1,"no overbooking");
        });
        test("concurrent duplicate operation one event",()->{
            var r=repo();var s=service(r);
            int successes=parallel(8,()->{s.assign(key("same"),1,0,"load");return 1;});
            check(successes==8 && r.events().size()==1 && r.employee(10).openTasks()==1,"dedup");
        });
        test("outbox snapshots immutable",()->{
            var r=repo();service(r).assign(key("a"),1,0,"load");
            expect(UnsupportedOperationException.class,()->r.events().clear());
        });
        test("token bucket burst and refill",()->{
            AtomicLong clock=new AtomicLong();var bucket=new TokenBucket(5,2,clock::get);
            for(int i=0;i<5;i++)check(bucket.allow(),"burst");
            check(!bucket.allow(),"limit");clock.set(500_000_000L);
            check(bucket.allow() && !bucket.allow(),"refill one");clock.set(10_000_000_000L);
            for(int i=0;i<5;i++)check(bucket.allow(),"capacity capped");
            check(!bucket.allow(),"cap");
        });
        test("token bucket concurrent cap",()->{
            var b=new TokenBucket(3,1,()->0L);
            check(parallel(12,()->b.allow()?1:0)==3,"atomic tokens");
        });
        test("parking fit duplicate exit and duration",()->{
            AtomicReference<Instant> time=new AtomicReference<>(Instant.EPOCH);
            var p=new ParkingLot(List.of(new ParkingLot.Spot(1,ParkingLot.Size.SMALL)),
                spots->spots.get(0),d->ParkingLot.hourlyFee(d,100),time::get);
            expect(IllegalStateException.class,()->p.enter(new ParkingLot.Vehicle("large",ParkingLot.Size.LARGE)));
            var v=new ParkingLot.Vehicle("small",ParkingLot.Size.SMALL);
            var t=p.enter(v);
            expect(IllegalStateException.class,()->p.enter(v));
            time.set(Instant.EPOCH.plusSeconds(3601));
            check(p.exit(t.id()).feeMinorUnits()==200 && p.occupiedCount()==0,"ceil and release");
            expect(IllegalStateException.class,()->p.exit(t.id()));
            check(ParkingLot.hourlyFee(Duration.ZERO,100)==0,"zero duration");
        });
        test("parking concurrent entry one spot",()->{
            var p=new ParkingLot(List.of(new ParkingLot.Spot(1,ParkingLot.Size.LARGE)),spots->spots.get(0),
                d->ParkingLot.hourlyFee(d,100),()->Instant.EPOCH);
            AtomicInteger ids=new AtomicInteger();
            int successes=parallel(6,()->{try{p.enter(new ParkingLot.Vehicle("v"+ids.incrementAndGet(),ParkingLot.Size.SMALL));return 1;}catch(IllegalStateException e){return 0;}});
            check(successes==1 && p.occupiedCount()==1,"capacity");
        });
        System.out.println(passed+" Java design checks passed");
    }
}
