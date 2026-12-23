
package duconnect.service;

import java.util.Collections;
import java.util.List;
import duconnect.model.user.User;
import duconnect.exception.InvalidLoginException;

import java.util.ArrayList;

public class AuthService {

    private final ArrayList<User> users;

    public AuthService() {
        users = new ArrayList<>();
    }

    // Register a new user
    public void register(User user) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }

        // Check whether the email is already registered
        for (User existingUser : users) {

            if (existingUser.getEmail().equalsIgnoreCase(user.getEmail())) {
                throw new IllegalArgumentException(
                        "An account with this email already exists."
                );
            }
        }

        users.add(user);
    }

    public List<User> getUsers() {
        return Collections.unmodifiableList(users);
    }

    // Authenticate an existing user
    public User login(String email, String passwordHash)
            throws InvalidLoginException {

        if (email == null || passwordHash == null) {
            throw new InvalidLoginException("Invalid email or password.");
        }

        for (User user : users) {

            if (user.getEmail().equalsIgnoreCase(email.trim())
                    && user.getPasswordHash().equals(passwordHash)
                    && user.isActive()) {

                return user;
            }
        }

        throw new InvalidLoginException("Invalid email or password.");
    }

    public int getUserCount() {
        return users.size();
    }
}
