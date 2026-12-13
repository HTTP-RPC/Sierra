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

import java.awt.Container;
import java.awt.Dimension;

/**
 * Arranges components in a vertical line, horizontally justifying content.
 */
public class ColumnPanel extends BoxPanel {
    private class ColumnLayoutManager extends AbstractLayoutManager {
        @Override
        public Dimension preferredLayoutSize(Container container) {
            var contentWidth = 0;

            var fixedHeight = 0;
            var variableHeight = 0;

            var totalWeight = 0.0;

            var n = getComponentCount();

            for (var i = 0; i < n; i++) {
                var weight = getWeight(i);

                if (!Double.isNaN(weight)) {
                    totalWeight += weight;
                }
            }

            for (var i = 0; i < n; i++) {
                var component = getComponent(i);

                var preferredSize = component.getPreferredSize();

                contentWidth = Math.max(contentWidth, preferredSize.width);

                var weight = getWeight(i);

                if (Double.isNaN(weight)) {
                    fixedHeight += preferredSize.height;
                } else {
                    variableHeight = Math.max(variableHeight, (int)Math.ceil(preferredSize.height * (totalWeight / weight)));
                }
            }

            var insets = getInsets();

            var preferredWidth = contentWidth + insets.left + insets.right;
            var preferredHeight = fixedHeight + variableHeight + getSpacing() * (n - 1) + insets.top + insets.bottom;

            return new Dimension(preferredWidth, preferredHeight);
        }

        @Override
        public void layoutContainer(Container container) {
            var size = getSize();
            var insets = getInsets();

            var width = Math.max(size.width - (insets.left + insets.right), 0);
            var height = Math.max(size.height - (insets.top + insets.bottom), 0);

            var fixedHeight = 0;
            var totalAlignmentY = 0.0;

            var totalWeight = 0.0;

            var n = getComponentCount();

            for (var i = 0; i < n; i++) {
                var component = getComponent(i);

                var weight = getWeight(i);

                if (Double.isNaN(weight)) {
                    component.setSize(width, Integer.MAX_VALUE);
                    component.setSize(width, component.getPreferredSize().height);

                    fixedHeight += component.getHeight();

                    totalAlignmentY += component.getAlignmentY();
                } else {
                    component.setSize(width, 0);

                    totalWeight += weight;
                }
            }

            var spacing = getSpacing();

            fixedHeight += spacing * (n - 1);

            var excessHeight = Math.max(height - fixedHeight, 0);

            var remainingHeight = excessHeight;

            var y = insets.top;

            for (var i = 0; i < n; i++) {
                var component = getComponent(i);

                var weight = getWeight(i);

                if (Double.isNaN(weight)) {
                    if (height < fixedHeight) {
                        var delta = (int)Math.round((fixedHeight - height) * (component.getAlignmentY() / totalAlignmentY));

                        component.setSize(new Dimension(component.getWidth(), Math.max(component.getHeight() - delta, 0)));
                    }
                } else if (i < n - 1) {
                    component.setSize(component.getWidth(), (int)Math.round(excessHeight * (weight / totalWeight)));

                    remainingHeight -= component.getHeight();
                } else {
                    component.setSize(component.getWidth(), remainingHeight);
                }

                component.setLocation(insets.left, y);

                y += component.getHeight() + spacing;
            }
        }
    }

    /**
     * Constructs a new column panel.
     */
    public ColumnPanel() {
        setLayout(new ColumnLayoutManager());
    }
}
