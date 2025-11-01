package org.ticket.booking.utils;

import org.mindrot.jbcrypt.BCrypt;

public class UserServiceUtil {
    public static String hashedPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    public static boolean checkPassword(String plainPassword, String hashedPassword) {
        // BCrypt.checkpw takes (plain, hashed)
        if (plainPassword == null || hashedPassword == null)
            return false;
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}
