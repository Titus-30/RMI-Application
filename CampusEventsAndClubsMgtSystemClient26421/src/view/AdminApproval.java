/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

// import dao.ClubDAO;
import service.ClubService;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Club;
import model.User;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import model.User;

/**
 *
 * @author PC
 */
public class AdminApproval extends javax.swing.JFrame {
    private User currentUser;
    
    // private ClubDAO clubDAO;

    private ClubService getClubService() throws Exception {
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (ClubService) registry.lookup("clubService");
    }

    /**
     * Creates new form ClubManagement
     */
    public AdminApproval() {
    initComponents();
    setLocationRelativeTo(null);
    getContentPane().setBackground(new java.awt.Color(255, 255, 255));
    
    clubIdTxt.setEditable(false);
    nameTxt.setEditable(false);
    categoryTxt.setEditable(false);
    descriptionTxtArea.setEditable(false);
    limitTxt.setEditable(false);
    createdByTxt.setEditable(false);
    requestDateTxt.setEditable(false);

     try {
            // Initialize DAO
            // clubDAO = new ClubDAO(); // Removed for RMI

            // Load pending clubs
            loadPendingClubs();

            // Table row selection listener
             pendingTbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && pendingTbl.getSelectedRow() != -1) {
                int row = pendingTbl.getSelectedRow();
                
                // Safely get values with null checks
                Object val0 = pendingTbl.getValueAt(row, 0); // ID
                Object val1 = pendingTbl.getValueAt(row, 1); // Club Name
                Object val2 = pendingTbl.getValueAt(row, 2); // Category
                Object val3 = pendingTbl.getValueAt(row, 3); // Description
                Object val4 = pendingTbl.getValueAt(row, 4); // Created By
                Object val5 = pendingTbl.getValueAt(row, 5); // Date
                Object val6 = pendingTbl.getValueAt(row, 6); // Member Limit
                
                clubIdTxt.setText(val0 != null ? val0.toString() : "");           
                nameTxt.setText(val1 != null ? val1.toString() : "");             
                categoryTxt.setText(val2 != null ? val2.toString() : "");         
                descriptionTxtArea.setText(val3 != null ? val3.toString() : ""); 
                createdByTxt.setText(val4 != null ? val4.toString() : "");       
                requestDateTxt.setText(val5 != null ? val5.toString() : "");     
                limitTxt.setText(val6 != null ? val6.toString() : "");           
            }
        });


        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to initialize Admin Approval form!");
        }

        // Button actions
        refreshPendingBtn.addActionListener(e -> loadPendingClubs());
        refreshBtn.addActionListener(e -> { loadPendingClubs(); clearFields(); });
        approveBtn.addActionListener(e -> approveSelectedClub());
        rejectBtn.addActionListener(e -> rejectSelectedClub());
       
    }

    // Load pending clubs into table
    private void loadPendingClubs() {
        DefaultTableModel model = (DefaultTableModel) pendingTbl.getModel();
        model.setRowCount(0); // Clear existing rows

        try {
            ClubService service = getClubService();
            List<Club> allClubs = service.findAllClubs();
            List<Club> pendingClubs = new ArrayList<>();
            
            if (allClubs != null) {
                for (Club c : allClubs) {
                    if ("Pending".equalsIgnoreCase(c.getApprovalStatus())) {
                        pendingClubs.add(c);
                    }
                }
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            for (Club club : pendingClubs) {
                String createdByName = (club.getCreatedBy() != null) ? club.getCreatedBy().toString() : "Unknown";
                
                Object[] row = {
                        club.getClubId(),
                        club.getClubName(),
                        club.getCategory(),
                        club.getDescription(),
                        createdByName,
                        club.getCreatedDate() != null ? sdf.format(club.getCreatedDate()) : "",
                        club.getMemberLimit()
                };
                model.addRow(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load pending clubs!");
        }
    }

    private Club loadClubDetails(int clubId) {
        try {
            ClubService service = getClubService();
            return service.findClubById(clubId);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }


    private void approveSelectedClub() {
    if (clubIdTxt.getText().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Select a club to approve!");
        return;
    }
    int clubId = Integer.parseInt(clubIdTxt.getText());
    // String comment = commentTxtArea.getText(); // Ignored as per current model limitations
    
    try {
        ClubService service = getClubService();
        Club c = service.findClubById(clubId);
        if (c != null) {
            c.setApprovalStatus("Approved");
            // Optional: Append comment to description if needed? skipping for now
            service.updateClub(c);
            JOptionPane.showMessageDialog(this, "Club approved successfully!");
            loadPendingClubs();
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Club not found!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error approving club: " + e.getMessage());
    }
}

    private void rejectSelectedClub() {
    if (clubIdTxt.getText().isEmpty()) {
        JOptionPane.showMessageDialog(this, "Select a club to reject!");
        return;
    }
    int clubId = Integer.parseInt(clubIdTxt.getText());
    // String comment = commentTxtArea.getText();
    
    try {
        ClubService service = getClubService();
        Club c = service.findClubById(clubId);
        if (c != null) {
            c.setApprovalStatus("Rejected");
            service.updateClub(c);
            JOptionPane.showMessageDialog(this, "Club rejected successfully!");
            loadPendingClubs();
            clearFields();
        } else {
             JOptionPane.showMessageDialog(this, "Club not found!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error rejecting club: " + e.getMessage());
    }
}
    // Clear all text fields
    private void clearFields() {
        clubIdTxt.setText("");
        nameTxt.setText("");
        descriptionTxtArea.setText("");
        limitTxt.setText("");
        createdByTxt.setText("");
        requestDateTxt.setText("");
        commentTxtArea.setText("");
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
        jLabel4 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        descriptionTxtArea = new javax.swing.JTextArea();
        jScrollPane2 = new javax.swing.JScrollPane();
        pendingTbl = new javax.swing.JTable();
        jLabel8 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        clubIdTxt = new javax.swing.JTextField();
        refreshPendingBtn = new javax.swing.JButton();
        nameTxt = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        limitTxt = new javax.swing.JTextField();
        createdByTxt = new javax.swing.JTextField();
        jLabel15 = new javax.swing.JLabel();
        requestDateTxt = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        commentTxtArea = new javax.swing.JTextArea();
        approveBtn = new javax.swing.JButton();
        rejectBtn = new javax.swing.JButton();
        refreshBtn = new javax.swing.JButton();
        jLabel18 = new javax.swing.JLabel();
        categoryTxt = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(51, 102, 255));
        setPreferredSize(new java.awt.Dimension(1150, 1000));
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(51, 153, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Admin Panel - Club Approvals");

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
        jLabel2.setText("Pending Club Requests:");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(51, 153, 255));
        jLabel4.setText("Selected Club Details: ");

        descriptionTxtArea.setColumns(20);
        descriptionTxtArea.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        descriptionTxtArea.setRows(5);
        jScrollPane1.setViewportView(descriptionTxtArea);

        pendingTbl.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        pendingTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Club Name", "Category", "Description", "CreatedBy", "Date", "Limit"
            }
        ));
        jScrollPane2.setViewportView(pendingTbl);

        jLabel8.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel8.setText(" Pending Clubs:");

        jLabel10.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel10.setText("Club ID:");

        clubIdTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        clubIdTxt.setText(" ");

        refreshPendingBtn.setBackground(new java.awt.Color(0, 153, 0));
        refreshPendingBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        refreshPendingBtn.setText("Refresh Pending");
        refreshPendingBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshPendingBtnActionPerformed(evt);
            }
        });

        nameTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        nameTxt.setText(" ");

        jLabel12.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel12.setText("Name:");

        jLabel13.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel13.setText("Description:");

        jLabel14.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel14.setText("Member Limit:");

        limitTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        limitTxt.setText(" ");

        createdByTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        createdByTxt.setText(" ");

        jLabel15.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel15.setText("Created By:");

        requestDateTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        requestDateTxt.setText(" ");

        jLabel16.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel16.setText(" Request Date:");

        jLabel17.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel17.setText("Comments:");

        commentTxtArea.setColumns(20);
        commentTxtArea.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        commentTxtArea.setRows(5);
        jScrollPane3.setViewportView(commentTxtArea);

        approveBtn.setBackground(new java.awt.Color(0, 153, 153));
        approveBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        approveBtn.setText("Approve");
        approveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                approveBtnActionPerformed(evt);
            }
        });

        rejectBtn.setBackground(new java.awt.Color(153, 0, 153));
        rejectBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        rejectBtn.setText("Reject");
        rejectBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                rejectBtnActionPerformed(evt);
            }
        });

        refreshBtn.setBackground(new java.awt.Color(0, 153, 0));
        refreshBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        refreshBtn.setText("Refresh");
        refreshBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                refreshBtnActionPerformed(evt);
            }
        });

        jLabel18.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel18.setText("Category:");

        categoryTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        categoryTxt.setText(" ");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(jLabel2))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(60, 60, 60)
                                .addComponent(jLabel8))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(71, 71, 71)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(refreshPendingBtn)
                                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(91, 91, 91)
                                .addComponent(jLabel4))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(146, 146, 146)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel16)
                                    .addComponent(jLabel12)
                                    .addComponent(jLabel10)
                                    .addComponent(jLabel13)
                                    .addComponent(jLabel14)
                                    .addComponent(jLabel15)
                                    .addComponent(jLabel17)
                                    .addComponent(jLabel18))
                                .addGap(18, 18, 18)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(clubIdTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(nameTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(limitTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(createdByTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(requestDateTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(categoryTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(723, 723, 723)
                        .addComponent(approveBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(rejectBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(21, 21, 21)
                        .addComponent(refreshBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(1045, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(jLabel2)
                .addGap(36, 36, 36)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(refreshPendingBtn))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(54, 54, 54)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(clubIdTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(27, 27, 27)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nameTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel12))
                        .addGap(27, 27, 27)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(categoryTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel18))
                        .addGap(23, 23, 23)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(15, 15, 15)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(limitTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(createdByTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel15))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(requestDateTxt, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel16))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel17)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(approveBtn)
                    .addComponent(rejectBtn)
                    .addComponent(refreshBtn))
                .addGap(0, 108, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void refreshBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshBtnActionPerformed
        // TODO add your handling code here:
        loadPendingClubs(); 
    clearFields();
    }//GEN-LAST:event_refreshBtnActionPerformed

    private void approveBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_approveBtnActionPerformed
        // TODO add your handling code here:
        approveSelectedClub();
    }//GEN-LAST:event_approveBtnActionPerformed

    private void refreshPendingBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_refreshPendingBtnActionPerformed
        // TODO add your handling code here:
        loadPendingClubs();
    }//GEN-LAST:event_refreshPendingBtnActionPerformed

    private void rejectBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rejectBtnActionPerformed
        // TODO add your handling code here:
        rejectSelectedClub();
    }//GEN-LAST:event_rejectBtnActionPerformed

    private void backBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backBtnActionPerformed
        // TODO add your handling code here:
         Dashboard dash = new Dashboard(currentUser); // pass current user if your Dashboard constructor accepts it
    dash.setVisible(true);
    dash.setLocationRelativeTo(null); // optional, center the dashboard
    this.dispose(); 
    }//GEN-LAST:event_backBtnActionPerformed

    /**
     * @param args the command line arguments
     */
 

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton approveBtn;
    private javax.swing.JButton backBtn;
    private javax.swing.JTextField categoryTxt;
    private javax.swing.JTextField clubIdTxt;
    private javax.swing.JTextArea commentTxtArea;
    private javax.swing.JTextField createdByTxt;
    private javax.swing.JTextArea descriptionTxtArea;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTextField limitTxt;
    private javax.swing.JTextField nameTxt;
    private javax.swing.JTable pendingTbl;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JButton refreshPendingBtn;
    private javax.swing.JButton rejectBtn;
    private javax.swing.JTextField requestDateTxt;
    // End of variables declaration//GEN-END:variables
}
