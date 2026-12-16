package io;

import java.io.*;

public class FileHandler {

    public static void saveToFile(Object data, String fileName) {
        File file = new File(fileName);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();  
        }

        try (ObjectOutputStream out =new ObjectOutputStream(new FileOutputStream(fileName))) {

            out.writeObject(data);

        } catch (IOException e) {
            System.out.println("Error Saving File: " + e.getMessage());
        }
    }

    public static Object readFromFile(String fileName) {

        try (ObjectInputStream in =
                new ObjectInputStream(new FileInputStream(fileName))) {

            return in.readObject();

        } catch (FileNotFoundException e) {
            return null;

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error Reading File: " + e.getMessage());
            return null;
        }
    }
}