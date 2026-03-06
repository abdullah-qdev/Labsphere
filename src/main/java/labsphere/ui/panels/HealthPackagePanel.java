package labsphere.ui.panels;

import labsphere.model.HealthPackage;
import labsphere.model.TestCatalog;
import labsphere.service.HealthPackageService;
import labsphere.service.TestService;
import labsphere.ui.theme.UIHelper;
import labsphere.ui.theme.ThemeManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class HealthPackagePanel extends JPanel {

    private HealthPackageService hpService;
    private TestService testService;
    
    private JTable hpTable;
    private DefaultTableModel tableModel;
    
    public HealthPackagePanel() {
        hpService = new HealthPackageService();
        testService = new TestService();
        
        setLayout(new BorderLayout(10, 10));
        UIHelper.addStandardPadding(this);
        
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        controlPanel.setOpaque(false);
        JButton btnAdd = new JButton("Create Package");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnDelete = new JButton("Delete Package");
        
        UIHelper.makePrimaryButton(btnAdd);
        UIHelper.makeSecondaryButton(btnRefresh);
        UIHelper.makeDangerButton(btnDelete);
        
        controlPanel.add(btnAdd);
        controlPanel.add(btnRefresh);
        controlPanel.add(btnDelete);
        add(controlPanel, BorderLayout.NORTH);
        
        String[] columns = {"ID", "Package Name", "Description", "Price ($)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        hpTable = new JTable(tableModel);
        hpTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        hpTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(hpTable);
        add(scrollPane, BorderLayout.CENTER);
        
        btnAdd.addActionListener(e -> showCreatePackageDialog());
        btnRefresh.addActionListener(e -> loadPackages());
        btnDelete.addActionListener(e -> deleteSelectedPackage());
        
        // Double click to view tests
        hpTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && hpTable.getSelectedRow() != -1) {
                    showPackageTestsDialog((int) tableModel.getValueAt(hpTable.getSelectedRow(), 0));
                }
            }
        });
        
        loadPackages();
    }
    
    private void loadPackages() {
        System.out.println("[UI] refreshTable() called for HealthPackagePanel");
        SwingWorker<List<HealthPackage>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<HealthPackage> doInBackground() throws Exception {
                return hpService.getAllHealthPackages();
            }

            @Override
            protected void done() {
                try {
                    List<HealthPackage> packages = get();
                    tableModel.setRowCount(0);
                    for (HealthPackage hp : packages) {
                        tableModel.addRow(new Object[]{
                                hp.getId(), hp.getPackageName(), hp.getDescription(), hp.getPrice()
                        });
                    }
                } catch (Exception ex) {
                    System.err.println("[UI] Error refreshing health package table: " + ex.getMessage());
                    JOptionPane.showMessageDialog(HealthPackagePanel.this, "Error loading packages: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }
    
    private void showCreatePackageDialog() {
        JTextField txtName = new JTextField(15);
        JTextField txtDesc = new JTextField(20);
        JTextField txtPrice = new JTextField(10);
        
        List<TestCatalog> allTests = testService.getAllTestCatalogs();
        JPanel checkboxPanel = new JPanel();
        checkboxPanel.setLayout(new BoxLayout(checkboxPanel, BoxLayout.Y_AXIS));
        checkboxPanel.setBackground(ThemeManager.getCardBackground());
        
        List<JCheckBox> checkBoxes = new ArrayList<>();
        for (TestCatalog t : allTests) {
            JCheckBox cb = new JCheckBox(t.getTestName() + " (" + t.getCategory() + ")");
            cb.putClientProperty("testId", t.getId());
            cb.setOpaque(false);
            cb.setForeground(ThemeManager.getTextColor());
            checkboxPanel.add(cb);
            checkBoxes.add(cb);
        }
        
        JScrollPane listScroller = new JScrollPane(checkboxPanel);
        listScroller.setPreferredSize(new Dimension(300, 200));
        listScroller.getVerticalScrollBar().setUnitIncrement(10);
        
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Package Name:"), gbc);
        gbc.gridx = 1; formPanel.add(txtName, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; formPanel.add(txtDesc, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Price ($):"), gbc);
        gbc.gridx = 1; formPanel.add(txtPrice, gbc);
        
        panel.add(formPanel, BorderLayout.NORTH);
        
        JPanel listPanel = new JPanel(new BorderLayout(5, 5));
        listPanel.setOpaque(false);
        JLabel selectLabel = new JLabel("Select Tests to Include:");
        selectLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        listPanel.add(selectLabel, BorderLayout.NORTH);
        listPanel.add(listScroller, BorderLayout.CENTER);
        
        panel.add(listPanel, BorderLayout.CENTER);

        int result = JOptionPane.showConfirmDialog(this, panel, "Create Multi-test Package", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            try {
                HealthPackage hp = new HealthPackage();
                hp.setPackageName(txtName.getText().trim());
                hp.setDescription(txtDesc.getText().trim());
                
                String priceStr = txtPrice.getText().trim();
                hp.setPrice(priceStr.isEmpty() ? 0.0 : Double.parseDouble(priceStr));
                
                List<Integer> selectedTestIds = new ArrayList<>();
                for (JCheckBox cb : checkBoxes) {
                    if (cb.isSelected()) {
                        selectedTestIds.add((Integer) cb.getClientProperty("testId"));
                    }
                }
                
                if (hpService.addHealthPackage(hp, selectedTestIds)) {
                    JOptionPane.showMessageDialog(this, "Health Package created successfully!");
                    loadPackages();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create package.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid price format.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "An unexpected error occurred: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showPackageTestsDialog(int packageId) {
        List<TestCatalog> tests = hpService.getTestsForPackage(packageId);
        StringBuilder sb = new StringBuilder("Tests in this Package:\n\n");
        for (TestCatalog t : tests) {
            sb.append("- ").append(t.getTestName()).append(" (").append(t.getCategory()).append(")\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Package Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedPackage() {
        int selectedRow = hpTable.getSelectedRow();
        if (selectedRow >= 0) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this Health Package?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (hpService.deleteHealthPackage(id)) {
                    JOptionPane.showMessageDialog(this, "Package deleted.");
                    loadPackages();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to delete package.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a package to delete.", "Information", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
