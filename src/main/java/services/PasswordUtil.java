package services;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    // Turns a password into a hash, so the real password is never saved in the database
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    // Checks if a typed password matches the hash from the database
    public static boolean checkPassword(String plainPassword, String hashedPasswordFromDB) {
        return BCrypt.checkpw(plainPassword, hashedPasswordFromDB);
    }
}