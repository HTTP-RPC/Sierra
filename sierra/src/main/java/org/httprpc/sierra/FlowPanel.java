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
 * Arranges components in a horizontal line, aligning contents to baseline.
 */
public class FlowPanel extends LayoutPanel {
    private class FlowLayoutManager extends AbstractLayoutManager {
        @Override
        public Dimension preferredLayoutSize(Container container) {
            var contentWidth = 0;

            var maximumAscent = 0;
            var maximumDescent = 0;

            var maximumHeight = 0;

            var n = getComponentCount();

            for (var i = 0; i < n; i++) {
                var component = getComponent(i);

                var preferredSize = component.getPreferredSize();

                contentWidth += preferredSize.width;

                var baseline = component.getBaseline(preferredSize.width, preferredSize.height);

                if (baseline >= 0) {
                    maximumAscent = Math.max(maximumAscent, baseline);
                    maximumDescent = Math.max(maximumDescent, preferredSize.height - baseline);
                }

                maximumHeight = Math.max(maximumHeight, preferredSize.height);
            }

            var insets = getInsets();

            var preferredWidth = contentWidth + getSpacing() * (n - 1) + insets.left + insets.right;
            var preferredHeight = Math.max(maximumAscent + maximumDescent, maximumHeight) + insets.top + insets.bottom;

            return new Dimension(preferredWidth, preferredHeight);
        }

        @Override
        public void layoutContainer(Container parent) {
            var size = getSize();
            var insets = getInsets();

            var height = Math.max(size.height - (insets.top + insets.bottom), 0);

            var n = getComponentCount();

            var baselines = new int[n];

            var maximumAscent = 0;
            var maximumDescent = 0;

            for (var i = 0; i < n; i++) {
                var component = getComponent(i);

                var preferredSize = component.getPreferredSize();

                component.setSize(preferredSize.width, preferredSize.height);

                var baseline = component.getBaseline(preferredSize.width, preferredSize.height);

                baselines[i] = baseline;

                if (baseline >= 0) {
                    maximumAscent = Math.max(maximumAscent, baseline);
                    maximumDescent = Math.max(maximumDescent, preferredSize.height - baseline);
                }
            }

            var x = insets.left;

            for (var i = 0; i < n; i++) {
                var component = getComponent(i);

                var y = insets.top;

                var baseline = baselines[i];

                if (baseline >= 0) {
                    y += (height - (maximumAscent + maximumDescent)) / 2 + maximumAscent - baseline;
                } else {
                    y += (height - component.getHeight()) / 2;
                }

                component.setLocation(x, y);

                x += component.getWidth() + spacing;
            }
        }
    }

    private int spacing = 4;

    /**
     * Constructs a new flow panel.
     */
    public FlowPanel() {
        setLayout(new FlowLayoutManager());
    }

    /**
     * Returns the amount of space to reserve between components. The default
     * value is 4.
     *
     * @return
     * The component spacing.
     */
    public int getSpacing() {
        return spacing;
    }

    /**
     * Sets the amount of space to reserve between components.
     *
     * @param spacing
     * The component spacing.
     */
    public void setSpacing(int spacing) {
        if (spacing < 0) {
            throw new IllegalArgumentException();
        }

        this.spacing = spacing;

        revalidate();
        repaint();
    }
}
