/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.httprpc.sierra.test;

import com.formdev.flatlaf.FlatLightLaf;
import org.httprpc.sierra.Outlet;
import org.httprpc.sierra.UILoader;
import org.httprpc.sierra.table.BasicTableModel;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.util.ResourceBundle;

import static org.httprpc.kilo.util.Collections.*;

public class BasicTableModelTest extends JFrame implements Runnable {
    public static class Row {
        private String a;
        private Double b;
        private Boolean c;

        public Row(String a, Double b) {
            this.a = a;
            this.b = b;

            c = false;
        }

        public String getA() {
            return a;
        }

        public void setA(String a) {
            this.a = a;
        }

        public Double getB() {
            return b;
        }

        public void setB(Double b) {
            this.b = b;
        }

        public Boolean isC() {
            return c;
        }

        public void setC(Boolean c) {
            this.c = c;
        }
    }

    private @Outlet JTable table = null;

    private @Outlet JButton addButton = null;
    private @Outlet JButton removeButton = null;

    private BasicTableModel<Row> tableModel = null;

    private static final ResourceBundle resourceBundle = ResourceBundle.getBundle(BasicTableModelTest.class.getName());

    private BasicTableModelTest() {
        super(resourceBundle.getString("title"));

        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    @Override
    public void run() {
        setContentPane(UILoader.load(this, "BasicTableModelTest.xml", resourceBundle));

        addButton.addActionListener(event -> addRow());

        removeButton.addActionListener(event -> removeSelectedRow());
        removeButton.setEnabled(false);

        tableModel = new BasicTableModel<>(Row.class, listOf("a", "b", "c"), listOf(
            new Row("One", 1.0),
            new Row("Two", 2.0),
            new Row("Three", 3.0),
            new Row("Four", 4.0),
            new Row("Five", 5.0)
        ));

        tableModel.setResourceBundle(resourceBundle);
        tableModel.setEditable(true);

        table.setModel(tableModel);

        table.getSelectionModel().addListSelectionListener(event -> {
            if (event.getValueIsAdjusting()) {
                return;
            }

            removeButton.setEnabled(table.getSelectedRow() != -1);
        });

        setSize(480, 360);
        setVisible(true);
    }

    private void addRow() {
        var n = tableModel.getRowCount();

        tableModel.insertRow(n, new Row("Zero", 0.0));

        var i = table.convertRowIndexToView(n);

        table.setRowSelectionInterval(i, i);

        if (table.editCellAt(i, 0)) {
            table.getEditorComponent().requestFocus();
        }
    }

    private void removeSelectedRow() {
        tableModel.deleteRow(table.convertRowIndexToModel(table.getSelectedRow()));
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();

        SwingUtilities.invokeLater(new BasicTableModelTest());
    }
}
