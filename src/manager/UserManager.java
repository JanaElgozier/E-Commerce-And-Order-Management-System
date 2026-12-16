package manager;
import java.util.*;

import model.Admin;
import model.User;
import io.FileHandler;
public class UserManager{
    private  List<User> users= new ArrayList<>();

    public UserManager() {
        loadUsers();
    }

    public List<User> getUsers() {
        return users;
    }
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
  }

    public boolean addUser(User requester, User user) {
    if (!hasPermission(requester, "MANAGE_USERS")) {
        System.out.println("Access denied: only Admin can add users.");
        return false;
    }
    if (user == null || isBlank(user.getId()) || isBlank(user.getUsername())
            || isBlank(user.getPassword()) || isBlank(user.getFullname())) {
        System.out.println("Incorrect Input Operations.");
        return false;
    }
    if (findById(user.getId()) != null) {
        System.out.println("This ID Already Exists.");
        return false;
    }
    if (findByUsername(user.getUsername()) != null) {
        System.out.println("This Username Already Exists.");
        return false;
    }
    users.add(user);
    saveUsers();
    return true;
}

public boolean deleteUser(User requester, String id) {
    if (!hasPermission(requester, "Manage_Users")) {
        System.out.println("Access denied: only Admin can delete users.");
        return false;
    }
    User u = findById(id);
    if (u == null) return false;
    if (u.getId().equalsIgnoreCase(requester.getId())) {
        System.out.println("You cannot delete yourself.");
        return false;
    }
    if (u instanceof Admin && countAdmins() <= 1) {
        System.out.println("Cannot delete the last Admin.");
        return false;
    }
    users.remove(u);
    saveUsers();
    return true;
}


public boolean updateUser(User requester, String id, String fullname, String username,String email, String phone, String password) {
    if (!hasPermission(requester, "Manage_Users")) {
        System.out.println("Access denied: only Admin can update other users.");
        return false;
    }
    return applyUpdate(id, fullname, username, email, phone, password);
}

    private int countAdmins() {
        int c = 0;
        for (User u : users) if (u instanceof Admin) c++;
        return c;
    }


    public User findById(String id) {
        if (id == null) return null;
        for (User u : users)
            if (u.getId().equalsIgnoreCase(id.trim())) return u;
        return null;
    }

    public User findByUsername(String username) {
        if (username == null) return null;
        for (User u : users)
            if (u.getUsername().equalsIgnoreCase(username.trim())) return u;
        return null;
    }

public List<User> search(User requester, String keyword) {
    List<User> result = new ArrayList<>();
    if (!hasPermission(requester, "Manage_Users")) return result;
    if (isBlank(keyword)) return result;
    String q = keyword.toLowerCase().trim();
    for (User u : users) {
        if (u.getFullname().toLowerCase().contains(q)
                || u.getUsername().toLowerCase().contains(q)
                || u.getRole().toLowerCase().contains(q)) {
            result.add(u);
        }
    }
    return result;
}

public List<User> getUsersByRole(User requester, String role) {
    List<User> result = new ArrayList<>();
    if (!hasPermission(requester, "Manage_Users")) return result;
    for (User u : users)
        if (u.getRole().equalsIgnoreCase(role)) result.add(u);
    return result;
}

private boolean applyUpdate(String id, String fullname, String username,String email, String phone, String password) {
    User u = findById(id);
    if (u == null) return false;
    if (isBlank(fullname) || isBlank(username) || isBlank(password)) {
        System.out.println("Incorrect Input Operations.");
        return false;
    }
    User other = findByUsername(username);
    if (other != null && !other.getId().equals(u.getId())) {
        System.out.println("This Username Is Already Used.");
        return false;
    }
    u.setFullname(fullname.trim());
    u.setUsername(username.trim());
    u.setEmail(email);
    u.setPhone(phone);
    u.setPassword(password);
    saveUsers();
    return true;
}

public List<User> getAllUsers(User requester) {
    if (!hasPermission(requester, "Manage_Users")) return new ArrayList<>();
    return new ArrayList<>(users);
}

    public boolean updateProfile(User current, String fullname, String username,String email, String phone, String password) {
    if (current == null || !hasPermission(current, "Update_Profile")) {
        System.out.println("Access denied.");
        return false;
    }
    return applyUpdate(current.getId(), fullname, username, email, phone, password);
}




    public boolean hasPermission(User user,String permission){
        return user!=null&& user.hasPermission(permission);
    }

    public void saveUsers() {
    FileHandler.saveToFile(users, "data/users.dat");
}

@SuppressWarnings("unchecked")
private void loadUsers() {
    Object data = FileHandler.readFromFile("data/users.dat");

    if (data instanceof List<?>) {
        users = (List<User>) data;
    }
}
}
