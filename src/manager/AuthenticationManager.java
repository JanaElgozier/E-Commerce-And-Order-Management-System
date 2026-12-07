package src.manager;
import java.util.*;
import src.model.User;
public class AuthenticationManager{
    private final List<User> users;
    private User currentUser;

    public AuthenticationManager(List<User> users) {
        this.users = users;
    }
    public boolean login(String username,String password){
        for(User u:users){
            if(u.getUsername().equalsIgnoreCase(username)&&u.getPassword().equalsIgnoreCase(password)){
               currentUser=u; 
               return true;
            }
        }
        return false;
    }
    public void logout(){
        currentUser=null;
    }

    public User getCurrentUser() {
        return currentUser;
    }
    
}
    
   
