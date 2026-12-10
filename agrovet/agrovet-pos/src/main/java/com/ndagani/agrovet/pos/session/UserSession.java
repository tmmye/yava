package com.ndagani.agrovet.pos.session;

import com.ndagani.agrovet.common.model.Role;
import com.ndagani.agrovet.common.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserSession {

    private User currentUser;

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public void clear() {
        this.currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public Role getRole() {
        return currentUser == null ? null : currentUser.getRole();
    }
}
