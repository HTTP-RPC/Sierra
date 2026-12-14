/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS"BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.httprpc.sierra.test;

import com.formdev.flatlaf.FlatLightLaf;
import org.httprpc.sierra.BasicListModel;
import org.httprpc.sierra.ColumnPanel;
import org.httprpc.sierra.Outlet;
import org.httprpc.sierra.RowPanel;
import org.httprpc.sierra.Spacer;
import org.httprpc.sierra.UILoader;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.List;

import static org.httprpc.kilo.util.Collections.*;

public class CellRendererTest extends JFrame implements Runnable {
    private record Flag(
        UILoader.SVGIcon icon,
        String name,
        String description
    ) {
        static Flag of(String iconName, String name, String description) {
            var icon = UILoader.createSVGIcon(Flag.class.getResource(String.format("flags/%s", iconName)));

            icon.setIconSize(ICON_SIZE, ICON_SIZE);

            return new Flag(icon, name, description);
        }
    }

    private static class FlagCellRenderer extends RowPanel implements ListCellRenderer<Flag> {
        JLabel iconLabel;
        JLabel nameLabel;
        JLabel descriptionLabel;

        FlagCellRenderer() {
            setOpaque(true);

            setSpacing(4);

            add(new ColumnPanel(), columnPanel -> {
                columnPanel.add(new JLabel(), label -> {
                    label.setPreferredSize(new Dimension(ICON_SIZE, ICON_SIZE));

                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setVerticalAlignment(SwingConstants.CENTER);

                    label.setBorder(UILoader.createRoundedLineBorder(UIManager.getColor("List.selectionInactiveBackground"),
                        new BasicStroke(1,
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND), 4));

                    iconLabel = label;
                });

                columnPanel.add(new Spacer(), 1.0);
            });

            add(new ColumnPanel(), columnPanel -> {
                columnPanel.add(new JLabel(), label -> {
                    label.putClientProperty("FlatLaf.styleClass", "h4");

                    nameLabel = label;
                });

                columnPanel.add(new JLabel(), label -> descriptionLabel = label);
            }, 1.0);

            setBorder(new EmptyBorder(4, 4, 4, 4));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Flag> list,
            Flag value, int index,
            boolean selected, boolean cellHasFocus) {
            iconLabel.setIcon(value.icon());
            nameLabel.setText(value.name());
            descriptionLabel.setText(value.description());

            Color background;
            Color foreground;
            if (selected) {
                background = list.getSelectionBackground();
                foreground = list.getSelectionForeground();
            } else {
                background = list.getBackground();
                foreground = list.getForeground();
            }

            setBackground(background);

            nameLabel.setForeground(foreground);
            descriptionLabel.setForeground(foreground);

            return this;
        }
    }

    private @Outlet JList<Flag> flagList = null;

    private List<Flag> flags = listOf(
        Flag.of("alpha.svg", "Alpha", "I have a diver down; keep well clear at slow speed."),
        Flag.of("bravo.svg", "Bravo", "I am taking in or discharging or carrying dangerous goods."),
        Flag.of("charlie.svg", "Charlie", "Affirmative."),
        Flag.of("delta.svg", "Delta", "Keep clear of me; I am maneuvering with difficulty."),
        Flag.of("echo.svg", "Echo", "I am altering my course to starboard."),
        Flag.of("foxtrot.svg", "Foxtrot", "I am disabled; communicate with me."),
        Flag.of("golf.svg", "Golf", "I require a pilot."),
        Flag.of("hotel.svg", "Hotel", "I have a pilot on board."),
        Flag.of("india.svg", "India", "I am altering my course to port."),
        Flag.of("juliet.svg", "Juliet", "I am leaking dangerous cargo."),
        Flag.of("kilo.svg", "Kilo", "I wish to communicate with you."),
        Flag.of("lima.svg", "Lima", "You should stop your vessel instantly."),
        Flag.of("mike.svg", "Mike", "My vessel is stopped and making no way through the water."),
        Flag.of("november.svg", "November", "Negative."),
        Flag.of("oscar.svg", "Oscar", "Man overboard."),
        Flag.of("papa.svg", "Papa", "My nets have come fast upon an obstruction."),
        Flag.of("quebec.svg", "Quebec", "My vessel is \"healthy\" and I request free pratique."),
        Flag.of("romeo.svg", "Romeo", "No ICS meaning as single flag."),
        Flag.of("sierra.svg", "Sierra", "I am operating astern propulsion."),
        Flag.of("tango.svg", "Tango", "Keep clear of me."),
        Flag.of("uniform.svg", "Uniform", "You are running into danger."),
        Flag.of("victor.svg", "Victor", "I require assistance."),
        Flag.of("whisky.svg", "Whiskey", "I require medical assistance."),
        Flag.of("xray.svg", "Xray", "Stop carrying out your intentions and watch for my signals."),
        Flag.of("yankee.svg", "Yankee", "I am dragging my anchor."),
        Flag.of("zulu.svg", "Zulu", "I require a tug.")
    );

    private static final int ICON_SIZE = 48;

    private CellRendererTest() {
        super("Cell Renderer Test");

        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    @Override
    public void run() {
        setContentPane(UILoader.load(this, "CellRendererTest.xml"));

        flagList.setModel(new BasicListModel<>(flags));

        flagList.setCellRenderer(new FlagCellRenderer());

        setSize(480, 640);
        setVisible(true);
    }

    public static void main(String[] args) {
        FlatLightLaf.setup();

        SwingUtilities.invokeLater(new CellRendererTest());
    }
}
