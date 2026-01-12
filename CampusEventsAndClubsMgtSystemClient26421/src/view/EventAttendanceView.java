/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

// import dao.EventDAO;
// import dao.EventAttendanceDAO;
import service.EventService;
import service.EventAttendanceService;
import model.Event;
import model.EventAttendance;
import model.User;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 *
 * @author PC
 */
public class EventAttendanceView extends javax.swing.JFrame {

    private User currentUser;
    // private EventDAO eventDAO;
    // private EventAttendanceDAO attendanceDAO;
    private DefaultTableModel tableModel;
    private Integer selectedEventId = null;

    private EventService getEventService() throws Exception {
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (EventService) registry.lookup("eventService");
    }

    private EventAttendanceService getEventAttendanceService() throws Exception {
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (EventAttendanceService) registry.lookup("eventAttendanceService");
    }

    /**
     * Creates new form ClubManagement
     */
   public EventAttendanceView() {
        initComponents();
        setLocationRelativeTo(null);
        getContentPane().setBackground(new java.awt.Color(255, 255, 255));
        
        // Initialize DAOs
        // eventDAO = new EventDAO();
        // attendanceDAO = new EventAttendanceDAO();
        
        // Make event detail fields non-editable
        makeFieldsNonEditable();
        
        // Group radio buttons
        setupRadioButtons();
        
        // Setup table
        setupTable();
        
        // Load data
        loadAvailableEvents();
        
        // Add listeners
        addListeners();
    }
    
    public EventAttendanceView(User user) {
        this();
        this.currentUser = user;
        loadUserRSVPs();
    }
    
    // Make event detail fields non-editable
    private void makeFieldsNonEditable() {
        eventTxt.setEditable(false);
        dateTxt.setEditable(false);
        timeTxt.setEditable(false);
        venueTxt.setEditable(false);
        capacityTxt.setEditable(false);
        
        // Set gray background for non-editable fields
        java.awt.Color nonEditableColor = new java.awt.Color(240, 240, 240);
        eventTxt.setBackground(nonEditableColor);
        dateTxt.setBackground(nonEditableColor);
        timeTxt.setBackground(nonEditableColor);
        venueTxt.setBackground(nonEditableColor);
        capacityTxt.setBackground(nonEditableColor);
    }
    
    // Setup radio buttons (group them so only one can be selected)
    private void setupRadioButtons() {
        javax.swing.ButtonGroup rsvpGroup = new javax.swing.ButtonGroup();
        rsvpGroup.add(goingRadioBtn);
        rsvpGroup.add(maybeRadioBtn);
        rsvpGroup.add(notGoingRadioBtn);
    }
    
    // Setup table
    private void setupTable() {
        tableModel = new DefaultTableModel(
            new Object[][] {},
            new String[] {"ID", "Event", "Date", "Status", "Attended"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        eventTbl.setModel(tableModel);
    }
    
    // Load available events into combo box
    private void loadAvailableEvents() {
        eventCombo.removeAllItems();
        eventCombo.addItem("-- Select Event --");
        
        try {
            EventService service = getEventService();
            List<Event> events = service.findAllEvents();
            if (events != null) {
                for (Event e : events) {
                    // Show all upcoming events
                    eventCombo.addItem(e.getEventId() + " - " + e.getEventName());
                }
            }
        } catch(Exception ex) {
            ex.printStackTrace();
        }
    }
    
    // Load user's RSVPs into table
    private void loadUserRSVPs() {
        if (currentUser == null) return;
        
        tableModel.setRowCount(0);
        try {
            EventAttendanceService eaService = getEventAttendanceService();
            EventService eService = getEventService();
            
            // We need findUserAttendances in service, or filter findAll
            List<EventAttendance> all = eaService.findAllEventAttendances();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            
            if (all != null) {
                for (EventAttendance ea : all) {
                   if(ea.getUser() != null && ea.getUser().getUserId() != null && ea.getUser().getUserId().equals(currentUser.getUserId())) {
                        // Get event details
                        Event event = eService.findEventById(ea.getEvent().getEventId());
                        
                        if (event != null) {
                            String dateStr = event.getEventDate() != null ? dateFormat.format(event.getEventDate()) : "";
                            String attendedStr = ea.getAttended() != null && ea.getAttended() ? "Yes" : "No";
                            
                            tableModel.addRow(new Object[]{
                                ea.getAttendanceId(),
                                event.getEventName(),
                                dateStr,
                                ea.getRsvpStatus(),
                                attendedStr
                            });
                        }
                   }
                }
            }
        } catch(Exception ex) {
            ex.printStackTrace();
        }
    }
    
    // Add action listeners
   private void addListeners() {
    // Event combo selection
    eventCombo.addActionListener(e -> displayEventDetails());
    
    // Buttons
    submitBtn.addActionListener(e -> submitRSVP());
    updateBtn.addActionListener(e -> updateRSVP());
    cancelBtn.addActionListener(e -> cancelRSVP());
    refreshBtn.addActionListener(e -> {
        loadUserRSVPs();
        JOptionPane.showMessageDialog(this, "Table refreshed successfully!", 
            "Refresh", JOptionPane.INFORMATION_MESSAGE);
    });
    
    eventDetailsBtn.addActionListener(e -> viewEventDetails());
    
    // Search button listener
    searchBtn.addActionListener(e -> searchRSVPById());
    
    backBtn.addActionListener(e -> {
        Dashboard dash = new Dashboard(currentUser);
        dash.setVisible(true);
        dash.setLocationRelativeTo(null);
        this.dispose();
    });
}

    
    // Display event details when selected
   private void displayEventDetails() {
        String selection = (String) eventCombo.getSelectedItem();
        
        if (selection == null || selection.equals("-- Select Event --")) {
            clearEventDetails();
            return;
        }
        
        try {
            int eventId = Integer.parseInt(selection.split(" - ")[0]);
            selectedEventId = eventId;
            
            EventService eService = getEventService();
            EventAttendanceService eaService = getEventAttendanceService();
            
            Event event = eService.findEventById(eventId);
            
            if (event != null) {
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
                SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
                
                eventTxt.setText(event.getEventName());
                dateTxt.setText(event.getEventDate() != null ? dateFormat.format(event.getEventDate()) : "");
                timeTxt.setText(event.getEventTime() != null ? timeFormat.format(event.getEventTime()) : "");
                venueTxt.setText(event.getVenue() != null ? event.getVenue() : "");
                capacityTxt.setText(event.getCapacity() != null ? event.getCapacity().toString() : "");
                
                // Check if user already RSVP'd and load their response
                boolean isJoined = false;
                String status = null;
                
                if (currentUser != null) {
                    List<EventAttendance> all = eaService.findAllEventAttendances();
                    if(all != null){
                        for(EventAttendance ea : all){
                            if(ea.getEvent() != null && ea.getEvent().getEventId() != null && ea.getEvent().getEventId().equals(eventId) && 
                               ea.getUser() != null && ea.getUser().getUserId() != null && ea.getUser().getUserId().equals(currentUser.getUserId())) {
                                isJoined = true;
                                status = ea.getRsvpStatus();
                                break;
                            }
                        }
                    }
                }
                
                if (isJoined) {
                    setRSVPStatus(status);
                } else {
                    // Clear radio buttons if not RSVP'd yet
                    goingRadioBtn.setSelected(false);
                    maybeRadioBtn.setSelected(false);
                    notGoingRadioBtn.setSelected(false);
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            clearEventDetails();
        }
    }
    
    // --------------------------
   // SEARCH RSVP BY ID
  // --------------------------
    // --------------------------
    // SEARCH RSVP BY ID
  // --------------------------
    private void searchRSVPById() {
    String searchText = searchTxt.getText().trim();
    
    // Validation
    if (searchText.isEmpty() || searchText.equals(" ")) {
        JOptionPane.showMessageDialog(this,
            "Please enter an Attendance ID to search.",
            "Empty Search Field",
            JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    if (currentUser == null) {
        JOptionPane.showMessageDialog(this,
            "You must be logged in to search RSVPs.",
            "Authentication Required",
            JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    try {
        int attendanceId = Integer.parseInt(searchText);
        
        // Get the attendance record from service
        EventAttendanceService eaService = getEventAttendanceService();
        EventAttendance attendance = eaService.findEventAttendanceById(attendanceId);
        
        if (attendance == null) {
            JOptionPane.showMessageDialog(this,
                "No RSVP found with Attendance ID: " + attendanceId,
                "RSVP Not Found",
                JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        
        // Verify this RSVP belongs to current user
        if (attendance.getUser() == null || !attendance.getUser().getUserId().equals(currentUser.getUserId())) {
            JOptionPane.showMessageDialog(this,
                "Access Denied!\n\n" +
                "This RSVP belongs to another user.\n" +
                "You can only view and modify your own RSVPs.",
                "Unauthorized Access",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Get event details
        EventService eService = getEventService();
        Event event = eService.findEventById(attendance.getEvent().getEventId());
        
        if (event == null) {
            JOptionPane.showMessageDialog(this,
                "Failed to load event details.",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Load data into fields
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        
        // Set the selected event ID for update/cancel operations
        selectedEventId = event.getEventId();
        
        // Update combo box to match the event
        for (int i = 0; i < eventCombo.getItemCount(); i++) {
            String item = eventCombo.getItemAt(i);
            if (item.startsWith(event.getEventId() + " - ")) {
                eventCombo.setSelectedIndex(i);
                break;
            }
        }
        
        // Fill in event details
        eventTxt.setText(event.getEventName());
        dateTxt.setText(event.getEventDate() != null ? dateFormat.format(event.getEventDate()) : "");
        timeTxt.setText(event.getEventTime() != null ? timeFormat.format(event.getEventTime()) : "");
        venueTxt.setText(event.getVenue() != null ? event.getVenue() : "");
        capacityTxt.setText(event.getCapacity() != null ? event.getCapacity().toString() : "");
        
        // Set the RSVP status radio buttons
        setRSVPStatus(attendance.getRsvpStatus());
        
        // Highlight the row in table
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Integer tableId = (Integer) tableModel.getValueAt(i, 0);
            if (tableId != null && tableId == attendanceId) {
                eventTbl.setRowSelectionInterval(i, i);
                eventTbl.scrollRectToVisible(eventTbl.getCellRect(i, 0, true));
                break;
            }
        }
        
        // Success message
        JOptionPane.showMessageDialog(this,
            "✓ Data Loaded Successfully!\n\n" +
            "Attendance ID: " + attendanceId + "\n" +
            "Event: " + event.getEventName() + "\n" +
            "Current RSVP Status: " + attendance.getRsvpStatus() + "\n\n" +
            "You can now:\n" +
            "• Change your RSVP status and click 'Update RSVP'\n" +
            "• Click 'Cancel RSVP' to remove this RSVP",
            "Data Loaded",
            JOptionPane.INFORMATION_MESSAGE);
        
    } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this,
            "Invalid ID Format!\n\n" +
            "Please enter a valid numeric Attendance ID.\n" +
            "Example: 1, 2, 3, etc.",
            "Invalid Input",
            JOptionPane.ERROR_MESSAGE);
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "An error occurred: " + ex.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}

 
 
    // Set RSVP status on radio buttons
    private void setRSVPStatus(String status) {
        if (status == null) return;
        
        switch (status.toLowerCase()) {
            case "going":
                goingRadioBtn.setSelected(true);
                break;
            case "maybe":
                maybeRadioBtn.setSelected(true);
                break;
            case "not going":
                notGoingRadioBtn.setSelected(true);
                break;
        }
    }
    
    // Clear event details
    private void clearEventDetails() {
        selectedEventId = null;
        eventTxt.setText("");
        dateTxt.setText("");
        timeTxt.setText("");
        venueTxt.setText("");
        capacityTxt.setText("");
        goingRadioBtn.setSelected(false);
        maybeRadioBtn.setSelected(false);
        notGoingRadioBtn.setSelected(false);
    }
    
    // Submit RSVP
    
//    private void submitRSVP() {
//        if (currentUser == null) {
//            JOptionPane.showMessageDialog(this, 
//                "You must be logged in to RSVP to events.", 
//                "Authentication Required", 
//                JOptionPane.WARNING_MESSAGE);
//            return;
//        }
//        
//        // Validation
//        String validationError = validateRSVP();
//        if (validationError != null) {
//            JOptionPane.showMessageDialog(this, validationError, 
//                "Validation Error", JOptionPane.WARNING_MESSAGE);
//            return;
//        }
//        
//        // Check if already RSVP'd
//        if (attendanceDAO.isUserJoined(selectedEventId, currentUser)) {
//            JOptionPane.showMessageDialog(this, 
//                "You have already RSVP'd to this event. Use 'Update RSVP' to change your response.", 
//                "Already RSVP'd", 
//                JOptionPane.WARNING_MESSAGE);
//            return;
//        }
//        
//        // Confirm
//        int confirm = JOptionPane.showConfirmDialog(this, 
//            "Are you sure you want to RSVP to this event?", 
//            "Confirm RSVP", 
//            JOptionPane.YES_NO_OPTION);
//        
//        if (confirm != JOptionPane.YES_OPTION) return;
//        
//        try {
//            EventAttendance ea = new EventAttendance();
//            ea.setEventId(selectedEventId);
//            ea.setRsvpStatus(getSelectedRSVPStatus());
//            ea.setRsvpDate(new Date());
//            ea.setAttended(false);
//            
//            int result = attendanceDAO.joinEvent(ea, currentUser);
//            
//            if (result > 0) {
//                JOptionPane.showMessageDialog(this, 
//                    "RSVP submitted successfully!", 
//                    "Success", 
//                    JOptionPane.INFORMATION_MESSAGE);
//                loadUserRSVPs();
//                clearEventDetails();
//                eventCombo.setSelectedIndex(0);
//            } else {
//                JOptionPane.showMessageDialog(this, 
//                    "Failed to submit RSVP. Please try again.", 
//                    "Error", 
//                    JOptionPane.ERROR_MESSAGE);
//            }
//        } catch (Exception ex) {
//            ex.printStackTrace();
//            JOptionPane.showMessageDialog(this, 
//                "An error occurred: " + ex.getMessage(), 
//                "Error", 
//                JOptionPane.ERROR_MESSAGE);
//        }
//    }
    private void submitRSVP() {
    if (currentUser == null) {
        JOptionPane.showMessageDialog(this, 
            "You must be logged in to RSVP to events.", 
            "Authentication Required", 
            JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    // Validation
    String validationError = validateRSVP();
    if (validationError != null) {
        JOptionPane.showMessageDialog(this, validationError, 
            "Validation Error", JOptionPane.WARNING_MESSAGE);
        return;
    }
    
    try {
        EventAttendanceService service = getEventAttendanceService();
        // Check if already RSVP'd
        boolean alreadyJoined = false;
        List<EventAttendance> all = service.findAllEventAttendances();
        if(all != null){
             for(EventAttendance ea : all){
                 if(ea.getEvent() != null && ea.getEvent().getEventId() != null && ea.getEvent().getEventId() == selectedEventId && 
                    ea.getUser() != null && ea.getUser().getUserId() != null && ea.getUser().getUserId().equals(currentUser.getUserId())) {
                     alreadyJoined = true;
                     break;
                 }
             }
        }

        if (alreadyJoined) {
            JOptionPane.showMessageDialog(this, 
                "You have already RSVP'd to this event. Use 'Update RSVP' to change your response.", 
                "Already RSVP'd", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // ✅ NEW: Check if event is full
        if (!hasAvailableCapacity(selectedEventId)) {
            int capacity = getEventCapacity(selectedEventId);
            int currentRSVPs = getCurrentRSVPCount(selectedEventId);
            
            JOptionPane.showMessageDialog(this,
                "Sorry! This event is already full.\n\n" +
                "Event Capacity: " + capacity + "\n" +
                "Current RSVPs: " + currentRSVPs + "\n\n" +
                "Please try another event.",
                "Event Full",
                JOptionPane.WARNING_MESSAGE);
            return; // Exit without creating RSVP
        }
        
        // Confirm
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to RSVP to this event?", 
            "Confirm RSVP", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        EventAttendance ea = new EventAttendance();
        Event event = getEventService().findEventById(selectedEventId);
        ea.setEvent(event);
        // Important: set User object
        ea.setUser(currentUser); 
        ea.setRsvpStatus(getSelectedRSVPStatus());
        ea.setRsvpDate(new Date());
        ea.setAttended(false);
        
        EventAttendance saved = service.createEventAttendance(ea);
        
        if (saved != null) {
            JOptionPane.showMessageDialog(this, 
                "RSVP submitted successfully!", 
                "Success", 
                JOptionPane.INFORMATION_MESSAGE);
            loadUserRSVPs();
            clearEventDetails();
            eventCombo.setSelectedIndex(0);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Failed to submit RSVP. Please try again.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, 
            "An error occurred: " + ex.getMessage(), 
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
}
    // Update RSVP
    private void updateRSVP() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, 
                "You must be logged in to update RSVP.", 
                "Authentication Required", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validation
        String validationError = validateRSVP();
        if (validationError != null) {
            JOptionPane.showMessageDialog(this, validationError, 
                "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            EventAttendanceService service = getEventAttendanceService();
            // Check if user has RSVP'd and get the ID
            EventAttendance existing = null;
            List<EventAttendance> all = service.findAllEventAttendances();
            if(all != null){
                 for(EventAttendance ea : all){
                     if(ea.getEvent() != null && ea.getEvent().getEventId() != null && ea.getEvent().getEventId().equals(selectedEventId) && 
                        ea.getUser() != null && ea.getUser().getUserId() != null && ea.getUser().getUserId().equals(currentUser.getUserId())) {
                         existing = ea;
                         break;
                     }
                 }
            }
            
            if (existing == null) {
                JOptionPane.showMessageDialog(this, 
                    "You haven't RSVP'd to this event yet. Use 'Submit RSVP' first.", 
                    "No RSVP Found", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Confirm
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to update your RSVP?", 
                "Confirm Update", 
                JOptionPane.YES_NO_OPTION);
            
            if (confirm != JOptionPane.YES_OPTION) return;
            
            existing.setRsvpStatus(getSelectedRSVPStatus());
            
            EventAttendance updated = service.updateAttendance(existing);
            
            if (updated != null) {
                JOptionPane.showMessageDialog(this, 
                    "RSVP updated successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadUserRSVPs();
                clearEventDetails();
                eventCombo.setSelectedIndex(0);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to update RSVP. Please try again.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "An error occurred: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Cancel RSVP
    private void cancelRSVP() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, 
                "You must be logged in to cancel RSVP.", 
                "Authentication Required", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (selectedEventId == null) {
            JOptionPane.showMessageDialog(this, 
                "Please select an event first.", 
                "No Event Selected", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            EventAttendanceService service = getEventAttendanceService();
            // Check if user has RSVP'd
            EventAttendance existing = null;
            List<EventAttendance> all = service.findAllEventAttendances();
            if(all != null){
                 for(EventAttendance ea : all){
                     if(ea.getEvent() != null && ea.getEvent().getEventId() != null && ea.getEvent().getEventId().equals(selectedEventId) && 
                        ea.getUser() != null && ea.getUser().getUserId() != null && ea.getUser().getUserId().equals(currentUser.getUserId())) {
                         existing = ea;
                         break;
                     }
                 }
            }
            
            if (existing == null) {
                JOptionPane.showMessageDialog(this, 
                    "You haven't RSVP'd to this event.", 
                    "No RSVP Found", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Confirm
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to cancel your RSVP?", 
                "Confirm Cancel", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm != JOptionPane.YES_OPTION) return;
            
            EventAttendance deleted = service.deleteEventAttendance(existing);
            
            if (deleted != null) {
                JOptionPane.showMessageDialog(this, 
                    "RSVP cancelled successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                loadUserRSVPs();
                clearEventDetails();
                eventCombo.setSelectedIndex(0);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Failed to cancel RSVP. Please try again.", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
             ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "An error occurred: " + ex.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // View event details (from table selection)
    private void viewEventDetails() {
        int selectedRow = eventTbl.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select an event from the table.", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int attendanceId = (Integer) tableModel.getValueAt(selectedRow, 0);
            String eventName = (String) tableModel.getValueAt(selectedRow, 1);
            String date = (String) tableModel.getValueAt(selectedRow, 2);
            String status = (String) tableModel.getValueAt(selectedRow, 3);
            String attended = (String) tableModel.getValueAt(selectedRow, 4);
            
            String details = String.format(
                "Event: %s\nDate: %s\nYour RSVP: %s\nAttended: %s",
                eventName, date, status, attended
            );
            
            JOptionPane.showMessageDialog(this, details, 
                "Event Details", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error loading event details.", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Validate RSVP
    private String validateRSVP() {
        if (selectedEventId == null) {
            return "Please select an event.";
        }
        
        if (!goingRadioBtn.isSelected() && !maybeRadioBtn.isSelected() && !notGoingRadioBtn.isSelected()) {
            return "Please select your RSVP response (Going, Maybe, or Not Going).";
        }
        
        return null; // Valid
    }
    
    // Get selected RSVP status
    private String getSelectedRSVPStatus() {
        if (goingRadioBtn.isSelected()) {
            return "Going";
        } else if (maybeRadioBtn.isSelected()) {
            return "Maybe";
        } else if (notGoingRadioBtn.isSelected()) {
            return "Not Going";
        }
        return null;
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
        eventCombo = new javax.swing.JComboBox<>();
        submitBtn = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        eventTbl = new javax.swing.JTable();
        eventDetailsBtn = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        eventTxt = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        dateTxt = new javax.swing.JTextField();
        timeTxt = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        refreshBtn = new javax.swing.JButton();
        venueTxt = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        capacityTxt = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        maybeRadioBtn = new javax.swing.JRadioButton();
        goingRadioBtn = new javax.swing.JRadioButton();
        notGoingRadioBtn = new javax.swing.JRadioButton();
        updateBtn = new javax.swing.JButton();
        cancelBtn = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        searchTxt = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        searchBtn = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(51, 102, 255));
        setPreferredSize(new java.awt.Dimension(1250, 900));
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(51, 153, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText(" Event RSVP & Attendance ");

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
        jLabel2.setText("RSVP to Event:");

        jLabel3.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel3.setText("Select Event:");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel4.setText("Event Details:");

        eventCombo.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        eventCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        submitBtn.setBackground(new java.awt.Color(0, 153, 153));
        submitBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        submitBtn.setText("Submit RSVP");

        eventTbl.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        eventTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Event", "Date", "Status", "Attended"
            }
        ));
        jScrollPane2.setViewportView(eventTbl);

        eventDetailsBtn.setBackground(new java.awt.Color(102, 102, 0));
        eventDetailsBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        eventDetailsBtn.setForeground(new java.awt.Color(255, 255, 255));
        eventDetailsBtn.setText("View Event Details");

        jLabel8.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(51, 153, 255));
        jLabel8.setText("My Event RSVPs:");

        jLabel9.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel9.setText(" Event:");

        eventTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        eventTxt.setText(" ");

        jLabel10.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel10.setText("Date:");

        dateTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        dateTxt.setText(" ");

        timeTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        timeTxt.setText(" ");

        jLabel11.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel11.setText("Time:");

        refreshBtn.setBackground(new java.awt.Color(0, 153, 0));
        refreshBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        refreshBtn.setForeground(new java.awt.Color(255, 255, 255));
        refreshBtn.setText("Refresh ");

        venueTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        venueTxt.setText(" ");

        jLabel12.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel12.setText("Venue:");

        jLabel13.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel13.setText("Capacity:");

        capacityTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        capacityTxt.setText(" ");

        jLabel14.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel14.setText("Your Response:");

        maybeRadioBtn.setBackground(new java.awt.Color(255, 255, 255));
        maybeRadioBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        maybeRadioBtn.setText("Maybe");

        goingRadioBtn.setBackground(new java.awt.Color(255, 255, 255));
        goingRadioBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        goingRadioBtn.setText("Going");
        goingRadioBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                goingRadioBtnActionPerformed(evt);
            }
        });

        notGoingRadioBtn.setBackground(new java.awt.Color(255, 255, 255));
        notGoingRadioBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        notGoingRadioBtn.setText("Not Going");

        updateBtn.setBackground(new java.awt.Color(153, 0, 153));
        updateBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        updateBtn.setText("Update RSVP");

        cancelBtn.setBackground(new java.awt.Color(51, 0, 204));
        cancelBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        cancelBtn.setForeground(new java.awt.Color(255, 255, 255));
        cancelBtn.setText("Cancel RSVPs");

        jLabel5.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel5.setText("Search:");

        searchTxt.setText(" ");

        jButton1.setText("jButton1");

        searchBtn.setBackground(new java.awt.Color(0, 204, 204));
        searchBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        searchBtn.setText("Search");
        searchBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                searchBtnActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addComponent(jLabel2))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(63, 63, 63)
                        .addComponent(submitBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(updateBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(15, 15, 15)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel3)
                                            .addComponent(jLabel4))
                                        .addGap(54, 54, 54))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addComponent(jLabel10)
                                            .addComponent(jLabel11)
                                            .addComponent(jLabel12)
                                            .addComponent(jLabel13)
                                            .addComponent(jLabel9))
                                        .addGap(54, 54, 54))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel14)
                                        .addGap(47, 47, 47))))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(goingRadioBtn)
                                .addGap(12, 12, 12)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(maybeRadioBtn)
                                .addGap(18, 18, 18)
                                .addComponent(notGoingRadioBtn))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(465, 465, 465)
                                .addComponent(eventDetailsBtn)
                                .addGap(18, 18, 18)
                                .addComponent(cancelBtn)
                                .addGap(18, 18, 18)
                                .addComponent(refreshBtn))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(eventTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(eventCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(dateTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(timeTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(venueTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(capacityTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(241, 241, 241)
                                .addComponent(jButton1))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(450, 450, 450)
                                .addComponent(jLabel5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(searchTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 295, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(33, 33, 33)
                                .addComponent(searchBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 125, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(665, 665, 665)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 548, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(344, Short.MAX_VALUE))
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
                    .addComponent(eventCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel5)
                                    .addComponent(searchTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(searchBtn))
                                .addGap(10, 10, 10)
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(83, 83, 83)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(eventDetailsBtn)
                                    .addComponent(refreshBtn)
                                    .addComponent(cancelBtn))
                                .addGap(354, 354, 354))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(jButton1)
                                .addContainerGap())))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(eventTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(dateTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel11)
                            .addComponent(timeTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel12)
                            .addComponent(venueTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel13)
                            .addComponent(capacityTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(73, 73, 73)
                        .addComponent(jLabel14)
                        .addGap(33, 33, 33)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(goingRadioBtn)
                            .addComponent(maybeRadioBtn)
                            .addComponent(notGoingRadioBtn))
                        .addGap(50, 50, 50)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(submitBtn)
                            .addComponent(updateBtn))
                        .addContainerGap())))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void goingRadioBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_goingRadioBtnActionPerformed
         // TODO add your handling code here:
          
    }//GEN-LAST:event_goingRadioBtnActionPerformed

    private void searchBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_searchBtnActionPerformed
        // TODO add your handling code here:
        searchRSVPById();
    }//GEN-LAST:event_searchBtnActionPerformed

    /**
     * @param args the command line arguments
     */
    
    private boolean hasAvailableCapacity(int eventId) {
        int capacity = getEventCapacity(eventId);
        int currentRSVPs = getCurrentRSVPCount(eventId);
        
        System.out.println("DEBUG - Event ID: " + eventId + 
                         ", Capacity: " + capacity + 
                         ", Current RSVPs: " + currentRSVPs);
        
        return currentRSVPs < capacity;
    }
/**
 * Get current RSVP count for an event
 */
/**
 * Get current RSVP count for an event
 */
private int getCurrentRSVPCount(int eventId) {
    try {
        EventAttendanceService service = getEventAttendanceService();
        List<EventAttendance> all = service.findAllEventAttendances();
        int count = 0;
        if(all != null){
            for(EventAttendance ea : all){
                if(ea.getEvent() != null && ea.getEvent().getEventId() != null && ea.getEvent().getEventId().equals(eventId)){
                    count++;
                }
            }
        }
        return count;
    } catch(Exception ex){
        ex.printStackTrace();
    }
    return 0;
}
/**
 * Get event capacity
 */
/**
 * Get event capacity
 */
private int getEventCapacity(int eventId) {
    try{
        EventService service = getEventService();
        Event event = service.findEventById(eventId);
        if(event != null && event.getCapacity() != null){
            return event.getCapacity();
        }
    } catch(Exception ex){
        ex.printStackTrace();
    }
    return 0;
}

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton backBtn;
    private javax.swing.JButton cancelBtn;
    private javax.swing.JTextField capacityTxt;
    private javax.swing.JTextField dateTxt;
    private javax.swing.JComboBox<String> eventCombo;
    private javax.swing.JButton eventDetailsBtn;
    private javax.swing.JTable eventTbl;
    private javax.swing.JTextField eventTxt;
    private javax.swing.JRadioButton goingRadioBtn;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JRadioButton maybeRadioBtn;
    private javax.swing.JRadioButton notGoingRadioBtn;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JButton searchBtn;
    private javax.swing.JTextField searchTxt;
    private javax.swing.JButton submitBtn;
    private javax.swing.JTextField timeTxt;
    private javax.swing.JButton updateBtn;
    private javax.swing.JTextField venueTxt;
    // End of variables declaration//GEN-END:variables
}
