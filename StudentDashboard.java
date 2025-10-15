import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;
import java.util.List;

class Student {
    int id;
    String name, email, course;
    int age;

    Student(int id, String name, String email, String course, int age) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.course = course;
        this.age = age;
    }
}

public class StudentDashboard extends JFrame {
    private ArrayList<Student> students = new ArrayList<>();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField nameField, emailField, courseField, ageField;
    private int selectedRow = -1;
    private int nextId = 1;
    private final String FILE_NAME = "students.csv";

    public StudentDashboard() {
        setTitle("🎓 Student Record Manager Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- Header ---
        JLabel header = new JLabel("Student Record Dashboard", JLabel.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setBackground(new Color(46, 134, 193));
        add(header, BorderLayout.NORTH);

        // --- Table Setup ---
        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Email", "Course", "Age"}, 0);
        table = new JTable(tableModel);
        table.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // --- Input Panel ---
        JPanel formPanel = new JPanel(new GridLayout(2, 5, 5, 5));
        nameField = new JTextField();
        emailField = new JTextField();
        courseField = new JTextField();
        ageField = new JTextField();

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton chartBtn = new JButton("📊 Charts");
        JButton saveBtn = new JButton("💾 Save");
        JButton loadBtn = new JButton("📂 Load");

        formPanel.add(new JLabel("Name:"));
        formPanel.add(new JLabel("Email:"));
        formPanel.add(new JLabel("Course:"));
        formPanel.add(new JLabel("Age:"));
        formPanel.add(new JLabel("")); // empty

        formPanel.add(nameField);
        formPanel.add(emailField);
        formPanel.add(courseField);
        formPanel.add(ageField);
        formPanel.add(addBtn);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.add(updateBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(clearBtn);
        bottomPanel.add(chartBtn);
        bottomPanel.add(saveBtn);
        bottomPanel.add(loadBtn);

        JPanel inputContainer = new JPanel(new BorderLayout());
        inputContainer.add(formPanel, BorderLayout.CENTER);
        inputContainer.add(bottomPanel, BorderLayout.SOUTH);
        add(inputContainer, BorderLayout.SOUTH);

        // --- Listeners ---
        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearFields());
        chartBtn.addActionListener(e -> showCharts());
        saveBtn.addActionListener(e -> saveToFile());
        loadBtn.addActionListener(e -> loadFromFile());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                selectedRow = table.getSelectedRow();
                if (selectedRow >= 0) {
                    nameField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    emailField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    courseField.setText(tableModel.getValueAt(selectedRow, 3).toString());
                    ageField.setText(tableModel.getValueAt(selectedRow, 4).toString());
                }
            }
        });

        // Auto load file if exists
        loadFromFile();
    }

    private void addStudent() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String course = courseField.getText().trim();
        String ageText = ageField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || course.isEmpty() || ageText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int age = Integer.parseInt(ageText);
            Student s = new Student(nextId++, name, email, course, age);
            students.add(s);
            tableModel.addRow(new Object[]{s.id, s.name, s.email, s.course, s.age});
            clearFields();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Age must be a number!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStudent() {
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to update!");
            return;
        }

        try {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String course = courseField.getText().trim();
            int age = Integer.parseInt(ageField.getText().trim());

            for (Student s : students) {
                if (s.id == id) {
                    s.name = name;
                    s.email = email;
                    s.course = course;
                    s.age = age;
                    break;
                }
            }

            tableModel.setValueAt(name, selectedRow, 1);
            tableModel.setValueAt(email, selectedRow, 2);
            tableModel.setValueAt(course, selectedRow, 3);
            tableModel.setValueAt(age, selectedRow, 4);
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid input!");
        }
    }

    private void deleteStudent() {
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a row to delete!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete this record?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            students.removeIf(s -> s.id == id);
            tableModel.removeRow(selectedRow);
            selectedRow = -1;
            clearFields();
        }
    }

    private void clearFields() {
        nameField.setText("");
        emailField.setText("");
        courseField.setText("");
        ageField.setText("");
        selectedRow = -1;
    }

    // --- CSV SAVE ---
    private void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Student s : students) {
                pw.println(s.id + "," + s.name + "," + s.email + "," + s.course + "," + s.age);
            }
            JOptionPane.showMessageDialog(this, "Data saved to " + FILE_NAME);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage());
        }
    }

    // --- CSV LOAD ---
    private void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        students.clear();
        tableModel.setRowCount(0);
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String[] parts = sc.nextLine().split(",");
                if (parts.length == 5) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String email = parts[2];
                    String course = parts[3];
                    int age = Integer.parseInt(parts[4]);
                    students.add(new Student(id, name, email, course, age));
                    tableModel.addRow(new Object[]{id, name, email, course, age});
                    nextId = Math.max(nextId, id + 1);
                }
            }
            JOptionPane.showMessageDialog(this, "Data loaded from " + FILE_NAME);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading file: " + e.getMessage());
        }
    }

    // --- Charts Window ---
    private void showCharts() {
        JFrame chartFrame = new JFrame("📊 Student Statistics");
        chartFrame.setSize(700, 400);
        chartFrame.setLocationRelativeTo(this);
        chartFrame.setLayout(new GridLayout(1, 2));

        chartFrame.add(new ChartPanel("Age Distribution", getAgeCounts()));
        chartFrame.add(new ChartPanel("Course Count", getCourseCounts()));

        chartFrame.setVisible(true);
    }

    private Map<String, Integer> getAgeCounts() {
        Map<String, Integer> map = new TreeMap<>();
        for (Student s : students) {
            map.put(String.valueOf(s.age), map.getOrDefault(String.valueOf(s.age), 0) + 1);
        }
        return map;
    }

    private Map<String, Integer> getCourseCounts() {
        Map<String, Integer> map = new TreeMap<>();
        for (Student s : students) {
            map.put(s.course, map.getOrDefault(s.course, 0) + 1);
        }
        return map;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentDashboard().setVisible(true));
    }
}

// --- Simple Bar Chart Panel ---
class ChartPanel extends JPanel {
    private String title;
    private Map<String, Integer> data;

    ChartPanel(String title, Map<String, Integer> data) {
        this.title = title;
        this.data = data;
        setBackground(Color.WHITE);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || data.isEmpty()) {
            g.drawString("No data to display", getWidth()/2 - 40, getHeight()/2);
            return;
        }

        int width = getWidth();
        int height = getHeight();
        int barWidth = Math.max(30, width / (data.size() * 2));
        int max = Collections.max(data.values());
        int x = 40;
        g.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g.drawString(title, width/2 - 60, 30);

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            int barHeight = (int) ((entry.getValue() / (double) max) * (height - 100));
            g.setColor(new Color(52, 152, 219));
            g.fillRect(x, height - barHeight - 50, barWidth, barHeight);
            g.setColor(Color.BLACK);
            g.drawRect(x, height - barHeight - 50, barWidth, barHeight);
            g.drawString(entry.getKey(), x, height - 30);
            g.drawString(String.valueOf(entry.getValue()), x + 10, height - barHeight - 60);
            x += barWidth + 30;
        }
    }
}
