package com.example.feepayment.Service;

import  com.example.feepayment.Entity.User;
import java.util.List;

public interface UserService {
    User registerUser(User user);
    User getUserById(Long id);
    User getUserByUsername(String username);
    List<User> getAllUsers();
    void deleteUser(Long id);
    User authenticate(String username, String password);
}
