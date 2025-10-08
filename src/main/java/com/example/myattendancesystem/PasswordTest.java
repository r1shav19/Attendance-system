package com.example.myattendancesystem;

public class PasswordTest {
    public static void main(String[] args) {
        String password = "password";
        String hash = String.valueOf(password.hashCode());
        System.out.println("Password: " + password);
        System.out.println("Hash: " + hash);
        System.out.println("Hash matches: " + hash.equals("-1141324471"));
    }
}
