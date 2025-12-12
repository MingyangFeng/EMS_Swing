package view;

import controller.MainController;
import dao.SectionDAO;
import dao.StudentDAO;
import model.Section;
import model.Student;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class MainUI extends JFrame {
    // 0) Course → Sections
    private final JList<Section> lstClasses = new JList<>(new DefaultListModel<>());
    private final JList<String>  lstClassSessions = new JList<>(new DefaultListModel<>());

    // 1) Teacher → Sections
    private final JList<Section> lstTeachers = new JList<>(new DefaultListModel<>());
    private final JList<String>  lstTeacherSessions = new JList<>(new DefaultListModel<>());

    // 2) Section → Students
    private final JList<Section> lstSections = new JList<>(new DefaultListModel<>());
    private final JList<Student> lstSectionStudents = new JList<>(new DefaultListModel<>());

    // 3) Student → Sections（含 CRUD）
    private final JList<Student> lstStudents = new JList<>(new DefaultListModel<>());
    private final JList<String>  lstStudentSections = new JList<>(new DefaultListModel<>());
    private final JButton btnAdd = new JButton("Add");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnDelete = new JButton("Delete");
    private final JTextField tfSearch = new JTextField(16);
    private final JButton btnSearch = new JButton("Search");

    // 4) Section Overview
    private final JComboBox<Section> cbOverview = new JComboBox<>();
    private final JButton btnShowOverview = new JButton("Show");
    private final JTextArea taOverview = new JTextArea(12, 60);

    // Top toolbar
    private final JButton btnLogoutToolbar = new JButton("Logout");

    private JTabbedPane tabs;

    // Callbacks used by controller
    private Runnable onCourseSel, onTeacherSel, onSectionSel, onStudentSel, onOverview;
    private Runnable onAdd, onEdit, onDelete, onLogout;
    private Consumer<String> onSearch;

    // Admin menu callbacks
    private Runnable onAdminCreateStudentAccount;
    private Runnable onAdminOpenClassCrud;
    private Runnable onAdminOpenEnrollment;

    public MainUI() {
        super("Swimming EMS • Master–Detail + Student CRUD");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 640);
        setLocationRelativeTo(null);

        // ===== Menu bar: Account + Admin =====
        JMenuBar bar = new JMenuBar();

        JMenu mAccount = new JMenu("Account");
        JMenuItem miLogout = new JMenuItem("Logout");
        mAccount.add(miLogout);
        bar.add(mAccount);

        JMenu mAdmin = new JMenu("Admin");
        JMenuItem miCreateStudentAccount = new JMenuItem("Create Student Account...");
        JMenuItem miManageClasses = new JMenuItem("Manage Classes...");
        JMenuItem miManageEnroll = new JMenuItem("Manage Enrollment...");
        mAdmin.add(miCreateStudentAccount);
        mAdmin.add(miManageClasses);
        mAdmin.add(miManageEnroll);
        bar.add(mAdmin);

        setJMenuBar(bar);

        // ===== Top toolbar with Logout =====
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JLabel title = new JLabel("Swimming EMS");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        topBar.add(title, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.add(btnLogoutToolbar);
        topBar.add(right, BorderLayout.EAST);

        // Wire menu & toolbar actions
        miLogout.addActionListener(e -> { if (onLogout != null) onLogout.run(); });
        btnLogoutToolbar.addActionListener(e -> { if (onLogout != null) onLogout.run(); });

        miCreateStudentAccount.addActionListener(e -> { if (onAdminCreateStudentAccount != null) onAdminCreateStudentAccount.run(); });
        miManageClasses.addActionListener(e -> { if (onAdminOpenClassCrud != null) onAdminOpenClassCrud.run(); });
        miManageEnroll.addActionListener(e -> { if (onAdminOpenEnrollment != null) onAdminOpenEnrollment.run(); });

        // ===== Tabs =====
        taOverview.setEditable(false);
        taOverview.setLineWrap(true);
        taOverview.setWrapStyleWord(true);

        tabs = new JTabbedPane();

        tabs.add("Course → Sections",
                twoPane(
                        titled(withScroll(lstClasses), "Courses"),
                        titled(withScroll(lstClassSessions), "Sections")
                ));

        tabs.add("Teacher → Sections",
                twoPane(
                        titled(withScroll(lstTeachers), "Teachers"),
                        titled(withScroll(lstTeacherSessions), "Sections")
                ));

        tabs.add("Section → Students",
                twoPane(
                        titled(withScroll(lstSections), "Sections"),
                        titled(withScroll(lstSectionStudents), "Students")
                ));

        tabs.add("Student → Sections",
                twoPane(
                        titled(buildStudentMaster(), "Students (CRUD)"),
                        titled(withScroll(lstStudentSections), "Sections")
                ));

        tabs.add("Section Overview", overviewPanel());

        // Root layout
        JPanel root = new JPanel(new BorderLayout());
        root.add(topBar, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        // ===== Selection / button events to controller callbacks =====
        lstClasses.addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && onCourseSel != null) onCourseSel.run(); });
        lstTeachers.addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && onTeacherSel != null) onTeacherSel.run(); });
        lstSections.addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && onSectionSel != null) onSectionSel.run(); });
        lstStudents.addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && onStudentSel != null) onStudentSel.run(); });
        btnShowOverview.addActionListener(e -> { if (onOverview != null) onOverview.run(); });
        btnSearch.addActionListener(e -> { if (onSearch != null) onSearch.accept(tfSearch.getText()); });
    }

    /* ---------- UI building helpers ---------- */

    private JScrollPane withScroll(JComponent c) { return new JScrollPane(c); }

    private JPanel twoPane(JComponent left, JComponent right) {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        p.add(left);
        p.add(right);
        return p;
    }

    private JPanel titled(JComponent c, String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private JPanel overviewPanel() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Choose Section:"));
        top.add(cbOverview);
        top.add(btnShowOverview);

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(taOverview), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildStudentMaster() {
        JPanel wrap = new JPanel(new BorderLayout(6, 6));
        JPanel north = new JPanel(new FlowLayout(FlowLayout.LEFT));
        north.add(btnAdd);
        north.add(btnEdit);
        north.add(btnDelete);
        north.add(Box.createHorizontalStrut(12));
        north.add(new JLabel("Keyword:"));
        north.add(tfSearch);
        north.add(btnSearch);

        wrap.add(north, BorderLayout.NORTH);
        wrap.add(new JScrollPane(lstStudents), BorderLayout.CENTER);
        return wrap;
    }

    /* ---------- Data population API for controller ---------- */

    public void setClasses(List<Section> rows) { setList((DefaultListModel<Section>) lstClasses.getModel(), rows); }
    public void setClassSessions(List<Section> rows) { setListText((DefaultListModel<String>) lstClassSessions.getModel(), rows); }
    public void setTeachers(List<Section> rows) { setList((DefaultListModel<Section>) lstTeachers.getModel(), rows); }
    public void setTeacherSessions(List<Section> rows) { setListText((DefaultListModel<String>) lstTeacherSessions.getModel(), rows); }
    public void setSections(List<Section> rows) { setList((DefaultListModel<Section>) lstSections.getModel(), rows); }
    public void setSectionStudents(List<Student> rows) { setList((DefaultListModel<Student>) lstSectionStudents.getModel(), rows); }
    public void setStudents(List<Student> rows) { setList((DefaultListModel<Student>) lstStudents.getModel(), rows); }
    public void setStudentSections(List<Section> rows) { setListText((DefaultListModel<String>) lstStudentSections.getModel(), rows); }
    public void setOverviewSessions(List<Section> rows) {
        cbOverview.removeAllItems();
        if (rows != null) rows.forEach(cbOverview::addItem);
    }
    public void setOverviewText(String s) { taOverview.setText(s == null ? "" : s); }

    public void selectStudentById(long id) {
        ListModel<Student> m = lstStudents.getModel();
        for (int i = 0; i < m.getSize(); i++) {
            if (m.getElementAt(i).getId() == id) {
                lstStudents.setSelectedIndex(i);
                lstStudents.ensureIndexIsVisible(i);
                break;
            }
        }
    }

    private <T> void setList(DefaultListModel<T> m, List<T> rows) {
        m.clear();
        if (rows != null) rows.forEach(m::addElement);
    }

    private void setListText(DefaultListModel<String> m, List<Section> rows) {
        m.clear();
        if (rows != null) rows.forEach(r -> m.addElement(r.toString()));
    }

    /* ---------- Callback binders for controller ---------- */

    public void onCourseSelected(Runnable r) { this.onCourseSel = r; }
    public void onTeacherSelected(Runnable r) { this.onTeacherSel = r; }
    public void onSectionSelectedForStudents(Runnable r) { this.onSectionSel = r; }
    public void onStudentSelected(Runnable r) { this.onStudentSel = r; }
    public void onOverviewRequested(Runnable r) { this.onOverview = r; }

    public void onAddStudent(Runnable r) { this.onAdd = r; btnAdd.addActionListener(e -> onAdd.run()); }
    public void onEditStudent(Runnable r) { this.onEdit = r; btnEdit.addActionListener(e -> onEdit.run()); }
    public void onDeleteStudent(Runnable r) { this.onDelete = r; btnDelete.addActionListener(e -> onDelete.run()); }
    public void onSearchStudent(Consumer<String> c) { this.onSearch = c; }

    public void onLogout(Runnable r) { this.onLogout = r; }

    // Admin hooks
    public void onAdminCreateStudentAccount(Runnable r) { this.onAdminCreateStudentAccount = r; }
    public void onAdminOpenClassCrud(Runnable r) { this.onAdminOpenClassCrud = r; }
    public void onAdminOpenEnrollment(Runnable r) { this.onAdminOpenEnrollment = r; }

    /* ---------- Role-based UI control ---------- */

    /** Enable/disable student CRUD strip (Admin/Instructor on; Student off). */
    public void setStudentCrudEnabled(boolean enabled) {
        btnAdd.setEnabled(enabled);
        btnEdit.setEnabled(enabled);
        btnDelete.setEnabled(enabled);
    }

    /** Student-mode: only enable Student→Sections (index 3) and Section Overview (index 4). */
    public void enterStudentMode() {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            boolean keep = (i == 3 || i == 4);
            tabs.setEnabledAt(i, keep);
        }
        setStudentCrudEnabled(false);
    }

    /** Exit student-mode: re-enable all tabs; controller will re-apply CRUD enable. */
    public void exitStudentMode() {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            tabs.setEnabledAt(i, true);
        }
    }

    /* ---------- Entry point for manual run ---------- */

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainUI v = new MainUI();
            new MainController(new SectionDAO(), new StudentDAO(), v);
            v.setVisible(true);
        });
    }

    /* ---------- Current selections for controller ---------- */

    public Section getSelectedClass() { return lstClasses.getSelectedValue(); }
    public Section getSelectedTeacher() { return lstTeachers.getSelectedValue(); }
    public Section getSelectedSection() { return lstSections.getSelectedValue(); }
    public Student getSelectedStudent() { return lstStudents.getSelectedValue(); }
    public Section getOverviewChosen() { return (Section) cbOverview.getSelectedItem(); }
}
