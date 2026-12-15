package com.example.little_explorer.parent;

import android.util.Base64;

import java.security.SecureRandom;
import java.security.MessageDigest;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PinSecurity {

    public static String generateSalt() {

        byte[] salt = new byte[16];

        new SecureRandom().nextBytes(salt);

        return Base64.encodeToString(
                salt, Base64.NO_WRAP);
    }

    public static String hashPin(String pin, String salt) {

        PBEKeySpec spec = new PBEKeySpec(
                pin.toCharArray(),
                Base64.decode(salt, Base64.NO_WRAP),
                120000,
                256);

        try {

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance(
                            "PBKDF2WithHmacSHA1");

            byte[] hash =
                    factory.generateSecret(spec).getEncoded();

            return Base64.encodeToString(
                    hash, Base64.NO_WRAP);

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to secure PIN", e);

        } finally {

            spec.clearPassword();
        }
    }

    public static boolean verifyPin(
            String pin, String salt, String savedHash) {

        byte[] actual = Base64.decode(
                hashPin(pin, salt), Base64.NO_WRAP);

        byte[] expected = Base64.decode(
                savedHash, Base64.NO_WRAP);

        return MessageDigest.isEqual(actual, expected);
    }
}
