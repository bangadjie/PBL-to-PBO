package backend;

public class PlainPasswordHasher implements PasswordHasher {
    @Override
    public String hash(String rawPassword) {
        return rawPassword;
    }

    @Override
    public boolean verify(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }
        return rawPassword.equals(storedHash);
    }
}