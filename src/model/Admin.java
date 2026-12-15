package src.model;
public class Admin extends User{

    public Admin(String id, String username, String password, String fullname, String email,String phone ) {
        super(id, username, password, fullname, email, phone,"Admin" );
    }
    @Override
    public boolean hasPermission(String permission){
    return true;
    }
    
}
