package src.manager;
import java.util.*;
import src.model.User;
public class UserManager{
    private final List<User> users= new ArrayList<>();

    public List<User> getUsers() {
        return users;
    }
    public void addUser(User user){
        users.add(user);
    }
    public boolean deleteUser(String id){
        boolean removed=false;
        for(User u:users){
            if(u.getId().equals(id)){
                users.remove(u);
                removed=true;
                break;
            }
        }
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
    }
    public boolean hasPermission(User user,String permission){
        return user!=null&& user.hasPermission(permission);
    }
}
