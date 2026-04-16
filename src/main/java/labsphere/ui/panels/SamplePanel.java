package labsphere.ui.panels;

import labsphere.model.Patient;
import labsphere.model.Sample;
import labsphere.model.TestCatalog;
import labsphere.service.PatientService;
import labsphere.service.SampleService;
import labsphere.service.TestService;
import labsphere.ui.theme.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SamplePanel extends JPanel {

    private SampleService sampleService;
    private PatientService patientService;
    private TestService testService;
    
    private JTable sampleTable;
    private DefaultTableModel tableModel;
    private Timer autoRefreshTimer;

    public SamplePanel() {
        sampleService = new SampleService();
        patientService = new PatientService();
        testService = new TestService();
        
        setLayout(new BorderLayout(10, 10));
        UIHelper.addStandardPadding(this);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        controlPanel.setOpaque(false);
        
        JButton btnAdd = new JButton("Register Sample");
        JButton btnUpdateStatus = new JButton("Update Status");
        JButton btnRefresh = new JButton("Refresh");
        
        UIHelper.makePrimaryButton(btnAdd);
        UIHelper.makeSecondaryButton(btnUpdateStatus);
        UIHelper.makeSecondaryButton(btnRefresh);
        
        controlPanel.add(btnAdd);
        controlPanel.add(btnUpdateStatus);
        controlPanel.add(btnRefresh);
        add(controlPanel, BorderLayout.NORTH);

        String[] columns = {"Sample ID", "Patient ID", "Test ID", "Status", "Collected Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        sampleTable = new JTable(tableModel);
        sampleTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        sampleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Apply visual renderer to the Status column
        sampleTable.getColumnModel().getColumn(3).setCellRenderer(new ProgressCellRenderer());
        
        JScrollPane scrollPane = new JScrollPane(sampleTable);
        add(scrollPane, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> showAddSampleDialog());
        btnUpdateStatus.addActionListener(e -> showUpdateStatusDialog());
        btnRefresh.addActionListener(e -> loadSamples());

        loadSamples();
        
        // Start auto-refresh polling every 5 seconds
        autoRefreshTimer = new Timer(5000, e -> loadSamples());
        autoRefreshTimer.start();
    }

    public void loadSamples() {
        refreshTable();
    }

    private void refreshTable() {
        System.out.println("[UI] refreshTable() called for SamplePanel");
        SwingWorker<List<Sample>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Sample> doInBackground() throws Exception {
                System.out.println("[UI] Fetching all samples from DB...");
                return sampleService.getAllSamples();
            }

            @Override
            protected void done() {
                try {
                    List<Sample> samples = get();
                    System.out.println("[UI] Samples fetched successfully, updating JTable on EDT...");
                    tableModel.setRowCount(0);
                    for (Sample s : samples) {
                        tableModel.addRow(new Object[]{
                                s.getId(), s.getPatientId(), s.getTestId(), s.getStatus(), s.getCollectedDate()
                        });
                    }
                } catch (Exception ex) {
                    System.err.println("[UI] Error refreshing sample table: " + ex.getMessage());
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(SamplePanel.this, "Error loading samples: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void showAddSampleDialog() {
        List<Patient> patients;
        List<TestCatalog> tests;
        try {
            patients = patientService.getAllPatients();
            tests = testService.getAllTestCatalogs();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load database prerequisites.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (patients.isEmpty() || tests.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please ensure you have at least 1 patient and 1 test catalog entry.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<Patient> cbPatients = new JComboBox<>(patients.toArray(new Patient[0]));
        JComboBox<TestCatalog> cbTests = new JComboBox<>(tests.toArray(new TestCatalog[0]));
        JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Pending Collection", "Collected", "In Progress", "Completed"});

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Select Patient:"), gbc);
        gbc.gridx = 1; panel.add(cbPatients, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Select Test:"), gbc);
        gbc.gridx = 1; panel.add(cbTests, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Initial Status:"), gbc);
        gbc.gridx = 1; panel.add(cbStatus, gbc);

        int result = JOptionPane.showConfirmDialog(this, panel, "Register New Sample", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            System.out.println("[UI] Register Sample dialog confirmed");
            try {
                Patient p = (Patient) cbPatients.getSelectedItem();
                TestCatalog t = (TestCatalog) cbTests.getSelectedItem();
                
                Sample s = new Sample();
                s.setPatientId(p.getId());
                s.setTestId(t.getId());
                s.setStatus((String) cbStatus.getSelectedItem());

                System.out.println("[UI] Calling SampleService.addSample()...");
                if (sampleService.addSample(s)) {
                    System.out.println("[UI] Sample registered successfully.");
                    JOptionPane.showMessageDialog(this, "Sample registered successfully!");
                    loadSamples();
                } else {
                    System.out.println("[UI] SampleService.addSample() returned false.");
                    JOptionPane.showMessageDialog(this, "Failed to register sample.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                System.out.println("[UI] Exception registering sample: " + ex.getMessage());
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            System.out.println("[UI] Register Sample dialog canceled");
        }
    }

    private void showUpdateStatusDialog() {
        int selectedRow = sampleTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a sample to update.");
            return;
        }
        
        int sampleId = (int) tableModel.getValueAt(selectedRow, 0);
        
        try {
            Sample s = sampleService.getSample(sampleId);
            if (s == null) {
                JOptionPane.showMessageDialog(this, "Sample not found.");
                return;
            }

            JComboBox<String> cbStatus = new JComboBox<>(new String[]{"Pending Collection", "Collected", "In Progress", "Completed"});
            cbStatus.setSelectedItem(s.getStatus());
            
            JPanel panel = new JPanel(new GridLayout(1, 2));
            panel.add(new JLabel("New Status:"));
            panel.add(cbStatus);

            int result = JOptionPane.showConfirmDialog(this, panel, "Update Sample Status", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                System.out.println("[UI] Update Sample Status confirmed");
                s.setStatus((String) cbStatus.getSelectedItem());
                System.out.println("[UI] Calling SampleService.updateSample()...");
                if (sampleService.updateSample(s)) {
                    System.out.println("[UI] Sample status updated successfully.");
                    JOptionPane.showMessageDialog(this, "Sample status updated.");
                    loadSamples();
                } else {
                    System.out.println("[UI] SampleService.updateSample() returned false.");
                    JOptionPane.showMessageDialog(this, "Failed to update status.");
                }
            } else {
                System.out.println("[UI] Update Sample Status canceled");
            }
        } catch (Exception ex) {
            System.out.println("[UI] Exception updating sample status: " + ex.getMessage());
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}
