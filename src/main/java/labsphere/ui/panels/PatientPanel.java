package labsphere.ui.panels;

import labsphere.model.Patient;
import labsphere.service.PatientService;

import labsphere.ui.theme.UIHelper;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PatientPanel extends JPanel {

    private PatientService patientService;
    private JTable patientTable;
    private DefaultTableModel tableModel;

    public PatientPanel() {
        patientService = new PatientService();
        setLayout(new BorderLayout(10, 10));
        UIHelper.addStandardPadding(this);

        // Top control panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        controlPanel.setOpaque(false);
        
        JButton btnAdd = new JButton("Add Patient");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnDelete = new JButton("Delete Selected");
        
        UIHelper.makePrimaryButton(btnAdd);
        UIHelper.makeSecondaryButton(btnRefresh);
        UIHelper.makeDangerButton(btnDelete);
        
        controlPanel.add(btnAdd);
        controlPanel.add(btnRefresh);
        controlPanel.add(btnDelete);
        add(controlPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Full Name", "Age", "Gender", "Phone", "Email"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only table
            }
        };
        patientTable = new JTable(tableModel);
        patientTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        patientTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(patientTable);
        add(scrollPane, BorderLayout.CENTER);

        // Event Listeners
        btnAdd.addActionListener(e -> showAddPatientDialog());
        btnRefresh.addActionListener(e -> loadPatients());
        btnDelete.addActionListener(e -> deleteSelectedPatient());

        // Initial Load
        loadPatients();
    }

    private void loadPatients() {
        refreshTable();
    }

    private void refreshTable() {
        System.out.println("[UI] refreshTable() called for PatientPanel");
        // Run on separate thread to keep UI responsive during DB call
        SwingWorker<List<Patient>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Patient> doInBackground() throws Exception {
                System.out.println("[UI] Fetching all patients from DB...");
                return patientService.getAllPatients();
            }

            @Override
            protected void done() {
                try {
                    List<Patient> patients = get();
                    System.out.println("[UI] Patients fetched successfully, updating JTable on EDT...");
                    tableModel.setRowCount(0); // clear existing
                    for (Patient p : patients) {
                        tableModel.addRow(new Object[]{
                                p.getId(), p.getFullName(), p.getAge(), p.getGender(), p.getPhone(), p.getEmail()
                        });
                    }
                } catch (Exception ex) {
                    System.err.println("[UI] Error refreshing patient table: " + ex.getMessage());
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(PatientPanel.this, "Error loading patients: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void showAddPatientDialog() {
        JTextField txtName = new JTextField(20);
        JTextField txtAge = new JTextField(20);
        JComboBox<String> cbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField txtPhone = new JTextField(20);
        JTextField txtEmail = new JTextField(20);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Row 0: Full Name
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; panel.add(txtName, gbc);

        // Row 1: Age & Gender
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Age:"), gbc);
        gbc.gridx = 1; panel.add(txtAge, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Gender:"), gbc);
        gbc.gridx = 3; panel.add(cbGender, gbc);

        // Row 2: Phone & Email
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Phone:"), gbc);
        gbc.gridx = 1; panel.add(txtPhone, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 3; panel.add(txtEmail, gbc);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Patient", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            System.out.println("[UI] Add Patient dialog confirmed");
            try {
                // Read and validate before making service call
                String name = txtName.getText().trim();
                String ageStr = txtAge.getText().trim();
                String phone = txtPhone.getText().trim();

                Patient p = new Patient();
                p.setFullName(name);
                if (!ageStr.isEmpty()) {
                    p.setAge(Integer.parseInt(ageStr));
                }
                p.setGender((String) cbGender.getSelectedItem());
                p.setPhone(phone);
                p.setEmail(txtEmail.getText().trim());

                System.out.println("[UI] Calling PatientService.addPatient()...");
                if (patientService.addPatient(p)) {
                    System.out.println("[UI] Patient added successfully.");
                    JOptionPane.showMessageDialog(this, "Patient added successfully!");
                    txtName.setText("");
                    txtAge.setText("");
                    txtPhone.setText("");
                    loadPatients();
                } else {
                    System.out.println("[UI] PatientService.addPatient() returned false.");
                    JOptionPane.showMessageDialog(this, "Failed to add patient. Check console for SQL errors.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                System.out.println("[UI] NumberFormatException: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric age.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                System.out.println("[UI] IllegalArgumentException: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                System.out.println("[UI] Unexpected Exception: " + ex.getMessage());
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            System.out.println("[UI] Add Patient dialog canceled");
        }
    }

    private void deleteSelectedPatient() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow >= 0) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this patient?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (patientService.deletePatient(id)) {
                    JOptionPane.showMessageDialog(this, "Patient deleted.");
                    loadPatients();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete patient.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a patient to delete.", "Information", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
