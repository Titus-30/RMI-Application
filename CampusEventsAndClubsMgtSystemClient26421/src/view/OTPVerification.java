package view;

import javax.swing.JOptionPane;
import model.User;
import service.UserService;

/**
 *
 * @author PC
 */
public class OTPVerification extends javax.swing.JFrame {

    private User user;
    private UserService userService;

    public OTPVerification(User user, UserService userService) {
        this.user = user;
        this.userService = userService;
        initComponents();
        setLocationRelativeTo(null);
        
        emailLbl.setText("Enter the OTP sent to: " + user.getEmail());
    }

    private void verifyOTP() {
        String otp = otpTxt.getText().trim();
        if (otp.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the OTP.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            boolean isValid = userService.verifyOTP(user.getEmail(), otp);
            
            if (isValid) {
                JOptionPane.showMessageDialog(this, "Verification Successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                Dashboard dashboard = new Dashboard(user);
                dashboard.setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid OTP. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error verifying OTP: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void resendOTP() {
        try {
            String result = userService.generateAndSendOTP(user.getEmail());
            if ("SUCCESS".equals(result)) {
                JOptionPane.showMessageDialog(this, "OTP Resent Successfully!", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to resend OTP: " + result, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error resending OTP: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        otpTxt = new javax.swing.JTextField();
        verifyBtn = new javax.swing.JButton();
        resendBtn = new javax.swing.JButton();
        emailLbl = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("2FA Verification");
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(51, 153, 255));
        jLabel1.setText("Two-Factor Authentication");

        jLabel2.setFont(new java.awt.Font("Times New Roman", 0, 16)); // NOI18N
        jLabel2.setText("Please enter the 6-digit code sent to your email.");

        otpTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        otpTxt.setHorizontalAlignment(javax.swing.JTextField.CENTER);

        verifyBtn.setBackground(new java.awt.Color(51, 153, 255));
        verifyBtn.setFont(new java.awt.Font("Times New Roman", 1, 16)); // NOI18N
        verifyBtn.setForeground(new java.awt.Color(255, 255, 255));
        verifyBtn.setText("VERIFY");
        verifyBtn.addActionListener(evt -> verifyOTP());

        resendBtn.setBackground(new java.awt.Color(255, 255, 255));
        resendBtn.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        resendBtn.setForeground(new java.awt.Color(51, 153, 255));
        resendBtn.setText("Resend Code");
        resendBtn.setBorder(null);
        resendBtn.setContentAreaFilled(false);
        resendBtn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        resendBtn.addActionListener(evt -> resendOTP());

        emailLbl.setFont(new java.awt.Font("Times New Roman", 2, 14)); // NOI18N
        emailLbl.setForeground(new java.awt.Color(102, 102, 102));
        emailLbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        emailLbl.setText("Enter the OTP sent to: user@example.com");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(68, 68, 68)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(10, 10, 10)
                                .addComponent(jLabel2))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(120, 120, 120)
                        .addComponent(otpTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 186, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(146, 146, 146)
                        .addComponent(verifyBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(171, 171, 171)
                        .addComponent(resendBtn))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addComponent(emailLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 345, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(48, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(emailLbl)
                .addGap(26, 26, 26)
                .addComponent(otpTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(verifyBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(resendBtn)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }
    
    private javax.swing.JLabel emailLbl;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextField otpTxt;
    private javax.swing.JButton resendBtn;
    private javax.swing.JButton verifyBtn;
}
