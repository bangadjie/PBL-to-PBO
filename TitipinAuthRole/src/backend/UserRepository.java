package backend;

import java.util.ArrayList;

public interface UserRepository {
    User findByEmail(String email);
    User findByNim(String nim);
    ArrayList<User> findAll();
    boolean existsNim(String nim);
    boolean existsEmail(String email);
    void save(User user);
    void updateRoleAndStatus(String nim, String roleBaru, String statusBaru);
}