import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String plainPassword = "123456";
        String hashedPassword = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8ioctKcng5c2ZqGZzKUUMdl4bNkAe";
        
        boolean matches = encoder.matches(plainPassword, hashedPassword);
        // Password matches: " + matches

        String newHash = encoder.encode(plainPassword);
        // New hash: " + newHash
        // New hash matches: " + encoder.matches(plainPassword, newHash)
    }
}