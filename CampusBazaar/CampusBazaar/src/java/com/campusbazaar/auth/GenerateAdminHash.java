package com.campusbazaar.auth;

public class GenerateAdminHash {
    public static void main(String[] args) throws Exception {

        String password = "12345";

        String hash = PasswordUtil.hash(password);

        System.out.println("GENERATED HASH:");
        System.out.println(hash);
    }
}