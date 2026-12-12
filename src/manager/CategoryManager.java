package src.manager;

import src.model.Category;
import java.util.ArrayList;
import java.util.List;

public class CategoryManager{
    private static List<Category> categories = new ArrayList<>();

    // Add Category
    public boolean addCategory(Category c){
        if(c == null || c.getName() == null || c.getName().trim().isEmpty() || 
        c.getCategoryId() == null || c.getCategoryId().trim().isEmpty()){
            return false;
        }

        if(findById(c.getCategoryId()) != null){
            System.out.println("This Category Already Exists.");
            return false;
        }

        categories.add(c);
        return true;
    }
    
    // Search & Find By Id
    public Category findById(String categoryId){
        if(categoryId == null) return null;
        
        for(Category c: categories){
            if(c.getCategoryId().equalsIgnoreCase(categoryId.trim()))
                return c;
        }
        
        return null;
    }
    
    // Update Category
    public boolean updateCategory(String categoryId, String newName, String newDescription){
        Category c = findById(categoryId);
        if(c == null){
            System.out.println("This Category Does Not Exist.");
            return false;
        }
        
        if(newName == null || newName.trim().isEmpty() || newDescription == null || newDescription.trim().isEmpty()){
            System.out.println("Incorrect Input Operations.");
            return false;
        }

        c.setName(newName.trim());
        c.setDescription(newDescription.trim());
        return true;
    }

    //Delete Category
    public boolean deleteCategory(String categoryId){
        Category c = findById(categoryId);
        if(c == null){
            System.out.println("This Category Does Not Exist.");
            return false;
        }

        categories.remove(c);
        return true;
    }

    // Get All Categories
    public List<Category> getAllCategories(){
        return new ArrayList<>(categories);
    }

    // Search Categories by Name or ID
    public List<Category> searchCategories(String keyword) {
        List<Category> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }

        String lowerKey = keyword.toLowerCase().trim();
        for (Category c : categories) {
            if (c.getName().toLowerCase().contains(lowerKey) ||
                c.getCategoryId().toLowerCase().contains(lowerKey)) {
                results.add(c);
            }
        }
        return results;
    }
}