import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainWindow extends JFrame {

    Color[] colors = {
        new Color(70,  130, 180),
        new Color(60,  179, 113),
        new Color(210, 105,  30),
        new Color(147, 112, 219),
        new Color(220,  20,  60),
        new Color(32,  178, 170),
        new Color(255, 140,   0),
        new Color(105, 105, 105)
    };

    JPanel              processRowsPanel;
    List<JTextField[]>  rows = new ArrayList<>();  // [pid, at, bt, priority]

    
    GanttPanel ganttSJF_NP;    // SJF Non-Preemptive
    GanttPanel ganttSJF_P;     // SJF Preemptive (SRTF)
    GanttPanel ganttPR_P;      // Priority Preemptive
    GanttPanel ganttPR_NP;     // Priority Non-Preemptive


    DefaultTableModel sjfNPModel, sjfPModel, prPModel, prNPModel;
    JTable            sjfNPTable, sjfPTable, prPTable, prNPTable;

    
    JTextArea queueArea;
    JTextArea comparisonArea;
    JTextArea conclusionArea;

    JLabel statusBar;

  
    public MainWindow() {
        setTitle("CPU Scheduling: SJF & Priority — Non-Preemptive vs Preemptive");
        setSize(1300, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
        setVisible(true);
    }


    void buildUI() {
        setLayout(new BorderLayout());

        JLabel title = new JLabel(
            "CPU Scheduling Simulator — SJF & Priority (Non-Preemptive vs Preemptive)",
            SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 8, 0));
        add(title, BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT, buildInputPanel(), buildOutputPanel());
        split.setDividerLocation(320);
        add(split, BorderLayout.CENTER);

        statusBar = new JLabel("  Ready. Add processes and click Run.");
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setFont(new Font("Arial", Font.PLAIN, 12));
        add(statusBar, BorderLayout.SOUTH);
    }


    JScrollPane buildInputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel ruleNote = new JLabel(
            "<html><b>Priority Rule:</b> Lower number = Higher priority<br>" +
            "(1 = most urgent)<br>" +
            "<b>SJF Preemptive</b> = SRTF (Shortest Remaining Time First)</html>");
        ruleNote.setFont(new Font("Arial", Font.PLAIN, 12));
        ruleNote.setAlignmentX(LEFT_ALIGNMENT);
        ruleNote.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 130, 180), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        panel.add(ruleNote);
        panel.add(Box.createVerticalStrut(12));

        JLabel procLabel = new JLabel("Processes:");
        procLabel.setFont(new Font("Arial", Font.BOLD, 13));
        procLabel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(procLabel);
        panel.add(Box.createVerticalStrut(4));

        JPanel colHeaders = new JPanel(new GridLayout(1, 5, 4, 0));
        colHeaders.setMaximumSize(new Dimension(300, 20));
        colHeaders.setAlignmentX(LEFT_ALIGNMENT);
        colHeaders.add(new JLabel("PID",      SwingConstants.CENTER));
        colHeaders.add(new JLabel("Arrival",  SwingConstants.CENTER));
        colHeaders.add(new JLabel("Burst",    SwingConstants.CENTER));
        colHeaders.add(new JLabel("Priority", SwingConstants.CENTER));
        colHeaders.add(new JLabel("",         SwingConstants.CENTER));
        panel.add(colHeaders);
        panel.add(Box.createVerticalStrut(3));

        processRowsPanel = new JPanel();
        processRowsPanel.setLayout(new BoxLayout(processRowsPanel, BoxLayout.Y_AXIS));
        JScrollPane rowsScroll = new JScrollPane(processRowsPanel);
        rowsScroll.setPreferredSize(new Dimension(300, 200));
        rowsScroll.setMaximumSize(new Dimension(300, 200));
        rowsScroll.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(rowsScroll);
        panel.add(Box.createVerticalStrut(8));

        addRow("P1", "0", "8", "3");
        addRow("P2", "1", "4", "1");
        addRow("P3", "2", "9", "2");

        JButton addBtn = new JButton("+ Add Process");
        addBtn.setAlignmentX(LEFT_ALIGNMENT);
        addBtn.addActionListener(e -> addRow("", "", "", ""));
        panel.add(addBtn);
        panel.add(Box.createVerticalStrut(6));

        JButton runBtn = new JButton("▶  Run Simulation");
        runBtn.setFont(new Font("Arial", Font.BOLD, 13));
        runBtn.setBackground(new Color(70, 130, 180));
        runBtn.setForeground(Color.WHITE);
        runBtn.setOpaque(true);
        runBtn.setAlignmentX(LEFT_ALIGNMENT);
        runBtn.setMaximumSize(new Dimension(220, 32));
        runBtn.addActionListener(e -> runSimulation());
        panel.add(runBtn);
        panel.add(Box.createVerticalStrut(6));

        JButton clearBtn = new JButton("Clear");
        clearBtn.setAlignmentX(LEFT_ALIGNMENT);
        clearBtn.addActionListener(e -> clearAll());
        panel.add(clearBtn);
        panel.add(Box.createVerticalStrut(4));

        JButton resetBtn = new JButton("Reset Input");
        resetBtn.setAlignmentX(LEFT_ALIGNMENT);
        resetBtn.setMaximumSize(new Dimension(220, 28));
        resetBtn.setBackground(new Color(180, 80, 80));
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setOpaque(true);
        resetBtn.addActionListener(e -> resetInput());
        panel.add(resetBtn);
        panel.add(Box.createVerticalStrut(14));

        JLabel scenLabel = new JLabel("Load Scenario:");
        scenLabel.setFont(new Font("Arial", Font.BOLD, 13));
        scenLabel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(scenLabel);
        panel.add(Box.createVerticalStrut(5));

        String[]   scNames   = {
            "Scenario A - Basic Mixed",
            "Scenario B - BT vs Priority Conflict",
            "Scenario C - Starvation Case",
            "Scenario D - Validation Demo"
        };
        Runnable[] scActions = {
            this::loadScenarioA, this::loadScenarioB,
            this::loadScenarioC, this::loadScenarioD
        };
        for (int i = 0; i < 4; i++) {
            final Runnable action = scActions[i];
            JButton sb = new JButton(scNames[i]);
            sb.setAlignmentX(LEFT_ALIGNMENT);
            sb.setMaximumSize(new Dimension(300, 28));
            sb.addActionListener(e -> action.run());
            panel.add(sb);
            panel.add(Box.createVerticalStrut(4));
        }

        return new JScrollPane(panel);
    }

    JScrollPane buildOutputPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── Gantt Charts (2×2 grid) 
        JLabel ganttTitle = new JLabel("Gantt Charts");
        ganttTitle.setFont(new Font("Arial", Font.BOLD, 14));
        ganttTitle.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(ganttTitle);
        panel.add(Box.createVerticalStrut(5));

        JPanel ganttGrid = new JPanel(new GridLayout(2, 2, 6, 6));
        ganttGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        ganttGrid.setAlignmentX(LEFT_ALIGNMENT);

        ganttSJF_NP = new GanttPanel();
        ganttGrid.add(titledGantt(ganttSJF_NP, "SJF — Non-Preemptive"));

        ganttSJF_P = new GanttPanel();
        ganttGrid.add(titledGantt(ganttSJF_P,  "SJF — Preemptive (SRTF)"));

        ganttPR_P = new GanttPanel();
        ganttGrid.add(titledGantt(ganttPR_P,   "Priority — Preemptive"));

        ganttPR_NP = new GanttPanel();
        ganttGrid.add(titledGantt(ganttPR_NP,  "Priority — Non-Preemptive"));

        panel.add(ganttGrid);
        panel.add(Box.createVerticalStrut(10));

      
        JLabel queueTitle = new JLabel("Ready Queue Log (all 4 algorithms)");
        queueTitle.setFont(new Font("Arial", Font.BOLD, 14));
        queueTitle.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(queueTitle);
        panel.add(Box.createVerticalStrut(4));

        queueArea = new JTextArea(5, 60);
        queueArea.setEditable(false);
        queueArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        queueArea.setText("Queue log will appear here...");
        JScrollPane queueScroll = new JScrollPane(queueArea);
        queueScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        queueScroll.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(queueScroll);
        panel.add(Box.createVerticalStrut(10));

        // ── Result Tables (2×2 grid) 
        JLabel tablesTitle = new JLabel("Results Tables");
        tablesTitle.setFont(new Font("Arial", Font.BOLD, 14));
        tablesTitle.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(tablesTitle);
        panel.add(Box.createVerticalStrut(5));

        JPanel tablesGrid = new JPanel(new GridLayout(2, 2, 8, 8));
        tablesGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));
        tablesGrid.setAlignmentX(LEFT_ALIGNMENT);

        String[] cols = {"PID", "AT", "BT", "PR", "CT", "TAT", "WT", "RT"};

        sjfNPModel = new DefaultTableModel(cols, 0);
        sjfNPTable = new JTable(sjfNPModel);
        sjfNPTable.setEnabled(false);
        tablesGrid.add(titledTable(sjfNPTable, "SJF Non-Preemptive Results"));

        sjfPModel = new DefaultTableModel(cols, 0);
        sjfPTable = new JTable(sjfPModel);
        sjfPTable.setEnabled(false);
        tablesGrid.add(titledTable(sjfPTable, "SJF Preemptive (SRTF) Results"));

        prPModel = new DefaultTableModel(cols, 0);
        prPTable = new JTable(prPModel);
        prPTable.setEnabled(false);
        tablesGrid.add(titledTable(prPTable, "Priority Preemptive Results"));

        prNPModel = new DefaultTableModel(cols, 0);
        prNPTable = new JTable(prNPModel);
        prNPTable.setEnabled(false);
        tablesGrid.add(titledTable(prNPTable, "Priority Non-Preemptive Results"));

        panel.add(tablesGrid);
        panel.add(Box.createVerticalStrut(10));

        // ── Comparison Summary 
        JLabel compTitle = new JLabel("Comparison Summary");
        compTitle.setFont(new Font("Arial", Font.BOLD, 14));
        compTitle.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(compTitle);
        panel.add(Box.createVerticalStrut(4));

        comparisonArea = new JTextArea(6, 60);
        comparisonArea.setEditable(false);
        comparisonArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        comparisonArea.setText("Comparison will appear here...");
        JScrollPane compScroll = new JScrollPane(comparisonArea);
        compScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));
        compScroll.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(compScroll);
        panel.add(Box.createVerticalStrut(10));

        // ── Final Conclusion 
        JLabel conclusionTitle = new JLabel("Final Conclusion");
        conclusionTitle.setFont(new Font("Arial", Font.BOLD, 14));
        conclusionTitle.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(conclusionTitle);
        panel.add(Box.createVerticalStrut(4));

        conclusionArea = new JTextArea(8, 60);
        conclusionArea.setEditable(false);
        conclusionArea.setFont(new Font("Arial", Font.PLAIN, 12));
        conclusionArea.setLineWrap(true);
        conclusionArea.setWrapStyleWord(true);
        conclusionArea.setText("Conclusion will appear here...");
        JScrollPane conclusionScroll = new JScrollPane(conclusionArea);
        conclusionScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));
        conclusionScroll.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(conclusionScroll);
        panel.add(Box.createVerticalStrut(10));

        return new JScrollPane(panel);
    }

    // ── Helper: wrap a GanttPanel in a titled border ─────────────────────────
    private JPanel titledGantt(GanttPanel gp, String title) {
        JPanel box = new JPanel(new BorderLayout());
        box.setBorder(BorderFactory.createTitledBorder(title));
        box.add(new JScrollPane(gp), BorderLayout.CENTER);
        return box;
    }

    // ── Helper: wrap a JTable in a titled border ─────────────────────────────
    private JPanel titledTable(JTable table, String title) {
        JPanel box = new JPanel(new BorderLayout());
        box.setBorder(BorderFactory.createTitledBorder(title));
        box.add(new JScrollPane(table));
        return box;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Add / Remove row helpers
    // ════════════════════════════════════════════════════════════════════════
    void addRow(String pid, String at, String bt, String pr) {
        JTextField pidField = new JTextField(pid, 4);
        JTextField atField  = new JTextField(at,  4);
        JTextField btField  = new JTextField(bt,  4);
        JTextField prField  = new JTextField(pr,  4);

        JTextField[] fields = {pidField, atField, btField, prField};

        JPanel row = new JPanel(new GridLayout(1, 5, 4, 0));
        row.setMaximumSize(new Dimension(300, 28));
        row.setAlignmentX(LEFT_ALIGNMENT);
        row.add(pidField); row.add(atField); row.add(btField); row.add(prField);

        JButton removeBtn = new JButton("X");
        removeBtn.setFont(new Font("Arial", Font.PLAIN, 10));
        removeBtn.addActionListener(e -> {
            processRowsPanel.remove(row);
            rows.remove(fields);
            processRowsPanel.revalidate();
            processRowsPanel.repaint();
        });
        row.add(removeBtn);

        rows.add(fields);
        processRowsPanel.add(row);
        processRowsPanel.revalidate();
        processRowsPanel.repaint();
    }

    void resetInput() {
        processRowsPanel.removeAll();
        rows.clear();
        processRowsPanel.revalidate();
        processRowsPanel.repaint();
        addRow("", "", "", "");
        addRow("", "", "", "");
        statusBar.setText("  Input reset. Enter new processes.");
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Run Simulation
    // ════════════════════════════════════════════════════════════════════════
    void runSimulation() {

        if (rows.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please add at least one process.", "No Processes",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Process> processList = new ArrayList<>();
        List<String>  usedPids   = new ArrayList<>();

        for (JTextField[] row : rows) {
            String pid    = row[0].getText().trim();
            String atText = row[1].getText().trim();
            String btText = row[2].getText().trim();
            String prText = row[3].getText().trim();

            if (pid.isEmpty())    { showErr("Process ID cannot be empty.");                    return; }
            if (atText.isEmpty()) { showErr("Arrival Time for " + pid + " cannot be empty.");  return; }
            if (btText.isEmpty()) { showErr("Burst Time for "   + pid + " cannot be empty.");  return; }
            if (prText.isEmpty()) { showErr("Priority for "     + pid + " cannot be empty.");  return; }

            if (usedPids.contains(pid)) { showErr("Duplicate process ID: " + pid); return; }
            usedPids.add(pid);

            int at;
            try { at = Integer.parseInt(atText); }
            catch (NumberFormatException e) { showErr("Arrival Time for " + pid + " must be an integer."); return; }
            if (at < 0) { showErr("Arrival Time for " + pid + " cannot be negative."); return; }

            int bt;
            try { bt = Integer.parseInt(btText); }
            catch (NumberFormatException e) { showErr("Burst Time for " + pid + " must be an integer."); return; }
            if (bt < 1) { showErr("Burst Time for " + pid + " must be at least 1."); return; }

            int pr;
            try { pr = Integer.parseInt(prText); }
            catch (NumberFormatException e) { showErr("Priority for " + pid + " must be an integer."); return; }
            if (pr < 1) { showErr("Priority for " + pid + " must be at least 1 (1 = highest)."); return; }

            processList.add(new Process(pid, at, bt, pr));
        }

        // Assign colours per PID
        List<String> pidColorList  = new ArrayList<>();
        List<Color>  colorAssigned = new ArrayList<>();
        for (int i = 0; i < processList.size(); i++) {
            pidColorList.add(processList.get(i).pid);
            colorAssigned.add(colors[i % colors.length]);
        }

        // Run all four algorithms
        ScenarioRunner runner = new ScenarioRunner();
        runner.run(processList);

        // ── Update Gantt charts ───────────────────────────────────────────────
        ganttSJF_NP.setData(runner.sjfResult.gantt,    pidColorList, colorAssigned);
        ganttSJF_P.setData(runner.sjfResult.ganttP,    pidColorList, colorAssigned);
        ganttPR_P.setData(runner.priorityResult.gantt,  pidColorList, colorAssigned);
        ganttPR_NP.setData(runner.priorityResult.ganttNP, pidColorList, colorAssigned);

        // ── Ready Queue Log ───────────────────────────────────────────────────
        StringBuilder qLog = new StringBuilder();

        qLog.append("=== SJF Non-Preemptive ===\n");
        for (String line : runner.sjfResult.queueLog)  qLog.append(line).append("\n");

        qLog.append("\n=== SJF Preemptive (SRTF) ===\n");
        for (String line : runner.sjfResult.queueLogP) qLog.append(line).append("\n");

        qLog.append("\n=== Priority Preemptive ===\n");
        for (String line : runner.priorityResult.queueLog)  qLog.append(line).append("\n");

        qLog.append("\n=== Priority Non-Preemptive ===\n");
        for (String line : runner.priorityResult.queueLogNP) qLog.append(line).append("\n");

        queueArea.setText(qLog.toString());
        queueArea.setCaretPosition(0);

        // ── Fill tables ───────────────────────────────────────────────────────
        fillTable(sjfNPModel, runner.sjfNPProcs,
                  runner.sjfResult.avgTAT,  runner.sjfResult.avgWT,  runner.sjfResult.avgRT,
                  false);

        fillTableP(sjfPModel, runner.sjfPProcs,
                   runner.sjfResult.avgTATP, runner.sjfResult.avgWTP, runner.sjfResult.avgRTP);

        fillTable(prPModel, runner.prPProcs,
                  runner.priorityResult.avgTAT,  runner.priorityResult.avgWT,  runner.priorityResult.avgRT,
                  false);

        fillTableNP(prNPModel, runner.prNPProcs,
                    runner.priorityResult.avgTATNP, runner.priorityResult.avgWTNP, runner.priorityResult.avgRTNP);

        // ── Comparison ────────────────────────────────────────────────────────
        double sjNP_WT  = runner.sjfResult.avgWT,   sjNP_TAT = runner.sjfResult.avgTAT,   sjNP_RT = runner.sjfResult.avgRT;
        double sjP_WT   = runner.sjfResult.avgWTP,  sjP_TAT  = runner.sjfResult.avgTATP,  sjP_RT  = runner.sjfResult.avgRTP;
        double prP_WT   = runner.priorityResult.avgWT,  prP_TAT  = runner.priorityResult.avgTAT,  prP_RT  = runner.priorityResult.avgRT;
        double prNP_WT  = runner.priorityResult.avgWTNP, prNP_TAT = runner.priorityResult.avgTATNP, prNP_RT = runner.priorityResult.avgRTNP;

        comparisonArea.setText(buildComparison(
            sjNP_WT, sjP_WT, prP_WT, prNP_WT,
            sjNP_TAT, sjP_TAT, prP_TAT, prNP_TAT,
            sjNP_RT,  sjP_RT,  prP_RT,  prNP_RT));

        conclusionArea.setText(buildConclusion(
            sjNP_WT, sjP_WT, prP_WT, prNP_WT,
            sjNP_TAT, sjP_TAT, prP_TAT, prNP_TAT,
            sjNP_RT,  sjP_RT,  prP_RT,  prNP_RT));
        conclusionArea.setCaretPosition(0);

        statusBar.setText("  Done. Processes = " + processList.size()
            + "  |  4 algorithms ran successfully.");
    }

    // ── Fill table from NP SJF results ───────────────────────────────────────
    private void fillTable(DefaultTableModel model, List<Process> procs,
                           double avgTAT, double avgWT, double avgRT, boolean unused) {
        model.setRowCount(0);
        for (Process p : procs)
            model.addRow(new Object[]{
                p.pid, p.arrivalTime, p.burstTime, p.priority,
                p.completionTime, p.turnaroundTime, p.waitingTime, p.responseTime
            });
        model.addRow(new Object[]{"Avg","-","-","-","-",
            fmt(avgTAT), fmt(avgWT), fmt(avgRT)});
    }

    // ── Fill table from SJF Preemptive results (uses *P fields) ─────────────
    private void fillTableP(DefaultTableModel model, List<Process> procs,
                            double avgTAT, double avgWT, double avgRT) {
        model.setRowCount(0);
        for (Process p : procs)
            model.addRow(new Object[]{
                p.pid, p.arrivalTime, p.burstTime, p.priority,
                p.completionTimeP, p.turnaroundTimeP, p.waitingTimeP, p.responseTimeP
            });
        model.addRow(new Object[]{"Avg","-","-","-","-",
            fmt(avgTAT), fmt(avgWT), fmt(avgRT)});
    }

    // ── Fill table from Priority NP results (uses *NP fields) ────────────────
    private void fillTableNP(DefaultTableModel model, List<Process> procs,
                             double avgTAT, double avgWT, double avgRT) {
        model.setRowCount(0);
        for (Process p : procs)
            model.addRow(new Object[]{
                p.pid, p.arrivalTime, p.burstTime, p.priority,
                p.completionTimeNP, p.turnaroundTimeNP, p.waitingTimeNP, p.responseTimeNP
            });
        model.addRow(new Object[]{"Avg","-","-","-","-",
            fmt(avgTAT), fmt(avgWT), fmt(avgRT)});
    }

    private String fmt(double v) { return String.format("%.2f", v); }

    // ── Comparison text ───────────────────────────────────────────────────────
    private String buildComparison(
            double sjNP_WT, double sjP_WT, double prP_WT, double prNP_WT,
            double sjNP_TAT, double sjP_TAT, double prP_TAT, double prNP_TAT,
            double sjNP_RT,  double sjP_RT,  double prP_RT,  double prNP_RT) {

        String hdr = String.format("%-22s  %-8s  %-8s  %-12s  %-14s  %s%n",
            "Metric", "SJF-NP", "SJF-P", "Priority-P", "Priority-NP", "Best");
        String sep = "-".repeat(80) + "\n";

        return hdr + sep
            + metricRow("Avg Waiting Time",    sjNP_WT,  sjP_WT,  prP_WT,  prNP_WT)
            + metricRow("Avg Turnaround Time", sjNP_TAT, sjP_TAT, prP_TAT, prNP_TAT)
            + metricRow("Avg Response Time",   sjNP_RT,  sjP_RT,  prP_RT,  prNP_RT)
            + "\nPriority Rule: lower number = higher priority (1 = most urgent).\n"
            + "SJF-P = SRTF (Shortest Remaining Time First — fully preemptive).";
    }

    private String metricRow(String label, double a, double b, double c, double d) {
        double min = Math.min(Math.min(a, b), Math.min(c, d));
        String winner = (min == a) ? "SJF-NP" : (min == b) ? "SJF-P"
                      : (min == c) ? "Priority-P" : "Priority-NP";
        return String.format("%-22s  %-8s  %-8s  %-12s  %-14s  %s%n",
            label, fmt(a), fmt(b), fmt(c), fmt(d), winner);
    }

    // ── Conclusion text ───────────────────────────────────────────────────────
    private String buildConclusion(
            double sjNP_WT, double sjP_WT, double prP_WT, double prNP_WT,
            double sjNP_TAT, double sjP_TAT, double prP_TAT, double prNP_TAT,
            double sjNP_RT,  double sjP_RT,  double prP_RT,  double prNP_RT) {

        StringBuilder sb = new StringBuilder();
        sb.append("=== Analysis ===\n\n");

        sb.append("Q1. SJF Non-Preemptive — runs the shortest job to completion; no context switch.\n");
        sb.append("    Good for batch systems. Long jobs may wait but no starvation caused by preemption.\n\n");

        sb.append("Q2. SJF Preemptive (SRTF) — preempts when a shorter job arrives.\n");
        sb.append("    Minimises avg WT theoretically, but causes more context switches.\n\n");

        sb.append("Q3. Priority Preemptive — urgent (low-number) jobs jump ahead immediately.\n");
        sb.append("    Can cause starvation for low-priority processes.\n\n");

        sb.append("Q4. Priority Non-Preemptive — picks highest-priority job at scheduling point;\n");
        sb.append("    does not interrupt running job. Less context-switch overhead.\n\n");

        double bestWT  = Math.min(Math.min(sjNP_WT,  sjP_WT),  Math.min(prP_WT,  prNP_WT));
        double bestTAT = Math.min(Math.min(sjNP_TAT, sjP_TAT), Math.min(prP_TAT, prNP_TAT));
        double bestRT  = Math.min(Math.min(sjNP_RT,  sjP_RT),  Math.min(prP_RT,  prNP_RT));

        sb.append("=== Results for this workload ===\n");
        sb.append(String.format("Best avg WT  (%.2f): %s%n", bestWT,  nameOfMin(sjNP_WT, sjP_WT, prP_WT, prNP_WT)));
        sb.append(String.format("Best avg TAT (%.2f): %s%n", bestTAT, nameOfMin(sjNP_TAT, sjP_TAT, prP_TAT, prNP_TAT)));
        sb.append(String.format("Best avg RT  (%.2f): %s%n", bestRT,  nameOfMin(sjNP_RT,  sjP_RT,  prP_RT,  prNP_RT)));

        sb.append("\n=== Trade-offs ===\n");
        sb.append("- Preemptive algorithms: lower WT/TAT but more context switches.\n");
        sb.append("- Non-Preemptive: simpler, fewer switches, predictable execution.\n");
        sb.append("- SJF ignores urgency; Priority ignores burst length.\n");
        sb.append("- Combine both criteria → Multilevel Feedback Queue (advanced).\n");

        return sb.toString();
    }

    private String nameOfMin(double a, double b, double c, double d) {
        double min = Math.min(Math.min(a, b), Math.min(c, d));
        if (min == a) return "SJF Non-Preemptive";
        if (min == b) return "SJF Preemptive (SRTF)";
        if (min == c) return "Priority Preemptive";
        return "Priority Non-Preemptive";
    }

    // ════════════════════════════════════════════════════════════════════════
    //  Clear / Scenarios
    // ════════════════════════════════════════════════════════════════════════
    void clearAll() {
        processRowsPanel.removeAll();
        rows.clear();
        processRowsPanel.revalidate();
        processRowsPanel.repaint();
        ganttSJF_NP.clear(); ganttSJF_P.clear();
        ganttPR_P.clear();   ganttPR_NP.clear();
        sjfNPModel.setRowCount(0); sjfPModel.setRowCount(0);
        prPModel.setRowCount(0);   prNPModel.setRowCount(0);
        queueArea.setText("Queue log will appear here...");
        comparisonArea.setText("Comparison will appear here...");
        conclusionArea.setText("Conclusion will appear here...");
        statusBar.setText("  Cleared.");
        addRow("", "", "", "");
        addRow("", "", "", "");
    }

    private void showErr(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    void loadScenario(String[][] data) {
        processRowsPanel.removeAll();
        rows.clear();
        processRowsPanel.revalidate();
        processRowsPanel.repaint();
        for (String[] d : data) addRow(d[0], d[1], d[2], d[3]);
        statusBar.setText("  Scenario loaded. Click Run Simulation.");
    }

    void loadScenarioA() {
        loadScenario(new String[][]{
            {"P1","0","6","3"}, {"P2","1","4","1"},
            {"P3","2","8","2"}, {"P4","3","3","4"},
            {"P5","4","5","2"}
        });
        statusBar.setText("  Scenario A: Basic mixed workload loaded.");
    }

    void loadScenarioB() {
        loadScenario(new String[][]{
            {"P1","0","2","4"}, {"P2","0","10","1"},
            {"P3","1","3","3"}, {"P4","2","5","2"}
        });
        statusBar.setText("  Scenario B: Burst vs Priority conflict loaded.");
    }

    void loadScenarioC() {
        loadScenario(new String[][]{
            {"P1","0","7","1"}, {"P2","0","3","1"},
            {"P3","0","5","1"}, {"P4","0","9","5"},
            {"P5","1","2","2"}
        });
        statusBar.setText("  Scenario C: Starvation/fairness case loaded.");
    }

    void loadScenarioD() {
        processRowsPanel.removeAll();
        rows.clear();
        processRowsPanel.revalidate();
        processRowsPanel.repaint();
        addRow("P1", "-1", "5",  "2");   // invalid: negative arrival
        addRow("P1",  "0", "0",  "1");   // invalid: duplicate pid + zero burst
        addRow("P2",  "1", "4",  "0");   // invalid: priority 0
        statusBar.setText("  Scenario D: Invalid data. Click Run to see validation.");
    }

    // ════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainWindow());
    }
}
