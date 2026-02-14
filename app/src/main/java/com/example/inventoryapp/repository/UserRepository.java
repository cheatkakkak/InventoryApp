package com.example.inventoryapp.repository;

import android.content.Context;
import com.example.inventoryapp.dao.UserDao;
import com.example.inventoryapp.model.User;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

public class UserRepository {
    private UserDao userDao;

    public UserRepository(Context context) {
        userDao = new UserDao(context);
    }

    public void open() {
        userDao.open();
    }

    public void close() {
        userDao.close();
    }

    // --- User CRUD operations ---

    public long addUser(User user) {
        // Hash password before saving
        user.setPassword(hashPassword(user.getPassword()));
        return userDao.addUser(user);
    }

    public User getUser(int id) {
        return userDao.getUser(id);
    }

    public User getUserByUsername(String username) {
        return userDao.getUserByUsername(username);
    }

    public List<User> getAllUsers() {
        return userDao.getAllUsers();
    }

    public int updateUser(User user) {
        // Optionally hash password if updated
        user.setPassword(hashPassword(user.getPassword()));
        return userDao.updateUser(user);
    }

    public int deleteUser(int userId) {
        return userDao.deleteUser(userId);
    }

    public int getTotalUsersCount() {
        return userDao.getTotalUsersCount();
    }

    // --- Authentication & Security ---

    public boolean authenticate(String username, String password) {
        String hashedPassword = hashPassword(password);
        return userDao.authenticateUser(username, hashedPassword);
    }

    public boolean doesUsernameExist(String username) {
        return userDao.isUsernameExists(username);
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        User user = userDao.getUser(userId);
        if (user != null && user.getPassword().equals(hashPassword(oldPassword))) {
            user.setPassword(hashPassword(newPassword));
            userDao.updateUser(user);
            return true;
        }
        return false;
    }

    // --- Helper: Simple SHA-256 hash ---
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return password; // fallback (not recommended)
        }
    }
}
