package com.carboncalc.ui;

import com.carboncalc.exceptions.InvalidInputException;
import com.carboncalc.interfaces.CalculationListener;
import com.carboncalc.model.CarbonFootprintResult;
import com.carboncalc.model.CarbonFootprintResult.CategoryBreakdown;
import com.carboncalc.model.DietEmission;
import com.carboncalc.model.EmissionSource;
import com.carboncalc.model.HomeEnergyEmission;
import com.carboncalc.model.LifestyleEmission;
import com.carboncalc.model.TransportEmission;
import com.carboncalc.service.FootprintCalculatorService;
import com.carboncalc.threads.CalculationThread;
import com.carboncalc.threads.EcoTipThread;
import com.carboncalc.threads.ReportExportTask;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Main Swing GUI Frame for the Carbon Footprint Calculator.
 * Implements {@link ActionListener}, {@link CalculationListener}, and {@link ReportExportTask.ExportCallback}.
 */
public final class CarbonCalculatorFrame extends JFrame
        implements ActionListener, CalculationListener, ReportExportTask.ExportCallback {

    private static final long serialVersionUID = 1L;

    private static final Color PRIMARY_GREEN = new Color(34, 108, 79);
    private static final Color ACCENT_GREEN = new Color(46, 139, 87);
    private static final Color BG_LIGHT = new Color(242, 246, 244);
    private static final Color CARD_BORDER = new Color(210, 222, 216);
    private static final Color TEXT_DARK = new Color(33, 47, 61);

    // Transport Inputs
    private JTextField txtCarKm;
    private JComboBox<String> cmbFuelType;
    private JTextField txtTransitKm;
    private JTextField txtShortFlights;
    private JTextField txtLongFlights;

    // Home Energy Inputs
    private JTextField txtElectricityKwh;
    private JTextField txtLpgCylinders;
    private JTextField txtNaturalGasM3;
    private JTextField txtRenewablePercent;
    private JTextField txtHouseholdMembers;

    // Diet Inputs
    private JComboBox<String> cmbDietType;
    private JTextField txtLocalFoodPercent;
    private JTextField txtFoodWastePercent;

    // Lifestyle Inputs
    private JTextField txtShoppingSpend;
    private JTextField txtDigitalHours;
    private JTextField txtRecyclingPercent;

    // Action Buttons
    private JButton btnCalculate;
    private JButton btnSample;
    private JButton btnReset;
    private JButton btnExport;

    // Output Components
    private JLabel lblMonthlyVal;
    private JLabel lblAnnualVal;
    private JLabel lblImpactVal;
    private JLabel lblTreesVal;
    private ChartPanel chartPanel;
    private DefaultTableModel tableModel;
    private JTextArea txtRecommendations;

    // Status & Thread Indicators
    private JLabel lblEcoTip;
    private JLabel lblThreadStatus;
    private JProgressBar progressBar;

    // Services & State
    private final transient FootprintCalculatorService calculatorService;
    private transient CarbonFootprintResult latestResult;
    private transient EcoTipThread ecoTipThread;
    private transient CalculationThread activeCalcThread;

    public CarbonCalculatorFrame() {
        super("EcoPulse - Java Carbon Footprint Calculator");
        this.calculatorService = new FootprintCalculatorService("1.0");
        initializeWindow();
        buildLayout();
        loadSampleValues();
        startBackgroundTipThread();
    }

    private void initializeWindow() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(1020, 700));
        setLocationRelativeTo(null);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (ecoTipThread != null) {
                    ecoTipThread.stopTicker();
                }
                if (activeCalcThread != null && activeCalcThread.isAlive()) {
                    activeCalcThread.interrupt();
                }
                dispose();
                System.exit(0);
            }
        });
    }

    private void buildLayout() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_LIGHT);
        setContentPane(root);

        root.add(createHeaderPanel(), BorderLayout.NORTH);
        root.add(createMainSplitPane(), BorderLayout.CENTER);
        root.add(createStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(16, 8));
        header.setBackground(PRIMARY_GREEN);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("EcoPulse Carbon Footprint Calculator");
        title.setFont(new Font("SansSerif", Font.BOLD, 21));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Pure Java OOP Mini-Project | Estimate monthly & annual CO2e across 4 life categories");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(214, 237, 226));

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subtitle);

        JPanel buttonBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        buttonBar.setOpaque(false);

        btnSample = createStyledButton("Load Sample", new Color(255, 255, 255), PRIMARY_GREEN);
        btnReset = createStyledButton("Reset", new Color(230, 238, 234), TEXT_DARK);
        btnExport = createStyledButton("Export Report", new Color(230, 238, 234), TEXT_DARK);
        btnExport.setEnabled(false);
        btnCalculate = createStyledButton("Calculate Footprint", new Color(243, 156, 18), TEXT_DARK);
        btnCalculate.setFont(new Font("SansSerif", Font.BOLD, 13));

        buttonBar.add(btnSample);
        buttonBar.add(btnReset);
        buttonBar.add(btnExport);
        buttonBar.add(btnCalculate);

        header.add(titleBox, BorderLayout.WEST);
        header.add(buttonBar, BorderLayout.EAST);
        return header;
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(this);
        return btn;
    }

    private JSplitPane createMainSplitPane() {
        JPanel inputContainer = new JPanel();
        inputContainer.setLayout(new BoxLayout(inputContainer, BoxLayout.Y_AXIS));
        inputContainer.setBackground(BG_LIGHT);
        inputContainer.setBorder(new EmptyBorder(12, 12, 12, 12));

        inputContainer.add(createTransportCard());
        inputContainer.add(Box.createVerticalStrut(10));
        inputContainer.add(createHomeEnergyCard());
        inputContainer.add(Box.createVerticalStrut(10));
        inputContainer.add(createDietCard());
        inputContainer.add(Box.createVerticalStrut(10));
        inputContainer.add(createLifestyleCard());
        inputContainer.add(Box.createVerticalGlue());

        JScrollPane leftScroll = new JScrollPane(inputContainer);
        leftScroll.setBorder(null);
        leftScroll.getVerticalScrollBar().setUnitIncrement(16);
        leftScroll.setMinimumSize(new Dimension(410, 400));

        JPanel rightPanel = createResultsPanel();

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftScroll, rightPanel);
        splitPane.setDividerLocation(445);
        splitPane.setResizeWeight(0.36);
        splitPane.setBorder(null);
        return splitPane;
    }

    private JPanel createCardPanel(String title) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        TitledBorder titled = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                " " + title + " ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 13),
                PRIMARY_GREEN
        );
        card.setBorder(BorderFactory.createCompoundBorder(titled, new EmptyBorder(8, 10, 10, 10)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        return card;
    }

    private void addFormRow(JPanel panel, int row, String labelText, java.awt.Component inputComp) {
        GridBagConstraints gbcLabel = new GridBagConstraints();
        gbcLabel.gridx = 0;
        gbcLabel.gridy = row;
        gbcLabel.weightx = 0.55;
        gbcLabel.anchor = GridBagConstraints.WEST;
        gbcLabel.insets = new Insets(4, 2, 4, 8);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(TEXT_DARK);
        panel.add(label, gbcLabel);

        GridBagConstraints gbcInput = new GridBagConstraints();
        gbcInput.gridx = 1;
        gbcInput.gridy = row;
        gbcInput.weightx = 0.45;
        gbcInput.fill = GridBagConstraints.HORIZONTAL;
        gbcInput.insets = new Insets(4, 2, 4, 2);

        inputComp.setFont(new Font("SansSerif", Font.PLAIN, 12));
        panel.add(inputComp, gbcInput);
    }

    private JPanel createTransportCard() {
        JPanel card = createCardPanel("1. Transportation");
        txtCarKm = new JTextField(10);
        cmbFuelType = new JComboBox<String>(new String[]{
            TransportEmission.FUEL_PETROL,
            TransportEmission.FUEL_DIESEL,
            TransportEmission.FUEL_HYBRID,
            TransportEmission.FUEL_ELECTRIC
        });
        txtTransitKm = new JTextField(10);
        txtShortFlights = new JTextField(10);
        txtLongFlights = new JTextField(10);

        addFormRow(card, 0, "Car Travel (km / month):", txtCarKm);
        addFormRow(card, 1, "Vehicle Fuel Type:", cmbFuelType);
        addFormRow(card, 2, "Public Transit (km / month):", txtTransitKm);
        addFormRow(card, 3, "Short Flights (<3h) / year:", txtShortFlights);
        addFormRow(card, 4, "Long Flights (>3h) / year:", txtLongFlights);
        return card;
    }

    private JPanel createHomeEnergyCard() {
        JPanel card = createCardPanel("2. Home Energy");
        txtElectricityKwh = new JTextField(10);
        txtLpgCylinders = new JTextField(10);
        txtNaturalGasM3 = new JTextField(10);
        txtRenewablePercent = new JTextField(10);
        txtHouseholdMembers = new JTextField(10);

        addFormRow(card, 0, "Electricity Usage (kWh / month):", txtElectricityKwh);
        addFormRow(card, 1, "LPG Cylinders / month:", txtLpgCylinders);
        addFormRow(card, 2, "Natural Gas (m3 / month):", txtNaturalGasM3);
        addFormRow(card, 3, "Renewable Power Share (0-100%):", txtRenewablePercent);
        addFormRow(card, 4, "People in Household:", txtHouseholdMembers);
        return card;
    }

    private JPanel createDietCard() {
        JPanel card = createCardPanel("3. Diet & Food");
        cmbDietType = new JComboBox<String>(new String[]{
            DietEmission.DIET_VEGAN,
            DietEmission.DIET_VEGETARIAN,
            DietEmission.DIET_BALANCED,
            DietEmission.DIET_MEAT_HEAVY
        });
        txtLocalFoodPercent = new JTextField(10);
        txtFoodWastePercent = new JTextField(10);

        addFormRow(card, 0, "Dietary Pattern:", cmbDietType);
        addFormRow(card, 1, "Local/Seasonal Food (0-100%):", txtLocalFoodPercent);
        addFormRow(card, 2, "Estimated Food Waste (0-100%):", txtFoodWastePercent);
        return card;
    }

    private JPanel createLifestyleCard() {
        JPanel card = createCardPanel("4. Lifestyle & Waste");
        txtShoppingSpend = new JTextField(10);
        txtDigitalHours = new JTextField(10);
        txtRecyclingPercent = new JTextField(10);

        addFormRow(card, 0, "Goods/Shopping Spend (/month):", txtShoppingSpend);
        addFormRow(card, 1, "Digital/Streaming (hrs / day):", txtDigitalHours);
        addFormRow(card, 2, "Waste Recycled (0-100%):", txtRecyclingPercent);
        return card;
    }

    private JPanel createResultsPanel() {
        JPanel right = new JPanel(new BorderLayout(10, 10));
        right.setBackground(BG_LIGHT);
        right.setBorder(new EmptyBorder(12, 6, 12, 12));

        // Top KPI Row
        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 10, 0));
        kpiRow.setOpaque(false);

        lblMonthlyVal = createKpiValueLabel("-- kg");
        lblAnnualVal = createKpiValueLabel("-- tonnes");
        lblImpactVal = createKpiValueLabel("Pending");
        lblTreesVal = createKpiValueLabel("-- trees");

        kpiRow.add(createKpiCard("Monthly CO2e", lblMonthlyVal, PRIMARY_GREEN));
        kpiRow.add(createKpiCard("Annual CO2e", lblAnnualVal, new Color(41, 128, 185)));
        kpiRow.add(createKpiCard("Impact Level", lblImpactVal, new Color(211, 84, 0)));
        kpiRow.add(createKpiCard("Offset Needed", lblTreesVal, ACCENT_GREEN));

        // Center Chart + Table
        JPanel centerStack = new JPanel(new BorderLayout(10, 10));
        centerStack.setOpaque(false);

        chartPanel = new ChartPanel();
        chartPanel.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1, true));
        centerStack.add(chartPanel, BorderLayout.NORTH);

        String[] columns = {"Category", "Monthly (kg CO2e)", "Annual (kg CO2e)", "Share (%)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable breakdownTable = new JTable(tableModel);
        breakdownTable.setRowHeight(25);
        breakdownTable.setFont(new Font("SansSerif", Font.PLAIN, 12));
        breakdownTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        breakdownTable.getTableHeader().setBackground(new Color(230, 238, 234));

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        breakdownTable.getColumnModel().getColumn(1).setCellRenderer(rightRenderer);
        breakdownTable.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        breakdownTable.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);

        JScrollPane tableScroll = new JScrollPane(breakdownTable);
        tableScroll.setPreferredSize(new Dimension(520, 135));
        tableScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                " Category Breakdown ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), PRIMARY_GREEN));
        centerStack.add(tableScroll, BorderLayout.CENTER);

        // Bottom Recommendations Box
        txtRecommendations = new JTextArea(5, 40);
        txtRecommendations.setEditable(false);
        txtRecommendations.setLineWrap(true);
        txtRecommendations.setWrapStyleWord(true);
        txtRecommendations.setFont(new Font("SansSerif", Font.PLAIN, 12));
        txtRecommendations.setText("Click 'Calculate Footprint' to receive tailored reduction recommendations.");

        JScrollPane recScroll = new JScrollPane(txtRecommendations);
        recScroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                " Personalized Action Recommendations ",
                TitledBorder.LEFT, TitledBorder.TOP,
                new Font("SansSerif", Font.BOLD, 12), PRIMARY_GREEN));
        recScroll.setPreferredSize(new Dimension(520, 130));

        right.add(kpiRow, BorderLayout.NORTH);
        right.add(centerStack, BorderLayout.CENTER);
        right.add(recScroll, BorderLayout.SOUTH);
        return right;
    }

    private JLabel createKpiValueLabel(String initial) {
        JLabel lbl = new JLabel(initial);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    private JPanel createKpiCard(String caption, JLabel valueLabel, Color accentBar) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 1, 1, 1, accentBar),
                new EmptyBorder(8, 10, 8, 10)
        ));

        JLabel lblCap = new JLabel(caption);
        lblCap.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblCap.setForeground(new Color(100, 115, 125));

        card.add(lblCap, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createStatusBar() {
        JPanel status = new JPanel(new BorderLayout(12, 4));
        status.setBackground(new Color(230, 236, 233));
        status.setBorder(new EmptyBorder(6, 14, 6, 14));

        lblEcoTip = new JLabel("Loading eco tip...");
        lblEcoTip.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblEcoTip.setForeground(PRIMARY_GREEN);

        JPanel rightProgress = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightProgress.setOpaque(false);

        lblThreadStatus = new JLabel("Ready");
        lblThreadStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblThreadStatus.setForeground(TEXT_DARK);

        progressBar = new JProgressBar(0, 100);
        progressBar.setPreferredSize(new Dimension(150, 16));
        progressBar.setStringPainted(true);
        progressBar.setValue(0);

        rightProgress.add(lblThreadStatus);
        rightProgress.add(progressBar);

        status.add(lblEcoTip, BorderLayout.WEST);
        status.add(rightProgress, BorderLayout.EAST);
        return status;
    }

    private void startBackgroundTipThread() {
        ecoTipThread = new EcoTipThread(lblEcoTip);
        ecoTipThread.start();
    }

    private void loadSampleValues() {
        txtCarKm.setText("450");
        cmbFuelType.setSelectedItem(TransportEmission.FUEL_PETROL);
        txtTransitKm.setText("120");
        txtShortFlights.setText("2");
        txtLongFlights.setText("0");

        txtElectricityKwh.setText("260");
        txtLpgCylinders.setText("1");
        txtNaturalGasM3.setText("15");
        txtRenewablePercent.setText("15");
        txtHouseholdMembers.setText("3");

        cmbDietType.setSelectedItem(DietEmission.DIET_BALANCED);
        txtLocalFoodPercent.setText("35");
        txtFoodWastePercent.setText("10");

        txtShoppingSpend.setText("180");
        txtDigitalHours.setText("4.5");
        txtRecyclingPercent.setText("45");
    }

    private void resetAllFields() {
        txtCarKm.setText("0");
        cmbFuelType.setSelectedIndex(0);
        txtTransitKm.setText("0");
        txtShortFlights.setText("0");
        txtLongFlights.setText("0");

        txtElectricityKwh.setText("0");
        txtLpgCylinders.setText("0");
        txtNaturalGasM3.setText("0");
        txtRenewablePercent.setText("0");
        txtHouseholdMembers.setText("1");

        cmbDietType.setSelectedIndex(1);
        txtLocalFoodPercent.setText("0");
        txtFoodWastePercent.setText("0");

        txtShoppingSpend.setText("0");
        txtDigitalHours.setText("0");
        txtRecyclingPercent.setText("0");

        latestResult = null;
        btnExport.setEnabled(false);
        lblMonthlyVal.setText("-- kg");
        lblAnnualVal.setText("-- tonnes");
        lblImpactVal.setText("Pending");
        lblTreesVal.setText("-- trees");
        tableModel.setRowCount(0);
        chartPanel.setResult(null);
        txtRecommendations.setText("Fields reset. Enter values and click 'Calculate Footprint'.");
        progressBar.setValue(0);
        lblThreadStatus.setText("Ready");
    }

    private List<EmissionSource> buildEmissionSourcesFromInputs() throws InvalidInputException {
        double carKm = FootprintCalculatorService.parseDoubleField("Car Travel (km)", txtCarKm.getText());
        String fuel = (String) cmbFuelType.getSelectedItem();
        double transitKm = FootprintCalculatorService.parseDoubleField("Public Transit (km)", txtTransitKm.getText());
        int shortFlights = FootprintCalculatorService.parseIntField("Short Flights / year", txtShortFlights.getText());
        int longFlights = FootprintCalculatorService.parseIntField("Long Flights / year", txtLongFlights.getText());
        TransportEmission transport = new TransportEmission(carKm, fuel, transitKm, shortFlights, longFlights);

        double kwh = FootprintCalculatorService.parseDoubleField("Electricity (kWh)", txtElectricityKwh.getText());
        double lpg = FootprintCalculatorService.parseDoubleField("LPG Cylinders", txtLpgCylinders.getText());
        double gasM3 = FootprintCalculatorService.parseDoubleField("Natural Gas (m3)", txtNaturalGasM3.getText());
        double renewablePct = FootprintCalculatorService.parseDoubleField("Renewable Share (%)", txtRenewablePercent.getText());
        int household = FootprintCalculatorService.parseIntField("Household Members", txtHouseholdMembers.getText());
        HomeEnergyEmission homeEnergy = new HomeEnergyEmission(kwh, lpg, gasM3, renewablePct, household);

        String dietType = (String) cmbDietType.getSelectedItem();
        double localPct = FootprintCalculatorService.parseDoubleField("Local Food (%)", txtLocalFoodPercent.getText());
        double wastePct = FootprintCalculatorService.parseDoubleField("Food Waste (%)", txtFoodWastePercent.getText());
        DietEmission diet = new DietEmission(dietType, localPct, wastePct);

        double shopping = FootprintCalculatorService.parseDoubleField("Shopping Spend", txtShoppingSpend.getText());
        double digitalHrs = FootprintCalculatorService.parseDoubleField("Digital Hours / day", txtDigitalHours.getText());
        double recyclePct = FootprintCalculatorService.parseDoubleField("Recycling Rate (%)", txtRecyclingPercent.getText());
        LifestyleEmission lifestyle = new LifestyleEmission(shopping, digitalHrs, recyclePct);

        List<EmissionSource> sources = new ArrayList<EmissionSource>();
        sources.add(transport);
        sources.add(homeEnergy);
        sources.add(diet);
        sources.add(lifestyle);
        return sources;
    }

    private void triggerCalculation() {
        try {
            List<EmissionSource> sources = buildEmissionSourcesFromInputs();
            btnCalculate.setEnabled(false);
            progressBar.setValue(0);
            lblThreadStatus.setText("Starting calculation thread...");

            activeCalcThread = new CalculationThread(sources, this);
            activeCalcThread.start();
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void triggerReportExport() {
        if (latestResult == null) {
            JOptionPane.showMessageDialog(this,
                    "Please calculate a footprint before exporting a report.",
                    "No Data",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Carbon Footprint Report");
        chooser.setSelectedFile(new File("carbon_footprint_report.txt"));
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));

        int choice = chooser.showSaveDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".txt")) {
                target = new File(target.getAbsolutePath() + ".txt");
            }
            lblThreadStatus.setText("Exporting report...");
            ReportExportTask exportTask = new ReportExportTask(target, latestResult, calculatorService, this);
            Thread exportThread = new Thread(exportTask, "Report-Export-Worker");
            exportThread.setDaemon(true);
            exportThread.start();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == btnCalculate) {
            triggerCalculation();
        } else if (src == btnSample) {
            loadSampleValues();
        } else if (src == btnReset) {
            resetAllFields();
        } else if (src == btnExport) {
            triggerReportExport();
        }
    }

    @Override
    public void onProgressUpdate(int percentComplete, String statusMessage) {
        progressBar.setValue(percentComplete);
        lblThreadStatus.setText(statusMessage);
    }

    @Override
    public void onCalculationComplete(CarbonFootprintResult result) {
        this.latestResult = result;
        btnCalculate.setEnabled(true);
        btnExport.setEnabled(true);

        lblMonthlyVal.setText(String.format("%.1f kg CO2e", result.getTotalMonthlyKg()));
        lblAnnualVal.setText(String.format("%.2f tonnes", result.getTotalAnnualTonnes()));
        lblImpactVal.setText(result.getImpactRating());
        lblTreesVal.setText(result.getTreesNeededToOffset() + " trees/yr");

        chartPanel.setResult(result);

        tableModel.setRowCount(0);
        StringBuilder recBuilder = new StringBuilder();
        List<CategoryBreakdown> items = result.getBreakdowns();
        for (int i = 0; i < items.size(); i++) {
            CategoryBreakdown item = items.get(i);
            tableModel.addRow(new Object[]{
                item.getCategoryName(),
                String.format("%.2f", item.getMonthlyKg()),
                String.format("%.2f", item.getAnnualKg()),
                String.format("%.1f%%", item.getPercentageShare())
            });
            recBuilder.append("- [").append(item.getCategoryName()).append("] ")
                    .append(item.getRecommendation()).append("\n");
        }
        txtRecommendations.setText(recBuilder.toString().trim());
        txtRecommendations.setCaretPosition(0);
    }

    @Override
    public void onCalculationError(String errorMessage) {
        btnCalculate.setEnabled(true);
        progressBar.setValue(0);
        lblThreadStatus.setText("Validation failed.");
        JOptionPane.showMessageDialog(this, errorMessage, "Calculation Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void onExportSuccess(File file) {
        lblThreadStatus.setText("Report saved: " + file.getName());
        JOptionPane.showMessageDialog(this,
                "Report exported successfully to:\n" + file.getAbsolutePath(),
                "Export Complete",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void onExportFailure(String errorMessage) {
        lblThreadStatus.setText("Export failed.");
        JOptionPane.showMessageDialog(this, errorMessage, "Export Error", JOptionPane.ERROR_MESSAGE);
    }
}
