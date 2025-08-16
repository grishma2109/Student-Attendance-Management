import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;

public class StyledAttendanceManagementSystem extends JFrame {
    private JTabbedPane tabbedPane;
    private JPanel sectionTab, attendanceTab, overviewTab;
    private JTable attendanceTable;
    private AttendanceTableModel attendanceTableModel;
    private String currentSection = null;
    private String currentSubject = null;
    private HashMap<String, HashMap<String, ArrayList<Student>>> dataMap;

    public StyledAttendanceManagementSystem() {
        setTitle("Attendance Management System");
        setSize(1200, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        tabbedPane = new JTabbedPane();
        dataMap = new HashMap<>();

        // Create Tabs
        sectionTab = createSectionTab();
        attendanceTab = createAttendanceTab();
        overviewTab = createOverviewTab();

        tabbedPane.addTab("Section & Subject", sectionTab);
        tabbedPane.addTab("Attendance", attendanceTab);
        tabbedPane.addTab("Overview", overviewTab);

        add(tabbedPane);
        setVisible(true);
    }

    private JPanel createSectionTab() {
        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(200, 230, 255));

        JLabel sectionLabel = new JLabel("Section:");
        sectionLabel.setBounds(50, 50, 100, 30);
        sectionLabel.setFont(new Font("Arial", Font.BOLD, 16));
        sectionLabel.setForeground(new Color(34, 45, 65));
        panel.add(sectionLabel);

        JTextField sectionField = new JTextField();
        sectionField.setBounds(150, 50, 200, 30);
        sectionField.setFont(new Font("Arial", Font.PLAIN, 14));
        sectionField.setBorder(new LineBorder(new Color(100, 149, 237), 2));
        panel.add(sectionField);

        JLabel subjectLabel = new JLabel("Subject:");
        subjectLabel.setBounds(50, 100, 100, 30);
        subjectLabel.setFont(new Font("Arial", Font.BOLD, 16));
        subjectLabel.setForeground(new Color(34, 45, 65));
        panel.add(subjectLabel);

        JTextField subjectField = new JTextField();
        subjectField.setBounds(150, 100, 200, 30);
        subjectField.setFont(new Font("Arial", Font.PLAIN, 14));
        subjectField.setBorder(new LineBorder(new Color(100, 149, 237), 2));
        panel.add(subjectField);

        JButton addButton = new JButton("Add Section & Subject");
        addButton.setBounds(50, 150, 200, 30);
        addButton.setBackground(new Color(34, 139, 34));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(addButton);

        addButton.addActionListener(e -> {
            String section = sectionField.getText().trim();
            String subject = subjectField.getText().trim();

            if (section.isEmpty() || subject.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Section and Subject cannot be empty.");
                return;
            }

            dataMap.putIfAbsent(section, new HashMap<>());
            dataMap.get(section).putIfAbsent(subject, new ArrayList<>());

            currentSection = section;
            currentSubject = subject;

            String studentCountStr = JOptionPane.showInputDialog(this, "Enter number of students for this section:");
            int studentCount;
            try {
                studentCount = Integer.parseInt(studentCountStr);
                if (studentCount <= 0) {
                    JOptionPane.showMessageDialog(this, "Enter a valid number of students!");
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid number format!");
                return;
            }

            ArrayList<Student> students = dataMap.get(section).get(subject);
            for (int i = 0; i < studentCount; i++) {
                String usn = JOptionPane.showInputDialog(this, "Enter USN for Student " + (i + 1) + ":");
                String name = JOptionPane.showInputDialog(this, "Enter Name for Student " + (i + 1) + ":");
                if (usn != null && name != null && !usn.trim().isEmpty() && !name.trim().isEmpty()) {
                    students.add(new Student(usn, name));
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid input for student. Skipping.");
                }
            }

            attendanceTableModel.setStudents(students);
            tabbedPane.setSelectedIndex(1);
        });

        return panel;
    }

    private JPanel createAttendanceTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 255, 240));

        JLabel titleLabel = new JLabel("Attendance Sheet", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(34, 139, 34));
        panel.add(titleLabel, BorderLayout.NORTH);

        attendanceTableModel = new AttendanceTableModel();
        attendanceTable = new JTable(attendanceTableModel);

        attendanceTable.getTableHeader().setBackground(new Color(50, 205, 50));
        attendanceTable.getTableHeader().setForeground(Color.WHITE);
        attendanceTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16));

        JScrollPane scrollPane = new JScrollPane(attendanceTable);

        JPanel topPanel = new JPanel(new FlowLayout());
        JButton addDateButton = new JButton("Add Date");

        addDateButton.setBackground(new Color(34, 139, 34));
        addDateButton.setForeground(Color.WHITE);
        addDateButton.setFont(new Font("Arial", Font.BOLD, 14));

        addDateButton.addActionListener(e -> {
            String date = JOptionPane.showInputDialog(this, "Enter Date (YYYY-MM-DD):");

            if (date != null && !date.trim().isEmpty()) {
                attendanceTableModel.addDate(date);
            }
        });

        topPanel.add(addDateButton);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createOverviewTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(255, 240, 240));

        JLabel overviewLabel = new JLabel("Attendance Overview", JLabel.CENTER);
        overviewLabel.setFont(new Font("Arial", Font.BOLD, 24));
        overviewLabel.setForeground(new Color(255, 69, 0));
        panel.add(overviewLabel, BorderLayout.NORTH);

        JTextArea overviewArea = new JTextArea();
        overviewArea.setFont(new Font("Arial", Font.PLAIN, 16));
        overviewArea.setForeground(Color.BLACK);
        overviewArea.setBackground(new Color(255, 250, 250));
        overviewArea.setMargin(new Insets(10, 10, 10, 10));
        overviewArea.setEditable(false);

        JButton calculateButton = new JButton("Show Overview");
        calculateButton.setBackground(new Color(255, 69, 0));
        calculateButton.setForeground(Color.WHITE);
        calculateButton.setFont(new Font("Arial", Font.BOLD, 14));

        calculateButton.addActionListener(e -> {
            StringBuilder overviewText = new StringBuilder();
            for (String section : dataMap.keySet()) {
                overviewText.append("Section: ").append(section).append("\n");
                for (String subject : dataMap.get(section).keySet()) {
                    overviewText.append("  Subject: ").append(subject).append("\n");
                    ArrayList<Student> students = dataMap.get(section).get(subject);
                    for (Student student : students) {
                        overviewText.append("    ").append(student.name).append(" - ");
                        overviewText.append(student.getAttendancePercentage()).append("% Attendance\n");
                    }
                }
            }
            overviewArea.setText(overviewText.toString());
        });

        panel.add(calculateButton, BorderLayout.SOUTH);
        panel.add(new JScrollPane(overviewArea), BorderLayout.CENTER);

        return panel;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StyledAttendanceManagementSystem::new);
    }
}

class Student {
    String usn;
    String name;
    HashMap<String, Boolean> attendance;

    public Student(String usn, String name) {
        this.usn = usn;
        this.name = name;
        this.attendance = new HashMap<>();
    }

    public int getAttendancePercentage() {
        if (attendance.isEmpty()) return 0;
        int presentCount = (int) attendance.values().stream().filter(a -> a).count();
        return (presentCount * 100) / attendance.size();
    }
}

class AttendanceTableModel extends AbstractTableModel {
    private ArrayList<Student> students;
    private ArrayList<String> dates;

    public AttendanceTableModel() {
        students = new ArrayList<>();
        dates = new ArrayList<>();
    }

    public void setStudents(ArrayList<Student> students) {
        this.students = students;
        fireTableDataChanged();
    }

    public void addDate(String date) {
        dates.add(date);
        for (Student student : students) {
            student.attendance.put(date, false);
        }
        fireTableStructureChanged();
    }

    @Override
    public int getRowCount() {
        return students.size();
    }

    @Override
    public int getColumnCount() {
        return 2 + dates.size();
    }

    @Override
    public String getColumnName(int column) {
        if (column == 0) return "USN";
        if (column == 1) return "Name";
        return dates.get(column - 2);
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Student student = students.get(rowIndex);
        if (columnIndex == 0) return student.usn;
        if (columnIndex == 1) return student.name;
        return student.attendance.get(dates.get(columnIndex - 2));
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex > 1;
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if (columnIndex > 1) {
            Student student = students.get(rowIndex);
            student.attendance.put(dates.get(columnIndex - 2), (Boolean) aValue);
        }
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex > 1) return Boolean.class;
        return String.class;
    }
}
