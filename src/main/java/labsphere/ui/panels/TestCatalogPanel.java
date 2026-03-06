package labsphere.ui.panels;

import labsphere.model.TestCatalog;
import labsphere.service.TestService;

import labsphere.ui.theme.UIHelper;
import labsphere.ui.theme.ThemeManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TestCatalogPanel extends JPanel {

    private TestService testService;
    private JTable testTable;
    private DefaultTableModel tableModel;

    public TestCatalogPanel() {
        testService = new TestService();
        setLayout(new BorderLayout(10, 10));
        UIHelper.addStandardPadding(this);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        controlPanel.setOpaque(false);
        JButton btnAdd = new JButton("Add Test");
        JButton btnEdit = new JButton("Edit Selected");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnDelete = new JButton("Delete Selected");
        
        UIHelper.makePrimaryButton(btnAdd);
        UIHelper.makeSecondaryButton(btnEdit);
        UIHelper.makeSecondaryButton(btnRefresh);
        UIHelper.makeDangerButton(btnDelete);
        
        controlPanel.add(btnAdd);
        controlPanel.add(btnEdit);
        controlPanel.add(btnRefresh);
        controlPanel.add(btnDelete);
        add(controlPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Code", "Category", "Price", "Unit", "Min", "Max"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        testTable = new JTable(tableModel);
        testTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        
        // Custom styling for price column
        testTable.getColumnModel().getColumn(4).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setForeground(ThemeManager.TEAL_PRIMARY);
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });
        testTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(testTable);
        add(scrollPane, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> showAddTestDialog());
        btnEdit.addActionListener(e -> showEditTestDialog());
        btnRefresh.addActionListener(e -> loadTests());
        btnDelete.addActionListener(e -> deleteSelectedTest());

        loadTests();
    }

    private void loadTests() {
        refreshTable();
    }

    private void refreshTable() {
        System.out.println("[UI] refreshTable() called for TestCatalogPanel");
        SwingWorker<List<TestCatalog>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<TestCatalog> doInBackground() throws Exception {
                System.out.println("[UI] Fetching all test catalogs from DB...");
                return testService.getAllTestCatalogs();
            }

            @Override
            protected void done() {
                try {
                    List<TestCatalog> tests = get();
                    System.out.println("[UI] Tests fetched successfully, updating JTable on EDT...");
                    tableModel.setRowCount(0);
                    for (TestCatalog t : tests) {
                        tableModel.addRow(new Object[]{
                            t.getId(), t.getTestName(), t.getTestCode(), t.getCategory(), 
                            t.getPrice() != null ? t.getPrice() : 0.0,
                            t.getUnit(), t.getMinRange(), t.getMaxRange()
                        });
                    }
                } catch (Exception ex) {
                    System.err.println("[UI] Error refreshing test table: " + ex.getMessage());
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(TestCatalogPanel.this, "Error loading test catalog: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void showEditTestDialog() {
        int selectedRow = testTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a test to edit.", "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int testId = (int) tableModel.getValueAt(selectedRow, 0);
        TestCatalog t = testService.getTestCatalog(testId);
        if (t == null) return;

        JTextField txtName = new JTextField(t.getTestName(), 20);
        JTextField txtCode = new JTextField(t.getTestCode(), 20);
        JComboBox<String> cbCategory = new JComboBox<>(new String[]{"General Pathology", "Cardiology", "Radiology", "Wellness", "Hematology", "Microbiology"});
        cbCategory.setSelectedItem(t.getCategory());
        JTextField txtUnit = new JTextField(t.getUnit(), 20);
        JTextField txtMin = new JTextField(t.getMinRange() != null ? t.getMinRange().toString() : "", 20);
        JTextField txtMax = new JTextField(t.getMaxRange() != null ? t.getMaxRange().toString() : "", 20);
        JTextField txtPrice = new JTextField(t.getPrice() != null ? t.getPrice().toString() : "", 20);
        JTextArea txtDesc = new JTextArea(t.getDescription(), 4, 30);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        JTextField txtImage = new JTextField(t.getImageUrl(), 20);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Reuse layout logic from add dialog
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; panel.add(txtName, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Code:"), gbc);
        gbc.gridx = 3; panel.add(txtCode, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; panel.add(cbCategory, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Price ($):"), gbc);
        gbc.gridx = 3; panel.add(txtPrice, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Unit:"), gbc);
        gbc.gridx = 1; panel.add(txtUnit, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Image URL:"), gbc);
        gbc.gridx = 3; panel.add(txtImage, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Min Range:"), gbc);
        gbc.gridx = 1; panel.add(txtMin, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Max Range:"), gbc);
        gbc.gridx = 3; panel.add(txtMax, gbc);

        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        panel.add(new JScrollPane(txtDesc), gbc);

        int result = JOptionPane.showConfirmDialog(this, panel, "Edit Test: " + t.getTestName(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                t.setTestName(txtName.getText().trim());
                t.setTestCode(txtCode.getText().trim());
                t.setCategory((String) cbCategory.getSelectedItem());
                t.setUnit(txtUnit.getText().trim());
                t.setMinRange(txtMin.getText().trim().isEmpty() ? null : Double.parseDouble(txtMin.getText().trim()));
                t.setMaxRange(txtMax.getText().trim().isEmpty() ? null : Double.parseDouble(txtMax.getText().trim()));
                t.setPrice(txtPrice.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(txtPrice.getText().trim()));
                t.setDescription(txtDesc.getText().trim());
                t.setImageUrl(txtImage.getText().trim());

                if (testService.updateTestCatalog(t)) {
                    JOptionPane.showMessageDialog(this, "Test updated successfully!");
                    loadTests();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update test.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void showAddTestDialog() {
        JTextField txtName = new JTextField(20);
        JTextField txtCode = new JTextField(20);
        JComboBox<String> cbCategory = new JComboBox<>(new String[]{"General Pathology", "Cardiology", "Radiology", "Wellness", "Hematology", "Microbiology"});
        JTextField txtUnit = new JTextField(20);
        JTextField txtMin = new JTextField(20);
        JTextField txtMax = new JTextField(20);
        JTextField txtPrice = new JTextField(20);
        JTextArea txtDesc = new JTextArea(4, 30);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        JTextField txtImage = new JTextField(20);
        
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Row 0: Name & Code
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; panel.add(txtName, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Code:"), gbc);
        gbc.gridx = 3; panel.add(txtCode, gbc);

        // Row 1: Category & Price
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1; panel.add(cbCategory, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Price ($):"), gbc);
        gbc.gridx = 3; panel.add(txtPrice, gbc);

        // Row 2: Unit & Image URL
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("Unit:"), gbc);
        gbc.gridx = 1; panel.add(txtUnit, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Image URL:"), gbc);
        gbc.gridx = 3; panel.add(txtImage, gbc);

        // Row 3: Min & Max
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("Min Range:"), gbc);
        gbc.gridx = 1; panel.add(txtMin, gbc);
        gbc.gridx = 2; panel.add(new JLabel("Max Range:"), gbc);
        gbc.gridx = 3; panel.add(txtMax, gbc);

        // Row 4: Description (Full Width)
        gbc.gridx = 0; gbc.gridy = 4; panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        panel.add(new JScrollPane(txtDesc), gbc);
        
        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Test", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            System.out.println("[UI] Add Test dialog confirmed");
            try {
                TestCatalog t = new TestCatalog();
                t.setTestName(txtName.getText().trim());
                t.setTestCode(txtCode.getText().trim());
                t.setCategory((String) cbCategory.getSelectedItem());
                t.setUnit(txtUnit.getText().trim());
                
                // Updated min/max range parsing
                t.setMinRange(txtMin.getText().trim().isEmpty() ? null : Double.parseDouble(txtMin.getText().trim()));
                t.setMaxRange(txtMax.getText().trim().isEmpty() ? null : Double.parseDouble(txtMax.getText().trim()));
                
                // Added price, description, image URL
                t.setPrice(txtPrice.getText().trim().isEmpty() ? 0.0 : Double.parseDouble(txtPrice.getText().trim()));
                t.setDescription(txtDesc.getText().trim());
                t.setImageUrl(txtImage.getText().trim());

                System.out.println("[UI] Calling TestService.addTestCatalog()...");
                if (testService.addTestCatalog(t)) {
                    System.out.println("[UI] Test added successfully.");
                    JOptionPane.showMessageDialog(this, "Test added successfully!");
                    txtName.setText("");
                    txtCode.setText("");
                    txtUnit.setText("");
                    txtMin.setText("");
                    txtMax.setText("");
                    loadTests();
                } else {
                    System.out.println("[UI] TestService.addTestCatalog() returned false.");
                    JOptionPane.showMessageDialog(this, "Failed to add test. Check console for SQL errors.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                System.out.println("[UI] NumberFormatException: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, "Please enter valid numeric values for ranges.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                System.out.println("[UI] IllegalArgumentException: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                System.out.println("[UI] Unexpected Exception: " + ex.getMessage());
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            System.out.println("[UI] Add Test dialog canceled");
        }
    }

    private void deleteSelectedTest() {
        int selectedRow = testTable.getSelectedRow();
        if (selectedRow >= 0) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this test?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (testService.deleteTestCatalog(id)) {
                    JOptionPane.showMessageDialog(this, "Test deleted.");
                    loadTests();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete test.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a test to delete.", "Information", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
