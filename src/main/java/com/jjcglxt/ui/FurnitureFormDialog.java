package com.jjcglxt.ui;

import com.jjcglxt.model.Furniture;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class FurnitureFormDialog extends JDialog {
    private final JTextField nameField = new JTextField();
    private final JTextField categoryField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField stockField = new JTextField();
    private final JTextField descField = new JTextField();
    private final JButton okBtn = new JButton("确定");
    private final JButton cancelBtn = new JButton("取消");
    private Furniture result;

    public Furniture openForCreate(java.awt.Component parent, Integer userId) {
        setTitle("新增家具");
        setup(parent, null);
        setVisible(true);
        if (result != null) result.setUserId(userId);
        return result;
    }

    public Furniture openForEdit(java.awt.Component parent, Furniture f) {
        setTitle("编辑家具");
        setup(parent, f);
        setVisible(true);
        if (result != null) { result.setId(f.getId()); result.setUserId(f.getUserId()); }
        return result;
    }

    private void setup(java.awt.Component parent, Furniture f) {
        setModal(true);
        setSize(new Dimension(520, 320));
        setLocationRelativeTo(parent);
        JPanel form = new JPanel(new GridBagLayout());
        JLabel nLabel = new JLabel("名称");
        JLabel cLabel = new JLabel("类别");
        JLabel pLabel = new JLabel("价格");
        JLabel sLabel = new JLabel("库存");
        JLabel dLabel = new JLabel("描述");
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 12, 8, 12);
        gbc.anchor = GridBagConstraints.EAST;
        if (f != null) {
            nameField.setText(f.getName());
            categoryField.setText(f.getCategory());
            priceField.setText(String.valueOf(f.getPrice()));
            stockField.setText(String.valueOf(f.getStock()));
            descField.setText(f.getDescription());
        }
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        form.add(nLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        form.add(cLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(categoryField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        form.add(pLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(priceField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        form.add(sLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(stockField, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0; gbc.fill = GridBagConstraints.NONE;
        form.add(dLabel, gbc);
        gbc.gridx = 1; gbc.gridy = 4; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        form.add(descField, gbc);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        actions.add(okBtn);
        actions.add(cancelBtn);
        add(form, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
        okBtn.addActionListener(e -> onOk());
        cancelBtn.addActionListener(e -> onCancel());
    }

    private void onOk() {
        try {
            String name = nameField.getText().trim();
            String category = categoryField.getText().trim();
            double price = Double.parseDouble(priceField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            String desc = descField.getText().trim();
            result = new com.jjcglxt.model.Furniture(null, name, category, price, stock, desc, null, null, null);
            dispose();
        } catch (Exception ex) {
            result = null;
            dispose();
        }
    }

    private void onCancel() {
        result = null;
        dispose();
    }
}

