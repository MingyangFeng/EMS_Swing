package view.dialogs;

import model.Level;
import model.Section;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class ClassCrudDialog extends JDialog {
    private final DefaultListModel<Section> model = new DefaultListModel<>();
    private final JList<Section> lst = new JList<>(model);

    private final JTextField tfTitle = new JTextField(32);
    private final JComboBox<Level> cbLevel = new JComboBox<>();

    private Consumer<Section> onDelete;
    private TriConsumer<Long, String, Long> onSave; // (classId, title, levelId) ; classId=-1 means insert

    public ClassCrudDialog(Frame owner) {
        super(owner, "Manage Classes", true);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ===== Left: classes list =====
        lst.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane spList = new JScrollPane(lst);
        spList.setPreferredSize(new Dimension(340, 420));
        JPanel left = titled(spList, "Classes");

        // ===== Right: editor =====
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        form.add(new JLabel("Title:"), gc);
        gc.gridx = 1; gc.gridy = 0; gc.weightx = 1.0;
        form.add(tfTitle, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        form.add(new JLabel("Level:"), gc);
        gc.gridx = 1; gc.gridy = 1; gc.weightx = 1.0;
        form.add(cbLevel, gc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnNew = new JButton("New");
        JButton btnSave = new JButton("Save");
        JButton btnDelete = new JButton("Delete");
        JButton btnClose = new JButton("Close");
        btns.add(btnNew); btns.add(btnSave); btns.add(btnDelete); btns.add(btnClose);

        JPanel right = new JPanel(new BorderLayout(10, 10));
        right.add(titled(form, "Editor"), BorderLayout.CENTER);
        right.add(btns, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.45);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        // ===== Events =====
        lst.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Section s = lst.getSelectedValue();
                if (s != null) {
                    tfTitle.setText(s.getLabel());
                    // level is not back-filled (simplified); select first item by default when editing new title
                }
            }
        });

        btnNew.addActionListener(e -> {
            lst.clearSelection();
            tfTitle.setText("");
            if (cbLevel.getItemCount() > 0) cbLevel.setSelectedIndex(0);
        });

        btnSave.addActionListener(e -> {
            String title = tfTitle.getText().trim();
            if (title.isBlank()) {
                JOptionPane.showMessageDialog(this, "Title required");
                return;
            }
            Level lv = (Level) cbLevel.getSelectedItem();
            if (lv == null) {
                JOptionPane.showMessageDialog(this, "Please choose a Level");
                return;
            }
            long classId = (lst.getSelectedValue() == null) ? -1 : lst.getSelectedValue().getId();
            if (onSave != null) onSave.accept(classId, title, lv.getId());
        });

        btnDelete.addActionListener(e -> {
            Section s = lst.getSelectedValue();
            if (s == null) return;
            if (onDelete != null) onDelete.accept(s);
        });

        btnClose.addActionListener(e -> dispose());

        setMinimumSize(new Dimension(900, 520));
        setSize(980, 560);
        setLocationRelativeTo(owner);
    }

    private JPanel titled(JComponent c, String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    /* ---------- API used by controller ---------- */
    public void setClasses(List<Section> classes) {
        model.clear();
        if (classes != null) classes.forEach(model::addElement);
    }

    public void setLevels(List<Level> levels) {
        cbLevel.removeAllItems();
        if (levels != null) levels.forEach(cbLevel::addItem);
    }

    public void onDelete(Consumer<Section> c) { this.onDelete = c; }
    public void onSave(TriConsumer<Long, String, Long> c) { this.onSave = c; }

    @FunctionalInterface
    public interface TriConsumer<A, B, C> { void accept(A a, B b, C c); }
}
