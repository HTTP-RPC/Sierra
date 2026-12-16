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

package org.httprpc.sierra;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

import static org.httprpc.kilo.util.Collections.*;
import static org.httprpc.kilo.util.Iterables.*;
import static org.httprpc.kilo.util.Optionals.*;

/**
 * Arranges components in a tabular grid.
 */
public class TablePanel extends LayoutPanel {
    private class TableLayoutManager extends AbstractLayoutManager {
        @Override
        public Dimension preferredLayoutSize(Container container) {
            var insets = getInsets();

            var columnWidths = listOf(iterableOf(0, columnCount));

            var contentHeight = 0;
            var rowCount = 0;

            var columnIndex = 0;

            var maximumAscent = 0;
            var maximumDescent = 0;

            var maximumHeight = 0;

            var n = getComponentCount();

            for (var i = 0; i < n; i++) {
                var component = getComponent(i);

                component.setSize(0, 0);

                var preferredSize = component.getPreferredSize();

                var columnSpan = getColumnSpan(i, columnIndex);

                if (columnSpan == 1) {
                    columnWidths.set(columnIndex, Math.max(columnWidths.get(columnIndex), preferredSize.width));
                }

                var baseline = component.getBaseline(preferredSize.width, preferredSize.height);

                if (baseline >= 0) {
                    maximumAscent = Math.max(maximumAscent, baseline);
                    maximumDescent = Math.max(maximumDescent, preferredSize.height - baseline);
                }

                maximumHeight = Math.max(maximumHeight, preferredSize.height);

                columnIndex += columnSpan;

                if (columnIndex == columnCount || i == n - 1) {
                    contentHeight += Math.max(maximumAscent + maximumDescent, maximumHeight);
                    rowCount++;

                    columnIndex = 0;

                    maximumAscent = 0;
                    maximumDescent = 0;

                    maximumHeight = 0;
                }
            }

            adjustColumnWidths(columnWidths);

            var preferredWidth = sumOf(columnWidths, Integer::intValue) + horizontalSpacing * (columnCount - 1) + insets.left + insets.right;
            var preferredHeight = contentHeight + verticalSpacing * (rowCount - 1) + insets.top + insets.bottom;

            return new Dimension(preferredWidth, preferredHeight);
        }

        @Override
        public void layoutContainer(Container parent) {
            var insets = getInsets();

            var columnWidths = listOf(iterableOf(0, columnCount));

            var maximumRowAscents = new ArrayList<Integer>();
            var maximumRowDescents = new ArrayList<Integer>();

            var rowHeights = new ArrayList<Integer>();

            var columnIndex = 0;

            var maximumAscent = 0;
            var maximumDescent = 0;

            var maximumHeight = 0;

            var n = getComponentCount();

            var baselines = new int[n];

            for (var i = 0; i < n; i++) {
                var component = getComponent(i);

                component.setSize(0, 0);

                var preferredSize = component.getPreferredSize();

                var columnSpan = getColumnSpan(i, columnIndex);

                if (columnSpan == 1) {
                    columnWidths.set(columnIndex, Math.max(columnWidths.get(columnIndex), preferredSize.width));
                }

                var baseline = component.getBaseline(preferredSize.width, preferredSize.height);

                if (baseline >= 0) {
                    maximumAscent = Math.max(maximumAscent, baseline);
                    maximumDescent = Math.max(maximumDescent, preferredSize.height - baseline);
                }

                maximumHeight = Math.max(maximumHeight, preferredSize.height);

                baselines[i] = baseline;

                columnIndex += columnSpan;

                if (columnIndex == columnCount || i == n - 1) {
                    maximumRowAscents.add(maximumAscent);
                    maximumRowDescents.add(maximumDescent);

                    rowHeights.add(Math.max(maximumAscent + maximumDescent, maximumHeight));

                    columnIndex = 0;

                    maximumAscent = 0;
                    maximumDescent = 0;

                    maximumHeight = 0;
                }
            }

            adjustColumnWidths(columnWidths);

            columnIndex = 0;

            var x = insets.left;
            var y = insets.top;

            var rowIndex = 0;

            for (var i = 0; i < n; i++) {
                var component = getComponent(i);

                var columnSpan = getColumnSpan(i, columnIndex);

                var cellWidth = 0;

                for (var j = 0; j < columnSpan; j++) {
                    cellWidth += columnWidths.get(columnIndex);

                    columnIndex++;
                }

                var cellHeight = component.getPreferredSize().height;

                component.setSize(cellWidth + horizontalSpacing * (columnSpan - 1), cellHeight);

                var rowHeight = rowHeights.get(rowIndex);

                var baseline = baselines[i];

                if (baseline >= 0) {
                    var maximumRowAscent = maximumRowAscents.get(rowIndex);
                    var maximumRowDescent = maximumRowDescents.get(rowIndex);

                    component.setLocation(x, y + (rowHeight - (maximumRowAscent + maximumRowDescent)) / 2 + maximumRowAscent - baseline);
                } else {
                    component.setLocation(x, y + (rowHeight - component.getHeight()) / 2);
                }

                if (columnIndex == columnCount) {
                    columnIndex = 0;

                    x = insets.left;

                    y += rowHeight + verticalSpacing;

                    rowIndex++;
                } else {
                    x += component.getWidth() + horizontalSpacing;
                }
            }
        }

        private int getColumnSpan(int i, int columnIndex) {
            return Math.min(coalesce(columnSpans.get(i), () -> 1), columnCount - columnIndex);
        }

        private void adjustColumnWidths(List<Integer> columnWidths) {
            var columnIndex = 0;

            var n = getComponentCount();

            for (var i = 0; i < n; i++) {
                var component = getComponent(i);

                var preferredSize = component.getPreferredSize();

                var columnSpan = getColumnSpan(i, columnIndex);

                var cellWidth = 0;

                for (var j = 0; j < columnSpan; j++) {
                    cellWidth += columnWidths.get(columnIndex);

                    columnIndex++;
                }

                cellWidth += horizontalSpacing * (columnSpan - 1);

                var delta = preferredSize.width - cellWidth;

                if (delta > 0) {
                    columnWidths.set(columnIndex - 1, columnWidths.get(columnIndex - 1) + delta);
                }

                if (columnIndex == columnCount) {
                    columnIndex = 0;
                }
            }
        }
    }

    private List<Integer> columnSpans = new ArrayList<>();

    private int columnCount = 1;

    private int horizontalSpacing = 4;
    private int verticalSpacing = 4;

    /**
     * Constructs a new table panel.
     */
    public TablePanel() {
        setLayout(new TableLayoutManager());
    }

    @Override
    protected void addImpl(Component component, Object constraints, int index) {
        super.addImpl(component, constraints, index);

        var columnSpan = (Integer)constraints;

        if (columnSpan != null && columnSpan < 1) {
            throw new IllegalArgumentException();
        }

        columnSpans.add(index == -1 ? columnSpans.size() : index, columnSpan);
    }

    /**
     * Returns the column count. The default value is 1.
     *
     * @return
     * The column count.
     */
    public int getColumnCount() {
        return columnCount;
    }

    /**
     * Sets the column count.
     *
     * @param columnCount
     * The column count.
     */
    public void setColumnCount(int columnCount) {
        if (columnCount < 1) {
            throw new IllegalArgumentException();
        }

        this.columnCount = columnCount;

        revalidate();
        repaint();
    }

    /**
     * Returns the amount of horizontal space to reserve between components.
     * The default value is 4.
     *
     * @return
     * The horizontal spacing.
     */
    public int getHorizontalSpacing() {
        return horizontalSpacing;
    }

    /**
     * Sets the amount of horizontal space to reserve between components.
     *
     * @param horizontalSpacing
     * The horizontal spacing.
     */
    public void setHorizontalSpacing(int horizontalSpacing) {
        if (horizontalSpacing < 0) {
            throw new IllegalArgumentException();
        }

        this.horizontalSpacing = horizontalSpacing;

        revalidate();
        repaint();
    }

    /**
     * Returns the amount of vertical space to reserve between components. The
     * default value is 4.
     *
     * @return
     * The vertical spacing.
     */
    public int getVerticalSpacing() {
        return verticalSpacing;
    }

    /**
     * Sets the amount of vertical space to reserve between components.
     *
     * @param verticalSpacing
     * The vertical spacing.
     */
    public void setVerticalSpacing(int verticalSpacing) {
        if (verticalSpacing < 0) {
            throw new IllegalArgumentException();
        }

        this.verticalSpacing = verticalSpacing;

        revalidate();
        repaint();
    }
}
