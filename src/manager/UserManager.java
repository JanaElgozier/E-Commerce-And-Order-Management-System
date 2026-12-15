package manager;
import java.util.*;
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
    public void addUser(User user){
        users.add(user);
        saveUsers();
    }
    public boolean deleteUser(String id){
        boolean removed=false;
        for(User u:users){
            if(u.getId().equals(id)){
                users.remove(u);
                removed=true;
                break;
            }
        }saveUsers();
        return removed;
    }
    public User findById(String id){
        for(User u:users){
        if(u.getId().equals(id)){
           return u ;
        }
            if(u.getId().equals(id)){
            return u ;
            }
        } 
        return null;
    }
    public List<User> search(String keyword){
        List<User> result=  new ArrayList<>();
        String q=keyword.toLowerCase();
        for(User u:users){
            if(u.getFullname().toLowerCase().contains(q)
                  || u.getUsername().toLowerCase().contains(q)
                  || u.getRole().toLowerCase().contains(q)){
                result.add(u);
            }
        }
        return result;
    }
    public void updateUser(String id,String fullname,String username,String email,String phone,String password){
        User u=findById(id);
        if(u!=null){
        u.setEmail(email);
        u.setFullname(fullname);
        u.setPassword(password);
        u.setPhone(phone);
        u.setUsername(username);
        }
        saveUsers();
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
