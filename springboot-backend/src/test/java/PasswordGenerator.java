import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("请提供要加密的密码作为参数");
            return;
        }
        
        String plainPassword = args[0];
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hashedPassword = encoder.encode(plainPassword);
        
        System.out.println("原始密码: " + plainPassword);
        System.out.println("加密后密码: " + hashedPassword);
        
        // 验证加密是否正确
        boolean matches = encoder.matches(plainPassword, hashedPassword);
        System.out.println("验证结果: " + matches);
    }
}