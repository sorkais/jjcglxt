package com.jjcglxt.ui;

import com.jjcglxt.dao.FurnitureDao;
import com.jjcglxt.model.Furniture;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class FurniturePanel extends JPanel {
    private final FurnitureDao dao = new FurnitureDao();
    private final JTable table = new JTable();
    private final DefaultTableModel model = new DefaultTableModel(new Object[]{"ID","名称","类别","价格","库存","卖出数量","所属用户","描述","创建时间","更新时间"}, 0) {
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTextField searchField = new JTextField(20);
    private final JButton searchBtn = new JButton("搜索");
    private final JButton refreshBtn = new JButton("刷新");
    private final JButton addBtn = new JButton("新增");
    private final JButton editBtn = new JButton("编辑");
    private final JButton deleteBtn = new JButton("删除");
    private final JButton sellBtn = new JButton("销售");
    private final boolean admin;
    private final Integer currentUserId;
    private Runnable onSalesChanged;

    public FurniturePanel(boolean admin, Integer currentUserId) {
        this.admin = admin;
        this.currentUserId = currentUserId;
        setLayout(new BorderLayout());
        table.setModel(model);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(searchField);
        top.add(searchBtn);
        top.add(refreshBtn);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(sellBtn);
        actions.add(deleteBtn);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        addBtn.setEnabled(true);
        editBtn.setEnabled(true);
        deleteBtn.setEnabled(true);
        searchBtn.addActionListener(e -> load(searchField.getText().trim()));
        refreshBtn.addActionListener(e -> load(null));
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
        sellBtn.addActionListener(e -> onSell());
        load(null);
    }

    private void load(String keyword) {
        List<Furniture> list = dao.list(keyword, admin ? null : currentUserId);
        model.setRowCount(0);
        for (Furniture f : list) {
            model.addRow(new Object[]{f.getId(), f.getName(), f.getCategory(), f.getPrice(), f.getStock(), f.getSoldCount(), f.getOwnerUsername(), f.getDescription(), f.getCreatedAt(), f.getUpdatedAt()});
        }
    }

    private void onAdd() {
        FurnitureFormDialog d = new FurnitureFormDialog();
        Furniture f = d.openForCreate(this, currentUserId);
        if (f != null) {
            dao.insert(f);
            load(null);
        }
    }

    private void onEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请选择要编辑的行", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Furniture f = new Furniture(
                (Integer) model.getValueAt(row, 0),
                (String) model.getValueAt(row, 1),
                (String) model.getValueAt(row, 2),
                Double.parseDouble(model.getValueAt(row, 3).toString()),
                Integer.parseInt(model.getValueAt(row, 4).toString()),
                (String) model.getValueAt(row, 7),
                admin ? null : currentUserId,
                null,
                null
        );
        FurnitureFormDialog d = new FurnitureFormDialog();
        Furniture updated = d.openForEdit(this, f);
        if (updated != null) {
            dao.update(updated);
            load(null);
        }
    }

    private void onDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请选择要删除的行", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        int ok = JOptionPane.showConfirmDialog(this, "确认删除编号 " + id + " 的家具？", "确认", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            dao.delete(id);
            load(null);
        }
    }

    private void onSell() {
        if (admin) {
            JOptionPane.showMessageDialog(this, "仅用户可进行销售操作", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "请选择要销售的家具", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        int stock = Integer.parseInt(model.getValueAt(row, 4).toString());
        String input = JOptionPane.showInputDialog(this, "输入销售数量");
        if (input == null) return;
        try {
            int qty = Integer.parseInt(input.trim());
            if (qty <= 0) { JOptionPane.showMessageDialog(this, "数量必须为正整数", "提示", JOptionPane.WARNING_MESSAGE); return; }
            if (qty > stock) { JOptionPane.showMessageDialog(this, "库存不足", "提示", JOptionPane.WARNING_MESSAGE); return; }
            com.jjcglxt.dao.SalesDao sdao = new com.jjcglxt.dao.SalesDao();
            com.jjcglxt.dao.FurnitureDao fdao = new com.jjcglxt.dao.FurnitureDao();
            fdao.updateStock(id, stock - qty);
            sdao.createSale(id, currentUserId, qty);
            load(null);
            if (onSalesChanged != null) onSalesChanged.run();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "请输入有效的整数", "提示", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void setOnSalesChanged(Runnable r) {
        this.onSalesChanged = r;
    }
}

