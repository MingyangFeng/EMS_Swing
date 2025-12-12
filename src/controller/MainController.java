package controller;

import dao.ClassDAO;
import dao.EnrollmentDAO;
import dao.LevelDAO;
import dao.SectionDAO;
import dao.StudentDAO;
import dao.UsersDAO;
import model.Level;
import model.Section;
import model.Student;
import service.SessionContext;
import view.MainUI;
import view.auth.LoginDialog;
import view.dialogs.ClassCrudDialog;
import view.dialogs.CreateStudentAccountDialog;
import view.dialogs.EnrollmentDialog;
import view.dialogs.StudentDialog;

import javax.swing.*;
import java.util.List;

/**
 * Full controller with:
 *  - login / logout
 *  - readonly master-detail tabs
 *  - student CRUD
 *  - Admin: create student account, manage classes (with Level dropdown), manage enrollments
 */
public class MainController {

    private final SectionDAO sectionDAO;
    private final StudentDAO studentDAO;
    private final UsersDAO usersDAO = new UsersDAO();

    private final ClassDAO classDAO = new ClassDAO();
    private final LevelDAO levelDAO = new LevelDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    private final MainUI view;

    public MainController(SectionDAO sectionDAO, StudentDAO studentDAO, MainUI view) {
        this.sectionDAO = sectionDAO;
        this.studentDAO = studentDAO;
        this.view = view;

        doLogin();
        initReadOnly();
        bindReadonlyEvents();
        bindStudentCrud();

        view.onLogout(this::handleLogout);

        // Admin menu hooks
        view.onAdminCreateStudentAccount(this::handleCreateStudentAccount);
        view.onAdminOpenClassCrud(this::handleOpenClassCrud);
        view.onAdminOpenEnrollment(this::handleOpenEnrollment);
    }

    /* ====================== Auth ======================= */

    private void doLogin() {
        reLoginAndApplyRole();
    }

    private void handleLogout() {
        try {
            SessionContext.set(null);
            view.exitStudentMode();
            view.setStudentCrudEnabled(false);

            // clear lists
            view.setClasses(List.of()); view.setClassSessions(List.of());
            view.setTeachers(List.of()); view.setTeacherSessions(List.of());
            view.setSections(List.of()); view.setSectionStudents(List.of());
            view.setStudents(List.of()); view.setStudentSections(List.of());
            view.setOverviewSessions(List.of()); view.setOverviewText("");

            reLoginAndApplyRole();
        } catch (Exception e) {
            show(e);
        }
    }

    private void reLoginAndApplyRole() {
        view.setVisible(false);
        LoginDialog dlg = new LoginDialog(view);
        if (dlg.showAndGet() == null) System.exit(0);

        var u = SessionContext.get();
        view.setTitle("Swimming EMS • Master–Detail + Student CRUD" +
                "   [User: " + u.getName() + " | Role: " + u.getRole() + "]");

        boolean canCrud = SessionContext.isAdmin() || SessionContext.isInstructorOrAdmin();
        view.setStudentCrudEnabled(canCrud);

        if ("STUDENT".equalsIgnoreCase(u.getRole())) {
            try {
                Long sid = usersDAO.findStudentIdByUserId(u.getUserId());
                if (sid == null) { JOptionPane.showMessageDialog(view, "No student is bound to this user."); System.exit(0); }
                Student me = studentDAO.getById(sid);
                if (me == null) { JOptionPane.showMessageDialog(view, "Student record not found."); System.exit(0); }
                view.enterStudentMode();
                view.setStudents(List.of(me));
                view.selectStudentById(sid);
                var mySessions = studentDAO.listSessionsByStudent(sid);
                view.setStudentSections(mySessions);
                view.setOverviewSessions(mySessions);
            } catch (Exception e) { show(e); }
        } else {
            try {
                view.exitStudentMode();
                view.setClasses(sectionDAO.listClasses());
                view.setTeachers(sectionDAO.listInstructors());
                view.setSections(sectionDAO.listAllSessions());
                view.setStudents(studentDAO.listStudents());
                view.setOverviewSessions(sectionDAO.listAllSessions());
            } catch (Exception e) { show(e); }
        }
        view.setVisible(true);
    }

    /* ================== Readonly master-detail ================== */

    private void initReadOnly() {
        try {
            view.setClasses(sectionDAO.listClasses());
            view.setTeachers(sectionDAO.listInstructors());
            view.setSections(sectionDAO.listAllSessions());
            view.setStudents(studentDAO.listStudents());
            view.setOverviewSessions(sectionDAO.listAllSessions());
        } catch (Exception e) { show(e); }
    }

    private void bindReadonlyEvents() {
        view.onCourseSelected(this::loadClassSessions);
        view.onTeacherSelected(this::loadTeacherSessions);
        view.onSectionSelectedForStudents(this::loadSectionStudents);
        view.onStudentSelected(this::loadStudentSections);
        view.onOverviewRequested(this::loadOverviewText);
    }

    private void loadClassSessions() { try {
        Section c = view.getSelectedClass(); if (c == null) return;
        view.setClassSessions(sectionDAO.listSessionsByClass(c.getId())); } catch (Exception e) { show(e); } }

    private void loadTeacherSessions() { try {
        Section t = view.getSelectedTeacher(); if (t == null) return;
        view.setTeacherSessions(sectionDAO.listSessionsByInstructor(t.getId())); } catch (Exception e) { show(e); } }

    private void loadSectionStudents() { try {
        Section s = view.getSelectedSection(); if (s == null) return;
        view.setSectionStudents(studentDAO.listStudentsBySession(s.getId())); } catch (Exception e) { show(e); } }

    private void loadStudentSections() { try {
        Student st = view.getSelectedStudent(); if (st == null) return;
        view.setStudentSections(studentDAO.listSessionsByStudent(st.getId())); } catch (Exception e) { show(e); } }

    private void loadOverviewText() { try {
        Section s = view.getOverviewChosen(); if (s == null) return;
        view.setOverviewText(sectionDAO.overviewForSession(s.getId())); } catch (Exception e) { show(e); } }

    /* ====================== Student CRUD ======================= */

    private void bindStudentCrud() {
        view.onAddStudent(() -> {
            var dlg = new StudentDialog(view, "Add Student");
            dlg.setVisible(true);
            if (dlg.isOk()) {
                try {
                    long id = studentDAO.insertStudent(dlg.getFirst(), dlg.getLast());
                    refreshStudents();
                    view.selectStudentById(id);
                } catch (Exception e) { show(e); }
            }
        });

        view.onEditStudent(() -> {
            Student s = view.getSelectedStudent();
            if (s == null) return;
            var dlg = new StudentDialog(view, "Edit Student");
            dlg.setFirst(s.getFirstName()); dlg.setLast(s.getLastName());
            dlg.setVisible(true);
            if (dlg.isOk()) {
                try {
                    studentDAO.updateStudent(s.getId(), dlg.getFirst(), dlg.getLast());
                    refreshStudents();
                    view.selectStudentById(s.getId());
                } catch (Exception e) { show(e); }
            }
        });

        view.onDeleteStudent(() -> {
            if (!SessionContext.isAdmin()) {
                JOptionPane.showMessageDialog(view, "Only ADMIN can delete students.");
                return;
            }
            Student s = view.getSelectedStudent();
            if (s == null) return;
            int ok = JOptionPane.showConfirmDialog(view, "Delete student: " + s + " ?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                try { studentDAO.deleteStudent(s.getId()); refreshStudents(); }
                catch (Exception e) { show(e); }
            }
        });

        view.onSearchStudent(kw -> {
            try {
                if (kw == null || kw.isBlank()) refreshStudents();
                else view.setStudents(studentDAO.searchStudents(kw.trim()));
            } catch (Exception e) { show(e); }
        });
    }

    private void refreshStudents() throws Exception {
        view.setStudents(studentDAO.listStudents());
    }

    /* ========================= Admin ========================== */

    // Admin → Create Student Account ...
    private void handleCreateStudentAccount() {
        if (!SessionContext.isAdmin()) {
            JOptionPane.showMessageDialog(view, "Only ADMIN can create accounts.");
            return;
        }
        Student selected = view.getSelectedStudent();
        if (selected == null) {
            JOptionPane.showMessageDialog(view, "Select a student first (Student → Sections left list).");
            return;
        }
        CreateStudentAccountDialog dlg = new CreateStudentAccountDialog(view, "Create Student Account");
        dlg.presetName(selected.getFirstName() + " " + selected.getLastName());
        dlg.setVisible(true);
        if (!dlg.isOk()) return;

        try {
            String name = dlg.getNameText();
            String email = dlg.getEmail();
            String pwd = dlg.getPassword();
            if (email.isBlank() || pwd.isBlank()) {
                JOptionPane.showMessageDialog(view, "Email and password are required.");
                return;
            }
            studentDAO.createStudentLoginAndBind(selected.getId(), name, email, pwd);
            JOptionPane.showMessageDialog(view, "Student account created & bound.");
        } catch (Exception e) { show(e); }
    }

    // Admin → Manage Classes ...
    private void handleOpenClassCrud() {
        if (!SessionContext.isAdmin()) {
            JOptionPane.showMessageDialog(view, "Only ADMIN can manage classes.");
            return;
        }
        try {
            ClassCrudDialog dlg = new ClassCrudDialog(view);
            dlg.setClasses(classDAO.listClasses());
            List<Level> levels = levelDAO.listLevels();
            if (levels.isEmpty()) {
                JOptionPane.showMessageDialog(view,
                        "No levels found. Please seed table 'levels' first.");
                return;
            }
            dlg.setLevels(levels);

            dlg.onSave((classId, title, levelId) -> {
                try {
                    if (classId <= 0) {
                        long id = classDAO.insertClass(title, levelId);
                        JOptionPane.showMessageDialog(view, "Created class #" + id);
                    } else {
                        classDAO.updateClass(classId, title, levelId);
                        JOptionPane.showMessageDialog(view, "Updated class #" + classId);
                    }
                    dlg.setClasses(classDAO.listClasses());
                    // Optional: refresh main lists
                    view.setClasses(sectionDAO.listClasses());
                    view.setSections(sectionDAO.listAllSessions());
                    view.setOverviewSessions(sectionDAO.listAllSessions());
                } catch (Exception ex) { show(ex); }
            });

            dlg.onDelete(sec -> {
                try {
                    int ok = JOptionPane.showConfirmDialog(view,
                            "Delete class #" + sec.getId() + " ?",
                            "Confirm", JOptionPane.YES_NO_OPTION);
                    if (ok == JOptionPane.YES_OPTION) {
                        classDAO.deleteClass(sec.getId());
                        dlg.setClasses(classDAO.listClasses());
                        view.setClasses(sectionDAO.listClasses());
                        view.setSections(sectionDAO.listAllSessions());
                        view.setOverviewSessions(sectionDAO.listAllSessions());
                    }
                } catch (Exception ex) { show(ex); }
            });

            dlg.setVisible(true);
        } catch (Exception e) { show(e); }
    }

    // Admin → Manage Enrollment ...
    private void handleOpenEnrollment() {
        if (!SessionContext.isAdmin()) {
            JOptionPane.showMessageDialog(view, "Only ADMIN can manage enrollments.");
            return;
        }
        try {
            List<Student> students = studentDAO.listStudents();
            List<Section> classes = classDAO.listClasses(); // class list as (id,label)
            EnrollmentDialog dlg = new EnrollmentDialog(view, students, classes);
            dlg.setVisible(true);
            if (!dlg.isOk()) return;

            long sid = dlg.getStudent().getId();
            long cid = dlg.getClazz().getId();
            if (dlg.isEnroll()) {
                enrollmentDAO.enroll(sid, cid);
                JOptionPane.showMessageDialog(view, "Enrolled.");
            } else {
                enrollmentDAO.unenroll(sid, cid);
                JOptionPane.showMessageDialog(view, "Unenrolled.");
            }
            view.setStudentSections(studentDAO.listSessionsByStudent(sid));
            view.setSections(sectionDAO.listAllSessions());
            view.setOverviewSessions(sectionDAO.listAllSessions());
        } catch (Exception e) { show(e); }
    }

    /* ======================== Utils ======================== */
    private void show(Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(view, "Error: " + e.getMessage());
    }
}
