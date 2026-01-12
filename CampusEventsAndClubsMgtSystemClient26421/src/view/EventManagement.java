/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package view;

// import dao.ClubDAO;
// import dao.EventDAO;
import service.ClubService;
import service.EventService;
import service.EventAttendanceService;
import model.EventAttendance;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Club;
import model.Event;
import model.User;
import java.text.SimpleDateFormat;
import java.sql.Time;
import javax.swing.SwingUtilities;

/**
 *
 * @author PC
 */
public class EventManagement extends javax.swing.JFrame {
    
    private EventService getEventService() throws Exception {
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (EventService) registry.lookup("eventService");
    }

    private ClubService getClubService() throws Exception {
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (ClubService) registry.lookup("clubService");
    }

    private EventAttendanceService getEventAttendanceService() throws Exception {
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 3000);
        return (EventAttendanceService) registry.lookup("eventAttendanceService");
    }
    
    private User currentUser;
    // private ClubDAO clubDAO;
    // private EventDAO eventDAO;
    DefaultTableModel tableModel = new DefaultTableModel();
    private Integer selectedEventId = null;

    /**
     * Creates new form ClubManagement
     */
    public EventManagement() {
        initComponents();
        setLocationRelativeTo(null);
        getContentPane().setBackground(new java.awt.Color(255, 255, 255));
         
        // clubDAO = new ClubDAO();
        // eventDAO = new EventDAO();
         
        jSpinner1.setModel(new javax.swing.SpinnerDateModel());
        jSpinner1.setEditor(new JSpinner.DateEditor(jSpinner1, "HH:mm:ss"));
        
        // Load data
        loadApprovedClubs();
        loadEventCategories();
        loadAllEventsFilter();
        loadAllCategoriesFilter();
        constructTableColumns();
        retrieveDataFromDBToTable();
        
        setupFocusLostValidation();
        
        addListeners();
    }
    public EventManagement(User user) {
        this();
        this.currentUser = user;
    }
    
    // Setup focus-lost validation
    private void setupFocusLostValidation() {
    // Event Name validation when focus lost
    addFocusLostValidation(eventNameTxt, this::validateEventName);

    // Venue validation when focus lost
    addFocusLostValidation(venueTxt, this::validateVenue);

    // Capacity validation when focus lost
    addFocusLostValidation(capacityTxt, this::validateCapacity);

    // Description validation when focus lost
    addFocusLostValidation(descriptionTxtArea, this::validateDescriptionField);
}

    // Overload for JTextField
    private void addFocusLostValidation(final javax.swing.JTextField textField, ValidationFunction validator) {
    textField.addFocusListener(new java.awt.event.FocusAdapter() {
        @Override
        public void focusLost(java.awt.event.FocusEvent e) {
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
    textArea.addFocusListener(new java.awt.event.FocusAdapter() {
        @Override
        public void focusLost(java.awt.event.FocusEvent e) {
            String text = textArea.getText().trim();
            if (!text.isEmpty()) {
                validator.validate(text, null);
            }
        }
    });
}

    // Validation methods
    private void validateEventName(String text, javax.swing.JTextField field) {
    // Business rule: only allow letters, numbers, spaces and basic punctuation
    if (!text.matches("^[A-Za-z0-9\\s\\-_'&,\\.]{3,100}$")) {
        showError(field, "Event name must be 3-100 chars and can contain letters, numbers and - _ ' & , .");
        return;
    }

    // Check duplicate name asynchronously
    checkDuplicateEventName(text, field);

    clearError(field);
}

    private void validateVenue(String text, javax.swing.JTextField field) {
    if (text.length() < 3) {
        showError(field, "Venue must be at least 3 characters.");
        return;
    }
    if (text.length() > 100) {
        showError(field, "Venue cannot exceed 100 characters.");
        return;
    }
    clearError(field);
}

    private void validateCapacity(String text, javax.swing.JTextField field) {
    try {
        int capacity = Integer.parseInt(text);
        if (capacity <= 0) {
            showError(field, "Capacity must be a positive integer.");
            return;
        }
        if (capacity > 10000) {
            showError(field, "Capacity seems too large. Enter a reasonable number.");
            return;
        }
    } catch (NumberFormatException nfe) {
        showError(field, "Capacity must be a valid integer.");
        return;
    }
    clearError(field);
}

    private void validateDescriptionField(String text, javax.swing.JTextField field) {
    // Use 500 char limit as business rule
        if (text.length() > 500) {
        if (field != null) {
            showError(field, "Description cannot exceed 500 characters.");
        } else {
            // Highlight description area border and show message
            descriptionTxtArea.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.RED, 2));
            descriptionTxtArea.setToolTipText("Description cannot exceed 500 characters.");
            JOptionPane.showMessageDialog(this, "Description cannot exceed 500 characters.", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
        return;
    }
    // Clear description styling
    descriptionTxtArea.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY, 1));
    descriptionTxtArea.setToolTipText(null);
    if (field != null) clearError(field);
}

    // Asynchronous duplicate name check
    private void checkDuplicateEventName(String eventName, javax.swing.JTextField field) {
    new Thread(() -> {
        try {
            EventService service = getEventService();
            List<Event> events = service.findAllEvents();
            if (events != null) {
                for (Event e : events) {
                    if (e.getEventName() != null && e.getEventName().equalsIgnoreCase(eventName)) {
                        // If we are in create mode (selectedEventId null) it's a true duplicate.
                        // If updating, ensure it's not the same record (compare IDs).
                        boolean isDuplicate = (selectedEventId == null) || !e.getEventId().equals(selectedEventId);
                        if (isDuplicate) {
                            SwingUtilities.invokeLater(() -> showError(field, "An event with this name already exists!"));
                            return;
                        }
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }).start();
}

    // UI helpers to show and clear error
    private void showError(javax.swing.JTextField field, String message) {
    if (field != null) {
        field.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.RED, 2));
        field.setToolTipText(message);
    }
    // Show JOptionPane when user leaves the field with invalid input
    JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
}

    private void clearError(javax.swing.JTextField field) {
    if (field != null) {
        field.setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY, 1));
        field.setToolTipText(null);
    }
}

    // Functional interface
    @FunctionalInterface
    private interface ValidationFunction {
    void validate(String text, javax.swing.JTextField field);
}
    // Load only approved clubs into clubCombo
    private void loadApprovedClubs() {
        clubCombo.removeAllItems();
        clubCombo.addItem("-- Select Club --");
        
        try {
            ClubService service = getClubService();
            List<Club> clubs = service.findAllClubs();
            if (clubs != null) {
                for (Club c : clubs) {
                    if ("Approved".equalsIgnoreCase(c.getApprovalStatus())) {
                        clubCombo.addItem(c.getClubId() + " - " + c.getClubName());
                    }
                }
            }
        } catch(Exception ex) {
            ex.printStackTrace();
        }
    }
     // Load event categories
    private void loadEventCategories() {
        categoryCombo.removeAllItems();
        
        String[] categories = {
            "-- Select Category --",
            "Workshop",
            "Seminar",
            "Competition",
            "Social Event",
            "Sports",
            "Cultural",
            "Academic",
            "Fundraiser",
            "Conference",
            "Exhibition",
            "Concert",
            "Meeting",
            "Training",
            "Other"
        };
        
        for (String cat : categories) {
            categoryCombo.addItem(cat);
        }
    }
    
    // Load filter for all events
    private void loadAllEventsFilter() {
        allEventsCombo.removeAllItems();
        allEventsCombo.addItem("-- All Events --");
        
        try {
            ClubService service = getClubService();
            List<Club> clubs = service.findAllClubs();
            if (clubs != null) {
                for (Club c : clubs) {
                    if ("Approved".equalsIgnoreCase(c.getApprovalStatus())) {
                        allEventsCombo.addItem(c.getClubId() + " - " + c.getClubName());
                    }
                }
            }
        } catch(Exception ex) {
            ex.printStackTrace();
        }
    }
    
    // Load filter for all categories
    private void loadAllCategoriesFilter() {
        allCategoriesCombo.removeAllItems();
        allCategoriesCombo.addItem("-- All Categories --");
        
        String[] categories = {
            "Workshop", "Seminar", "Competition", "Social Event", 
            "Sports", "Cultural", "Academic", "Fundraiser",
            "Conference", "Exhibition", "Concert", "Meeting", 
            "Training", "Other"
        };
        
        for (String cat : categories) {
            allCategoriesCombo.addItem(cat);
        }
    }
    
    // Construct table columns
    private void constructTableColumns() {
        tableModel.addColumn("ID");
        tableModel.addColumn("Event");
        tableModel.addColumn("Date");
        tableModel.addColumn("Time");
        tableModel.addColumn("Venue");
        tableModel.addColumn("Capacity");
        tableModel.addColumn("RSVPs");
        eventTbl.setModel(tableModel);
    }
    
   // Retrieve data from DB to table
private void retrieveDataFromDBToTable() {
    tableModel.setRowCount(0);
    try {
        EventService service = getEventService();
        List<Event> events = service.findAllEvents();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        
        if (events != null) {
            for (Event event : events) {
                String dateStr = event.getEventDate() != null ? dateFormat.format(event.getEventDate()) : "";
                String timeStr = event.getEventTime() != null ? timeFormat.format(event.getEventTime()) : "";
                
                // ✅ GET ACTUAL RSVP COUNT
                int rsvpCount = getRSVPCount(event.getEventId());
                
                tableModel.addRow(new Object[]{
                    event.getEventId(),
                    event.getEventName(),
                    dateStr,
                    timeStr,
                    event.getVenue(),
                    event.getCapacity(),
                    rsvpCount  // ✅ Now showing real count!
                });
            }
        }
    } catch(Exception ex) {
        ex.printStackTrace();
    }
}
    
    // Add action listeners
    private void addListeners() {
        backBtn.addActionListener(e -> {
            Dashboard dash = new Dashboard(currentUser);
            dash.setVisible(true);
            dash.setLocationRelativeTo(null);
            this.dispose();
        });
        
        addBtn.addActionListener(e -> addEvent());
        updateBtn.addActionListener(e -> updateEvent());
        deleteBtn.addActionListener(e -> deleteEvent());
        clearBtn.addActionListener(e -> clearForm());
        refreshBtn.addActionListener(e -> {
            retrieveDataFromDBToTable();
            JOptionPane.showMessageDialog(this, "Table refreshed successfully!");
        });
        searchBtn.addActionListener(e -> searchEvent());
        
        // Filter listeners
        allEventsCombo.addActionListener(e -> filterByClub());
        allCategoriesCombo.addActionListener(e -> filterByCategory());
    }
    
    // Add event
    private void addEvent() {
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "You must be logged in to create an event.", 
                "Authentication Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validation
        String validationError = validateEventForm();
        if (validationError != null) {
            JOptionPane.showMessageDialog(this, validationError, 
                "VALIDATION ERROR", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Confirm creation
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to create this event?\nName: " + eventNameTxt.getText().trim(),
            "CONFIRM CREATE", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try {
            Event event = new Event();
            event.setEventName(eventNameTxt.getText().trim());
            event.setDescription(descriptionTxtArea.getText().trim());
            
            // Get club ID
            String clubSelection = (String) clubCombo.getSelectedItem();
            if (clubSelection != null && !clubSelection.equals("-- Select Club --")) {
                int clubId = Integer.parseInt(clubSelection.split(" - ")[0]);
                ClubService cService = getClubService();
                Club club = cService.findClubById(clubId);
                event.setClub(club);
            }
            
            // Get category
            String category = (String) categoryCombo.getSelectedItem();
            if (category != null && !category.equals("-- Select Category --")) {
                event.setCategory(category);
            }
            
            // Get date
            Date selectedDate = (Date) DateChooser1.getValue();
            if (selectedDate != null) {
                event.setEventDate(selectedDate);
            }
            
            // Get time
            Date timeValue = (Date) jSpinner1.getValue();
            if (timeValue != null) {
                event.setEventTime(new Time(timeValue.getTime()));
            }
            
            event.setVenue(venueTxt.getText().trim());
            
            // Get capacity
            String capacityStr = capacityTxt.getText().trim();
            if (!capacityStr.isEmpty()) {
                event.setCapacity(Integer.parseInt(capacityStr));
            }
            
            event.setCreatedBy(currentUser);
            
            EventService service = getEventService();
            Event savedEvent = service.createEvent(event);
            if (savedEvent != null) {
                JOptionPane.showMessageDialog(this, "Event created successfully!");
                retrieveDataFromDBToTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Event not saved. Please check logs.", 
                    "ERROR", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), 
                "ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Update event
    private void updateEvent() {
        if (selectedEventId == null) {
            JOptionPane.showMessageDialog(this, "Please search an event by ID before updating.", 
                "VALIDATION", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String validationError = validateEventForm();
        if (validationError != null) {
            JOptionPane.showMessageDialog(this, validationError, 
                "VALIDATION ERROR", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to update this event?", 
            "CONFIRM UPDATE", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try {
            EventService service = getEventService();
            // Re-fetch existing to keep fields like createdBy
            Event existing = service.findEventById(selectedEventId);
             if (existing == null) {
                 JOptionPane.showMessageDialog(this, "Event no longer exists!");
                 return;
             }
            
            Event event = new Event();
            event.setEventId(selectedEventId);
            event.setEventName(eventNameTxt.getText().trim());
            event.setDescription(descriptionTxtArea.getText().trim());
            
            String clubSelection = (String) clubCombo.getSelectedItem();
            if (clubSelection != null && !clubSelection.equals("-- Select Club --")) {
                int clubId = Integer.parseInt(clubSelection.split(" - ")[0]);
                ClubService cService = getClubService();
                Club club = cService.findClubById(clubId);
                event.setClub(club);
            }
            
            String category = (String) categoryCombo.getSelectedItem();
            if (category != null && !category.equals("-- Select Category --")) {
                event.setCategory(category);
            }
            
            Date selectedDate = (Date) DateChooser1.getValue();
            if (selectedDate != null) {
                event.setEventDate(selectedDate);
            }
            
            Date timeValue = (Date) jSpinner1.getValue();
            if (timeValue != null) {
                event.setEventTime(new Time(timeValue.getTime()));
            }
            
            event.setVenue(venueTxt.getText().trim());
            
            String capacityStr = capacityTxt.getText().trim();
            if (!capacityStr.isEmpty()) {
                event.setCapacity(Integer.parseInt(capacityStr));
            }
            
            // Keep original createdBy
            event.setCreatedBy(existing.getCreatedBy());
            
            Event updatedEvent = service.updateEvent(event);
            if (updatedEvent != null) {
                JOptionPane.showMessageDialog(this, "Event updated successfully!");
                retrieveDataFromDBToTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Event not updated.", 
                    "ERROR", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), 
                "ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Delete event
    private void deleteEvent() {
        if (selectedEventId == null) {
            JOptionPane.showMessageDialog(this, "Please search an event by ID before deleting.", 
                "VALIDATION", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            EventService service = getEventService();
            Event existing = service.findEventById(selectedEventId);
            
            if (existing == null) {
                JOptionPane.showMessageDialog(this, "Selected event no longer exists.", 
                    "ERROR", JOptionPane.ERROR_MESSAGE);
                retrieveDataFromDBToTable();
                clearForm();
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete the event: " + existing.getEventName() + "?",
                "CONFIRM DELETE", JOptionPane.YES_NO_OPTION);
            
            if (confirm != JOptionPane.YES_OPTION) return;
        
            Event toDelete = new Event();
            toDelete.setEventId(selectedEventId);
            Event deletedEvent = service.deleteEvent(toDelete);
            
            if (deletedEvent != null) {
                JOptionPane.showMessageDialog(this, "Event deleted successfully!");
                retrieveDataFromDBToTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "Event not deleted.", 
                    "ERROR", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage(), 
                "ERROR", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Search event
    private void searchEvent() {
        String idText = searchTxt.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter event ID to search.", 
                "VALIDATION", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Event ID must be a valid integer.", 
                "VALIDATION", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            EventService service = getEventService();
            Event found = service.findEventById(id);
            
            if (found != null) {
                selectedEventId = found.getEventId();
                eventNameTxt.setText(found.getEventName());
                descriptionTxtArea.setText(found.getDescription());
                
                // Set club combo
                if (found.getClub() != null && found.getClub().getClubId() != null) {
                    for (int i = 0; i < clubCombo.getItemCount(); i++) {
                        String item = (String) clubCombo.getItemAt(i);
                        if (item.startsWith(found.getClub().getClubId() + " - ")) {
                            clubCombo.setSelectedItem(item);
                            break;
                        }
                    }
                }
                
                // Set category
                if (found.getCategory() != null) {
                    categoryCombo.setSelectedItem(found.getCategory());
                }
                
                // Set date
                if (found.getEventDate() != null) {
                    DateChooser1.setValue(found.getEventDate());
                }
                
                // Set time
                if (found.getEventTime() != null) {
                    jSpinner1.setValue(new Date(found.getEventTime().getTime()));
                }
                
                venueTxt.setText(found.getVenue() != null ? found.getVenue() : "");
                capacityTxt.setText(found.getCapacity() != null ? found.getCapacity().toString() : "");
                
                JOptionPane.showMessageDialog(this, "Event found and loaded into form.");
            } else {
                JOptionPane.showMessageDialog(this, "Event with ID " + id + " not found.", 
                    "NOT FOUND", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "An error occurred: " + ex.getMessage());
        }
    }
    
   // Filter by club
private void filterByClub() {
    String selection = (String) allEventsCombo.getSelectedItem();
    if (selection == null || selection.equals("-- All Events --")) {
        retrieveDataFromDBToTable();
        return;
    }
    
    try {
        int clubId = Integer.parseInt(selection.split(" - ")[0]);
        tableModel.setRowCount(0);
        
        EventService service = getEventService();
        List<Event> events = service.findAllEvents(); // Ideally filter in duplicate, but service should have findByClub
        // I will just fetch all and filter client side as we did elsewhere
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        
        if (events != null) {
            for (Event event : events) {
                if(event.getClub() != null && event.getClub().getClubId() != null && event.getClub().getClubId() == clubId) {
                    String dateStr = event.getEventDate() != null ? dateFormat.format(event.getEventDate()) : "";
                    String timeStr = event.getEventTime() != null ? timeFormat.format(event.getEventTime()) : "";
                    
                    // ✅ GET ACTUAL RSVP COUNT
                    int rsvpCount = getRSVPCount(event.getEventId());
                    
                    tableModel.addRow(new Object[]{
                        event.getEventId(),
                        event.getEventName(),
                        dateStr,
                        timeStr,
                        event.getVenue(),
                        event.getCapacity(),
                        rsvpCount  // ✅ Now showing real count!
                    });
                }
            }
        }
    } catch (Exception ex) {
        ex.printStackTrace();
    }
}
    
    
    // Filter by category
private void filterByCategory() {
    String category = (String) allCategoriesCombo.getSelectedItem();
    if (category == null || category.equals("-- All Categories --")) {
        retrieveDataFromDBToTable();
        return;
    }
    
    try {
        tableModel.setRowCount(0);
        EventService service = getEventService();
        List<Event> allEvents = service.findAllEvents();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        
        if (allEvents != null) {
            for (Event event : allEvents) {
                if (category.equals(event.getCategory())) {
                    String dateStr = event.getEventDate() != null ? dateFormat.format(event.getEventDate()) : "";
                    String timeStr = event.getEventTime() != null ? timeFormat.format(event.getEventTime()) : "";
                    
                    // ✅ GET ACTUAL RSVP COUNT
                    int rsvpCount = getRSVPCount(event.getEventId());
                    
                    tableModel.addRow(new Object[]{
                        event.getEventId(),
                        event.getEventName(),
                        dateStr,
                        timeStr,
                        event.getVenue(),
                        event.getCapacity(),
                        rsvpCount  // ✅ Now showing real count!
                    });
                }
            }
        }
    } catch (Exception ex) {
        ex.printStackTrace();
    }
}
    // Validate event form
    private String validateEventForm() {
        String name = eventNameTxt.getText().trim();
        if (name.isEmpty()) {
            return "Event name is required!";
        }
        if (name.length() < 3 || name.length() > 100) {
            return "Event name must be between 3 and 100 characters.";
        }
        
        String clubSelection = (String) clubCombo.getSelectedItem();
        if (clubSelection == null || clubSelection.equals("-- Select Club --")) {
            return "Please select a club for this event.";
        }
        
        String category = (String) categoryCombo.getSelectedItem();
        if (category == null || category.equals("-- Select Category --")) {
            return "Please select an event category.";
        }
        
        if (DateChooser1.getValue() == null) {
            return "Event date is required!";
        }
        
        // Check if date is in the past
        Date selectedDate = (Date) DateChooser1.getValue();
        Date today = new Date();
        if (selectedDate == null) return "Event date is required!"; 
        if (selectedDate.before(new Date(today.getYear(), today.getMonth(), today.getDate()))) {
            return "Event date cannot be in the past!";
        }
        
        String venue = venueTxt.getText().trim();
        if (venue.isEmpty()) {
            return "Venue is required!";
        }
        
        String capacityStr = capacityTxt.getText().trim();
        if (capacityStr.isEmpty()) {
            return "Capacity is required!";
        }
        
        try {
            int capacity = Integer.parseInt(capacityStr);
            if (capacity <= 0) {
                return "Capacity must be a positive integer.";
            }
            if (capacity > 10000) {
                return "Capacity seems too large.";
            }
        } catch (NumberFormatException nfe) {
            return "Capacity must be a valid integer.";
        }
        
        return null; // valid
    }
    
    // Clear form
    private void clearForm() {
        selectedEventId = null;
        eventNameTxt.setText("");
        descriptionTxtArea.setText("");
        clubCombo.setSelectedIndex(0);
        categoryCombo.setSelectedIndex(0);
        DateChooser1.setValue(new Date());
        jSpinner1.setValue(new Date());
        venueTxt.setText("");
        capacityTxt.setText("");
        searchTxt.setText("");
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
        clubCombo = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        descriptionTxtArea = new javax.swing.JTextArea();
        eventNameTxt = new javax.swing.JTextField();
        addBtn = new javax.swing.JButton();
        updateBtn = new javax.swing.JButton();
        deleteBtn = new javax.swing.JButton();
        clearBtn = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        eventTbl = new javax.swing.JTable();
        refreshBtn = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        searchTxt = new javax.swing.JTextField();
        searchBtn = new javax.swing.JButton();
        jLabel9 = new javax.swing.JLabel();
        categoryCombo = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        DateChooser1 = new javax.swing.JSpinner();
        jLabel11 = new javax.swing.JLabel();
        jSpinner1 = new javax.swing.JSpinner();
        jLabel12 = new javax.swing.JLabel();
        venueTxt = new javax.swing.JTextField();
        capacityTxt = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        allEventsCombo = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        allCategoriesCombo = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(51, 102, 255));
        setPreferredSize(new java.awt.Dimension(1450, 1000));
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(51, 153, 255));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Event Management");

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
        jLabel2.setText("Event Details:");

        jLabel3.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel3.setText("Event Name:");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel4.setText("Club:");

        jLabel5.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel5.setText("Description:");

        clubCombo.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        clubCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        descriptionTxtArea.setColumns(20);
        descriptionTxtArea.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        descriptionTxtArea.setRows(5);
        jScrollPane1.setViewportView(descriptionTxtArea);

        eventNameTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        addBtn.setBackground(new java.awt.Color(0, 153, 153));
        addBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        addBtn.setText("Add");

        updateBtn.setBackground(new java.awt.Color(153, 0, 153));
        updateBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        updateBtn.setText("Update");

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

        eventTbl.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        eventTbl.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Event", "Date", "Time", "Venue", "Capacity", "RSVPs"
            }
        ));
        jScrollPane2.setViewportView(eventTbl);

        refreshBtn.setBackground(new java.awt.Color(102, 102, 0));
        refreshBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        refreshBtn.setText("Refresh Table");

        jLabel8.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel8.setText("Search:");

        searchTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        searchBtn.setBackground(new java.awt.Color(51, 204, 0));
        searchBtn.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        searchBtn.setText("Search");

        jLabel9.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel9.setText("Category:");

        categoryCombo.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        categoryCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel10.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel10.setText("Date:");

        DateChooser1.setBackground(new java.awt.Color(255, 255, 255));
        DateChooser1.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        DateChooser1.setModel(new javax.swing.SpinnerDateModel());
        DateChooser1.setEditor(new javax.swing.JSpinner.DateEditor(DateChooser1, "MM, dd, yyyy"));

        jLabel11.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel11.setText("Time:");

        jSpinner1.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        jLabel12.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel12.setText("Venue:");

        venueTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        capacityTxt.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N

        jLabel13.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel13.setText("Filter (All Events):");

        allEventsCombo.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        allEventsCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel14.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel14.setText("Filter (All Categories):");

        allCategoriesCombo.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        allCategoriesCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel6.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel6.setText("Capacity");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel9)
                            .addComponent(jLabel4)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3)
                                    .addComponent(jLabel11)
                                    .addComponent(jLabel5))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(36, 36, 36)
                                        .addComponent(eventNameTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(37, 37, 37)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(DateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(categoryCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(venueTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(capacityTxt, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(clubCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 255, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 254, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                            .addComponent(jLabel12)
                            .addComponent(jLabel6)
                            .addComponent(jLabel10))
                        .addGap(317, 317, 317)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel8)
                                        .addComponent(jLabel13)
                                        .addComponent(jLabel14))
                                    .addGap(18, 18, 18)
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(searchTxt, javax.swing.GroupLayout.DEFAULT_SIZE, 232, Short.MAX_VALUE)
                                        .addComponent(allCategoriesCombo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(allEventsCombo, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addGap(18, 18, 18)
                                    .addComponent(searchBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(jScrollPane2))
                            .addComponent(refreshBtn, javax.swing.GroupLayout.Alignment.TRAILING))
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
            .addGroup(layout.createSequentialGroup()
                .addGap(47, 47, 47)
                .addComponent(addBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(updateBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(deleteBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21)
                .addComponent(clearBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(eventNameTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel13)
                            .addComponent(allEventsCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel14)
                            .addComponent(allCategoriesCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(clubCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(categoryCombo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(29, 29, 29)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel10)
                            .addComponent(DateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel11))
                        .addGap(29, 29, 29)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel12)
                            .addComponent(venueTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(capacityTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(42, 42, 42))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(searchTxt, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(searchBtn))
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(39, 39, 39)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(refreshBtn)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 121, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(39, 39, 39)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(addBtn)
                    .addComponent(updateBtn)
                    .addComponent(deleteBtn)
                    .addComponent(clearBtn))
                .addGap(50, 50, 50))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void deleteBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_deleteBtnActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_deleteBtnActionPerformed

    /**
     * @param args the command line arguments
     */
    /**
 * Get actual RSVP count for an event from database
 */
    /**
     * Get actual RSVP count for an event from database
     */
    private int getRSVPCount(int eventId) {
        try {
            EventAttendanceService service = getEventAttendanceService();
            // Assuming we don't have a count method, we fetch all and filter or findAllAttendances
            // Ideally should be countByEventId. Checking previous pattern, we likely replaced DAOs with basic Services.
            // If service has findAllAttendances:
            List<EventAttendance> all = service.findAllEventAttendances();
            int count = 0;
            if (all != null) {
                for (EventAttendance ea : all) {
                    if (ea.getEvent() != null && ea.getEvent().getEventId() != null && ea.getEvent().getEventId() == eventId) {
                        count++;
                    }
                }
            }
            return count;
        } catch (Exception e) {
            System.err.println("Error getting RSVP count for event " + eventId + ": " + e.getMessage());
        }
        return 0;
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JSpinner DateChooser1;
    private javax.swing.JButton addBtn;
    private javax.swing.JComboBox<String> allCategoriesCombo;
    private javax.swing.JComboBox<String> allEventsCombo;
    private javax.swing.JButton backBtn;
    private javax.swing.JTextField capacityTxt;
    private javax.swing.JComboBox<String> categoryCombo;
    private javax.swing.JButton clearBtn;
    private javax.swing.JComboBox<String> clubCombo;
    private javax.swing.JButton deleteBtn;
    private javax.swing.JTextArea descriptionTxtArea;
    private javax.swing.JTextField eventNameTxt;
    private javax.swing.JTable eventTbl;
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
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JButton refreshBtn;
    private javax.swing.JButton searchBtn;
    private javax.swing.JTextField searchTxt;
    private javax.swing.JButton updateBtn;
    private javax.swing.JTextField venueTxt;
    // End of variables declaration//GEN-END:variables
}
