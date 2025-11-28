package bin.ui;

import javax.swing.*;
import java.awt.*;

public class MainMenu extends JFrame {
    public MainMenu() {
        setTitle("Java Quiz App - Main Menu");
        setSize(400, 220);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Ứng dụng Quiz Offline", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        JPanel p = new JPanel();
        p.setLayout(new GridLayout(3, 1, 10, 10));
        JButton btnManage = new JButton("Quản lý ngân hàng câu hỏi");
        JButton btnQuiz = new JButton("Làm bài trắc nghiệm");
        JButton btnResults = new JButton("Xem kết quả");

        p.add(btnManage); p.add(btnQuiz); p.add(btnResults);
        add(p, BorderLayout.CENTER);

        btnManage.addActionListener(e -> {
            QuestionManager qm = new QuestionManager();
            qm.setVisible(true);
        });

        btnQuiz.addActionListener(e -> {
            QuizForm qf = new QuizForm();
            qf.setVisible(true);
        });

        btnResults.addActionListener(e -> {
            ResultScreen rs = new ResultScreen();
            rs.setVisible(true);
        });
    }
}
