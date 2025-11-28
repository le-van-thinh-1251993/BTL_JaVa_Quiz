package bin.dao;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

import bin.dao.QuestionDAO;
import bin.model.Question;

import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

public class QuestionManager extends JFrame {
    private JTextArea txtQuestion;
    private JTextField txtA, txtB, txtC, txtD;
    private JComboBox<String> cbCorrect;
    private JTable table;
    private DefaultTableModel tableModel;
    private QuestionDAO dao = new QuestionDAO();
    private int selectedId = -1;

    public QuestionManager() {
        setTitle("Quản lý câu hỏi");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // top form
        JPanel form = new JPanel(new GridLayout(6,2,5,5));
        form.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        form.add(new JLabel("Câu hỏi:"));
        txtQuestion = new JTextArea(3,20);
        form.add(new JScrollPane(txtQuestion));
        form.add(new JLabel("A:")); txtA = new JTextField(); form.add(txtA);
        form.add(new JLabel("B:")); txtB = new JTextField(); form.add(txtB);
        form.add(new JLabel("C:")); txtC = new JTextField(); form.add(txtC);
        form.add(new JLabel("D:")); txtD = new JTextField(); form.add(txtD);
        form.add(new JLabel("Đáp án đúng:")); cbCorrect = new JComboBox<>(new String[]{"A","B","C","D"}); form.add(cbCorrect);

        add(form, BorderLayout.NORTH);

        // table with checkbox column
        // Columns: Select(Boolean), ID, Question, A, B, C, D, Correct
        tableModel = new DefaultTableModel(
                new Object[]{"Chọn","ID","Câu hỏi","A","B","C","D","Đúng"}, 0
        ) {
            // allow editing only for the checkbox column and not others
            @Override
            public boolean isCellEditable(int row, int column) {
                // column 0 (Chọn) editable; others not
                return column == 0;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Boolean.class; // checkbox
                if (columnIndex == 1) return Integer.class; // id
                return String.class;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // keep single-row click for load into form
        table.setRowHeight(24);

        // hide ID column (keep it in model for deletion)
        TableColumn idCol = table.getColumnModel().getColumn(1);
        table.removeColumn(idCol); // removes from view but model still has it (index 1 in model)

        add(new JScrollPane(table), BorderLayout.CENTER);

        // buttons (include delete selected & select all)
        JPanel b = new JPanel();
        JButton btnShow = new JButton("Hiển thị");
        JButton btnAdd = new JButton("Thêm");
        JButton btnUpdate = new JButton("Cập nhật");
        JButton btnDelete = new JButton("Xoá");
        JButton btnDeleteSelected = new JButton("Xóa đã chọn");
        JButton btnReset = new JButton("Reset");
        JButton btnImport = new JButton("Import CSV");
        JCheckBox cbSelectAll = new JCheckBox("Chọn tất cả");

        b.add(btnShow);
        b.add(btnAdd);
        b.add(btnUpdate);
        b.add(btnDelete);
        b.add(btnDeleteSelected);
        b.add(btnReset);
        b.add(btnImport);
        b.add(cbSelectAll);
        add(b, BorderLayout.SOUTH);

        // action listeners
        btnShow.addActionListener(e -> loadTable());
        btnAdd.addActionListener(e -> addQuestion());
        btnUpdate.addActionListener(e -> updateQuestion());
        btnDelete.addActionListener(e -> deleteQuestion());
        btnReset.addActionListener(e -> resetForm());
        btnImport.addActionListener(e -> importCSV());

        btnDeleteSelected.addActionListener(e -> deleteSelectedRows());

        cbSelectAll.addActionListener(e -> {
            boolean sel = cbSelectAll.isSelected();
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                tableModel.setValueAt(sel, r, 0); // set checkbox column (model col 0)
            }
        });

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                // when clicking a visible row, load its data into form
                int viewRow = table.getSelectedRow();
                if (viewRow >= 0) {
                    // convert view index to model index if columns removed
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    // id is at model index 1
                    Object idObj = tableModel.getValueAt(modelRow, 1);
                    if (idObj != null) {
                        selectedId = (Integer) idObj;
                        txtQuestion.setText((String) tableModel.getValueAt(modelRow, 2));
                        txtA.setText((String) tableModel.getValueAt(modelRow, 3));
                        txtB.setText((String) tableModel.getValueAt(modelRow, 4));
                        txtC.setText((String) tableModel.getValueAt(modelRow, 5));
                        txtD.setText((String) tableModel.getValueAt(modelRow, 6));
                        cbCorrect.setSelectedItem(tableModel.getValueAt(modelRow, 7).toString());
                    }
                }
            }
        });

        loadTable();
    }

    private void loadTable() {
        try {
            tableModel.setRowCount(0);
            List<Question> list = dao.getAll();
            for (Question q : list) {
                // model columns: checkbox(false), id, question, A,B,C,D, correct
                tableModel.addRow(new Object[]{Boolean.FALSE, q.getId(), q.getQuestion(), q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD(), q.getCorrectAnswer()});
            }
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi load: "+ex.getMessage()); }
    }

    private void addQuestion() {
        try {
            Question q = new Question(txtQuestion.getText().trim(), txtA.getText().trim(), txtB.getText().trim(), txtC.getText().trim(), txtD.getText().trim(), cbCorrect.getSelectedItem().toString());
            if (q.getQuestion().isEmpty()) { JOptionPane.showMessageDialog(this,"Nhập câu hỏi"); return; }
            dao.insert(q);
            loadTable(); resetForm();
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi thêm: "+ex.getMessage()); }
    }

    private void updateQuestion() {
        if (selectedId < 0) { JOptionPane.showMessageDialog(this,"Chọn một câu trong bảng"); return; }
        try {
            Question q = new Question(selectedId, txtQuestion.getText().trim(), txtA.getText().trim(), txtB.getText().trim(), txtC.getText().trim(), txtD.getText().trim(), cbCorrect.getSelectedItem().toString());
            dao.update(q);
            loadTable(); resetForm();
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi update: "+ex.getMessage()); }
    }

    private void deleteQuestion() {
        if (selectedId < 0) { JOptionPane.showMessageDialog(this,"Chọn một câu trong bảng"); return; }
        try {
            dao.delete(selectedId);
            loadTable(); resetForm();
        } catch (SQLException ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi xóa: "+ex.getMessage()); }
    }

    private void resetForm() {
        selectedId = -1;
        txtQuestion.setText(""); txtA.setText(""); txtB.setText(""); txtC.setText(""); txtD.setText("");
        cbCorrect.setSelectedIndex(0);
        // uncheck all checkboxes as well
        for (int r = 0; r < tableModel.getRowCount(); r++) tableModel.setValueAt(Boolean.FALSE, r, 0);
    }

    private void importCSV() {
        JFileChooser fc = new JFileChooser();
        int r = fc.showOpenDialog(this);
        if (r != JFileChooser.APPROVE_OPTION) return;
        File f = fc.getSelectedFile();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            String line; int count=0;
            try (Connection conn = dao.DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement("INSERT INTO Question(question, optionA, optionB, optionC, optionD, correctAnswer) VALUES (?,?,?,?,?,?)")) {
                while ((line = br.readLine())!=null) {
                    if (line.trim().isEmpty()) continue;
                    // skip header line if exists
                    if (line.toLowerCase().startsWith("câu hỏi") || line.toLowerCase().startsWith("question")) continue;
                    String[] parts = line.split(",", -1);
                    if (parts.length < 6) continue;
                    ps.setString(1, parts[0].trim());
                    ps.setString(2, parts[1].trim());
                    ps.setString(3, parts[2].trim());
                    ps.setString(4, parts[3].trim());
                    ps.setString(5, parts[4].trim());
                    ps.setString(6, parts[5].trim().toUpperCase());
                    ps.addBatch();
                    count++;
                }
                ps.executeBatch();
            }
            JOptionPane.showMessageDialog(this, "Import xong: " + count + " câu");
            loadTable();
        } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this, "Lỗi import: "+ex.getMessage()); }
    }

    private void deleteSelectedRows() {
        int modelRowCount = tableModel.getRowCount();
        if (modelRowCount == 0) { JOptionPane.showMessageDialog(this, "Không có dữ liệu để xóa."); return; }

        // collect selected ids
        java.util.List<Integer> ids = new java.util.ArrayList<>();
        for (int r = 0; r < modelRowCount; r++) {
            Object val = tableModel.getValueAt(r, 0);
            if (val instanceof Boolean && (Boolean) val) {
                Object idObj = tableModel.getValueAt(r, 1);
                if (idObj instanceof Integer) ids.add((Integer) idObj);
            }
        }

        if (ids.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chọn ít nhất 1 câu để xóa.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn xóa " + ids.size() + " câu hỏi?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        // delete in batch
        String sql = "DELETE FROM Question WHERE id = ?";
        try (Connection conn = dao.DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (Integer id : ids) {
                ps.setInt(1, id);
                ps.addBatch();
            }
            ps.executeBatch();
            JOptionPane.showMessageDialog(this, "Đã xóa " + ids.size() + " câu hỏi.");
            loadTable();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi xóa: " + ex.getMessage());
        }
    }
}
