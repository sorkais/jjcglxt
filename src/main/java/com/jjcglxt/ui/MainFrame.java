package com.jjcglxt.ui;

import com.jjcglxt.model.Role;
import com.jjcglxt.model.User;
import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class MainFrame extends JFrame {
    private final User currentUser;
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("家具城管理系统 - " + (user.getRole() == Role.管理员 ? "管理员" : "用户") + "：" + user.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        boolean isAdmin = user.getRole() == Role.管理员;
        FurniturePanel furniturePanel = new FurniturePanel(isAdmin, user.getId());
        tabs.addTab("家具管理", furniturePanel);
        if (isAdmin) {
            tabs.addTab("用户管理", new UsersPanel());
        }
        SalesRecordPanel salesPanel = new SalesRecordPanel(isAdmin, user.getId());
        tabs.addTab("销售记录", salesPanel);
        tabs.addTab("密码修改", new PasswordPanel(user));
        add(tabs, BorderLayout.CENTER);
        furniturePanel.setOnSalesChanged(() -> salesPanel.reload());
        tabs.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                int idx = tabs.getSelectedIndex();
                if (idx >= 0 && tabs.getTitleAt(idx).equals("销售记录")) {
                    salesPanel.reload();
                }
            }
        });
    }
}

