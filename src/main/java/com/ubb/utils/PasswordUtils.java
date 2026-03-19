package com.ubb.utils;

import java.math.BigInteger;
import java.security.MessageDigest;

public class PasswordUtils {
    public static String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes());

            BigInteger no = new BigInteger(1, digest);
            String hash = no.toString(16);

            while (hash.length() < 32) hash = "0" + hash;
            return hash;

        } catch (Exception e) {
            throw new RuntimeException("MD5 error", e);
        }
    }
}
