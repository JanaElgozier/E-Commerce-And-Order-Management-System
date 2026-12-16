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

    public boolean addUser(User user){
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

    public boolean deleteUser(String id, String requesterId) {
        User u = findById(id);
        if (u == null) return false;
        if (u.getId().equals(requesterId)) {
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

    public List<User> search(String keyword){
        List<User> result=  new ArrayList<>();
        if (isBlank(keyword)) return result;
        String q=keyword.toLowerCase().trim();
        for(User u:users){
            if(u.getFullname().toLowerCase().contains(q)
                || u.getUsername().toLowerCase().contains(q)
                || u.getRole().toLowerCase().contains(q)){
                result.add(u);
            }
        }
        return result;
    }

    public List<User> getUsersByRole(String role) {
        List<User> result = new ArrayList<>();
        for (User u : users)
            if (u.getRole().equalsIgnoreCase(role)) result.add(u);
        return result;
    }

    public boolean updateUser(String id, String fullname, String username,String email, String phone, String password) {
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

        public boolean updateProfile(User current, String fullname, String username,String email, String phone, String password) {
        if (current == null) return false;
        return updateUser(current.getId(), fullname, username, email, phone, password);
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
