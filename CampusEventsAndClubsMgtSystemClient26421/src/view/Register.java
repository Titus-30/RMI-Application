/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;


// import dao.UserDAO;
import service.UserService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import model.User;
import javax.swing.JOptionPane;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Date;
/**
 *
 * @author PC
 */
public class Register extends javax.swing.JFrame {
    
    

    /**
     * Creates new form Register
     */
    public Register() {
        initComponents();
         setLocationRelativeTo(null);
        
        loginHereLbl.setForeground(new java.awt.Color(0, 102, 204)); 
        loginHereLbl.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        loginHereLbl.setText("<html><u>Login here</u></html>"); 
        
        roleCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {"Student", "Organizer", "Admin"}));
        
        registerBtn.addActionListener(e -> registerUser());
        
         setupFocusLostValidation();
         
          loginHereLbl.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                new Login().setVisible(true);
                 dispose();
            } 
         });
    }
    
    
    private UserService getUserService() throws Exception {
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (UserService) registry.lookup("userService");
    }

    private void setupFocusLostValidation() {
        // Full Name validation when focus lost
        addFocusLostValidation(fullNameTxt, this::validateFullName);
        
        // Student ID validation when focus lost
        addFocusLostValidation(studentIdTxt, this::validateStudentId);
        
        // Email validation when focus lost
        addFocusLostValidation(emailTxt, this::validateEmail);
        
        // Phone number validation when focus lost
        addFocusLostValidation(phoneNumberTxt, this::validatePhoneNumber);
        
        // Password validation when focus lost
        addFocusLostValidation(PasswordField, this::validatePassword);
        
        // Confirm password validation when focus lost
        addFocusLostValidation(confirmPasswordField, this::validateConfirmPassword);
    }
    
    
     
     private void addFocusLostValidation(javax.swing.JTextField textField, ValidationFunction validator) {
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                String text = textField.getText().trim();
                // Only validate if field is not empty
                if (!text.isEmpty()) {
                    validator.validate(text, textField);
                }
            }
        });
    }
      // Overload for JPasswordField
    private void addFocusLostValidation(final javax.swing.JPasswordField pwdField, ValidationFunction validator) {
        pwdField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                char[] chars = pwdField.getPassword();
                String text = (chars == null) ? "" : new String(chars).trim();
                if (!text.isEmpty()) {
                    // pass null for JTextField param — validator should only rely on text for password fields
                    validator.validate(text, null);
                }
                if (chars != null) java.util.Arrays.fill(chars, '\0');
            }
        });
    }
    
    // Validation methods
    private void validateFullName(String text, javax.swing.JTextField field) {
        if (!text.matches("^[a-zA-Z\\s]+$")) {
            showError(field, "Full name should contain only letters and spaces");
        } else {
            clearError(field);
        }
    }
    
    private void validateStudentId(String text, javax.swing.JTextField field) {
    // Regular expression to allow only digits
    if (!text.matches("\\d+")) {
        showError(field, "Student ID must be numeric (numbers only)");
    } else {
        clearError(field);
    }
}

    
    private void validateEmail(String text, javax.swing.JTextField field) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
        if (!text.matches(emailRegex)) {
            showError(field, "Invalid email format! Example: user@example.com");
        } else {
            clearError(field);
            // Check for duplicate email (only if format is valid)
            checkDuplicateEmail(text, field);
        }
    }
    
    private void validatePhoneNumber(String text, javax.swing.JTextField field) {
        if (!text.matches("\\d{10}")) {
            showError(field, "Phone number must be exactly 10 digits");
        } else {
            clearError(field);
        }
    }
    
    private void validatePassword(String text, javax.swing.JTextField field) {
        String passwordRegex = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&]).{6,}$";
        if (!text.matches(passwordRegex)) {
            // show message on PasswordField
            showErrorOnPassword(PasswordField, "Password must have:\n- At least one letter\n- At least one number\n- At least one special character (@$!%*#?&)\n- Minimum 6 characters");
        } else {
            clearErrorOnPassword(PasswordField);
        }
    }
    
    private void validateConfirmPassword(String text, javax.swing.JTextField field) {
        // compare with PasswordField
        char[] passChars = PasswordField.getPassword();
        String password = (passChars == null) ? "" : new String(passChars).trim();
        if (!text.equals(password)) {
            showErrorOnPassword(confirmPasswordField, "Passwords do not match!");
        } else {
            clearErrorOnPassword(confirmPasswordField);
        }
        if (passChars != null) java.util.Arrays.fill(passChars, '\0');
    }
    
    private void checkDuplicateEmail(String email, javax.swing.JTextField field) {
        new Thread(() -> {
            try {
                UserService service = getUserService();
                List<User> users = service.findAllUsers();
                if (users != null) {
                    for(User u : users) {
                        if(u.getEmail() != null && u.getEmail().equalsIgnoreCase(email)) {
                            javax.swing.SwingUtilities.invokeLater(() -> {
                                showError(field, "This email is already registered!");
                            });
                            return;
                        }
                    }
                }
            } catch (Exception ex) {
                // Don't show error for database issues during typing
                ex.printStackTrace();
            }
        }).start();
    }
    
    private void showError(javax.swing.JTextField field, String message) {
        field.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.RED, 2));
        field.setToolTipText(message);
        
        // Show JOptionPane when user leaves the field with invalid input
        JOptionPane.showMessageDialog(this, 
            message, 
            "Validation Error", 
            JOptionPane.ERROR_MESSAGE);
        
        // Don't automatically request focus - let user continue with other fields
    }
    
    private void clearError(javax.swing.JTextField field) {
        field.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY, 1));
        field.setToolTipText(null);
    }
     private void showErrorOnPassword(javax.swing.JPasswordField pwd, String message) {
        pwd.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.RED, 2));
        pwd.setToolTipText(message);
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
      private void clearErrorOnPassword(javax.swing.JPasswordField pwd) {
        pwd.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY, 1));
        pwd.setToolTipText(null);
    }

    @FunctionalInterface
    private interface ValidationFunction {
        void validate(String text, javax.swing.JTextField field);
    }

    // Your original registerUser method (unchanged)
    private void registerUser() {
        String fullName = fullNameTxt.getText().trim();
        String studentId = studentIdTxt.getText().trim();
        String email = emailTxt.getText().trim();
        char[] passChars = PasswordField.getPassword();
        char[] confirmChars = confirmPasswordField.getPassword();
        String password = (passChars == null) ? "" : new String(passChars).trim();
        String confirmPassword = (confirmChars == null) ? "" : new String(confirmChars).trim();
        
        String phone = phoneNumberTxt.getText().trim();
        String role = roleCombo.getSelectedItem().toString();

        // 1. Full Name validation
        if(fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full name cannot be empty!");
            fullNameTxt.requestFocus();
            return;
        }

        // 2. Student ID validation
        if(studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID cannot be empty!");
            studentIdTxt.requestFocus();
            return;
        }
        if(!studentId.matches("[A-Za-z0-9]+")) {
            JOptionPane.showMessageDialog(this, "Student ID must be alphanumeric!");
            studentIdTxt.requestFocus();
            return;
        }

        // 3. Email validation
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
        if(!email.matches(emailRegex)) {
            JOptionPane.showMessageDialog(this, "Invalid email format!");
            emailTxt.requestFocus();
            return;
        }

        try {
            UserService service = getUserService();
            // Check email uniqueness via list
            List<User> users = service.findAllUsers();
             if (users != null) {
                for(User u : users) {
                    if(u.getEmail() != null && u.getEmail().equalsIgnoreCase(email)) {
                         JOptionPane.showMessageDialog(this, "This email is already registered!");
                         emailTxt.requestFocus();
                         return;
                    }
                }
             }

        // 4. Phone number validation
        if(!phone.matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Phone number must be 10 digits!");
            phoneNumberTxt.requestFocus();
            return;
        }

        // 5. Password validation
        String passwordRegex = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@$!%*#?&]).{6,}$";
        if(!password.matches(passwordRegex)) {
            JOptionPane.showMessageDialog(this, "Password must have at least one letter, one number, one special character, and minimum 6 characters!");
            PasswordField.requestFocus();
            return;
        }

        // 6. Confirm password
        if(!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!");
            confirmPasswordField.requestFocus();
            return;
        }

        // If all validations pass, create user
      
            User user = new User();
            user.setFullName(fullName);
            user.setStudentId(studentId);
            user.setEmail(email);
            user.setPassword(password); 
            user.setRole(role);
            user.setPhoneNumber(phone);
            user.setRegistrationDate(new Date());
            user.setStatus("Active");

            User savedUser = service.registerUser(user);
            if(savedUser != null) {
                JOptionPane.showMessageDialog(this, "Registration successful!");
                this.dispose();
                new Login().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed. Try again.");
            }
        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }finally {
            wipeChars(passChars, confirmChars);
        }
    }
    private void wipeChars(char[]... arrays) {
        if (arrays == null) return;
        for (char[] a : arrays) {
            if (a != null) java.util.Arrays.fill(a, '\0');
        }
    }

    
  
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        fullNameTxt = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        emailTxt = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        registerBtn = new javax.swing.JButton();
        jLabel10 = new javax.swing.JLabel();
        loginHereLbl = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        roleCombo = new javax.swing.JComboBox<>();
        jLabel11 = new javax.swing.JLabel();
        phoneNumberTxt = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        studentIdTxt = new javax.swing.JTextField();
        PasswordField = new javax.swing.JPasswordField();
        confirmPasswordField = new javax.swing.JPasswordField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setRequestFocusEnabled(false);
        jPanel1.setVerifyInputWhenFocusTarget(false);

        jPanel2.setBackground(new java.awt.Color(51, 153, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText(" Clubs Management System");

        jLabel2.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Campus Events and");

        jLabel12.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(255, 255, 255));
        jLabel12.setText("Join hundreds of students discovering campus events");

        jLabel13.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(255, 255, 255));
        jLabel13.setText("and clubs effortlessly. Create your account now and ");

        jLabel14.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(255, 255, 255));
        jLabel14.setText("start connecting, attending, and engaging!");

        jLabel17.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Event_hub_logo.png"))); // NOI18N
        jLabel17.setText(" ");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(142, 142, 142)
                        .addComponent(jLabel17))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(43, 43, 43)
                        .addComponent(jLabel1))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(56, 56, 56)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 359, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(57, 57, 57)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13)
                            .addComponent(jLabel12)
                            .addComponent(jLabel14))))
                .addContainerGap(53, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(126, 126, 126)
                .addComponent(jLabel17)
                .addGap(27, 27, 27)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 77, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(jLabel12)
                .addGap(18, 18, 18)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel14)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(51, 153, 255));
        jLabel3.setText("Create Account");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(51, 51, 51));
        jLabel4.setText("Create an account to get started with Campus event");

        jLabel5.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(51, 51, 51));
        jLabel5.setText("and Club Management System");

        jLabel6.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel6.setText("Full Name");

        fullNameTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        jLabel7.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel7.setText("Email");

        emailTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        emailTxt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                emailTxtActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel8.setText("Password");

        jLabel9.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel9.setText("Confirm Password");

        registerBtn.setBackground(new java.awt.Color(51, 153, 255));
        registerBtn.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        registerBtn.setForeground(new java.awt.Color(255, 255, 255));
        registerBtn.setText("REGISTER");

        jLabel10.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        jLabel10.setText("Already have an account? ");

        loginHereLbl.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        loginHereLbl.setForeground(new java.awt.Color(51, 153, 255));
        loginHereLbl.setText("Login here");

        jLabel15.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel15.setText("Role");

        roleCombo.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        roleCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel11.setText("Phone Number");

        phoneNumberTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        phoneNumberTxt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                phoneNumberTxtActionPerformed(evt);
            }
        });

        jLabel16.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel16.setText("Student Id");

        studentIdTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        PasswordField.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        confirmPasswordField.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(88, 88, 88)
                        .addComponent(jLabel10)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(loginHereLbl)
                        .addContainerGap())
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 51, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(registerBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(167, 167, 167))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addGap(165, 165, 165))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(fullNameTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel6)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(jLabel4)
                                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 266, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jLabel16)
                                    .addComponent(studentIdTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7)
                                    .addComponent(emailTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel11)
                                    .addComponent(phoneNumberTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel8)
                                    .addComponent(PasswordField, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel9)
                                    .addComponent(confirmPasswordField, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel15)
                                    .addComponent(roleCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(92, 92, 92))))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(11, 11, 11)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addGap(40, 40, 40)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(fullNameTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(jLabel16)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(studentIdTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel7)
                .addGap(22, 22, 22)
                .addComponent(emailTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel11)
                .addGap(7, 7, 7)
                .addComponent(phoneNumberTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(PasswordField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(confirmPasswordField, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel15)
                .addGap(16, 16, 16)
                .addComponent(roleCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 15, Short.MAX_VALUE)
                .addComponent(registerBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(loginHereLbl))
                .addGap(28, 28, 28))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void emailTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_emailTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_emailTxtActionPerformed

    private void phoneNumberTxtActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_phoneNumberTxtActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_phoneNumberTxtActionPerformed

    /**
     * @param args the command line arguments
     */


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPasswordField PasswordField;
    private javax.swing.JPasswordField confirmPasswordField;
    private javax.swing.JTextField emailTxt;
    private javax.swing.JTextField fullNameTxt;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel loginHereLbl;
    private javax.swing.JTextField phoneNumberTxt;
    private javax.swing.JButton registerBtn;
    private javax.swing.JComboBox<String> roleCombo;
    private javax.swing.JTextField studentIdTxt;
    // End of variables declaration//GEN-END:variables
}
