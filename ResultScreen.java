package bin.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import bin.dao.ResultDAO;
import bin.model.Result;

import java.awt.*;
import java.io.FileWriter;
import java.util.List;

public class ResultScreen extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private ResultDAO dao = new ResultDAO();

    public ResultScreen() {
        setTitle("Kết quả thi");
        setSize(600,400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        model = new DefaultTableModel(new String[]{"ID","Tên","Điểm","Tổng","Ngày"},0){ public boolean isCellEditable(int r,int c){return false;}};
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel b = new JPanel();
        JButton btnLoad = new JButton("Tải");
        JButton btnExport = new JButton("Export CSV");
        b.add(btnLoad); b.add(btnExport);
        add(b, BorderLayout.SOUTH);

        btnLoad.addActionListener(e -> load());
        btnExport.addActionListener(e -> exportCSV());

        load();
    }

    private void load() {
        try {
            model.setRowCount(0);
            List<Result> list = dao.getAll();
            for (Result r : list) model.addRow(new Object[]{r.getId(), r.getUsername(), r.getScore(), r.getTotal(), r.getExamDate()});
        } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Lỗi: "+ex.getMessage()); }
    }

    private void exportCSV() {
        JFileChooser fc = new JFileChooser();
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter fw = new FileWriter(fc.getSelectedFile())) {
            fw.write("ID,Name,Score,Total,Date\n");
            for (int i=0;i<model.getRowCount();i++) {
                fw.write(model.getValueAt(i,0)+","+model.getValueAt(i,1)+","+model.getValueAt(i,2)+","+model.getValueAt(i,3)+","+model.getValueAt(i,4)+"\n");
            }
            JOptionPane.showMessageDialog(this,"Export xong");
        } catch (Exception ex) { ex.printStackTrace(); JOptionPane.showMessageDialog(this,"Lỗi export: "+ex.getMessage()); }
    }
}
