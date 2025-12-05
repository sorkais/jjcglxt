package com.jjcglxt.ui;

import com.jjcglxt.dao.SalesDao;
import com.jjcglxt.model.SaleRecord;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class SalesRecordPanel extends JPanel {
    private final SalesDao dao = new SalesDao();
    private final JTable table = new JTable();
    private final DefaultTableModel adminModel = new DefaultTableModel(new Object[]{"ID","账号","家具","数量","时间"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel userModel = new DefaultTableModel(new Object[]{"ID","家具","数量","时间"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final boolean admin;
    private final Integer userId;

    public SalesRecordPanel(boolean admin, Integer userId) {
        this.admin = admin; this.userId = userId;
        setLayout(new BorderLayout());
        table.setModel(admin ? adminModel : userModel);
        add(new JScrollPane(table), BorderLayout.CENTER);
        load();
    }

    private void load() {
        List<SaleRecord> list = dao.list(admin, userId);
        if (admin) adminModel.setRowCount(0); else userModel.setRowCount(0);
        for (SaleRecord r : list) {
            if (admin) adminModel.addRow(new Object[]{r.getId(), r.getUsername(), r.getFurnitureName(), r.getQuantity(), r.getCreatedAt()});
            else userModel.addRow(new Object[]{r.getId(), r.getFurnitureName(), r.getQuantity(), r.getCreatedAt()});
        }
    }

    public void reload() {
        load();
    }
}

