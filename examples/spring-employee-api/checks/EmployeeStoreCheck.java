package com.vishwambhar.microservices.employee_service;

import java.util.concurrent.*;

public class EmployeeStoreCheck {
    public static void main(String[] args) throws Exception {
        EmployeeStore store = new EmployeeStore();
        var a = store.create(" Asha ", " Asha@example.com ");
        if (a.id() != 1 || !a.name().equals("Asha") ||
                !a.email().equals("asha@example.com") || !a.active())
            throw new AssertionError("create");
        try {
            store.create("Duplicate", "ASHA@example.com");
            throw new AssertionError("duplicate not rejected");
        } catch (EmployeeStore.DuplicateEmail expected) {}
        var b = store.create("Ravi", "ravi@example.com");
        try {
            store.replace(b.id(), "Ravi", a.email(), true);
            throw new AssertionError("replace duplicate");
        } catch (EmployeeStore.DuplicateEmail expected) {}
        if (store.setActive(a.id(), false).active()) throw new AssertionError("patch");
        if (!store.replace(a.id(), "Asha P", a.email(), true).active())
            throw new AssertionError("replace");
        if (store.findAll().size() != 2) throw new AssertionError("list");
        store.delete(b.id());
        try {
            store.find(b.id());
            throw new AssertionError("delete");
        } catch (EmployeeStore.NotFound expected) {}

        EmployeeStore concurrent = new EmployeeStore();
        ExecutorService workers = Executors.newFixedThreadPool(2);
        CountDownLatch start = new CountDownLatch(1);
        Callable<Boolean> create = () -> {
            start.await();
            try { concurrent.create("Employee", "same@example.com"); return true; }
            catch (EmployeeStore.DuplicateEmail e) { return false; }
        };
        try {
            Future<Boolean> first = workers.submit(create);
            Future<Boolean> second = workers.submit(create);
            start.countDown();
            if (first.get(2, TimeUnit.SECONDS) == second.get(2, TimeUnit.SECONDS)
                    || concurrent.findAll().size() != 1)
                throw new AssertionError("concurrent uniqueness");
        } finally {
            workers.shutdownNow();
        }
        System.out.println("EmployeeStore checks passed: create, duplicate, replace, patch, list, delete, concurrent uniqueness");
    }
}
