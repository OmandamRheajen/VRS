package main;

import java.util.Scanner;
import config.config; 
import java.sql.Connection;
import java.time.LocalDate;

public class Main {
    
    // Centralized Resources (Instance variables)
    private final Scanner sc = new Scanner(System.in);
    private final config conf = new config();
    
    public static void main(String[] args) {
        // Create an instance of Main to hold state and call non-static methods
        Main app = new Main();
        
        // Use the static connectDB from config
        Connection con = config.connectDB(); 
        if (con == null) {
            System.out.println("Cannot proceed without a database connection.");
            return;
        }
        
        app.runApplication();
        
        app.sc.close(); 
    }
    
    /**
     * Main application loop that shows the operator menu.
     */
    private void runApplication() {
        int choice = -1;
        while (choice != 0) {
            System.out.println("\n===== VEHICLES AND OWNER REGISTRATION SYSTEM: MAIN MENU =====");
            System.out.println("--- I. Vehicle Owner Records ---");
            System.out.println("1. Register New Owner");
            System.out.println("2. View All Owners");
            System.out.println("3. Update Owner Profile");
            System.out.println("4. Delete Owner Record");
            System.out.println("\n");
            System.out.println("--- II. Vehicle Records ---");
            System.out.println("5. Register New Vehicle & Initial Registration");
            System.out.println("6. Search Vehicle by Plate Number");
            System.out.println("7. Update Vehicle Details");
            System.out.println("8. Decommission Vehicle");
            System.out.println("\n");
            System.out.println("--- III. Registration Transactions ---");
            System.out.println("9. Process Change of Ownership");
            System.out.println("10. Process Registration Renewal");
            
            System.out.println("0. Exit System");
            System.out.print("Enter Choice: ");
            
            if (!sc.hasNextInt()) { 
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine(); // Consume invalid input
                continue; // Restart loop
            }
            
            choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            switch (choice) {
                case 1: registerNewOwner(); break;
                case 2: viewOwners(); break;
                case 3: viewOwners(); updateOwnerProfile(); break;
                case 4: viewOwners(); removeOwnerRecord(); break;
                case 5: registerNewVehicle(); break;
                case 6: searchVehicleByPlate(); break;
                case 7: viewVehicles(); updateVehicleDetails(); break;
                case 8: viewVehicles(); decommissionVehicle(); break;
                case 9: processOwnershipTransfer(); break;
                case 10: processRegistrationRenewal(); break;
                case 0: System.out.println("VRS System Shutting Down. Goodbye!"); break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        }
    }
    
    // =========================================================================
    //             I. OWNER MANAGEMENT (CRUD)
    // =========================================================================

    /** Register New Owner */
    private void registerNewOwner() {
        System.out.println("\n--- 1. REGISTER NEW OWNER ---");
        
        System.out.print("Full Name: "); String name = sc.nextLine();
        System.out.print("Address: "); String address = sc.nextLine();
        System.out.print("Driver License (Unique ID): "); String license = sc.nextLine();
        System.out.print("Contact Number: "); String contact = sc.nextLine();
        System.out.print("Email: "); String email = sc.nextLine();

        String sql = "INSERT INTO tbl_users (U_name, U_address, U_driverlicense, U_contact, U_email, U_Status) VALUES (?, ?, ?, ?, ?, ?)";
        conf.executeUpdate(sql, name, address, license, contact, email, "Active");
    }

    /** View Owner Details (Read) */
    private void viewOwners() {
        System.out.println("\n--- 2. VIEW ALL OWNER DETAILS ---");
        String qry = "SELECT U_id, U_name, U_driverlicense, U_address, U_contact, U_email, U_Status FROM tbl_users";
        String[] hdrs = {"Owner ID", "Name", "License ID", "Address", "Contact", "Email", "Status"};
        // Column names are the same (U_id, U_name, etc.)
        String[] clms = {"U_id", "U_name", "U_driverlicense", "U_address", "U_contact", "U_email", "U_Status"}; 
        conf.viewRecords(qry, hdrs, clms);
    }
    
    /** Update Owner Profile */
    private void updateOwnerProfile() {
        System.out.println("\n--- 3. UPDATE OWNER PROFILE ---");
        System.out.print("Enter the **Owner ID** of the Owner to Update: ");
        if (!sc.hasNextInt()) { System.out.println("Invalid ID format. Must be a number."); sc.nextLine(); return; }
        int id = sc.nextInt(); sc.nextLine(); 
        
        System.out.print("Enter new Contact Number: "); String nContact = sc.nextLine();
        System.out.print("Enter new Address: "); String nAddress = sc.nextLine();
        System.out.print("Enter new Email: "); String nEmail = sc.nextLine();
        
        String qry = "UPDATE tbl_users SET U_contact=?, U_address=?, U_email=? WHERE U_id = ?";
        conf.executeUpdate(qry, nContact, nAddress, nEmail, id);
    }

    /** Remove Owner Record (Delete) */
    private void removeOwnerRecord() {
        System.out.println("\n--- 4. DELETE OWNER RECORD ---");
        System.out.println("WARNING: This should only be done if the owner has no active vehicle registrations.");
        System.out.print("Enter the **Owner ID** to DELETE: ");
        if (!sc.hasNextInt()) { System.out.println("Invalid ID format. Must be a number."); sc.nextLine(); return; }
        int id = sc.nextInt(); sc.nextLine();
        
        String qry = "DELETE FROM tbl_users WHERE U_id = ?";
        conf.executeUpdate(qry, id);
    }

    // =========================================================================
    //             II. VEHICLE MANAGEMENT (CRUD)
    // =========================================================================
    
    /** Register New Vehicle (Create/Initial Link) */
    private void registerNewVehicle() {
        System.out.println("\n--- 5. REGISTER NEW VEHICLE & INITIAL REGISTRATION ---");
        
        // 1. Get Owner ID
        viewOwners();
        System.out.print("Enter the **Owner ID** who is registering this vehicle: ");
        if (!sc.hasNextInt()) { System.out.println("Invalid Owner ID. Must be a number."); sc.nextLine(); return; }
        int uId = sc.nextInt(); sc.nextLine();

        // 2. Get Vehicle Details
        System.out.print("Plate Number (Unique ID): "); String plate = sc.nextLine();
        System.out.print("Brand: "); String brand = sc.nextLine();
        System.out.print("Model: "); String model = sc.nextLine();
        System.out.print("Year: "); String year = sc.nextLine();
        System.out.print("Color: "); String color = sc.nextLine();

        // 3. Insert into tbl_vehicles
        String vehicleSql = "INSERT INTO tbl_vehicles (V_plate_number, V_brand, V_model, V_year, V_color) VALUES (?, ?, ?, ?, ?)";
        conf.executeUpdate(vehicleSql, plate, brand, model, year, color);
        
        // NOTE: Operator must look up the V_id after insertion or use another method to retrieve it.
        System.out.print("Enter the **Vehicle ID** of the vehicle you JUST created (check your DB): ");
        if (!sc.hasNextInt()) { System.out.println("Invalid Vehicle ID. Registration link failed."); sc.nextLine(); return; }
        int vId = sc.nextInt(); sc.nextLine();

        // 4. Create Initial Registration (Link)
        String regDate = LocalDate.now().toString();
        String expiryDate = LocalDate.now().plusYears(1).toString();
        
        String regSql = "INSERT INTO tbl_registration (R_Date, R_ExpiryDate, R_payment_status, U_id, V_id) VALUES (?, ?, 'PAID', ?, ?)";
        conf.executeUpdate(regSql, regDate, expiryDate, uId, vId);
    }
    
    /** Search Vehicle by VIN/Plate (Read) */
    private void searchVehicleByPlate() {
        System.out.println("\n--- 6. SEARCH VEHICLE BY PLATE ---");
        System.out.print("Enter Vehicle Plate Number: ");
        String plateNo = sc.nextLine();

        String qry = "SELECT " + 
                     "t3.V_plate_number, t3.V_brand, t3.V_model, t3.V_year, t3.V_color, " + 
                     "t1.R_Date, t1.R_ExpiryDate, t1.R_payment_status, " + 
                     "t2.U_name AS Owner_Name, t2.U_driverlicense, t2.U_Status AS Owner_Status " + 
                     "FROM tbl_registration t1 " +
                     "JOIN tbl_users t2 ON t1.U_id = t2.U_id " +
                     "JOIN tbl_vehicles t3 ON t1.V_id = t3.V_id " +
                     "WHERE t3.V_plate_number = '" + plateNo + "'";
        
        String[] hdrs = {"Plate No.", "Brand", "Model", "Year", "Reg. Date", "Expiry Date", "Payment Status", "Owner Name", "License ID", "Owner Status"};
        String[] clms = {"V_plate_number", "V_brand", "V_model", "V_year", "R_Date", "R_ExpiryDate", "R_payment_status", "Owner_Name", "U_driverlicense", "Owner_Status"};
        
        conf.viewRecords(qry, hdrs, clms);
    }
    
    /** Helper to view all vehicles */
    private void viewVehicles() {
        System.out.println("\n--- VIEW ALL VEHICLES ---");
        String qry = "SELECT V_id, V_plate_number, V_brand, V_model, V_year, V_color FROM tbl_vehicles";
        String[] hdrs = {"Vehicle ID", "Plate No.", "Brand", "Model", "Year", "Color"};
        // Column names are the same (V_id, V_plate_number, etc.)
        String[] clms = {"V_id", "V_plate_number", "V_brand", "V_model", "V_year", "V_color"};
        conf.viewRecords(qry, hdrs, clms);
    }

    /** Update Vehicle Status/Details (Update) */
    private void updateVehicleDetails() {
        System.out.println("\n--- 7. UPDATE VEHICLE DETAILS ---");
        System.out.print("Enter the **Vehicle ID** of the Vehicle to Update: ");
        if (!sc.hasNextInt()) { System.out.println("Invalid ID format. Must be a number."); sc.nextLine(); return; }
        int id = sc.nextInt(); sc.nextLine(); 
        
        System.out.print("Enter new Plate Number: "); String nPlate = sc.nextLine();
        System.out.print("Enter new Color: "); String nColor = sc.nextLine();
        
        String qry = "UPDATE tbl_vehicles SET V_plate_number = ?, V_color = ? WHERE V_id = ?";
        conf.executeUpdate(qry, nPlate, nColor, id);
    }

    /** Decommission Vehicle (Delete) */
    private void decommissionVehicle() {
        System.out.println("\n--- 8. DECOMMISSION VEHICLE ---");
        System.out.println("WARNING: This removes the vehicle and its registration record.");
        System.out.print("Enter the **Vehicle ID** to DECOMMISSION: ");
        if (!sc.hasNextInt()) { System.out.println("Invalid ID format. Must be a number."); sc.nextLine(); return; }
        int id = sc.nextInt(); sc.nextLine();
        
        // 1. Delete associated registration record
        String deleteRegQry = "DELETE FROM tbl_registration WHERE V_id = ?";
        conf.executeUpdate(deleteRegQry, id);

        // 2. Delete vehicle record
        String deleteVehQry = "DELETE FROM tbl_vehicles WHERE V_id = ?";
        conf.executeUpdate(deleteVehQry, id);
    }
    
    // =========================================================================
    //             III. CORE RELATIONSHIP & TRANSACTION
    // =========================================================================

    /** Process Ownership Transfer (Relationship Update) */
    private void processOwnershipTransfer() {
        System.out.println("\n--- 9. PROCESS CHANGE OF OWNERSHIP ---");
        
        viewVehicles();
        System.out.print("Enter **Vehicle ID** for Title Transfer: "); 
        if (!sc.hasNextInt()) { System.out.println("Invalid Vehicle ID. Must be a number."); sc.nextLine(); return; }
        int vId = sc.nextInt(); sc.nextLine();

        viewOwners();
        System.out.print("Enter **New Owner ID**: ");
        if (!sc.hasNextInt()) { System.out.println("Invalid Owner ID. Must be a number."); sc.nextLine(); return; }
        int newUId = sc.nextInt(); sc.nextLine();
        
        // Update the registration table with the new U_id and update the R_Date (date of transfer)
        String transferDate = LocalDate.now().toString();
        String qry = "UPDATE tbl_registration SET U_id = ?, R_Date = ?, R_payment_status = 'TRANSFER_FEE_PAID' WHERE V_id = ?";
        
        conf.executeUpdate(qry, newUId, transferDate, vId);
        System.out.println("Ownership of Vehicle ID " + vId + " successfully transferred to Owner ID " + newUId + " as of " + transferDate + ".");
    }

    /** Process Registration Renewal (Transaction Update) */
    private void processRegistrationRenewal() {
        System.out.println("\n--- 10. PROCESS REGISTRATION RENEWAL ---");
        
        // Show current expiration status
        String checkQry = "SELECT t1.R_Id, t3.V_plate_number, t2.U_name, t1.R_ExpiryDate FROM tbl_registration t1 JOIN tbl_users t2 ON t1.U_id = t2.U_id JOIN tbl_vehicles t3 ON t1.V_id = t3.V_id";
        String[] hdrs = {"Reg ID", "Plate No.", "Owner", "Current Expiry"};
        String[] clms = {"R_Id", "V_plate_number", "U_name", "R_ExpiryDate"};
        conf.viewRecords(checkQry, hdrs, clms);

        System.out.print("Enter the **Registration ID** to RENEW: ");
        if (!sc.hasNextInt()) { System.out.println("Invalid Registration ID. Must be a number."); sc.nextLine(); return; }
        int rId = sc.nextInt(); sc.nextLine();
        
        System.out.print("Enter NEW Expiry Date (YYYY-MM-DD): ");
        String newExpiryDate = sc.nextLine();
        
        // Update the expiry date and set payment status to PAID
        String qry = "UPDATE tbl_registration SET R_ExpiryDate = ?, R_payment_status = 'PAID' WHERE R_Id = ?";
        
        conf.executeUpdate(qry, newExpiryDate, rId);
        System.out.println("Registration ID " + rId + " successfully renewed. New expiration: " + newExpiryDate + ".");
    }
}