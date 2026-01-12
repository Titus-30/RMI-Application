/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

import model.User;
import javax.swing.JOptionPane;

/**
 *
 * @author PC
 */
public class Dashboard extends javax.swing.JFrame {
    
    private User currentUser;

    /**
     * Creates new form Dashboard
     */
    public Dashboard() {
        initComponents();
        initActions();
        setupQuickStatsCards();
        setLocationRelativeTo(null);
    }

     public Dashboard(User user) {
        this(); // initialize components
        this.currentUser = user;
        applyUserSettings();
        updateQuickStats();
    }
     /**
     * Update Quick Stats with fresh data from database
     */
    public void updateQuickStats() {
        // Get real statistics from database
        int totalClubs = getTotalClubs();
        int upcomingEvents = getUpcomingEvents();
        int totalMembers = getTotalMembers();
        
        System.out.println("DEBUG - Total Clubs: " + totalClubs);
        System.out.println("DEBUG - Upcoming Events: " + upcomingEvents);
        System.out.println("DEBUG - Total Members: " + totalMembers);
        
        // Rebuild the stats panel with new data
        setupQuickStatsCardsWithData(totalClubs, upcomingEvents, totalMembers);
    }
    /**
     * Setup Quick Stats with colored cards - called after initComponents()
     */
    private void setupQuickStatsCards() {
        // Initially setup with loading text
        setupQuickStatsCardsWithData(0, 0, 0);
    }
     /**
     * Setup Quick Stats cards with specific data values
     */
    private void setupQuickStatsCardsWithData(int totalClubs, int upcomingEvents, int totalMembers) {
        // Clear the jPanel9 and rebuild with cards
        jPanel9.removeAll();
        jPanel9.setLayout(new java.awt.BorderLayout(10, 10));
        jPanel9.setBackground(new java.awt.Color(245, 245, 245));
        jPanel9.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Title
        javax.swing.JLabel titleLabel = new javax.swing.JLabel("QUICK STATS");
        titleLabel.setFont(new java.awt.Font("Times New Roman", 1, 28));
        jPanel9.add(titleLabel, java.awt.BorderLayout.NORTH);
        
        // Cards container
        javax.swing.JPanel statsCardsPanel = new javax.swing.JPanel();
        statsCardsPanel.setLayout(new java.awt.GridLayout(1, 3, 15, 0));
        statsCardsPanel.setOpaque(false);
        statsCardsPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        // Create cards with real data
        statsCardsPanel.add(createStatCard(String.valueOf(totalClubs), "Total Clubs", new java.awt.Color(0, 51, 102)));
        statsCardsPanel.add(createStatCard(String.valueOf(upcomingEvents), "Upcoming Events", new java.awt.Color(204, 102, 0)));
        statsCardsPanel.add(createStatCard(String.valueOf(totalMembers), "Total Members", new java.awt.Color(0, 153, 153)));
        
        jPanel9.add(statsCardsPanel, java.awt.BorderLayout.CENTER);
        
        jPanel9.revalidate();
        jPanel9.repaint();
    }
    
    private service.ClubService getClubService() throws Exception {
        java.rmi.registry.Registry registry = java.rmi.registry.LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (service.ClubService) registry.lookup("clubService");
    }

    private service.EventService getEventService() throws Exception {
        java.rmi.registry.Registry registry = java.rmi.registry.LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (service.EventService) registry.lookup("eventService");
    }

    private service.UserService getUserService() throws Exception {
        java.rmi.registry.Registry registry = java.rmi.registry.LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (service.UserService) registry.lookup("userService");
    }

    /**
     * Get total number of approved clubs from database using RMI
     */
    private int getTotalClubs() {
        int count = 0;
        try {
            service.ClubService service = getClubService();
            java.util.List<model.Club> clubs = service.findAllClubs();
            if (clubs != null) {
                for (model.Club c : clubs) {
                    if ("Approved".equalsIgnoreCase(c.getApprovalStatus())) {
                        count++;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting total clubs: " + e.getMessage());
            e.printStackTrace();
        }
        return count;
    }

    /**
     * Get number of upcoming events from database using RMI
     */
    private int getUpcomingEvents() {
        int count = 0;
        try {
            service.EventService service = getEventService();
            java.util.List<model.Event> events = service.findAllEvents();
            if (events != null) {
                java.util.Date today = new java.util.Date();
                // Reset time part of today to 00:00:00 for accurate comparison
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.setTime(today);
                cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
                cal.set(java.util.Calendar.MINUTE, 0);
                cal.set(java.util.Calendar.SECOND, 0);
                cal.set(java.util.Calendar.MILLISECOND, 0);
                today = cal.getTime();

                for (model.Event e : events) {
                    if (e.getEventDate() != null && !e.getEventDate().before(today)) {
                        count++;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting upcoming events: " + e.getMessage());
            e.printStackTrace();
        }
        return count;
    }
    
    /**
     * Get total number of members from database using RMI
     */
    private int getTotalMembers() {
        int count = 0;
        try {
            service.UserService service = getUserService();
            java.util.List<model.User> users = service.findAllUsers();
            
            if (users != null) {
                count = users.size();
            }
        } catch (Exception e) {
            System.err.println("Error getting total members: " + e.getMessage());
            e.printStackTrace();
        }
        return count;
    }
    
    /**
     * Creates a styled stat card panel
     */
    private javax.swing.JPanel createStatCard(String value, String label, java.awt.Color bgColor) {
        javax.swing.JPanel card = new javax.swing.JPanel();
        card.setBackground(bgColor);
        card.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(bgColor.darker(), 2),
            javax.swing.BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));
        
        javax.swing.JLabel valueLabel = new javax.swing.JLabel(value);
        valueLabel.setFont(new java.awt.Font("Times New Roman", 1, 42));
        valueLabel.setForeground(java.awt.Color.WHITE);
        valueLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        
        javax.swing.JLabel descLabel = new javax.swing.JLabel(label);
        descLabel.setFont(new java.awt.Font("Times New Roman", 0, 18));
        descLabel.setForeground(new java.awt.Color(230, 230, 230));
        descLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        
        javax.swing.GroupLayout cardLayout = new javax.swing.GroupLayout(card);
        card.setLayout(cardLayout);
        cardLayout.setHorizontalGroup(
            cardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
            .addComponent(valueLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
            .addComponent(descLabel, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
        );
        cardLayout.setVerticalGroup(
            cardLayout.createSequentialGroup()
            .addComponent(valueLabel)
            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
            .addComponent(descLabel)
        );
        
        return card;
    }
       /**
     * Configure UI based on user's role and show welcome messages.
     */
    private void applyUserSettings() {
        if (currentUser == null) return;

        // 1) update username label on dashboard
        String displayName = currentUser.getFullName() != null && !currentUser.getFullName().isEmpty()
                ? currentUser.getFullName()
                : currentUser.getEmail();
        usernameLbl.setText(displayName);

        // 2) show JOptionPane welcome message
        JOptionPane.showMessageDialog(this,
                "Welcome, " + displayName + "!",
                "Welcome",
                JOptionPane.INFORMATION_MESSAGE);

        // 3) role-based enable/disable logic
        
        String role = currentUser.getRole() == null ? "" : currentUser.getRole().trim().toLowerCase();
        switch (role) {
            case "admin":
                // Admin: sees everything
                setPanelVisible(clubsPanel, true);
                setPanelVisible(eventsPanel, true);
                setPanelVisible(eventAttendancePanel, true);
                setPanelVisible(membershipPanel, true);
                setPanelVisible(jPanel7, true);
                setPanelVisible(reportsPanel, true);
                break;

            case "organizer":
                // Organizer: only clubs and events
                setPanelVisible(clubsPanel, true);
                setPanelVisible(eventsPanel, true);
                setPanelVisible(eventAttendancePanel, false);
                setPanelVisible(membershipPanel, false);
                setPanelVisible(jPanel7, false);
                setPanelVisible(reportsPanel, false);
                break;

            case "student":
            default:
                // Student: only attendance and membership
                setPanelVisible(clubsPanel, false);
                setPanelVisible(eventsPanel, false);
                setPanelVisible(reportsPanel, false);
                setPanelVisible(jPanel7, false);
                setPanelVisible(eventAttendancePanel, true);
                setPanelVisible(membershipPanel, true);
                break;
        }
      
                rebuildCenterPanels();
                this.revalidate();
                this.repaint();
       }

     /**
     * Utility to enable/disable whole panel and contained components.
     */
   private void setPanelVisible(javax.swing.JPanel panel, boolean visible) {
        if (panel == null) return;
        panel.setVisible(visible);
    }
   
   
   /**
     * Initialize action listeners (logout + open forms)
     * REMOVED duplicate logout listener - only added once here
     */
    private void initActions() {
        // logout - ONLY ONE listener
        logoutBtn.addActionListener(e -> logout());

        // navigation: the method openForm will try to instantiate view.<n> with (User) or no-arg
        clubsBtn.addActionListener(e -> openForm("view.ClubManagement"));
        eventsBtn.addActionListener(e -> openForm("view.EventManagement"));
        eventAttendanceBtn.addActionListener(e -> openForm("view.EventAttendanceView"));
        membershipBtn.addActionListener(e -> openForm("view.MembershipManagement"));
        approvalBtn.addActionListener(e -> openForm("view.AdminApproval"));
        reportBtn.addActionListener(e -> openForm("view.Report"));
    }

   
   // 3) rebuild center area to a compact grid and keep stats panel at bottom
    private void rebuildCenterPanels() {
    // Remove everything inside jPanel2 and re-layout
    jPanel2.removeAll();
    jPanel2.setLayout(new java.awt.BorderLayout(10, 10));

    // Create a grid container for the action panels
    javax.swing.JPanel grid = new javax.swing.JPanel();
    grid.setOpaque(false);
    
    // Count visible panels
    int visibleCount = 0;
    if (clubsPanel != null && clubsPanel.isVisible()) visibleCount++;
    if (eventsPanel != null && eventsPanel.isVisible()) visibleCount++;
    if (eventAttendancePanel != null && eventAttendancePanel.isVisible()) visibleCount++;
    if (membershipPanel != null && membershipPanel.isVisible()) visibleCount++;
    if (jPanel7 != null && jPanel7.isVisible()) visibleCount++;
    if (reportsPanel != null && reportsPanel.isVisible()) visibleCount++;
    
    // Determine columns based on visible panel count
    int columns;
    if (visibleCount <= 2) {
        columns = 2; // For student/organizer with 2 panels
    } else {
        columns = 3; // For admin with 6 panels
    }
    
    grid.setLayout(new java.awt.GridLayout(0, columns, 10, 10));

    // Add panels in the same visual order you had originally,
    // but only add those that are visible.
    if (clubsPanel != null && clubsPanel.isVisible()) grid.add(clubsPanel);
    if (eventsPanel != null && eventsPanel.isVisible()) grid.add(eventsPanel);
    if (eventAttendancePanel != null && eventAttendancePanel.isVisible()) grid.add(eventAttendancePanel);
    if (membershipPanel != null && membershipPanel.isVisible()) grid.add(membershipPanel);
    if (jPanel7 != null && jPanel7.isVisible()) grid.add(jPanel7);
    if (reportsPanel != null && reportsPanel.isVisible()) grid.add(reportsPanel);

    // If grid has no children, show placeholder
    if (grid.getComponentCount() == 0) {
        javax.swing.JLabel placeholder = new javax.swing.JLabel("No sections available for your role.");
        placeholder.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        grid.add(placeholder);
    }
    
    // Wrap grid in a centering panel for better appearance when few items
    javax.swing.JPanel centerWrapper = new javax.swing.JPanel(new java.awt.GridBagLayout());
    centerWrapper.setOpaque(false);
    centerWrapper.add(grid);

    // Put the wrapper in center
    jPanel2.add(centerWrapper, java.awt.BorderLayout.CENTER);

    // Keep your jPanel9 (quick stats) as the footer (south)
    if (jPanel9 != null) {
        jPanel2.add(jPanel9, java.awt.BorderLayout.SOUTH);
    }

    // Refresh
    jPanel2.revalidate();
    jPanel2.repaint();
}

   
     /**
     * Logout functionality - NO DUPLICATE CALL
     */
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            new Login().setVisible(true); // go back to login screen
            this.dispose(); // close dashboard
        }
    }
    
    /**
     * Try to open a form class by name. First attempt constructor(Class<User>), then no-arg.
     * Shows error dialogs if instantiation fails.
     */
    private void openForm(String fullyQualifiedClassName) {
        try {
            Class<?> cls = Class.forName(fullyQualifiedClassName);

            // Try constructor(User) first
            try {
                java.lang.reflect.Constructor<?> ctor = cls.getConstructor(User.class);
                Object instance = ctor.newInstance(currentUser);
                if (instance instanceof javax.swing.JFrame) {
                    javax.swing.JFrame f = (javax.swing.JFrame) instance;
                    f.setLocationRelativeTo(this);
                    f.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, fullyQualifiedClassName + " is not a JFrame.", "Error", JOptionPane.ERROR_MESSAGE);
                }
                return;
            } catch (NoSuchMethodException nsme) {
                // no constructor(User) — fall through to try no-arg
            }

            // Try no-arg constructor
            try {
                Object instance = cls.getConstructor().newInstance();
                if (instance instanceof javax.swing.JFrame) {
                    javax.swing.JFrame f = (javax.swing.JFrame) instance;
                    // If that frame has a method to accept a User, try to call setUser(User) reflexively (optional)
                    try {
                        java.lang.reflect.Method setUser = cls.getMethod("setUser", User.class);
                        setUser.invoke(instance, currentUser);
                    } catch (NoSuchMethodException ignore) {
                        // ignore if not present
                    }
                    f.setLocationRelativeTo(this);
                    f.setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, fullyQualifiedClassName + " is not a JFrame.", "Error", JOptionPane.ERROR_MESSAGE);
                }
                return;
            } catch (NoSuchMethodException nsme2) {
                JOptionPane.showMessageDialog(this, "No suitable constructor found for " + fullyQualifiedClassName, "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (ClassNotFoundException cnfe) {
            JOptionPane.showMessageDialog(this, "Class not found: " + fullyQualifiedClassName, "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            // catch reflection and instantiation problems
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to open " + fullyQualifiedClassName + "\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
        usernameLbl = new javax.swing.JLabel();
        logoutBtn = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        clubsPanel = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        clubsBtn = new javax.swing.JButton();
        eventsPanel = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        eventsBtn = new javax.swing.JButton();
        eventAttendancePanel = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        eventAttendanceBtn = new javax.swing.JButton();
        membershipPanel = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        membershipBtn = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        jLabel7 = new javax.swing.JLabel();
        approvalBtn = new javax.swing.JButton();
        reportsPanel = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        reportBtn = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(51, 153, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel1.setText("EventHub Dashboard");

        usernameLbl.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        usernameLbl.setText("Username");

        logoutBtn.setFont(new java.awt.Font("Times New Roman", 0, 18)); // NOI18N
        logoutBtn.setText("logout");

        jLabel13.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel13.setText("Welcome, ");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 84, Short.MAX_VALUE)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(usernameLbl)
                .addGap(80, 80, 80)
                .addComponent(logoutBtn)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(logoutBtn)
                    .addComponent(jLabel13)
                    .addComponent(usernameLbl))
                .addContainerGap(42, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setPreferredSize(new java.awt.Dimension(850, 695));

        clubsPanel.setBackground(new java.awt.Color(0, 51, 102));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("CLUBS");

        clubsBtn.setBackground(new java.awt.Color(0, 51, 102));
        clubsBtn.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        clubsBtn.setForeground(new java.awt.Color(255, 255, 255));
        clubsBtn.setText("MANAGE CLUBS");

        javax.swing.GroupLayout clubsPanelLayout = new javax.swing.GroupLayout(clubsPanel);
        clubsPanel.setLayout(clubsPanelLayout);
        clubsPanelLayout.setHorizontalGroup(
            clubsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(clubsPanelLayout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(jLabel3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, clubsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(clubsBtn, javax.swing.GroupLayout.DEFAULT_SIZE, 251, Short.MAX_VALUE)
                .addContainerGap())
        );
        clubsPanelLayout.setVerticalGroup(
            clubsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(clubsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addComponent(clubsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47))
        );

        eventsPanel.setBackground(new java.awt.Color(204, 102, 0));

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("EVENTS");

        eventsBtn.setBackground(new java.awt.Color(204, 102, 0));
        eventsBtn.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        eventsBtn.setForeground(new java.awt.Color(255, 255, 255));
        eventsBtn.setText("MANAGE EVENTS");

        javax.swing.GroupLayout eventsPanelLayout = new javax.swing.GroupLayout(eventsPanel);
        eventsPanel.setLayout(eventsPanelLayout);
        eventsPanelLayout.setHorizontalGroup(
            eventsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(eventsPanelLayout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(jLabel4)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, eventsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(eventsBtn, javax.swing.GroupLayout.DEFAULT_SIZE, 293, Short.MAX_VALUE)
                .addContainerGap())
        );
        eventsPanelLayout.setVerticalGroup(
            eventsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(eventsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addComponent(eventsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47))
        );

        eventAttendancePanel.setBackground(new java.awt.Color(51, 153, 0));

        jLabel5.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("EVENT ATTENDANCE");

        eventAttendanceBtn.setBackground(new java.awt.Color(51, 153, 0));
        eventAttendanceBtn.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        eventAttendanceBtn.setForeground(new java.awt.Color(255, 255, 255));
        eventAttendanceBtn.setText("RSVP TO EVENTS");

        javax.swing.GroupLayout eventAttendancePanelLayout = new javax.swing.GroupLayout(eventAttendancePanel);
        eventAttendancePanel.setLayout(eventAttendancePanelLayout);
        eventAttendancePanelLayout.setHorizontalGroup(
            eventAttendancePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, eventAttendancePanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(eventAttendanceBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(eventAttendancePanelLayout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(jLabel5)
                .addContainerGap(72, Short.MAX_VALUE))
        );
        eventAttendancePanelLayout.setVerticalGroup(
            eventAttendancePanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(eventAttendancePanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addComponent(eventAttendanceBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47))
        );

        membershipPanel.setBackground(new java.awt.Color(0, 153, 153));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 1, 24)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("MEMBERSHIPS");

        membershipBtn.setBackground(new java.awt.Color(0, 153, 153));
        membershipBtn.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        membershipBtn.setForeground(new java.awt.Color(255, 255, 255));
        membershipBtn.setText("JOIN CLUBS");

        javax.swing.GroupLayout membershipPanelLayout = new javax.swing.GroupLayout(membershipPanel);
        membershipPanel.setLayout(membershipPanelLayout);
        membershipPanelLayout.setHorizontalGroup(
            membershipPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, membershipPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(membershipBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(membershipPanelLayout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addComponent(jLabel6)
                .addContainerGap(55, Short.MAX_VALUE))
        );
        membershipPanelLayout.setVerticalGroup(
            membershipPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(membershipPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 31, Short.MAX_VALUE)
                .addComponent(membershipBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47))
        );

        jPanel7.setBackground(new java.awt.Color(153, 0, 153));

        jLabel7.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(255, 255, 255));
        jLabel7.setText("CLUB APPROAVALS");

        approvalBtn.setBackground(new java.awt.Color(153, 0, 153));
        approvalBtn.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        approvalBtn.setForeground(new java.awt.Color(255, 255, 255));
        approvalBtn.setText("APPROVE/REJECT CLUBS");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(jLabel7)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(approvalBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addComponent(approvalBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47))
        );

        reportsPanel.setBackground(new java.awt.Color(102, 102, 102));

        jLabel8.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("REPORTS");

        reportBtn.setBackground(new java.awt.Color(102, 102, 102));
        reportBtn.setFont(new java.awt.Font("Times New Roman", 1, 18)); // NOI18N
        reportBtn.setForeground(new java.awt.Color(255, 255, 255));
        reportBtn.setText("VIEW REPORTS");

        javax.swing.GroupLayout reportsPanelLayout = new javax.swing.GroupLayout(reportsPanel);
        reportsPanel.setLayout(reportsPanelLayout);
        reportsPanelLayout.setHorizontalGroup(
            reportsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(reportsPanelLayout.createSequentialGroup()
                .addGap(56, 56, 56)
                .addComponent(jLabel8)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, reportsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(reportBtn, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        reportsPanelLayout.setVerticalGroup(
            reportsPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(reportsPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                .addComponent(reportBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 63, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(47, 47, 47))
        );

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 243, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(clubsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(membershipPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(reportsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(eventsPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(eventAttendancePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(48, 48, 48)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(eventAttendancePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(eventsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(reportsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(membershipPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(clubsPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        getContentPane().add(jPanel2, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton approvalBtn;
    private javax.swing.JButton clubsBtn;
    private javax.swing.JPanel clubsPanel;
    private javax.swing.JButton eventAttendanceBtn;
    private javax.swing.JPanel eventAttendancePanel;
    private javax.swing.JButton eventsBtn;
    private javax.swing.JPanel eventsPanel;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JButton logoutBtn;
    private javax.swing.JButton membershipBtn;
    private javax.swing.JPanel membershipPanel;
    private javax.swing.JButton reportBtn;
    private javax.swing.JPanel reportsPanel;
    private javax.swing.JLabel usernameLbl;
    // End of variables declaration//GEN-END:variables
}
