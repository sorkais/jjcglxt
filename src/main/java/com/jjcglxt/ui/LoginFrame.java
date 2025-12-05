package com.jjcglxt.ui;

import com.jjcglxt.model.User;
import com.jjcglxt.service.AuthService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.FlowLayout;
import java.util.Optional;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JButton loginBtn = new JButton("登录");
    private final JButton registerBtn = new JButton("注册");
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("家具城管理系统 - 登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(new Dimension(420, 240));
        setLocationRelativeTo(null);
        JPanel form = new JPanel(new GridBagLayout());
        JLabel uLabel = new JLabel("用户名");
        JLabel pLabel = new JLabel("密码");
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.anchor = GridBagConstraints.EAST;
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        form.add(uLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        form.add(pLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(passwordField, gbc);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        actions.add(loginBtn);
        actions.add(registerBtn);
        add(form, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        loginBtn.addActionListener(e -> onLogin());
        registerBtn.addActionListener(e -> onRegister());
    }

    private void onLogin() {
        String u = usernameField.getText().trim();
        String p = new String(passwordField.getPassword());
        Optional<User> user = authService.login(u, p);
        if (user.isPresent()) {
            dispose();
            new MainFrame(user.get()).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "用户名或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onRegister() {
        new RegisterFrame().setVisible(true);
    }
}

