package com.jjcglxt.service;

import com.jjcglxt.dao.UserDao;
import com.jjcglxt.model.Role;
import com.jjcglxt.model.User;
import java.util.Optional;
import org.mindrot.jbcrypt.BCrypt;

public class AuthService {
    private final UserDao userDao = new UserDao();

    public Optional<User> login(String username, String password) {
        Optional<User> u = userDao.findByUsername(username);
        if (u.isPresent()) {
            if (BCrypt.checkpw(password, u.get().getPasswordHash())) return u;
        }
        return Optional.empty();
    }

    public Optional<User> register(String username, String password) {
        if (userDao.findByUsername(username).isPresent()) return Optional.empty();
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        User u = userDao.create(username, hash, Role.用户);
        return Optional.of(u);
    }

    public boolean changePassword(String username, String oldPwd, String newPwd) {
        Optional<User> u = userDao.findByUsername(username);
        if (u.isEmpty()) return false;
        if (!BCrypt.checkpw(oldPwd, u.get().getPasswordHash())) return false;
        String newHash = BCrypt.hashpw(newPwd, BCrypt.gensalt());
        userDao.updatePassword(u.get().getId(), newHash);
        return true;
    }
}

