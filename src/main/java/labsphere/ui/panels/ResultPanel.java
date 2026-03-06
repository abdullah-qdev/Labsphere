package labsphere.ui.panels;

import labsphere.model.Sample;
import labsphere.model.TestResult;
import labsphere.service.ResultService;
import labsphere.service.SampleService;
import labsphere.ui.theme.UIHelper;
import labsphere.ui.components.ResultTableCellRenderer;
import labsphere.service.EmailService;
import labsphere.model.Patient;
import labsphere.model.TestCatalog;
import labsphere.service.TestService;
import labsphere.dao.PatientDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ResultPanel extends JPanel {

    private ResultService resultService;
    private SampleService sampleService;
    private TestService testService;
    private PatientDAO patientDAO;
    
    private JTable resultTable;
    private DefaultTableModel tableModel;

    public ResultPanel() {
        resultService = new ResultService();
        sampleService = new SampleService();
        testService = new TestService();
        patientDAO = new PatientDAO();
        
        setLayout(new BorderLayout(10, 10));
        UIHelper.addStandardPadding(this);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        controlPanel.setOpaque(false);
        JButton btnAdd = new JButton("Enter Result");
        JButton btnRefresh = new JButton("Refresh");
        
        UIHelper.makePrimaryButton(btnAdd);
        UIHelper.makeSecondaryButton(btnRefresh);
        
        controlPanel.add(btnAdd);
        controlPanel.add(btnRefresh);
        add(controlPanel, BorderLayout.NORTH);

        String[] columns = {"Result ID", "Sample ID", "Result Value", "Abnormal?", "Result Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        resultTable = new JTable(tableModel);
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        resultTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Apply custom cell renderer for highlighting abnormal results
        resultTable.setDefaultRenderer(Object.class, new ResultTableCellRenderer());
        
        JScrollPane scrollPane = new JScrollPane(resultTable);
        add(scrollPane, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> showEnterResultDialog());
        btnRefresh.addActionListener(e -> loadResults());

        loadResults();
    }

    private void loadResults() {
        refreshTable();
    }

    private void refreshTable() {
        System.out.println("[UI] refreshTable() called for ResultPanel");
        SwingWorker<List<TestResult>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<TestResult> doInBackground() throws Exception {
                System.out.println("[UI] Fetching all results from DB...");
                return resultService.getAllResults();
            }

            @Override
            protected void done() {
                try {
                    List<TestResult> results = get();
                    System.out.println("[UI] Results fetched successfully, updating JTable on EDT...");
                    tableModel.setRowCount(0);
                    for (TestResult r : results) {
                        tableModel.addRow(new Object[]{
                                r.getId(), r.getSampleId(), r.getResultValue(), r.getAbnormalFlag() ? "YES" : "NO", r.getResultDate()
                        });
                    }
                } catch (Exception ex) {
                    System.err.println("[UI] Error refreshing result table: " + ex.getMessage());
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(ResultPanel.this, "Error loading results: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void showEnterResultDialog() {
        List<Sample> samples;
        try {
            samples = sampleService.getAllSamples();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load samples.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (samples.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No samples available.", "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JComboBox<Sample> cbSamples = new JComboBox<>(samples.toArray(new Sample[0]));
        JTextField txtValue = new JTextField(20);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Select Sample:"), gbc);
        gbc.gridx = 1; panel.add(cbSamples, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Numeric Result Value:"), gbc);
        gbc.gridx = 1; panel.add(txtValue, gbc);

        int confirm = JOptionPane.showConfirmDialog(this, panel, "Enter Test Result", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (confirm == JOptionPane.OK_OPTION) {
            System.out.println("[UI] Enter Test Result dialog confirmed");
            try {
                Sample selectedSample = (Sample) cbSamples.getSelectedItem();
                double val = Double.parseDouble(txtValue.getText().trim());
                
                TestResult r = new TestResult();
                r.setSampleId(selectedSample.getId());
                r.setResultValue(val);

                // Note: the testCatalogId is required by ResultService to calculate abnormal flags
                int testCatalogId = selectedSample.getTestId();
                
                System.out.println("[UI] Calling ResultService.addResult()...");
                if (resultService.addResult(r, testCatalogId)) {
                    System.out.println("[UI] Result saved successfully. Updating sample status indirectly...");
                    // Automatically mark sample as Completed via SampleService
                    selectedSample.setStatus("Completed");
                    sampleService.updateSample(selectedSample);
                    
                    JOptionPane.showMessageDialog(this, "Result saved. If outside expected ranges, it has been flagged abnormal automatically.");
                    
                    // Trigger Email Notification
                    try {
                        Patient p = patientDAO.getById(selectedSample.getPatientId());
                        TestCatalog tc = testService.getTestCatalog(testCatalogId);
                        if (p != null && p.getEmail() != null && !p.getEmail().isEmpty()) {
                            EmailService.sendResultNotification(
                                p.getEmail(), 
                                p.getFullName(), 
                                tc != null ? tc.getTestName() : "Diagnostic Test", 
                                val, 
                                r.getAbnormalFlag()
                            );
                        }
                    } catch (Exception ex) {
                        System.err.println("[UI] Failed to send result email: " + ex.getMessage());
                    }
                    
                    loadResults();
                } else {
                    System.out.println("[UI] ResultService.addResult() returned false.");
                    JOptionPane.showMessageDialog(this, "Failed to save result.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                System.out.println("[UI] NumberFormatException: " + ex.getMessage());
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric result.", "Validation Error", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                System.out.println("[UI] Exception entering result: " + ex.getMessage());
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        } else {
            System.out.println("[UI] Enter Test Result dialog canceled");
        }
    }
}
