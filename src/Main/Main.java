package main;

import java.util.Scanner;
import config.config; 

public class Main {
    
    private static final Scanner sc = new Scanner(System.in);
    private static final config conf = new config();
    
    public static void main(String[] args) {
        
        Main app = new Main(); 
        
        String resp = "yes";
        
        do{
            System.out.println("\n===== VEHICLE & OWNER MANAGEMENT SYSTEM =====");
            System.out.println("1. ADD Owner & Vehicle");
            System.out.println("2. VIEW Records");
            System.out.println("3. UPDATE Records");
            System.out.println("4. DELETE Records");
            System.out.println("5. EXIT");

            System.out.print("Enter Action: ");
            
            if (!sc.hasNextInt()) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
                continue;
            }
            
            int action = sc.nextInt();
            sc.nextLine();
            
            switch(action){
                case 1:
                    app.addOwnerAndVehicle();
                    break;
                case 2:
                    app.viewRecordsMenu();
                    break;
                case 3:
                    app.updateRecordsMenu();
                    break;
                case 4:
                    app.deleteRecordsMenu();
                    break;
                case 5:
                    System.out.println("Exiting application.");
                    resp = "no"; 
                    continue; 
                default:
                    System.out.println("Invalid option.");
                    break;
            }
            
            if (action != 5) {
                System.out.print("Continue? (yes/no): ");
                resp = sc.nextLine();
            } else {
                break;
            }

        }while(resp.equalsIgnoreCase("yes"));
        
        System.out.println("Thank You!");
        sc.close();
    }
    
    
    public void addOwnerAndVehicle(){
        System.out.println("\n--- ADD OWNER ---");
        System.out.print("Owner Name: ");
        String oname = sc.nextLine(); 
        System.out.print("License: ");
        String license = sc.nextLine();
        System.out.print("Contact: ");
        String contact = sc.nextLine();

        String ownerSql = "INSERT INTO tbl_owners (O_name, O_license, O_contact, O_status) VALUES (?, ?, ?, 'Active')";
        conf.addRecord(ownerSql, oname, license, contact);
        
        System.out.println("\n--- ADD VEHICLE ---");
        System.out.print("Enter Owner ID: ");
        if (!sc.hasNextInt()) { System.err.println("Invalid Owner ID. Operation cancelled."); sc.nextLine(); return; }
        int ownerId = sc.nextInt(); sc.nextLine();

        System.out.print("Plate Number: ");
        String plate = sc.nextLine(); 
        System.out.print("Brand: ");
        String brand = sc.nextLine();
        System.out.print("Model: ");
        String model = sc.nextLine();
        
        String vehicleSql = "INSERT INTO tbl_vehicles (V_plate, V_brand, V_model, O_id) VALUES (?, ?, ?, ?)";
        conf.addRecord(vehicleSql, plate, brand, model, ownerId);
    }
    
    private void viewRecordsMenu() {
        System.out.println("\n--- VIEW RECORDS ---");
        System.out.println("1. Owners");
        System.out.println("2. Vehicles (Full Details)");
        System.out.print("Enter choice (1 or 2): ");
        
        if (!sc.hasNextInt()) { System.out.println("Invalid choice."); sc.nextLine(); return; }
        int choice = sc.nextInt(); sc.nextLine();
        
        if (choice == 1) {
            String qry = "SELECT O_id, O_name, O_license, O_contact, O_status FROM tbl_owners";
            String[] hdrs = {"ID", "Name", "License", "Contact", "Status"};
            String[] clms = {"O_id", "O_name", "O_license", "O_contact", "O_status"};
            conf.viewRecords(qry, hdrs, clms);
        } else if (choice == 2) {
            String qry = "SELECT t1.V_id, t1.V_plate, t1.V_brand, t1.V_model, t2.O_name AS OwnerName, t2.O_license FROM tbl_vehicles t1 JOIN tbl_owners t2 ON t1.O_id = t2.O_id";
            String[] hdrs = {"V_ID", "Plate", "Brand", "Model", "Owner Name", "License"};
            String[] clms = {"V_id", "V_plate", "V_brand", "V_model", "OwnerName", "O_license"};
            conf.viewRecords(qry, hdrs, clms);
        } else {
            System.out.println("Invalid view option.");
        }
    }
    
    private void updateRecordsMenu(){
        System.out.println("\n--- UPDATE RECORDS ---");
        System.out.println("1. Update Owner Status");
        System.out.println("2. Update Vehicle Model");
        System.out.print("Enter choice (1 or 2): ");
        
        if (!sc.hasNextInt()) { System.out.println("Invalid choice."); sc.nextLine(); return; }
        int choice = sc.nextInt(); sc.nextLine();
        
        if (choice == 1) {
            viewOwnerStatusUpdate();
        } else if (choice == 2) {
            viewVehicleUpdate();
        } else {
            System.out.println("Invalid update option.");
        }
    }

    private void viewOwnerStatusUpdate() {
        String qry = "SELECT O_id, O_name, O_status FROM tbl_owners";
        String[] hdrs = {"ID", "Name", "Status"};
        String[] clms = {"O_id", "O_name", "O_status"};
        conf.viewRecords(qry, hdrs, clms);
        
        System.out.print("Enter Owner ID to update: ");
        if (!sc.hasNextInt()) { System.err.println("Invalid ID."); sc.nextLine(); return; }
        int id = sc.nextInt(); sc.nextLine();
        
        System.out.print("Enter new Status: ");
        String nstatus = sc.nextLine();
        
        String updateQry = "UPDATE tbl_owners SET O_status = ? WHERE O_id = ?";
        conf.updateRecord(updateQry, nstatus, id);
    }

    private void viewVehicleUpdate() {
        String qry = "SELECT V_id, V_plate, V_model FROM tbl_vehicles";
        String[] hdrs = {"ID", "Plate", "Model"};
        String[] clms = {"V_id", "V_plate", "V_model"};
        conf.viewRecords(qry, hdrs, clms);
        
        System.out.print("Enter Vehicle ID to update: ");
        if (!sc.hasNextInt()) { System.err.println("Invalid ID."); sc.nextLine(); return; }
        int id = sc.nextInt(); sc.nextLine();
        
        System.out.print("Enter new Model: ");
        String nmodel = sc.nextLine();
        
        String updateQry = "UPDATE tbl_vehicles SET V_model = ? WHERE V_id = ?";
        conf.updateRecord(updateQry, nmodel, id);
    }
    
    private void deleteRecordsMenu(){
        System.out.println("\n--- DELETE RECORDS ---");
        System.out.println("1. Owner (Deletes all vehicles)");
        System.out.println("2. Vehicle");
        System.out.print("Enter choice (1 or 2): ");
        
        if (!sc.hasNextInt()) { System.out.println("Invalid choice."); sc.nextLine(); return; }
        int choice = sc.nextInt(); sc.nextLine();
        
        if (choice == 1) {
            deleteOwner();
        } else if (choice == 2) {
            deleteVehicle();
        } else {
            System.out.println("Invalid delete option.");
        }
    }

    private void deleteOwner(){
        System.out.println("\n--- DELETE OWNER ---");
        System.out.print("Enter Owner ID: ");
        
        if (!sc.hasNextInt()) { System.err.println("Invalid ID format. Operation cancelled."); sc.nextLine(); return; }
        int id = sc.nextInt(); sc.nextLine();
        
        String qry = "DELETE FROM tbl_owners WHERE O_id = ?";
        conf.deleteRecord(qry, id);
    }
    
    private void deleteVehicle(){
        System.out.println("\n--- DELETE VEHICLE ---");
        System.out.print("Enter Vehicle ID: ");
        
        if (!sc.hasNextInt()) { System.err.println("Invalid ID format. Operation cancelled."); sc.nextLine(); return; }
        int id = sc.nextInt(); sc.nextLine();
        
        String qry = "DELETE FROM tbl_vehicles WHERE V_id = ?";
        conf.deleteRecord(qry, id);
    }
}