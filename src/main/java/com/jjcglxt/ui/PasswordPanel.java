package com.jjcglxt.ui;

import com.jjcglxt.model.User;
import com.jjcglxt.service.AuthService;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

public class PasswordPanel extends JPanel {
    private final User currentUser;
    private final AuthService authService = new AuthService();
    private final JPasswordField oldField = new JPasswordField();
    private final JPasswordField newField = new JPasswordField();
    private final JPasswordField confirmField = new JPasswordField();
    private final JButton submitBtn = new JButton("修改密码");

    public PasswordPanel(User user) {
        this.currentUser = user;
        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.anchor = GridBagConstraints.EAST;
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE; form.add(new JLabel("原密码"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; form.add(oldField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE; form.add(new JLabel("新密码"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; form.add(newField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE; form.add(new JLabel("确认新密码"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; form.add(confirmField, gbc);
        add(form, BorderLayout.CENTER);
        add(submitBtn, BorderLayout.SOUTH);
        submitBtn.addActionListener(e -> onChange());
    }

    private void onChange() {
        String old = new String(oldField.getPassword());
        String np = new String(newField.getPassword());
        String cp = new String(confirmField.getPassword());
        if (np.isEmpty()) { JOptionPane.showMessageDialog(this, "新密码不能为空", "提示", JOptionPane.WARNING_MESSAGE); return; }
        if (!np.equals(cp)) { JOptionPane.showMessageDialog(this, "两次新密码不一致", "提示", JOptionPane.WARNING_MESSAGE); return; }
        boolean ok = authService.changePassword(currentUser.getUsername(), old, np);
        if (ok) {
            JOptionPane.showMessageDialog(this, "密码修改成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            oldField.setText(""); newField.setText(""); confirmField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "原密码错误", "失败", JOptionPane.ERROR_MESSAGE);
        }
    }
}

