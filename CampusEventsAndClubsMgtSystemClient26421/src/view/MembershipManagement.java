/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

// import dao.ClubDAO;
// import dao.MembershipDAO;
import service.ClubService;
import service.MembershipService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.awt.Component;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import model.Club;
import model.Membership;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import model.User;
import java.util.Date;


/**
 *
 * @author PC
 */
public class MembershipManagement extends javax.swing.JFrame {
    
    // private ClubDAO clubDAO = new ClubDAO();
    // private MembershipDAO membershipDAO = new MembershipDAO();
    private User currentUser;

    private ClubService getClubService() throws Exception {
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (ClubService) registry.lookup("clubService");
    }

    private MembershipService getMembershipService() throws Exception {
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (MembershipService) registry.lookup("membershipService");
    }

    /**
     * Creates new form ClubManagement
     */
    public MembershipManagement() {
        initComponents();
        setLocationRelativeTo(null);
        getContentPane().setBackground(new java.awt.Color(255, 255, 255));
         
         // Make club info fields non-editable
        clubNameTxt.setEditable(false);
        categoryTxt.setEditable(false);
        descriptionTextArea.setEditable(false);
        membersTxt.setEditable(false);
        memberLimitTxt.setEditable(false);
        
        // Set background color for non-editable fields
        java.awt.Color nonEditableColor = new java.awt.Color(240, 240, 240);
        clubNameTxt.setBackground(nonEditableColor);
        categoryTxt.setBackground(nonEditableColor);
        descriptionTextArea.setBackground(nonEditableColor);
        membersTxt.setBackground(nonEditableColor);
        memberLimitTxt.setBackground(nonEditableColor);
        
        loadAvailableClubs();
        loadUserMemberships();
        addListeners();
        updateTotalMemberships();
        
       // Setup button column
        membershipTbl.getColumn("Action").setCellRenderer(new ButtonRenderer());
        membershipTbl.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));
    }
    
     public MembershipManagement(User user) {
        this();
        this.currentUser = user;
        loadAvailableClubs();
        loadUserMemberships();
        updateTotalMemberships();
    }
     // Load clubs into availableClubsCombo (only approved clubs that user hasn't joined)
    private void loadAvailableClubs() {
        availableClubsCombo.removeAllItems();
        availableClubsCombo.addItem("-- Select a Club --");
        
        try {
            ClubService cService = getClubService();
            MembershipService mService = getMembershipService();
            
            List<Club> clubs = cService.findAllClubs();
            List<Membership> memberships = mService.findAllMemberships();
            
            if (clubs != null && currentUser != null) {
                for (Club c : clubs) {
                    // Only show approved clubs
                    if ("Approved".equalsIgnoreCase(c.getApprovalStatus())) {
                        // Check if user is not already a member logic:
                        boolean isMember = false;
                        if(memberships != null){
                            for(Membership m : memberships){
                                if(m.getUser() != null && m.getUser().getUserId() != null && m.getUser().getUserId().equals(currentUser.getUserId())
                                   && m.getClub() != null && m.getClub().getClubId() != null && m.getClub().getClubId().equals(c.getClubId())){
                                    isMember = true;
                                    break;
                                }
                            }
                        }
                        
                        if (!isMember) {
                            availableClubsCombo.addItem(c.getClubId() + " - " + c.getClubName());
                        }
                    }
                }
            }
        } catch(Exception ex) {
            ex.printStackTrace();
        }
    }
    
   
    
    // Load memberships into membershipTbl
    private void loadUserMemberships() {
        if (currentUser == null) return;
        
        try {
            MembershipService mService = getMembershipService();
            ClubService cService = getClubService();
            
            List<Membership> allMemberships = mService.findAllMemberships();
            DefaultTableModel model = (DefaultTableModel) membershipTbl.getModel();
            model.setRowCount(0); // clear table

            if (allMemberships != null) {
                for (Membership m : allMemberships) {
                    if(m.getUser() != null && m.getUser().getUserId() != null && m.getUser().getUserId().equals(currentUser.getUserId())) {
                        // Get club info
                        Club c = cService.findClubById(m.getClub().getClubId());

                        if (c != null) {
                            // Add to table
                            model.addRow(new Object[]{
                                m.getMembershipId(),
                                c.getClubName(),
                                m.getJoinDate(),
                                m.getRole(),
                                "Leave" // This will be rendered as a button
                            });
                        }
                    }
                }
            }
        } catch(Exception ex) {
            ex.printStackTrace();
        }
    }
    
    
    // When a club is selected, display info in text fields
    private void addListeners() {
        availableClubsCombo.addActionListener(e -> {
            String selected = (String) availableClubsCombo.getSelectedItem();
            if (selected != null && !selected.equals("-- Select a Club --")) {
                try {
                    int clubId = Integer.parseInt(selected.split(" - ")[0]);
                    ClubService cService = getClubService();
                    Club c = cService.findClubById(clubId);
                    
                    if (c != null) {
                        clubNameTxt.setText(c.getClubName());
                        categoryTxt.setText(c.getCategory() != null ? c.getCategory() : "");
                        descriptionTextArea.setText(c.getDescription() != null ? c.getDescription() : "");
                        memberLimitTxt.setText(c.getMemberLimit() != null ? c.getMemberLimit().toString() : "N/A");

                        // Count members for this club
                        int memberCount = countClubMembers(clubId);
                        membersTxt.setText(String.valueOf(memberCount));
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    clearClubInfo();
                }
            } else {
                clearClubInfo();
            }
        });
        
        joinClubBtn.addActionListener(e -> joinSelectedClub());
        refreshBtn.addActionListener(e -> refreshAll());
        backBtn.addActionListener(e -> {
            Dashboard dash = new Dashboard(currentUser);
            dash.setVisible(true);
            dash.setLocationRelativeTo(null);
            this.dispose();
        });
    }
    
    // Count members of a specific club
    private int countClubMembers(int clubId) {
        try {
            MembershipService service = getMembershipService();
            List<Membership> all = service.findAllMemberships();
            int count = 0;
            if(all != null){
                for(Membership m : all){
                    if(m.getClub() != null && m.getClub().getClubId() != null && m.getClub().getClubId() == clubId){
                        count++;
                    }
                }
            }
            return count;
        } catch (Exception ex) {
            ex.printStackTrace();
            return 0;
        }
    }
    
    // Join selected club
    private void joinSelectedClub() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, 
                "You must be logged in to join a club.", 
                "Authentication Required", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String selected = (String) availableClubsCombo.getSelectedItem();
        if (selected == null || selected.equals("-- Select a Club --")) {
            JOptionPane.showMessageDialog(this, 
                "Please select a club to join.", 
                "No Club Selected", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int clubId = Integer.parseInt(selected.split(" - ")[0]);
            ClubService cService = getClubService();
            Club club = cService.findClubById(clubId);
            
            if (club == null) {
                JOptionPane.showMessageDialog(this, 
                    "Club not found.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check member limit
            if (club.getMemberLimit() != null) {
                int currentMembers = countClubMembers(clubId); // Updated to use local service-based method
                if (currentMembers >= club.getMemberLimit()) {
                    JOptionPane.showMessageDialog(this, 
                        "This club has reached its member limit (" + club.getMemberLimit() + ").", 
                        "Club Full", 
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            
            // Confirm with user
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to join '" + club.getClubName() + "'?", 
                "Confirm Join", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                Membership m = new Membership();
                m.setUser(currentUser);
                m.setClub(club);
                m.setJoinDate(new Date());
                m.setStatus("Active");
                m.setRole("Member");
                
                MembershipService mService = getMembershipService();
                Membership joined = mService.registerMembership(m);
                
                if (joined != null) {
                    JOptionPane.showMessageDialog(this, 
                        "Successfully joined '" + club.getClubName() + "'!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Refresh everything
                    loadUserMemberships();
                    loadAvailableClubs();
                    updateTotalMemberships();
                    clearClubInfo();
                    availableClubsCombo.setSelectedIndex(0);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to join the club. You may already be a member.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "An error occurred: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Leave a club
    private void leaveClub(int membershipId, int clubId, String clubName) {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to leave '" + clubName + "'?", 
            "Confirm Leave", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                MembershipService service = getMembershipService();
                Membership toDelete = service.findMembershipById(membershipId);
                if (toDelete == null) {
                     // fallback if ID not found, try to find by user+club?
                     // For now, fail gracefully
                     JOptionPane.showMessageDialog(this, "Membership not found.", "Error", JOptionPane.ERROR_MESSAGE);
                     return;
                }
                
                Membership deleted = service.deleteMembership(toDelete);
                
                if (deleted != null) {
                    JOptionPane.showMessageDialog(this, 
                        "You have successfully left '" + clubName + "'.", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Refresh everything
                    loadUserMemberships();
                    loadAvailableClubs();
                    updateTotalMemberships();
                    clearClubInfo();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to leave the club.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch(Exception ex) {
                ex.printStackTrace();
                 JOptionPane.showMessageDialog(this, "Error leaving club: " + ex.getMessage());
            }
        }
    }
    
    // Clear club info fields
    private void clearClubInfo() {
        clubNameTxt.setText("");
        categoryTxt.setText("");
        descriptionTextArea.setText("");
        membersTxt.setText("");
        memberLimitTxt.setText("");
    }
    
    // Update total memberships label
    private void updateTotalMemberships() {
        if (currentUser != null) {
            try {
                MembershipService service = getMembershipService();
                List<Membership> all = service.findAllMemberships();
                int count = 0;
                if(all != null) {
                    for(Membership m : all) {
                        if(m.getUser() != null && m.getUser().getUserId() != null && m.getUser().getUserId().equals(currentUser.getUserId())) {
                            count++;
                        }
                    }
                }
                totalMembershipLbl.setText(String.valueOf(count));
            } catch(Exception ex) {
                ex.printStackTrace();
                 totalMembershipLbl.setText("0");
            }
        } else {
            totalMembershipLbl.setText("0");
        }
    }
    
    // Refresh all data
    private void refreshAll() {
        loadAvailableClubs();
        loadUserMemberships();
        updateTotalMemberships();
        clearClubInfo();
        availableClubsCombo.setSelectedIndex(0);
        JOptionPane.showMessageDialog(this, 
            "Data refreshed successfully!", 
            "Refresh", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    // Custom renderer for JButton in JTable
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "Leave" : value.toString());
            setBackground(new java.awt.Color(255, 102, 102));
            setForeground(java.awt.Color.WHITE);
            setFont(new java.awt.Font("Times New Roman", 0, 14));
            return this;
        }
    }

    // Custom editor for JButton in JTable
    class ButtonEditor extends DefaultCellEditor {
    protected JButton button;
    private String label;
    private boolean isPushed;
    private int currentRow;
    private JTable table;

    public ButtonEditor(JCheckBox checkBox) {
        super(checkBox);
        button = new JButton();
        button.setOpaque(true);
        button.setBackground(new java.awt.Color(255, 102, 102));
        button.setForeground(java.awt.Color.WHITE);
        button.setFont(new java.awt.Font("Times New Roman", 0, 14));
        
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                isPushed = true;
                // Process the button click
                handleButtonClick();
                // Cancel editing instead of stopping it
                cancelCellEditing();
            }
        });
    }


    @Override
    public Component getTableCellEditorComponent(JTable table, Object value,
            boolean isSelected, int row, int column) {
        this.table = table;
        label = (value == null) ? "Leave" : value.toString();
        button.setText(label);
        currentRow = row;
        isPushed = false;
        return button;
    }
    private void handleButtonClick() {
        if (currentRow >= 0 && currentRow < membershipTbl.getRowCount()) {
            try {
                // Get membership info from the current row
                Object idObj = membershipTbl.getValueAt(currentRow, 0);
                Object nameObj = membershipTbl.getValueAt(currentRow, 1);
                
                if (idObj != null && nameObj != null) {
                    int membershipId = (Integer) idObj;
                    String clubName = (String) nameObj;
                    
                    // Get club ID from membership
                    if (currentUser != null) {
                        MembershipService service = getMembershipService();
                        List<Membership> all = service.findAllMemberships();
                         if(all != null) {
                            for (Membership m : all) {
                                // Match user and membership ID to be safe
                                if (m.getUser() != null && m.getUser().getUserId() != null && m.getUser().getUserId().equals(currentUser.getUserId()) && m.getMembershipId() == membershipId) {
                                    // Use SwingUtilities.invokeLater to prevent table update conflicts
                                    final int clubId = m.getClub() != null ? m.getClub().getClubId() : -1;
                                    SwingUtilities.invokeLater(() -> {
                                        leaveClub(membershipId, clubId, clubName);
                                    });
                                    break;
                                }
                            }
                         }
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(MembershipManagement.this, 
                    "Error processing leave request: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public Object getCellEditorValue() {
        isPushed = false;
        return label;
    }

    @Override
    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }
    @Override
    protected void fireEditingStopped() {
        // Override to prevent the ArrayIndexOutOfBoundsException
        // Don't call super if we're in the middle of deleting rows
        if (!isPushed) {
            super.fireEditingStopped();
        }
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
        jLabel1 = new javax.swing.JLabel();
        backBtn = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        availableClubsCombo = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        descriptionTextArea = new javax.swing.JTextArea();
        joinClubBtn = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        membershipTbl = new javax.swing.JTable();
        viewClubDetailsBtn = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        clubNameTxt = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        categoryTxt = new javax.swing.JTextField();
        membersTxt = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        refreshBtn = new javax.swing.JButton();
        totalMembershipLbl = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        memberLimitTxt = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(51, 102, 255));
        setPreferredSize(new java.awt.Dimension(1150, 779));
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(51, 153, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("My Clubs and Memberships");

        backBtn.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        backBtn.setText("Back to dashboard");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(backBtn)
                .addGap(456, 456, 456))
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
        jLabel2.setText("Join New Club:");

        jLabel3.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel3.setText("Available Clubs:");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel4.setText("Club info:");

        jLabel5.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel5.setText("Description:");

        availableClubsCombo.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        availableClubsCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        descriptionTextArea.setColumns(20);
        descriptionTextArea.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        descriptionTextArea.setRows(5);
        jScrollPane1.setViewportView(descriptionTextArea);

        joinClubBtn.setBackground(new java.awt.Color(0, 153, 153));
        joinClubBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        joinClubBtn.setText("Join This Club");
        joinClubBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                joinClubBtnActionPerformed(evt);
            }
        });

        membershipTbl.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        membershipTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Club Name", "Join Date", "Role", "Action"
            }
        ));
        jScrollPane2.setViewportView(membershipTbl);

        viewClubDetailsBtn.setBackground(new java.awt.Color(102, 102, 0));
        viewClubDetailsBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        viewClubDetailsBtn.setText("View Club Details");
        viewClubDetailsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                viewClubDetailsBtnActionPerformed(evt);
            }
        });

        jLabel8.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(51, 153, 255));
        jLabel8.setText("My Active Memberships:");

        jLabel9.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel9.setText("Name:");

        clubNameTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        clubNameTxt.setText(" ");

        jLabel10.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel10.setText("Category:");

        categoryTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        categoryTxt.setText(" ");

        membersTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        membersTxt.setText(" ");

        jLabel11.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel11.setText("Members:");

        jLabel6.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel6.setText("Total Active Memberships:");

        refreshBtn.setBackground(new java.awt.Color(0, 153, 0));
        refreshBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        refreshBtn.setText("Refresh ");
        refreshBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshBtnActionPerformed(evt);
            }
        });

        totalMembershipLbl.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        totalMembershipLbl.setText("jLabel7");

        jLabel12.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel12.setText("Member Limit:");

        memberLimitTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        memberLimitTxt.setText(" ");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel4))
                                .addGap(37, 37, 37))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel5)
                                    .addComponent(jLabel12)
                                    .addComponent(jLabel9)
                                    .addComponent(jLabel10)
                                    .addComponent(jLabel11))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(150, 150, 150))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(membersTxt, javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(categoryTxt, javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(clubNameTxt)
                                            .addComponent(memberLimitTxt, javax.swing.GroupLayout.Alignment.LEADING))
                                        .addGap(149, 149, 149)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel6)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(totalMembershipLbl))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(viewClubDetailsBtn)
                                        .addGap(26, 26, 26)
                                        .addComponent(refreshBtn))
                                    .addComponent(jLabel8))
                                .addGap(488, 488, 488))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(availableClubsCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(141, 141, 141))))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addContainerGap())))
            .addGroup(layout.createSequentialGroup()
                .addGap(167, 167, 167)
                .addComponent(joinClubBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(jLabel2)
                .addGap(34, 34, 34)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(availableClubsCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel8)
                        .addGap(36, 36, 36)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(totalMembershipLbl))
                        .addGap(37, 37, 37)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(viewClubDetailsBtn)
                            .addComponent(refreshBtn))
                        .addGap(132, 132, 132))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(clubNameTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(categoryTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel11)
                            .addComponent(membersTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel12)
                            .addComponent(memberLimitTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel5))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(17, 17, 17)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(52, 52, 52)
                        .addComponent(joinClubBtn)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void joinClubBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_joinClubBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_joinClubBtnActionPerformed

    private void viewClubDetailsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_viewClubDetailsBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_viewClubDetailsBtnActionPerformed

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_refreshBtnActionPerformed

    /**
     * @param args the command line arguments
     */


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> availableClubsCombo;
    private javax.swing.JButton backBtn;
    private javax.swing.JTextField categoryTxt;
    private javax.swing.JTextField clubNameTxt;
    private javax.swing.JTextArea descriptionTextArea;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JButton joinClubBtn;
    private javax.swing.JTextField memberLimitTxt;
    private javax.swing.JTextField membersTxt;
    private javax.swing.JTable membershipTbl;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JLabel totalMembershipLbl;
    private javax.swing.JButton viewClubDetailsBtn;
    // End of variables declaration//GEN-END:variables
}
