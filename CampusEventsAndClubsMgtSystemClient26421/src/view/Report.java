/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

// import dao.ReportDAO;
import service.*;
import model.User;
import model.Club;
import model.Event;
import model.Membership;
import model.EventAttendance;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.awt.BorderLayout;
import java.awt.Color;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;



/**
 *
 * @author PC
 */
public class Report extends javax.swing.JFrame {
    
    private User currentUser;
    // private ReportDAO reportDAO;
    private DefaultTableModel tableModel;
    private String currentReportType = "";
    
    // Service lookups
    private Registry getRegistry() throws Exception {
        return LocateRegistry.getRegistry("127.0.0.1", 3000);
    }
    
    private ClubService getClubService() throws Exception {
        return (ClubService) getRegistry().lookup("clubService");
    }
    
    private EventService getEventService() throws Exception {
        return (EventService) getRegistry().lookup("eventService");
    }
    
    private UserService getUserService() throws Exception {
        return (UserService) getRegistry().lookup("userService");
    }
    
    private MembershipService getMembershipService() throws Exception {
        return (MembershipService) getRegistry().lookup("membershipService");
    }
    
    private EventAttendanceService getEventAttendanceService() throws Exception {
        return (EventAttendanceService) getRegistry().lookup("eventAttendanceService");
    }

    /**
     * Creates new form ClubManagement
     */
     public Report() {
        initComponents();
        setLocationRelativeTo(null);
        getContentPane().setBackground(new java.awt.Color(255, 255, 255));
        
        // reportDAO = new ReportDAO();
        tableModel = (DefaultTableModel) reportTbl.getModel();
        
        setupListeners();
        showStatistics();
    }
     public Report(User user) {
        this();
        this.currentUser = user;
    }

    private void displayChart(JFreeChart chart) {
        if (chart == null) return;
        
        // Open chart in a new dialog
        JDialog chartDialog = new JDialog(this, "Report Visualization", true); // Modal
        chartDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        chartDialog.setSize(800, 600);
        chartDialog.setLocationRelativeTo(this);
        chartDialog.setLayout(new BorderLayout());
        
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setMouseWheelEnabled(true);
        chartDialog.add(chartPanel, BorderLayout.CENTER);
        
        chartDialog.setVisible(true);
    }
     
     /**
     * Helper method to repeat a string (Java 8 compatible)
     * Replaces String.repeat() which is only available in Java 11+
     */
    private String repeat(String str, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(str);
        }
        return sb.toString();
    }
    
    
      private void setupListeners() {
        backBtn.addActionListener(e -> {
            if (currentUser != null) {
                Dashboard dash = new Dashboard(currentUser);
                dash.setVisible(true);
                dash.setLocationRelativeTo(null);
            }
            this.dispose();
        });
        
        // Listeners below are already handled by initComponents generated code
        // clubMembershipBtn.addActionListener(e -> showClubMembershipReport());
        // eventAttendanceBtn.addActionListener(e -> showEventAttendanceReport());
        // popularClubsAndEventsBtn.addActionListener(e -> showPopularClubsAndEventsReport());
        
        // exportExcelBtn.addActionListener(e -> exportToCSV());
        // ExportPdfBtn.addActionListener(e -> exportToText());
    }
      /**
     * Show overall statistics
     */
      /**
     * Show overall statistics
     */
    private void showStatistics() {
        try {
            int totalClubs = 0;
            int totalEvents = 0;
            int totalUsers = 0;
            int totalMemberships = 0;
            int totalRSVPs = 0;
            
            List<Club> clubs = getClubService().findAllClubs();
            if(clubs != null) {
                for(Club c : clubs) {
                    if("Approved".equalsIgnoreCase(c.getApprovalStatus())) {
                        totalClubs++;
                    }
                }
            }
            
            List<Event> events = getEventService().findAllEvents();
            if(events != null) totalEvents = events.size();
            
            List<User> users = getUserService().findAllUsers();
            if(users != null) totalUsers = users.size(); // Or active users only?
            
            List<Membership> memberships = getMembershipService().findAllMemberships();
            if(memberships != null) totalMemberships = memberships.size();
            
            List<EventAttendance> rsvps = getEventAttendanceService().findAllEventAttendances();
            if(rsvps != null) totalRSVPs = rsvps.size();
            
            StringBuilder message = new StringBuilder();
            message.append("=== EVENTHUB STATISTICS ===\n\n");
            message.append("Total Approved Clubs: ").append(totalClubs).append("\n");
            message.append("Total Events: ").append(totalEvents).append("\n");
            message.append("Total Users: ").append(totalUsers).append("\n");
            message.append("Total Memberships: ").append(totalMemberships).append("\n");
            message.append("Total Event RSVPs: ").append(totalRSVPs).append("\n");
            
            JOptionPane.showMessageDialog(this, 
                message.toString(), 
                "System Statistics", 
                JOptionPane.INFORMATION_MESSAGE);
                
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error fetching statistics: " + ex.getMessage());
        }
    }
    
    /**
     * Show Club Membership Report
     */
    /**
     * Show Club Membership Report
     */
    private void showClubMembershipReport() {
        currentReportType = "Club Membership";
        tableModel.setRowCount(0);

        try {
            ClubService cService = getClubService();
            MembershipService mService = getMembershipService();
            
            List<Club> clubs = cService.findAllClubs();
            List<Membership> allMemberships = mService.findAllMemberships();
            
            if (clubs == null || clubs.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No clubs found.", "No Data", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Set up table columns
            String[] columns = {"Club ID", "Club Name", "Category", "Status", "Members", "Limit", "Capacity"};
            tableModel.setColumnIdentifiers(columns);
            
            for (Club club : clubs) {
                int memberCount = 0;
                if(allMemberships != null) {
                    for(Membership m : allMemberships) {
                        if(m.getClub() != null && m.getClub().getClubId() != null && m.getClub().getClubId().equals(club.getClubId())) {
                            memberCount++;
                        }
                    }
                }
                
                String limitStr = club.getMemberLimit() != null ? club.getMemberLimit().toString() : "No Limit";
                String capacityPercentage = "N/A";
                if(club.getMemberLimit() != null && club.getMemberLimit() > 0) {
                    int pct = (int) ((double)memberCount / club.getMemberLimit() * 100);
                    capacityPercentage = pct + "%";
                }
                
                Object[] rowData = {
                    club.getClubId(),
                    club.getClubName(),
                    club.getCategory(),
                    club.getApprovalStatus(),
                    memberCount,
                    limitStr,
                    capacityPercentage
                };
                tableModel.addRow(rowData);
            }

            JOptionPane.showMessageDialog(this, 
                "Club Membership Report loaded successfully!\nTotal Clubs: " + clubs.size(), 
                "Report Generated", 
                JOptionPane.INFORMATION_MESSAGE);
                
            // Generate Pie Chart
            DefaultPieDataset dataset = new DefaultPieDataset();
            for (Club club : clubs) {
                int memberCount = 0;
                if(allMemberships != null) {
                    for(Membership m : allMemberships) {
                        if(m.getClub() != null && m.getClub().getClubId() != null && m.getClub().getClubId().equals(club.getClubId())) {
                            memberCount++;
                        }
                    }
                }
                if (memberCount > 0) {
                   dataset.setValue(club.getClubName(), memberCount);
                }
            }
            
            JFreeChart chart = ChartFactory.createPieChart(
                "Club Membership Distribution",
                dataset,
                true, true, false);
                
            PiePlot plot = (PiePlot) chart.getPlot();
            // plot.setSectionPaint("Section", Color.BLUE); // Optional: Set default if needed, or leave automatic
            
            displayChart(chart);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage());
        }
    }
    
    /**
     * Show Event Attendance Report
     */
    /**
     * Show Event Attendance Report
     */
    private void showEventAttendanceReport() {
        currentReportType = "Event Attendance";
        tableModel.setRowCount(0);
        
        try {
            EventService eService = getEventService();
            EventAttendanceService eaService = getEventAttendanceService();
            
            List<Event> events = eService.findAllEvents();
            List<EventAttendance> allAttendances = eaService.findAllEventAttendances();
            
            if (events == null || events.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No events data available.", "No Data", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            
            // Set up table columns
            String[] columns = {"Event ID", "Event Name", "Date", "Venue", "Capacity", 
                               "Total RSVPs", "Going", "Maybe", "Not Going", "Attended", "Rate"};
            tableModel.setColumnIdentifiers(columns);
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            for (Event event : events) {
                int totalRsvps = 0;
                int going = 0;
                int maybe = 0;
                int notGoing = 0;
                int attended = 0;
                
                if(allAttendances != null) {
                    for(EventAttendance ea : allAttendances) {
                        if(ea.getEvent() != null && ea.getEvent().getEventId() != null && ea.getEvent().getEventId().equals(event.getEventId())) {
                            totalRsvps++;
                            String status = ea.getRsvpStatus();
                            if(status != null) {
                                if(status.equalsIgnoreCase("Going")) going++;
                                else if(status.equalsIgnoreCase("Maybe")) maybe++;
                                else if(status.equalsIgnoreCase("Not Going")) notGoing++;
                            }
                            if(ea.getAttended() != null && ea.getAttended()) {
                                attended++;
                            }
                        }
                    }
                }
                
                String dateStr = event.getEventDate() != null ? dateFormat.format(event.getEventDate()) : "N/A";
                String capacityStr = event.getCapacity() != null ? event.getCapacity().toString() : "No Limit";
                
                String rate = "0%";
                if(going > 0) {
                    rate = (int)((double)attended / going * 100) + "%";
                }
                
                Object[] rowData = {
                    event.getEventId(),
                    event.getEventName(),
                    dateStr,
                    event.getVenue(),
                    capacityStr,
                    totalRsvps,
                    going,
                    maybe,
                    notGoing,
                    attended,
                    rate
                };
                tableModel.addRow(rowData);
            }
            
            JOptionPane.showMessageDialog(this, 
                "Event Attendance Report loaded successfully!\nTotal Events: " + events.size(), 
                "Report Generated", 
                JOptionPane.INFORMATION_MESSAGE);
                
            // Generate Bar Chart
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            for (Event event : events) {
                 int totalRsvps = 0;
                 if(allAttendances != null) {
                    for(EventAttendance ea : allAttendances) {
                        if(ea.getEvent() != null && ea.getEvent().getEventId() != null && ea.getEvent().getEventId().equals(event.getEventId())) {
                            totalRsvps++;
                        }
                    }
                 }
                 dataset.addValue(totalRsvps, "RSVPs", event.getEventName());
            }

            JFreeChart chart = ChartFactory.createBarChart(
                "Event Attendance Overview",
                "Event",
                "Number of RSVPs",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false);
                
            CategoryPlot plot = chart.getCategoryPlot();
            // plot.getRenderer().setSeriesPaint(0, Color.ORANGE);

            displayChart(chart);
                
        } catch(Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage());
        }
    }
    
    /**
     * Show Popular Clubs and Events Report
     */
    /**
     * Show Popular Clubs and Events Report
     */
    private void showPopularClubsAndEventsReport() {
        currentReportType = "Popular Clubs & Events";
        tableModel.setRowCount(0);

        try {
            ClubService cService = getClubService();
            MembershipService mService = getMembershipService();
            EventService eService = getEventService();
            EventAttendanceService eaService = getEventAttendanceService();

            List<Club> allClubs = cService.findAllClubs();
            List<Membership> allMemberships = mService.findAllMemberships();
            List<Event> allEvents = eService.findAllEvents();
            List<EventAttendance> allAttendances = eaService.findAllEventAttendances();
            
            if ((allClubs == null || allClubs.isEmpty()) && (allEvents == null || allEvents.isEmpty())) {
                JOptionPane.showMessageDialog(this, 
                    "No data available for popular clubs and events.", 
                    "No Data", 
                    JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Set up table columns
            String[] columns = {"Rank", "Type", "Name", "Metric", "Value", "Date"};
            tableModel.setColumnIdentifiers(columns);
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

            // Process Clubs
            if (allClubs != null) {
                // Calculate member counts
                Map<Integer, Integer> clubCounts = new HashMap<>();
                if (allMemberships != null) {
                    for (Membership m : allMemberships) {
                        if(m.getClub() != null && m.getClub().getClubId() != null) {
                            clubCounts.put(m.getClub().getClubId(), clubCounts.getOrDefault(m.getClub().getClubId(), 0) + 1);
                        }
                    }
                }
                
                // Sort clubs by member count
                allClubs.sort((c1, c2) -> {
                    int count1 = clubCounts.getOrDefault(c1.getClubId(), 0);
                    int count2 = clubCounts.getOrDefault(c2.getClubId(), 0);
                    return Integer.compare(count2, count1); // Descending
                });
                
                // Top 10 Clubs
                int rank = 1;
                for (int i = 0; i < Math.min(allClubs.size(), 10); i++) {
                    Club c = allClubs.get(i);
                    int count = clubCounts.getOrDefault(c.getClubId(), 0);
                    
                    String dateStr = c.getCreatedDate() != null ? dateFormat.format(c.getCreatedDate()) : "N/A";
                    
                    Object[] rowData = {
                        rank++,
                        "CLUB",
                        c.getClubName() + " (" + c.getCategory() + ")",
                        "Members",
                        count,
                        dateStr
                    };
                    tableModel.addRow(rowData);
                }
            }

            // Process Events
            if (allEvents != null) {
                // Calculate RSVP counts
                Map<Integer, Integer> eventRsvps = new HashMap<>();
                Map<Integer, Integer> eventGoing = new HashMap<>();
                
                if (allAttendances != null) {
                    for (EventAttendance ea : allAttendances) {
                            if(ea.getEvent() != null && ea.getEvent().getEventId() != null) {
                                eventRsvps.put(ea.getEvent().getEventId(), eventRsvps.getOrDefault(ea.getEvent().getEventId(), 0) + 1);
                                if("Going".equalsIgnoreCase(ea.getRsvpStatus())) {
                                    eventGoing.put(ea.getEvent().getEventId(), eventGoing.getOrDefault(ea.getEvent().getEventId(), 0) + 1);
                                }
                            }
                    }
                }
                
                // Sort events by RSVP count
                allEvents.sort((e1, e2) -> {
                    int count1 = eventRsvps.getOrDefault(e1.getEventId(), 0);
                    int count2 = eventRsvps.getOrDefault(e2.getEventId(), 0);
                    return Integer.compare(count2, count1); // Descending
                });
                
                // Top 10 Events
                int rank = 1;
                for (int i = 0; i < Math.min(allEvents.size(), 10); i++) {
                    Event e = allEvents.get(i);
                    int total = eventRsvps.getOrDefault(e.getEventId(), 0);
                    int going = eventGoing.getOrDefault(e.getEventId(), 0);
                    
                    String dateStr = e.getEventDate() != null ? dateFormat.format(e.getEventDate()) : "N/A";
                    
                    Object[] rowData = {
                        rank++,
                        "EVENT",
                        e.getEventName() + " @ " + e.getVenue(),
                        "RSVPs",
                        total + " (" + going + " going)",
                        dateStr
                    };
                    tableModel.addRow(rowData);
                }
            }

            JOptionPane.showMessageDialog(this, 
                "Popular Clubs & Events Report loaded!\n" +
                "Top Clubs and Events displayed.", 
                "Report Generated", 
                JOptionPane.INFORMATION_MESSAGE);
                
            // Generate Chart for Top Clubs
            DefaultCategoryDataset dataset = new DefaultCategoryDataset();
            int limit = Math.min(allClubs.size(), 5);
            for(int i=0; i<limit; i++) {
                Club c = allClubs.get(i);
                int count = 0; // recalculate or use map
                if (allMemberships != null) {
                    for (Membership m : allMemberships) {
                         if(m.getClub() != null && m.getClub().getClubId() != null && m.getClub().getClubId().equals(c.getClubId())) {
                             count++;
                         }
                    }
                }
                dataset.addValue(count, "Members", c.getClubName());
            }

            JFreeChart chart = ChartFactory.createBarChart(
                "Top 5 Popular Clubs",
                "Club",
                "Members",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false);
            
             CategoryPlot plot = chart.getCategoryPlot();
            //plot.getRenderer().setSeriesPaint(0, UIUtils.COLOR_SECONDARY);

            displayChart(chart);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error generating report: " + ex.getMessage());
        }
    }
    
    /**
     * Export current report to CSV format
     */
    private void exportToCSV() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, 
                "No report data to export. Please generate a report first.", 
                "No Data", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Report as CSV");
        fileChooser.setSelectedFile(new File(currentReportType.replace(" ", "_") + "_Report.csv"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileToSave))) {
                
                // Write header
                int columnCount = tableModel.getColumnCount();
                for (int i = 0; i < columnCount; i++) {
                    writer.print(tableModel.getColumnName(i));
                    if (i < columnCount - 1) {
                        writer.print(",");
                    }
                }
                writer.println();
                
                // Write data
                for (int row = 0; row < tableModel.getRowCount(); row++) {
                    for (int col = 0; col < columnCount; col++) {
                        Object value = tableModel.getValueAt(row, col);
                        String cellValue = value != null ? value.toString().replace(",", ";") : "";
                        writer.print(cellValue);
                        if (col < columnCount - 1) {
                            writer.print(",");
                        }
                    }
                    writer.println();
                }
                
                JOptionPane.showMessageDialog(this, 
                    "Report exported successfully to:\n" + fileToSave.getAbsolutePath(), 
                    "Export Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error exporting report: " + ex.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Export current report to text format (Java 8 compatible)
     */
    private void exportToText() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, 
                "No report data to export. Please generate a report first.", 
                "No Data", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Report as Text");
        fileChooser.setSelectedFile(new File(currentReportType.replace(" ", "_") + "_Report.txt"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(fileToSave))) {
                
                // Write header
                writer.println(repeat("=", 80));
                writer.println("EVENTHUB REPORT - " + currentReportType.toUpperCase());
                writer.println("Generated: " + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                writer.println(repeat("=", 80));
                writer.println();
                
                // Get column widths
                int columnCount = tableModel.getColumnCount();
                int[] colWidths = new int[columnCount];
                for (int i = 0; i < columnCount; i++) {
                    colWidths[i] = tableModel.getColumnName(i).length();
                    for (int row = 0; row < tableModel.getRowCount(); row++) {
                        Object value = tableModel.getValueAt(row, i);
                        if (value != null) {
                            colWidths[i] = Math.max(colWidths[i], value.toString().length());
                        }
                    }
                    colWidths[i] = Math.min(colWidths[i] + 2, 30); // Max 30 chars
                }
                
                // Write column headers
                for (int i = 0; i < columnCount; i++) {
                    writer.print(padRight(tableModel.getColumnName(i), colWidths[i]));
                }
                writer.println();
                
                // Write separator
                for (int i = 0; i < columnCount; i++) {
                    writer.print(repeat("-", colWidths[i]));
                }
                writer.println();
                
                // Write data
                for (int row = 0; row < tableModel.getRowCount(); row++) {
                    for (int col = 0; col < columnCount; col++) {
                        Object value = tableModel.getValueAt(row, col);
                        String cellValue = value != null ? value.toString() : "";
                        if (cellValue.length() > colWidths[col] - 2) {
                            cellValue = cellValue.substring(0, colWidths[col] - 5) + "...";
                        }
                        writer.print(padRight(cellValue, colWidths[col]));
                    }
                    writer.println();
                }
                
                // Write footer
                writer.println();
                writer.println(repeat("=", 80));
                writer.println("Total Records: " + tableModel.getRowCount());
                writer.println(repeat("=", 80));
                
                JOptionPane.showMessageDialog(this, 
                    "Report exported successfully to:\n" + fileToSave.getAbsolutePath(), 
                    "Export Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, 
                    "Error exporting report: " + ex.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Helper method to pad strings
     */
    private String padRight(String s, int n) {
        if (s.length() >= n) return s.substring(0, n);
        return String.format("%-" + n + "s", s);
    }
    
    // ==================== ACTION HANDLER WRAPPER METHODS ====================
    
    /**
     * Load Club Membership Report
     */
    private void loadClubMembershipReport() {
        showClubMembershipReport();
    }
    
    /**
     * Load Event Attendance Report
     */
    private void loadEventAttendanceReport() {
        showEventAttendanceReport();
    }
    
    /**
     * Show Popular Clubs and Events
     */
    private void showPopularClubsAndEvents() {
        showPopularClubsAndEventsReport();
    }
    
    /**
     * Export to Excel (CSV format for Java 8 compatibility)
     */
    private void exportToExcel() {
        exportToCSV();
    }
    
    /**
     * Export to PDF (Text format for Java 8 compatibility)
     */
    private void exportToPDF() {
        exportToText();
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
        clubMembershipBtn = new javax.swing.JButton();
        eventAttendanceBtn = new javax.swing.JButton();
        popularClubsAndEventsBtn = new javax.swing.JButton();
        exportExcelBtn = new javax.swing.JButton();
        ExportPdfBtn = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        reportTbl = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(51, 102, 255));
        setPreferredSize(new java.awt.Dimension(950, 650));
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(51, 153, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Reports");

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
                .addGap(179, 179, 179))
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
        jLabel2.setText("Reports Analytics:");

        clubMembershipBtn.setBackground(new java.awt.Color(0, 153, 153));
        clubMembershipBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        clubMembershipBtn.setText("Club Membership");
        clubMembershipBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clubMembershipBtnActionPerformed(evt);
            }
        });

        eventAttendanceBtn.setBackground(new java.awt.Color(153, 0, 153));
        eventAttendanceBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        eventAttendanceBtn.setText("Event Attendance");
        eventAttendanceBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                eventAttendanceBtnActionPerformed(evt);
            }
        });

        popularClubsAndEventsBtn.setBackground(new java.awt.Color(0, 153, 0));
        popularClubsAndEventsBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        popularClubsAndEventsBtn.setText("Popular Clubs & Events");
        popularClubsAndEventsBtn.setPreferredSize(new java.awt.Dimension(255, 37));
        popularClubsAndEventsBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                popularClubsAndEventsBtnActionPerformed(evt);
            }
        });

        exportExcelBtn.setBackground(new java.awt.Color(102, 102, 102));
        exportExcelBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        exportExcelBtn.setText("Export to Excel");
        exportExcelBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exportExcelBtnActionPerformed(evt);
            }
        });

        ExportPdfBtn.setBackground(new java.awt.Color(102, 102, 0));
        ExportPdfBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        ExportPdfBtn.setText("Export to PDF");
        ExportPdfBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ExportPdfBtnActionPerformed(evt);
            }
        });

        reportTbl.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        reportTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(reportTbl);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(jLabel2)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(exportExcelBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(ExportPdfBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 196, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(199, 199, 199))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(126, 126, 126)
                        .addComponent(clubMembershipBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(44, 44, 44)
                        .addComponent(eventAttendanceBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 233, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 30, Short.MAX_VALUE)
                        .addComponent(popularClubsAndEventsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 266, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 837, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(182, 182, 182))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(clubMembershipBtn)
                    .addComponent(eventAttendanceBtn)
                    .addComponent(popularClubsAndEventsBtn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 238, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(exportExcelBtn)
                    .addComponent(ExportPdfBtn))
                .addContainerGap(146, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void popularClubsAndEventsBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_popularClubsAndEventsBtnActionPerformed
        // TODO add your handling code here:
        showPopularClubsAndEvents();
    }//GEN-LAST:event_popularClubsAndEventsBtnActionPerformed

    private void exportExcelBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exportExcelBtnActionPerformed
        // TODO add your handling code here:
        exportToExcel();
    }//GEN-LAST:event_exportExcelBtnActionPerformed

    private void ExportPdfBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ExportPdfBtnActionPerformed
        // TODO add your handling code here:
        exportToPDF();
    }//GEN-LAST:event_ExportPdfBtnActionPerformed

    private void clubMembershipBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clubMembershipBtnActionPerformed
        // TODO add your handling code here:
        loadClubMembershipReport();
    }//GEN-LAST:event_clubMembershipBtnActionPerformed

    private void eventAttendanceBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_eventAttendanceBtnActionPerformed
        // TODO add your handling code here:
         loadEventAttendanceReport();
    }//GEN-LAST:event_eventAttendanceBtnActionPerformed

   /**
     * @param args the command line arguments
     */
 

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton ExportPdfBtn;
    private javax.swing.JButton backBtn;
    private javax.swing.JButton clubMembershipBtn;
    private javax.swing.JButton eventAttendanceBtn;
    private javax.swing.JButton exportExcelBtn;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JButton popularClubsAndEventsBtn;
    private javax.swing.JTable reportTbl;
    // End of variables declaration//GEN-END:variables
}
