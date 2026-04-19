import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;
import java.util.ArrayList;
import javax.swing.JFileChooser;

public class listMaker {
    static ArrayList<String> myArrList = new ArrayList<>();
    static boolean dirty = false;
    static String currentFileName = "";

    public static void main(String[] args) {
        boolean done = false;
        Scanner in = new Scanner(System.in);
        do {
            try {
                display();
                String choice = SafeInput.getRegExString(in, "What would you like to do with your list?\n[A=Add an item, C=Clear list, D=Delete an item, I=Insert an item, M=Move an item, O=Open a list file, S=Save, Q=Quit program, V=View]", "^([aAcCdDiImMoOsSqQvV])$");
                if (choice.equalsIgnoreCase("q")) {
                    if (dirty) {
                        if (SafeInput.getYNConfirm(in, "You have unsaved changes, are you sure you want to quit?")) {
                            done = true;
                        }
                    } else {
                        done = true;
                    }
                } else if (choice.equalsIgnoreCase("a")) {
                    add(in);
                    dirty = true;
                } else if (choice.equalsIgnoreCase("D")) {
                    delete(in);
                    dirty = true;
                } else if (choice.equalsIgnoreCase("v")) {
                } else if (choice.equalsIgnoreCase("I")) {
                    insert(in);
                    dirty = true;
                } else if (choice.equalsIgnoreCase("M")) {
                    move(in);
                    dirty = true;
                } else if (choice.equalsIgnoreCase("C")) {
                    clear();
                    dirty = true;
                } else if (choice.equalsIgnoreCase("O")) {
                    openFile(in);
                } else if (choice.equalsIgnoreCase("S")) {
                    saveFile(in);
                }
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
            }
        } while (!done);
    }

    public static void clear() {
        myArrList.clear();
        System.out.println("List cleared");
    }

    public static void display() {
        for (int i = 0; i < myArrList.size(); i++) {
            System.out.print((i + 1) + ".) " + myArrList.get(i));
            System.out.println();
        }
    }

    public static void delete(Scanner pipe) {
        if (myArrList.size() > 0) {
            int m = SafeInput.getRangedInt(pipe, "Enter the location of the item you wish to delete in the list", 1, myArrList.size());
            m = m - 1;
            myArrList.remove(m);
        }
    }

    public static void add(Scanner pipe) {
        boolean loop = true;
        do {
            String item = SafeInput.getNonZeroLenString(pipe, "Enter an item to add to the list");
            myArrList.add(item);
            loop = SafeInput.getYNConfirm(pipe, "Would you like to continue adding items?");
        } while (loop);
    }

    public static void insert(Scanner pipe) {
        if (myArrList.size() > 0) {
            int place = SafeInput.getRangedInt(pipe, "Enter the place where you would like to insert the new item", 1, myArrList.size());
            place = place - 1;
            String newItem = SafeInput.getNonZeroLenString(pipe, "Enter the name of the new item");
            myArrList.add(place, newItem);
        }
    }

    public static void move(Scanner pipe) {
        if (myArrList.size() > 0) {

            int initial = SafeInput.getRangedInt(pipe, "Enter the list number for the item you wish to move", 1, myArrList.size());
            int destination = SafeInput.getRangedInt(pipe, "Enter the list number you would like to move the item to", 1, myArrList.size());
            String placeHold = myArrList.get(initial - 1);
            myArrList.remove(initial - 1);
            myArrList.add(destination - 1, placeHold);
        } else System.out.println("Your list doesn't contain any items.\n");
    }

    public static void openFile(Scanner pipe) {
        if (dirty) {
            boolean confirm = SafeInput.getYNConfirm(pipe, "You have unsaved changes, are you sure you want to open a new file without saving?");
            if (!confirm) {
                return;
            }
        }
        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(null);
        if (result == JFileChooser.APPROVE_OPTION) {
            File chosenFile = fileChooser.getSelectedFile();
            currentFileName = chosenFile.getAbsolutePath();
            System.out.println("Selected file: " + currentFileName);
            try (BufferedReader reader = new BufferedReader(new FileReader(chosenFile))) {
                String line;
                myArrList.clear();
                while ((line = reader.readLine()) != null) {
                    myArrList.add(line);
                }
                dirty = false;
            } catch (IOException e) {
                System.out.println("Error reading file: " + e.getMessage());
            }
        } else {
            System.out.println("The file selection was canceled");
        }
    }

    public static void saveFile(Scanner pipe) {
        if (currentFileName.isEmpty()) {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showSaveDialog(null);
            if (result == JFileChooser.APPROVE_OPTION) {
                File chosenFile = fileChooser.getSelectedFile();
                currentFileName = chosenFile.getAbsolutePath();
                if (!currentFileName.endsWith(".txt")) {
                    currentFileName += ".txt";
                }
            } else {
                System.out.println("Save canceled.");
                return;
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(currentFileName))) {
            for (String item : myArrList) {
                writer.write(item);
                writer.newLine();
            }
            dirty = false;
            System.out.println("File saved successfully to " + currentFileName);
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }
}









