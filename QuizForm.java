package bin.ui;

import javax.swing.*;

import bin.dao.QuestionDAO;
import bin.dao.ResultDAO;
import bin.model.Question;
import bin.model.Result;

import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class QuizForm extends JFrame {
    private final List<Question> questions = new ArrayList<>();
    private final Map<Integer, String> answers = new HashMap<>(); // questionId -> chosen
    private int index = 0;
    private final JLabel lblQ;
    private final JRadioButton rA, rB, rC, rD;
    private final JButton btnNext, btnPrev, btnSubmit;
    private final JLabel lblTimer;
    private javax.swing.Timer swingTimer;
    private int secondsLeft;

    public QuizForm() {
        setTitle("Làm bài trắc nghiệm");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        lblQ = new JLabel("", SwingConstants.LEFT);
        lblQ.setFont(new Font("Arial", Font.PLAIN, 16));
        top.add(lblQ, BorderLayout.CENTER);
        lblTimer = new JLabel("00:00", SwingConstants.RIGHT);
        lblTimer.setFont(new Font("Arial", Font.BOLD, 16));
        top.add(lblTimer, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(4, 1));
        ButtonGroup g = new ButtonGroup();
        rA = new JRadioButton();
        rB = new JRadioButton();
        rC = new JRadioButton();
        rD = new JRadioButton();
        g.add(rA);
        g.add(rB);
        g.add(rC);
        g.add(rD);
        center.add(rA);
        center.add(rB);
        center.add(rC);
        center.add(rD);
        add(center, BorderLayout.CENTER);

        JPanel bot = new JPanel();
        btnPrev = new JButton("Previous");
        btnNext = new JButton("Next");
        btnSubmit = new JButton("Nộp bài");
        bot.add(btnPrev);
        bot.add(btnNext);
        bot.add(btnSubmit);
        add(bot, BorderLayout.SOUTH);

        btnPrev.addActionListener(e -> {
            saveAnswer();
            if (index > 0) index--;
            refresh();
        });
        btnNext.addActionListener(e -> {
            saveAnswer();
            if (index < questions.size() - 1) index++;
            refresh();
        });
        btnSubmit.addActionListener(e -> {
            saveAnswer();
            submit();
        });

        askInit();
    }

    private void askInit() {
        String s = JOptionPane.showInputDialog(this, "Số câu muốn làm (ví dụ 5):", "10");
        if (s == null) {
            dispose();
            return;
        }
        int num = 10;
        try {
            num = Integer.parseInt(s);
        } catch (Exception ex) {
            num = 10;
        }
        try {
            questions.clear();
            questions.addAll(new QuestionDAO().getRandom(num));
            if (questions.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Chưa có câu hỏi trong DB");
                dispose();
                return;
            }
            // timer: hỏi thời gian phút
            String t = JOptionPane.showInputDialog(this, "Thời gian (phút):", "10");
            int mins = 10;
            try {
                mins = Integer.parseInt(t);
            } catch (Exception ex) {
                mins = 10;
            }
            secondsLeft = mins * 60;
            startTimer();
            index = 0;
            refresh();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage());
            dispose();
        }
    }

    private void startTimer() {
        if (swingTimer != null) {
            swingTimer.stop();
        }
        swingTimer = new javax.swing.Timer(1000, e -> {
            secondsLeft--;
            int m = secondsLeft / 60;
            int s = secondsLeft % 60;
            lblTimer.setText(String.format("%02d:%02d", m, s));
            if (secondsLeft <= 0) {
                swingTimer.stop();
                JOptionPane.showMessageDialog(QuizForm.this, "Hết giờ - tự động nộp bài");
                saveAnswer();
                submit();
            }
        });
        swingTimer.start();
    }

    private void refresh() {
        if (questions.isEmpty()) return;
        Question q = questions.get(index);
        lblQ.setText((index + 1) + ". " + q.getQuestion());
        rA.setText("A. " + q.getOptionA());
        rB.setText("B. " + q.getOptionB());
        rC.setText("C. " + q.getOptionC());
        rD.setText("D. " + q.getOptionD());
        // load answer if exists
        String chosen = answers.get(q.getId());
        rA.setSelected("A".equals(chosen));
        rB.setSelected("B".equals(chosen));
        rC.setSelected("C".equals(chosen));
        rD.setSelected("D".equals(chosen));

        // Update button states
        btnPrev.setEnabled(index > 0);
        btnNext.setEnabled(index < questions.size() - 1);
        btnSubmit.setEnabled(index == questions.size() - 1);
    }

    private void saveAnswer() {
        if (questions.isEmpty()) return;
        Question q = questions.get(index);
        String chosen = null;
        if (rA.isSelected()) chosen = "A";
        else if (rB.isSelected()) chosen = "B";
        else if (rC.isSelected()) chosen = "C";
        else if (rD.isSelected()) chosen = "D";
        if (chosen != null) {
            answers.put(q.getId(), chosen);
        }
    }

    private void submit() {
        if (swingTimer != null) {
            swingTimer.stop();
            swingTimer = null;
        }
        int correct = 0;
        StringBuilder detail = new StringBuilder();
        for (Question q : questions) {
            String chosen = answers.getOrDefault(q.getId(), "");
            boolean ok = chosen.equalsIgnoreCase(q.getCorrectAnswer());
            if (ok) correct++;
            detail.append((questions.indexOf(q) + 1)).append(". ").append(q.getQuestion()).append("\n");
            detail.append("Your: ").append(chosen).append(" | Ans: ").append(q.getCorrectAnswer()).append("\n\n");
        }
        int total = questions.size();
        String resMsg = "Kết quả: " + correct + " / " + total;
        JOptionPane.showMessageDialog(this, resMsg);
        String username = JOptionPane.showInputDialog(this, "Nhập tên (lưu kết quả):", "User");
        if (username != null && !username.trim().isEmpty()) {
            try {
                Result r = new Result(username, correct, total, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
                new ResultDAO().insert(r);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        // show review in new window
        JTextArea ta = new JTextArea(detail.toString());
        ta.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Chi tiết bài làm", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}