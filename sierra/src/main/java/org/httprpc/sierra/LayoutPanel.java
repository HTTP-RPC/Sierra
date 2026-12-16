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

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.LayoutManager2;
import java.awt.Rectangle;
import java.util.function.Consumer;

/**
 * Abstract base class for layout panels.
 */
public abstract class LayoutPanel extends JPanel implements Scrollable {
    /**
     * Abstract base class for layout managers.
     */
    protected abstract static class AbstractLayoutManager implements LayoutManager2 {
        @Override
        public void addLayoutComponent(String name, Component component) {
            // No-op
        }

        @Override
        public void addLayoutComponent(Component component, Object constraints) {
            // No-op
        }

        @Override
        public void removeLayoutComponent(Component component) {
            // No-op
        }

        @Override
        public void invalidateLayout(Container container) {
            // No-op
        }

        @Override
        public float getLayoutAlignmentX(Container container) {
            return 0;
        }

        @Override
        public float getLayoutAlignmentY(Container container) {
            return 0;
        }

        @Override
        public Dimension minimumLayoutSize(Container container) {
            return new Dimension(0, 0);
        }

        @Override
        public Dimension maximumLayoutSize(Container container) {
            return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
        }
    }

    private boolean scrollableTracksViewportWidth = false;
    private boolean scrollableTracksViewportHeight = false;

    private static final int SCROLLABLE_UNIT_INCREMENT = 24;

    /**
     * Constructs a new layout panel.
     */
    public LayoutPanel() {
        super(null, false);

        setOpaque(false);
    }

    /**
     * Adds a component to the layout panel.
     *
     * @param <T>
     * The component type.
     *
     * @param component
     * The component to add.
     *
     * @param builder
     * The builder to apply to the component.
     */
    public <T extends JComponent> void add(T component, Consumer<? super T> builder) {
        add(component, builder, null);
    }

    /**
     * Adds a component to the layout panel.
     *
     * @param <T>
     * The component type.
     *
     * @param component
     * The component to add.
     *
     * @param builder
     * The builder to apply to the component.
     *
     * @param constraints
     * The layout constraints.
     */
    public <T extends JComponent> void add(T component, Consumer<? super T> builder, Object constraints) {
        if (component == null || builder == null) {
            throw new IllegalArgumentException();
        }

        builder.accept(component);

        add(component, constraints);
    }

    @Override
    protected void addImpl(Component component, Object constraints, int index) {
        super.addImpl(component, constraints, index);

        revalidate();
        repaint();
    }

    @Override
    public void remove(int index) {
        super.remove(index);

        revalidate();
        repaint();
    }

    @Override
    public void removeAll() {
        super.removeAll();

        revalidate();
        repaint();
    }

    @Override
    public void paint(Graphics graphics) {
        graphics = getComponentGraphics(graphics).create();

        paintComponent(graphics);
        paintChildren(graphics);
        paintBorder(graphics);

        graphics.dispose();
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
        return SCROLLABLE_UNIT_INCREMENT;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
        return SCROLLABLE_UNIT_INCREMENT * 4;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return scrollableTracksViewportWidth;
    }

    /**
     * Toggles viewport width tracking.
     *
     * @param scrollableTracksViewportWidth
     * {@code true} to enable viewport width tracking; {@code false} to disable
     * it.
     */
    public void setScrollableTracksViewportWidth(boolean scrollableTracksViewportWidth) {
        this.scrollableTracksViewportWidth = scrollableTracksViewportWidth;

        revalidate();
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return scrollableTracksViewportHeight;
    }

    /**
     * Toggles viewport height tracking.
     *
     * @param scrollableTracksViewportHeight
     * {@code true} to enable viewport height tracking; {@code false} to
     * disable it.
     */
    public void setScrollableTracksViewportHeight(boolean scrollableTracksViewportHeight) {
        this.scrollableTracksViewportHeight = scrollableTracksViewportHeight;

        revalidate();
    }

    @Override
    public int getBaseline(int width, int height) {
        setSize(width, height);
        validate();

        var n = getComponentCount();

        for (var i = 0; i < n; i++) {
            var component = getComponent(i);

            var baselineResizeBehavior = component.getBaselineResizeBehavior();

            if (baselineResizeBehavior != BaselineResizeBehavior.OTHER) {
                var baseline = component.getBaseline(component.getWidth(), component.getHeight());

                if (baseline >= 0) {
                    return component.getY() + baseline;
                }
            }
        }

        return -1;
    }

    @Override
    public BaselineResizeBehavior getBaselineResizeBehavior() {
        var n = getComponentCount();

        for (var i = 0; i < n; i++) {
            var component = getComponent(i);

            var baselineResizeBehavior = component.getBaselineResizeBehavior();

            if (baselineResizeBehavior != BaselineResizeBehavior.OTHER) {
                return baselineResizeBehavior;
            }
        }

        return BaselineResizeBehavior.OTHER;
    }
}
