package com.jjcglxt.ui;

import com.jjcglxt.dao.UserDao;
import com.jjcglxt.model.Role;
import com.jjcglxt.model.User;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class UsersPanel extends JPanel {
    private final UserDao dao = new UserDao();
    private final JTable table = new JTable();
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID","用户名","角色","创建时间"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTextField searchField = new JTextField(20);
    private final JButton searchBtn = new JButton("搜索");
    private final JButton refreshBtn = new JButton("刷新");
    private final JButton addBtn = new JButton("新增用户");
    private final JButton delBtn = new JButton("删除用户");
    private final JButton roleBtn = new JButton("修改角色");

    public UsersPanel() {
        setLayout(new BorderLayout());
        table.setModel(model);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(searchField);
        top.add(searchBtn);
        top.add(refreshBtn);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actions.add(addBtn);
        actions.add(roleBtn);
        actions.add(delBtn);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        searchBtn.addActionListener(e -> load(searchField.getText().trim()));
        refreshBtn.addActionListener(e -> load(null));
        addBtn.addActionListener(e -> onAdd());
        delBtn.addActionListener(e -> onDelete());
        roleBtn.addActionListener(e -> onRole());
        load(null);
    }

    private void load(String keyword) {
        List<User> list = dao.list(keyword);
        model.setRowCount(0);
        for (User u : list) {
            model.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole().toString(), u.getCreatedAt()});
        }
    }

    private void onAdd() {
        String username = JOptionPane.showInputDialog(this, "输入用户名");
        if (username == null || username.trim().isEmpty()) return;
        String password = JOptionPane.showInputDialog(this, "输入初始密码");
        if (password == null || password.isEmpty()) return;
        Role role = (Role) JOptionPane.showInputDialog(this, "选择角色", "角色", JOptionPane.PLAIN_MESSAGE, null, Role.values(), Role.用户);
        if (role == null) return;
        try {
            dao.createWithPlainPassword(username.trim(), password, role);
            load(null);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "创建失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请选择要删除的用户", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(this, "确认删除用户ID " + id + "?", "确认", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            dao.deleteById(id);
            load(null);
        }
    }

    private void onRole() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请选择要修改的用户", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        Role current = Role.fromString(model.getValueAt(row, 2).toString());
        JComboBox<Role> combo = new JComboBox<>(Role.values());
        combo.setSelectedItem(current);
        int ret = JOptionPane.showConfirmDialog(this, combo, "选择新角色", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ret == JOptionPane.OK_OPTION) {
            Role newRole = (Role) combo.getSelectedItem();
            dao.updateRole(id, newRole);
            load(null);
        }
    }
}

