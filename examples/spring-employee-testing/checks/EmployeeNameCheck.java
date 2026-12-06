package com.vishwambhar.microservices.employee_service;

public class EmployeeNameCheck {
    public static void main(String[] args) {
        for (String input : new String[]{"Asha", " Asha ", "\tAsha\n"}) {
            if (!EmployeeName.normalize(input).equals("Asha")) throw new AssertionError();
        }
        for (String input : new String[]{null, "", " ", "\t"}) {
            try {
                EmployeeName.normalize(input);
                throw new AssertionError("Missing rejection");
            } catch (IllegalArgumentException expected) {
                if (!"Name is required".equals(expected.getMessage())) throw new AssertionError();
            }
        }
        System.out.println("EmployeeName: 7 dependency-free cases passed");
    }
}
