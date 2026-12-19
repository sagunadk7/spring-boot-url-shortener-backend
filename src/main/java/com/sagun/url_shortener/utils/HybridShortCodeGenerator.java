package com.sagun.url_shortener.utils;

import java.security.SecureRandom;

public class HybridShortCodeGenerator {

    private static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private final static int BASE = ALPHABET.length();
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generate(Long userId) {

        if(userId < 0 ){
            throw new IllegalArgumentException("userId must be non-negative");
        }

        String timePart = toBase62(System.currentTimeMillis());
        String userPart = toBase62(userId);
        String randomPart = randomBase62(3);

        String code = timePart + userPart + randomPart;

        if(code.length() > 16){
            throw new IllegalStateException("Generated code exceeded 16 characters");
        }

        return code;

    }

    private static String toBase62(long num){
        if(num == 0) return "0";
        StringBuilder sb = new StringBuilder();
        while(num>0){
            sb.append(ALPHABET.charAt((int)(num%BASE)));
            num /= BASE;
        }
        return sb.reverse().toString();
    }

    private static String randomBase62(int length){
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < length; i++){
            sb.append(ALPHABET.charAt(RANDOM.nextInt(BASE)));
        }
        return sb.toString();
    }

}
