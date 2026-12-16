package model;
public class Customer extends User{

    public Customer(String id, String username, String password, String fullname, String email, String phone) {
        super(id, username, password, fullname, email, phone, "Customer");
    }
    @Override
    public boolean hasPermission(String permission){
        return "View_profile".equalsIgnoreCase(permission) ||
                "View_own_orders".equalsIgnoreCase(permission) ||
                "Buy_Products".equalsIgnoreCase(permission)||
                "UPDATE_PROFILE".equalsIgnoreCase(permission)||
                "BROWSE_PRODUCTS".equalsIgnoreCase(permission)||
                "CANCEL_OWN_ORDER".equalsIgnoreCase(permission);
}
}  
