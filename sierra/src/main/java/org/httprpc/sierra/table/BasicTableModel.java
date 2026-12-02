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

package org.httprpc.sierra.table;

import org.httprpc.kilo.beans.BeanAdapter;

import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.TableModel;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

import static org.httprpc.kilo.util.Collections.*;
import static org.httprpc.kilo.util.Iterables.*;

/**
 * Basic table model.
 *
 * @param <R>
 * The row type.
 */
public class BasicTableModel<R> implements TableModel {
    private Map<String, BeanAdapter.Property> properties;

    private List<String> columnNames;
    private List<BeanAdapter> rows;

    private ResourceBundle resourceBundle = null;

    private boolean editable = false;

    private List<TableModelListener> tableModelListeners = new LinkedList<>();

    /**
     * Constructs a new basic table model.
     *
     * @param type
     * The row type.
     *
     * @param columnNames
     * The column names.
     *
     * @param rows
     * The row values.
     */
    public BasicTableModel(Class<R> type, List<String> columnNames, Iterable<? extends R> rows) {
        properties = BeanAdapter.getProperties(type);

        if (columnNames == null) {
            throw new IllegalArgumentException();
        }

        this.columnNames = columnNames;
        this.rows = listOf(mapAll(rows, BeanAdapter::new));
    }

    /**
     * Returns the resource bundle.
     *
     * @return
     * The resource bundle, or {@code null} if a resource bundle has not been
     * set.
     */
    public ResourceBundle getResourceBundle() {
        return resourceBundle;
    }

    /**
     * Sets the resource bundle.
     *
     * @param resourceBundle
     * The resource bundle, or {@code null} for no resource bundle.
     */
    public void setResourceBundle(ResourceBundle resourceBundle) {
        this.resourceBundle = resourceBundle;
    }

    /**
     * Indicates that the model is editable.
     *
     * @return
     * {@code true} if the model is editable; {@code false}, otherwise.
     */
    public boolean isEditable() {
        return editable;
    }

    /**
     * Toggles editability.
     *
     * @param editable
     * {@code true} to enable editing; {@code false} to disable it.
     */
    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    /**
     * Returns the row at a given index.
     *
     * @param index
     * The row index.
     *
     * @return
     * The row value.
     */
    @SuppressWarnings("unchecked")
    public R getRow(int index) {
        return (R)rows.get(index).getBean();
    }

    /**
     * Inserts a new row.
     *
     * @param index
     * The row index.
     *
     * @param row
     * The row value.
     */
    public void insertRow(int index, R row) {
        rows.add(index, new BeanAdapter(row));

        var event = new TableModelEvent(this, index, index, TableModelEvent.ALL_COLUMNS, TableModelEvent.INSERT);

        for (var listener : tableModelListeners) {
            listener.tableChanged(event);
        }
    }

    /**
     * Updates an existing row.
     *
     * @param index
     * The row index.
     *
     * @param row
     * The row value.
     */
    public void updateRow(int index, R row) {
        rows.set(index, new BeanAdapter(row));

        var event = new TableModelEvent(this, index, index, TableModelEvent.ALL_COLUMNS, TableModelEvent.UPDATE);

        for (var listener : tableModelListeners) {
            listener.tableChanged(event);
        }
    }

    /**
     * Deletes a row.
     *
     * @param index
     * The row index.
     */
    public void deleteRow(int index) {
        rows.remove(index);

        var event = new TableModelEvent(this, index, index, TableModelEvent.ALL_COLUMNS, TableModelEvent.DELETE);

        for (var listener : tableModelListeners) {
            listener.tableChanged(event);
        }
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.size();
    }

    @Override
    public String getColumnName(int columnIndex) {
        var columnName = columnNames.get(columnIndex);

        return (resourceBundle == null) ? columnName : resourceBundle.getString(columnName);
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return properties.get(columnNames.get(columnIndex)).getAccessor().getReturnType();
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return editable && properties.get(columnNames.get(columnIndex)).getMutator() != null;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return rows.get(rowIndex).get(columnNames.get(columnIndex));
    }

    @Override
    public void setValueAt(Object value, int rowIndex, int columnIndex) {
        rows.get(rowIndex).put(columnNames.get(columnIndex), value);

        var event = new TableModelEvent(this, rowIndex, rowIndex, columnIndex);

        for (var listener : tableModelListeners) {
            listener.tableChanged(event);
        }
    }

    /**
     * Sorts the table model.
     *
     * @param columnName
     * The name of the column to sort by.
     */
    @SuppressWarnings("unchecked")
    public void sortBy(String columnName, boolean ascending) {
        if (columnName == null) {
            throw new IllegalArgumentException();
        }

        var columnType = properties.get(columnName).getAccessor().getReturnType();

        if (!Comparable.class.isAssignableFrom(columnType)) {
            throw new IllegalArgumentException();
        }

        Comparator<BeanAdapter> comparator = Comparator.comparing(row -> (Comparable<Object>)row.get(columnName));

        if (!ascending) {
            comparator = comparator.reversed();
        }

        rows.sort(comparator);

        var event = new TableModelEvent(this);

        for (var listener : tableModelListeners) {
            listener.tableChanged(event);
        }
    }

    @Override
    public void addTableModelListener(TableModelListener listener) {
        tableModelListeners.add(listener);
    }

    @Override
    public void removeTableModelListener(TableModelListener listener) {
        tableModelListeners.remove(listener);
    }
}
