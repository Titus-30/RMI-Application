/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

// import dao.ClubDAO;
import service.ClubService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Club;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.SwingUtilities;
import model.User;

/**
 *
 * @author PC
 */
public class ClubManagement extends javax.swing.JFrame {
    
    private User currentUser;
    
     // variable global declaration
    DefaultTableModel tableModel = new DefaultTableModel();
    // hold currently selected club id (used for update/delete)
    private Integer selectedClubId = null;


    /**
     * Creates new form ClubManagement
     */
    public ClubManagement(User user) {
        initComponents();
        this.currentUser = user;
        loadCategories();
        setLocationRelativeTo(null);
        constructTableColumns();
        retriveDataFromDBToTable();
        // keep radio buttons disabled by default (as in your original form)
        pendingRadioBtn.setEnabled(false);
        approvedRadioBtn.setEnabled(false);
        rejectedRadioBtn.setEnabled(false);
        
        javax.swing.ButtonGroup statusGroup = new javax.swing.ButtonGroup();
        statusGroup.add(pendingRadioBtn);
        statusGroup.add(approvedRadioBtn);
        statusGroup.add(rejectedRadioBtn);
        
         if (currentUser != null && "admin".equalsIgnoreCase(currentUser.getRole())) {
            pendingRadioBtn.setEnabled(true);
            approvedRadioBtn.setEnabled(true);
            rejectedRadioBtn.setEnabled(true);
            // Set Pending as default selection for admins
            pendingRadioBtn.setSelected(true);
    } else {
            // Keep radio buttons disabled for non-admins
            pendingRadioBtn.setEnabled(false);
            approvedRadioBtn.setEnabled(false);
            rejectedRadioBtn.setEnabled(false);
    }
        setupFocusLostValidation();
         getContentPane().setBackground(new java.awt.Color(255, 255, 255));
    }
    
    private ClubService getClubService() throws Exception {
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (ClubService) registry.lookup("clubService");
    }
    
    private void loadCategories() {
    categoryCombo.removeAllItems();

    String[] categories = {
        "--Select--",
        "Science",
        "Technology & Coding",
        "Business & Entrepreneurship",
        "Debate & Public Speaking",
        "Robotics",
        "Football",
        "Basketball",
        "Volleyball",
        "Music",
        "Drama",
        "Dance",
        "Photography",
        "Environmental Protection",
        "Community Service",
        "Peer Mentorship",
        "Fashion & Design",
        "Others"
        
    };

    for(String cat : categories) {
        categoryCombo.addItem(cat);
    }
}

    
    // method responsible to add columns to table
    private void constructTableColumns(){
        tableModel.addColumn("ID");
        tableModel.addColumn("Name");
        tableModel.addColumn("Category");
        tableModel.addColumn("Description"); // placeholder
        tableModel.addColumn("Limit");
        tableModel.addColumn("Status");
        clubTbl.setModel(tableModel);
    }
    
    private void retriveDataFromDBToTable(){
    tableModel.setRowCount(0);
    try {
        ClubService service = getClubService();
        List<Club> clubs = service.findAllClubs();
    
        if(clubs != null){
            for(Club theClub : clubs){
                String desc = theClub.getDescription();
                if (desc != null && desc.length() > 50) {
                    desc = desc.substring(0, 47) + "..."; 
                }
                
                tableModel.addRow(new Object[]{
                    theClub.getClubId(),
                    theClub.getClubName(),
                    theClub.getCategory(),
                    desc, 
                    theClub.getMemberLimit(),
                    theClub.getApprovalStatus()
                });
            }
        }
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error returning data: " + ex.getMessage());
    }
}
    
    private void setupFocusLostValidation() {
    // Club Name validation when focus lost
    addFocusLostValidation(clubNameTxt, this::validateClubName);

    // Member Limit validation when focus lost
    addFocusLostValidation(limitTxt, this::validateMemberLimit);

    // Description validation when focus lost (optional; checks max length)
    addFocusLostValidation(descriptionTxtArea, this::validateDescription);

    // Category validation when focus lost (JComboBox doesn't have focus events like JTextField,
    // so we perform a small check when focus leaves any related field or on add/update)
}
    // Overload for JTextField
    private void addFocusLostValidation(final javax.swing.JTextField textField, ValidationFunction validator) {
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
    // Overload for JTextArea (description)
    private void addFocusLostValidation(final javax.swing.JTextArea textArea, ValidationFunction validator) {
    textArea.addFocusListener(new FocusAdapter() {
        @Override
        public void focusLost(FocusEvent e) {
            String text = textArea.getText().trim();
            if (!text.isEmpty()) {
                // reuse validator (we pass null for JTextField param)
                validator.validate(text, null);
            }
        }
    });
}

    // Validation methods
    private void validateClubName(String text, javax.swing.JTextField field) {
    // business rule: only allow letters, numbers, spaces and basic punctuation
    if (!text.matches("^[A-Za-z0-9\\s\\-_'&,\\.]{3,100}$")) {
        showError(field, "Club name must be 3-100 chars and can contain letters, numbers and - _ ' & , .");
        return;
    }

    // check duplicate name asynchronously (so typing isn't blocked)
    checkDuplicateClubName(text, field);

    clearError(field);
}

    private void validateMemberLimit(String text, javax.swing.JTextField field) {
    try {
        int limit = Integer.parseInt(text);
        if (limit <= 0) {
            showError(field, "Member limit must be a positive integer.");
            return;
        }
        if (limit > 10000) {
            showError(field, "Member limit seems too large. Enter a reasonable number.");
            return;
        }
    } catch (NumberFormatException nfe) {
        showError(field, "Member limit must be a valid integer.");
        return;
    }
    clearError(field);
}

    private void validateDescription(String text, javax.swing.JTextField field) {
    // Use 500 char limit as business rule
    if (text.length() > 500) {
        // If a JTextField is not available (we passed null), create a temporary field to show message
        if (field != null) showError(field, "Description cannot exceed 500 characters.");
        else {
            // highlight description area border and show message
            descriptionTxtArea.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.RED, 2));
            descriptionTxtArea.setToolTipText("Description cannot exceed 500 characters.");
            JOptionPane.showMessageDialog(this, "Description cannot exceed 500 characters.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
        return;
    }
    // clear description styling
    descriptionTxtArea.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY, 1));
    descriptionTxtArea.setToolTipText(null);
    if (field != null) clearError(field);
}

    // Asynchronous duplicate name check (calls Service)
    private void checkDuplicateClubName(String clubName, javax.swing.JTextField field) {
    new Thread(() -> {
        try {
            ClubService service = getClubService();
            // Service doesn't have findByName; using findAllClubs for simplicity (matches your style)
            List<Club> clubs = service.findAllClubs();
            if (clubs != null) {
                for (Club c : clubs) {
                    if (c.getClubName() != null && c.getClubName().equalsIgnoreCase(clubName)) {
                        // If we are in create mode (selectedClubId null) it's a true duplicate.
                        // If updating, ensure it's not the same record (compare IDs).
                        boolean isDuplicate = (selectedClubId == null) || !c.getClubId().equals(selectedClubId);
                        if (isDuplicate) {
                            SwingUtilities.invokeLater(() -> showError(field, "A club with this name already exists!"));
                            return;
                        }
                    }
                }
            }
        } catch (Exception ex) {
            // avoid bothering user on DB errors during typing — print stack for logs
            ex.printStackTrace();
        }
    }).start();
}

    // UI helpers to show and clear error (uses JOptionPane like your example)
    private void showError(javax.swing.JTextField field, String message) {
    if (field != null) {
        field.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.RED, 2));
        field.setToolTipText(message);
    }
    // Show JOptionPane when user leaves the field with invalid input
    JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    // Do not force focus back — let user correct later
}

    private void clearError(javax.swing.JTextField field) {
    if (field != null) {
        field.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY, 1));
        field.setToolTipText(null);
    }
}

    // Functional interface (same pattern you provided)
    @FunctionalInterface
    private interface ValidationFunction {
    void validate(String text, javax.swing.JTextField field);
}
    
     // ============ Validations ============

    // Business & technical validations for create/update
    private String validateClubForm(boolean isCreate){
        String name = clubNameTxt.getText().trim();
        String desc = descriptionTxtArea.getText().trim();
        String limitStr = limitTxt.getText().trim();
        String category = (String) categoryCombo.getSelectedItem();

        // required fields
        if(name.isEmpty()){
            return "Club name is required!";
        }
        // business rule: name length
        if(name.length() < 3 || name.length() > 100){
            return "Club name must be between 3 and 100 characters.";
        }
        // description optional but limit length
        if(desc.length() > 500){
            return "Description cannot exceed 500 characters.";
        }
        // category check
        if(category == null || category.isEmpty()){
            return "Category is required.";
        }
        // member limit required
        if(limitStr.isEmpty()){
            return "Member limit is required!";
        }
        // technical: member limit numeric
        try{
            int limit = Integer.parseInt(limitStr);
            if(limit <= 0){
                return "Member limit must be a positive integer.";
            }
            if(limit > 10000){
                return "Member limit seems too large. Please enter a reasonable number.";
            }
        }catch(NumberFormatException nfe){
            return "Member limit must be a valid integer.";
        }

        // business rule: unique name on create
        try {
            ClubService service = getClubService();
            List<Club> clubs = service.findAllClubs();
            
            if(isCreate){
                if(clubs != null){
                    for(Club c : clubs){
                        if(c.getClubName() != null && c.getClubName().equalsIgnoreCase(name)){
                            return "A club with this name already exists. Please choose a different name.";
                        }
                    }
                }
            } else {
                // on update ensure if name changed it doesn't clash with another club
                if(clubs != null){
                    for(Club c : clubs){
                        if(c.getClubId() != null && selectedClubId != null && !c.getClubId().equals(selectedClubId)){
                            if(c.getClubName() != null && c.getClubName().equalsIgnoreCase(name)){
                                return "Another club with this name already exists. Choose a different name.";
                            }
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return "Error validating unique name: " + ex.getMessage();
        }

        return null; // valid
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
        jLabel1 = new javax.swing.JLabel();
        backBtn = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        limitTxt = new javax.swing.JTextField();
        categoryCombo = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        descriptionTxtArea = new javax.swing.JTextArea();
        clubNameTxt = new javax.swing.JTextField();
        pendingRadioBtn = new javax.swing.JRadioButton();
        approvedRadioBtn = new javax.swing.JRadioButton();
        rejectedRadioBtn = new javax.swing.JRadioButton();
        addBtn = new javax.swing.JButton();
        updateBtn = new javax.swing.JButton();
        deleteBtn = new javax.swing.JButton();
        clearBtn = new javax.swing.JButton();
        refreshBtn = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        searchTxt = new javax.swing.JTextField();
        searchBtn = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        clubTbl = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(51, 102, 255));
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(51, 153, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Club Management");

        backBtn.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        backBtn.setText("Back to dashboard");
        backBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                backBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(backBtn)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(backBtn))
                .addContainerGap(37, Short.MAX_VALUE))
        );

        jLabel2.setFont(new java.awt.Font("Times New Roman", 0, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(51, 153, 255));
        jLabel2.setText("Club Details:");

        jLabel3.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel3.setText("Club Name:");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel4.setText("Category:");

        jLabel5.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel5.setText("Description:");

        jLabel6.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel6.setText("Member Limit:");

        jLabel7.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel7.setText("Status:");

        limitTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        categoryCombo.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        categoryCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        descriptionTxtArea.setColumns(20);
        descriptionTxtArea.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        descriptionTxtArea.setRows(5);
        jScrollPane1.setViewportView(descriptionTxtArea);

        clubNameTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        pendingRadioBtn.setBackground(new java.awt.Color(255, 255, 255));
        pendingRadioBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        pendingRadioBtn.setText("Pending");
        pendingRadioBtn.setEnabled(false);

        approvedRadioBtn.setBackground(new java.awt.Color(255, 255, 255));
        approvedRadioBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        approvedRadioBtn.setText("Approved");
        approvedRadioBtn.setEnabled(false);

        rejectedRadioBtn.setBackground(new java.awt.Color(255, 255, 255));
        rejectedRadioBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        rejectedRadioBtn.setText("Rejected");
        rejectedRadioBtn.setEnabled(false);

        addBtn.setBackground(new java.awt.Color(0, 153, 153));
        addBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        addBtn.setText("Add");
        addBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addBtnActionPerformed(evt);
            }
        });

        updateBtn.setBackground(new java.awt.Color(153, 0, 153));
        updateBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        updateBtn.setText("Update");
        updateBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateBtnActionPerformed(evt);
            }
        });

        deleteBtn.setBackground(new java.awt.Color(0, 153, 0));
        deleteBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        deleteBtn.setText("Delete");
        deleteBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                deleteBtnActionPerformed(evt);
            }
        });

        clearBtn.setBackground(new java.awt.Color(102, 102, 102));
        clearBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        clearBtn.setText("Clear");
        clearBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearBtnActionPerformed(evt);
            }
        });

        refreshBtn.setBackground(new java.awt.Color(102, 102, 0));
        refreshBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        refreshBtn.setText("Refresh Table");
        refreshBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshBtnActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel8.setText("Search:");

        searchTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        searchBtn.setBackground(new java.awt.Color(51, 204, 0));
        searchBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        searchBtn.setText("Search");
        searchBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchBtnActionPerformed(evt);
            }
        });

        clubTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Name", "Category", "Description", "Limit", "Status"
            }
        ));
        jScrollPane3.setViewportView(clubTbl);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(51, 51, 51)
                                .addComponent(addBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(updateBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(deleteBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(clearBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel7)
                            .addComponent(jLabel3)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel5))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(limitTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(categoryCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(clubNameTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(pendingRadioBtn)
                                        .addGap(47, 47, 47)
                                        .addComponent(approvedRadioBtn)
                                        .addGap(41, 41, 41)
                                        .addComponent(rejectedRadioBtn)))))
                        .addGap(215, 215, 215)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(searchTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 325, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(searchBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane3))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(refreshBtn)
                .addGap(50, 50, 50))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(jLabel2)
                .addGap(37, 37, 37)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(clubNameTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel4)
                            .addComponent(categoryCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(43, 43, 43)
                                .addComponent(jLabel5)
                                .addGap(93, 93, 93))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel6)
                                .addGap(51, 51, 51))
                            .addGroup(layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(limitTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(pendingRadioBtn)
                            .addComponent(approvedRadioBtn)
                            .addComponent(rejectedRadioBtn))
                        .addGap(2, 2, 2))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(searchTxt, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel8)
                                .addComponent(searchBtn)))
                        .addGap(57, 57, 57)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                        .addGap(18, 18, 18)))
                .addComponent(refreshBtn)
                .addGap(1, 1, 1)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(addBtn)
                    .addComponent(updateBtn)
                    .addComponent(deleteBtn)
                    .addComponent(clearBtn))
                .addGap(38, 38, 38))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void deleteBtnActionPerformed(java.awt.event.ActionEvent evt) {
         // must search by ID first
        if(selectedClubId == null){
            JOptionPane.showMessageDialog(this, "Please search a club by ID before deleting.", "VALIDATION", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try{
            ClubService service = getClubService();
            // re-check exists
            Club existing = service.findClubById(selectedClubId);
            if(existing == null){
                JOptionPane.showMessageDialog(this, "Selected club no longer exists. Refresh table.", "ERROR", JOptionPane.ERROR_MESSAGE);
                retriveDataFromDBToTable();
                clearForm();
                return;
            }

            // confirm delete
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete the club: " + existing.getClubName() + " ?",
                    "CONFIRM DELETE", JOptionPane.YES_NO_OPTION);
            if(confirm != JOptionPane.YES_OPTION) return;
        
            Club toDelete = new Club();
            toDelete.setClubId(selectedClubId);
            Club deletedClub = service.deleteClub(toDelete);
            
            if(deletedClub != null){
                JOptionPane.showMessageDialog(this, "Club deleted successfully.");
                retriveDataFromDBToTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Club not deleted. Please check logs.", "ERROR", JOptionPane.ERROR_MESSAGE);
            }
        }catch(Exception ex){
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred while deleting club: " + ex.getMessage(), "ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addBtnActionPerformed(java.awt.event.ActionEvent evt) {
         String validationError = validateClubForm(true);
    if (validationError != null) {
        JOptionPane.showMessageDialog(this, validationError, "VALIDATION ERROR", JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Ensure category is selected and not empty or the placeholder "Select"
    String category = (String) categoryCombo.getSelectedItem();
    if (category == null || category.trim().isEmpty() || "Select".equalsIgnoreCase(category.trim())) {
        // set a sensible default (Science) and notify user
        category = "Science";
        categoryCombo.setSelectedItem(category);
        JOptionPane.showMessageDialog(this, "Category was empty. Defaulting to: " + category, "INFO", JOptionPane.INFORMATION_MESSAGE);
    }

    // Confirm creation with the user
    int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to create this club?\nName: " + clubNameTxt.getText().trim()
            + "\nCategory: " + category,
            "CONFIRM CREATE",
            JOptionPane.YES_NO_OPTION);

    if (confirm != JOptionPane.YES_OPTION) {
        return; // user cancelled
    }

    // compose model and save
    try {
        Club theClub = new Club();
        theClub.setClubName(clubNameTxt.getText().trim());
        theClub.setDescription(descriptionTxtArea.getText().trim());
        theClub.setCategory(category);

        // parse member limit safely
        String limitText = limitTxt.getText().trim();
        try {
            Integer limit = Integer.parseInt(limitText);
            theClub.setMemberLimit(limit);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Member limit must be a valid integer.", "VALIDATION ERROR", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Set approval status based on role
        String approvalStatus = "Pending"; // Default for non-admins
        
        if (currentUser != null && "admin".equalsIgnoreCase(currentUser.getRole())) {
            // Admin can set the status via radio buttons
            if (approvedRadioBtn.isSelected()) {
                approvalStatus = "Approved";
            } else if (rejectedRadioBtn.isSelected()) {
                approvalStatus = "Rejected";
            } else {
                approvalStatus = "Pending";
            }
        }
        
        theClub.setApprovalStatus(approvalStatus);
        theClub.setCreatedDate(new Date());
        theClub.setCreatedBy(currentUser); // Updated to pass User object

        ClubService service = getClubService();
        Club savedClub = service.createClub(theClub);
        
        if (savedClub != null) {
            JOptionPane.showMessageDialog(this, "Club created successfully with status: " + approvalStatus);
            retriveDataFromDBToTable();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Club not saved. Please check logs.", "ERROR", JOptionPane.ERROR_MESSAGE);
        }
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "An error occurred while creating club: " + ex.getMessage(), "ERROR", JOptionPane.ERROR_MESSAGE);
    }
    }

    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {
         String idText = searchTxt.getText().trim();
        if(idText.isEmpty()){
            JOptionPane.showMessageDialog(this, "Please enter club ID to search.", "VALIDATION", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id;
        try{
            id = Integer.parseInt(idText);
        }catch(NumberFormatException nfe){
            JOptionPane.showMessageDialog(this, "Club ID must be a valid integer.", "VALIDATION", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // search by id
            ClubService service = getClubService();
            Club found = service.findClubById(id);
            
            if(found != null){
                selectedClubId = found.getClubId();
                clubNameTxt.setText(found.getClubName());
                descriptionTxtArea.setText(found.getDescription());
                categoryCombo.setSelectedItem(found.getCategory() == null ? "Select" : found.getCategory());
                limitTxt.setText(found.getMemberLimit() == null ? "" : found.getMemberLimit().toString());
                String status = found.getApprovalStatus() == null ? "" : found.getApprovalStatus();
                pendingRadioBtn.setSelected(status.equalsIgnoreCase("Pending"));
                approvedRadioBtn.setSelected(status.equalsIgnoreCase("Approved"));
                rejectedRadioBtn.setSelected(status.equalsIgnoreCase("Rejected"));
                JOptionPane.showMessageDialog(this, "Club found and loaded into form.");
            }else{
                JOptionPane.showMessageDialog(this, "Club with ID " + id + " not found.", "NOT FOUND", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error searching club: " + ex.getMessage());
        }
    }

    private void updateBtnActionPerformed(java.awt.event.ActionEvent evt) {
          // must search by ID first
        if(selectedClubId == null){
            JOptionPane.showMessageDialog(this, "Please search a club by ID before updating.", "VALIDATION", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // validate form (business + technical, exclude unique name check compares with other records)
        String validationError = validateClubForm(false);
        if(validationError != null){
            JOptionPane.showMessageDialog(this, validationError, "VALIDATION ERROR", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            ClubService service = getClubService();
            // Before update, re-check club exists in DB
            Club existing = service.findClubById(selectedClubId);
            if(existing == null){
                JOptionPane.showMessageDialog(this, "Selected club no longer exists in database. Refresh table.", "ERROR", JOptionPane.ERROR_MESSAGE);
                retriveDataFromDBToTable();
                clearForm();
                return;
            }

            // confirm update
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to update this club?", "CONFIRM UPDATE", JOptionPane.YES_NO_OPTION);
            if(confirm != JOptionPane.YES_OPTION) return;
        
            Club theClub = new Club();
            theClub.setClubId(selectedClubId);
            theClub.setClubName(clubNameTxt.getText().trim());
            theClub.setDescription(descriptionTxtArea.getText().trim());
            theClub.setCategory((String) categoryCombo.getSelectedItem());
            theClub.setMemberLimit(Integer.parseInt(limitTxt.getText().trim()));
            // allow status update only if radio buttons are enabled (they are disabled by default)
            if(approvedRadioBtn.isSelected()){
                theClub.setApprovalStatus("Approved");
            } else if(rejectedRadioBtn.isSelected()){
                theClub.setApprovalStatus("Rejected");
            } else {
                theClub.setApprovalStatus("Pending");
            }
            // keep createdDate as existing createdDate ideally; here we set now (or you can fetch and set existing.getCreatedDate())
            theClub.setCreatedDate(new Date());
            theClub.setCreatedBy(existing.getCreatedBy());

            Club updatedClub = service.updateClub(theClub);
            
            if(updatedClub != null){
                JOptionPane.showMessageDialog(this, "Club updated successfully.");
                retriveDataFromDBToTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Club not updated. Please check logs.", "ERROR", JOptionPane.ERROR_MESSAGE);
            }
        }catch(Exception ex){
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred while updating club: " + ex.getMessage(), "ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearBtnActionPerformed
        // TODO add your handling code here:
        clearForm();
    }//GEN-LAST:event_clearBtnActionPerformed

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        // TODO add your handling code here:
        retriveDataFromDBToTable();
    }//GEN-LAST:event_refreshBtnActionPerformed

    private void backBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backBtnActionPerformed
        // TODO add your handling code here:
         Dashboard dash = new Dashboard(currentUser); // pass current user if your Dashboard constructor accepts it
    dash.setVisible(true);
    dash.setLocationRelativeTo(null); // optional, center the dashboard
    this.dispose();
    }//GEN-LAST:event_backBtnActionPerformed

     private void clearForm(){
    selectedClubId = null;
    clubNameTxt.setText("");
    descriptionTxtArea.setText("");
    categoryCombo.setSelectedIndex(0);
    limitTxt.setText("");
    
    // Reset radio buttons based on user role
    if (currentUser != null && "admin".equalsIgnoreCase(currentUser.getRole())) {
        pendingRadioBtn.setSelected(true); // Default to Pending for admin
        approvedRadioBtn.setSelected(false);
        rejectedRadioBtn.setSelected(false);
    } else {
        pendingRadioBtn.setSelected(false);
        approvedRadioBtn.setSelected(false);
        rejectedRadioBtn.setSelected(false);
    }
    
    searchTxt.setText("");
}
    /**
     * @param args the command line arguments
     */


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addBtn;
    private javax.swing.JRadioButton approvedRadioBtn;
    private javax.swing.JButton backBtn;
    private javax.swing.JComboBox<String> categoryCombo;
    private javax.swing.JButton clearBtn;
    private javax.swing.JTextField clubNameTxt;
    private javax.swing.JTable clubTbl;
    private javax.swing.JButton deleteBtn;
    private javax.swing.JTextArea descriptionTxtArea;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTextField limitTxt;
    private javax.swing.JRadioButton pendingRadioBtn;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JRadioButton rejectedRadioBtn;
    private javax.swing.JButton searchBtn;
    private javax.swing.JTextField searchTxt;
    private javax.swing.JButton updateBtn;
    // End of variables declaration//GEN-END:variables
}
