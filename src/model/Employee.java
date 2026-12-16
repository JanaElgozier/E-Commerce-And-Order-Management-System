package model;

public class Employee extends User{

    public Employee(String id, String username, String password, String fullname, String email, String phone) {
        super(id, username, password, fullname, email, phone, "Employee");
    }
    @Override
    public boolean hasPermission(String permission){
        return "Manage_Orders".equalsIgnoreCase(permission)||
                "View_Profile".equalsIgnoreCase(permission)||
                "UPDATE_PROFILE".equalsIgnoreCase(permission)||
                "DELETE_PROFILE".equalsIgnoreCase(permission)||
                "BROWSE_PRODUCTS".equalsIgnoreCase(permission);


    }
}
