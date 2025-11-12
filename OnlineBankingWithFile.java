import java.io.*;
import java.util.*;

public class OnlineBankingWithFile {
    public static void main(String[] args) throws IOException {
        Scanner sc = new Scanner(System.in);

        String fileName = "accounts.txt";
        File file = new File(fileName);
        if (!file.exists()) file.createNewFile();

        String[] usernames = new String[100];
        String[] passwords = new String[100];
        double[] balances = new double[100];
        boolean[] active = new boolean[100];
        int userCount = 0;

        BufferedReader br = new BufferedReader(new FileReader(file));
        String line;
        while ((line = br.readLine()) != null) {
            String[] parts = line.split(",");
            if (parts.length == 4) {
                usernames[userCount] = parts[0];
                passwords[userCount] = parts[1];
                balances[userCount] = Double.parseDouble(parts[2]);
                active[userCount] = parts[3].equals("true");
                userCount++;
            }
        }
        br.close();

        int loggedInIndex = -1;
        int choice;

        while (true) {
            System.out.println("\n====== ONLINE BANKING SYSTEM ======");
            if (loggedInIndex == -1) {
                System.out.println("1. Signup (Create New Account)");
                System.out.println("2. Sign In");
                System.out.println("3. Exit");
                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                if (choice == 1) {
                    System.out.print("Enter username: ");
                    String uname = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pass = sc.nextLine();

                    boolean exists = false;
                    for (int i = 0; i < userCount; i++) {
                        if (usernames[i].equals(uname) && active[i]) {
                            exists = true;
                            break;
                        }
                    }

                    if (exists) {
                        System.out.println("Username already exists!");
                    } else {
                        usernames[userCount] = uname;
                        passwords[userCount] = pass;
                        balances[userCount] = 0.0;
                        active[userCount] = true;
                        userCount++;
                        saveToFile(fileName, usernames, passwords, balances, active, userCount);
                        System.out.println("Account created successfully!");
                    }

                } else if (choice == 2) {
                    System.out.print("Enter username: ");
                    String uname = sc.nextLine();
                    System.out.print("Enter password: ");
                    String pass = sc.nextLine();

                    boolean found = false;
                    for (int i = 0; i < userCount; i++) {
                        if (active[i] && usernames[i].equals(uname) && passwords[i].equals(pass)) {
                            loggedInIndex = i;
                            found = true;
                            break;
                        }
                    }

                    if (found)
                        System.out.println("Login successful! Welcome " + usernames[loggedInIndex]);
                    else
                        System.out.println("Invalid username or password!");

                } else if (choice == 3) {
                    System.out.println("Thank you for using Online Banking. Goodbye!");
                    break;
                } else {
                    System.out.println("Invalid choice!");
                }

            } else {
                System.out.println("\nWelcome, " + usernames[loggedInIndex]);
                System.out.println("1. View Balance");
                System.out.println("2. Deposit Amount");
                System.out.println("3. Withdraw Amount");
                System.out.println("4. Transfer Amount");
                System.out.println("5. Close Account");
                System.out.println("6. Sign Out");
                System.out.print("Enter your choice: ");
                choice = sc.nextInt();

                if (choice == 1) {
                    System.out.println("Current Balance: Rs." + balances[loggedInIndex]);

                } else if (choice == 2) {
                    System.out.print("Enter amount to deposit: ");
                    double amt = sc.nextDouble();
                    if (amt > 0) {
                        balances[loggedInIndex] += amt;
                        saveToFile(fileName, usernames, passwords, balances, active, userCount);
                        System.out.println("Deposit successful! New balance: Rs." + balances[loggedInIndex]);
                    } else {
                        System.out.println("Invalid amount!");
                    }

                } else if (choice == 3) {
                    System.out.print("Enter amount to withdraw: Rs.");
                    double amt = sc.nextDouble();
                    if (amt > 0 && amt <= balances[loggedInIndex]) {
                        balances[loggedInIndex] -= amt;
                        saveToFile(fileName, usernames, passwords, balances, active, userCount);
                        System.out.println("Withdrawal successful! Remaining balance: Rs." + balances[loggedInIndex]);
                    } else {
                        System.out.println("Insufficient balance or invalid amount!");
                    }

                } else if (choice == 4) {
                    sc.nextLine();
                    System.out.print("Enter recipient username: ");
                    String receiver = sc.nextLine();
                    System.out.print("Enter amount to transfer: Rs.");
                    double amt = sc.nextDouble();

                    int rIndex = -1;
                    for (int i = 0; i < userCount; i++) {
                        if (active[i] && usernames[i].equals(receiver)) {
                            rIndex = i;
                            break;
                        }
                    }

                    if (rIndex == -1) {
                        System.out.println("Recipient not found!");
                    } else if (amt <= 0 || amt > balances[loggedInIndex]) {
                        System.out.println("Invalid or insufficient amount!");
                    } else {
                        balances[loggedInIndex] -= amt;
                        balances[rIndex] += amt;
                        saveToFile(fileName, usernames, passwords, balances, active, userCount);
                        System.out.println("Transfer successful to " + receiver + "! New balance: Rs." + balances[loggedInIndex]);
                    }

                } else if (choice == 5) {
                    sc.nextLine();
                    System.out.print("Are you sure you want to close your account? (yes/no): ");
                    String confirm = sc.nextLine();
                    if (confirm.equalsIgnoreCase("yes")) {
                        active[loggedInIndex] = false;
                        saveToFile(fileName, usernames, passwords, balances, active, userCount);
                        System.out.println("Account closed successfully!");
                        loggedInIndex = -1;
                    } else {
                        System.out.println("Account not closed.");
                    }

                } else if (choice == 6) {
                    System.out.println("Signed out successfully!");
                    loggedInIndex = -1;
                } else {
                    System.out.println("Invalid choice!");
                }
            }
        }
        sc.close();
    }

    public static void saveToFile(String fileName, String[] usernames, String[] passwords, double[] balances, boolean[] active, int userCount) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(fileName));
        for (int i = 0; i < userCount; i++) {
            bw.write(usernames[i] + "," + passwords[i] + "," + balances[i] + "," + active[i]);
            bw.newLine();
        }
        bw.close();
    }
}
