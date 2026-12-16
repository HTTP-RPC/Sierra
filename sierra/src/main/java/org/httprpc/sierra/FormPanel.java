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

import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.Component;

/**
 * Arranges components in a labeled grid.
 */
public class FormPanel extends TablePanel {
    /**
     * Constructs a new form panel.
     */
    public FormPanel() {
        super.setColumnCount(2);
    }

    @Override
    public void setColumnCount(int columnCount) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(Component component, Object constraints) {
        var text = (String)constraints;

        JLabel label;
        if (text == null) {
            label = new JLabel();
        } else {
            var textBuilder = new StringBuilder();

            var displayedMnemonic = (char)0;
            var displayedMnemonicIndex = -1;

            var n = text.length();

            var i = 0;

            while (i < n) {
                var character = text.charAt(i++);

                if (character == '&') {
                    if (i == n) {
                        break;
                    }

                    character = text.charAt(i);

                    if (character != '&' && displayedMnemonic == 0) {
                        displayedMnemonic = character;
                        displayedMnemonicIndex = i - 1;
                    }

                    i++;
                }

                textBuilder.append(character);
            }

            label = new JLabel(textBuilder.toString());

            label.setHorizontalAlignment(SwingConstants.TRAILING);

            if (displayedMnemonic > 0) {
                label.setDisplayedMnemonic(displayedMnemonic);
                label.setDisplayedMnemonicIndex(displayedMnemonicIndex);

                label.setLabelFor(component);
            }
        }

        super.add(label, null, -1);

        var fieldPanel = new FlowPanel();

        fieldPanel.add(component);

        super.add(fieldPanel, null, -1);
    }

    @Override
    public void add(Component component, Object constraints, int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void remove(int index) {
        throw new UnsupportedOperationException();
    }
}