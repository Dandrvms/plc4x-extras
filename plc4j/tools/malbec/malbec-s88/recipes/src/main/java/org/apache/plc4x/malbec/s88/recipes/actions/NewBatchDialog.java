/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.plc4x.malbec.s88.recipes.actions;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import org.apache.plc4x.malbec.s88.api.S88ControlRecipe;

/** Collects the output folder and speed of a simulated control recipe run. */
final class NewBatchDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JTextField output = new JTextField(36);
    private final JComboBox<String> speed =
            new JComboBox<>(new String[]{"1x", "5x", "10x", "30x", "60x"});
    private final JLabel status = new JLabel(" ");

    private BatchDetails result;

    NewBatchDialog(Window owner, S88ControlRecipe control, Path defaultOutput) {
        super(owner, "Run Simulation", ModalityType.APPLICATION_MODAL);
        output.setText(defaultOutput == null ? "" : defaultOutput.toString());
        speed.setSelectedItem("10x");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.insets = new Insets(3, 3, 3, 3);
        constraints.gridx = 0;
        constraints.gridy = 0;
        addLine(form, constraints, "Batch id:", new JLabel(control.getBatchId()));
        addOutput(form, constraints);
        addLine(form, constraints, "Speed:", speed);
        addLine(form, constraints, "Profile:", new JLabel("defaults"));

        JPanel south = new JPanel(new BorderLayout(8, 0));
        south.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));
        south.add(status, BorderLayout.CENTER);
        JPanel buttons = new JPanel();
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(event -> dispose());
        buttons.add(cancel);
        JButton run = new JButton("Run");
        run.addActionListener(event -> accept());
        buttons.add(run);
        south.add(buttons, BorderLayout.EAST);

        add(form, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        setSize(new Dimension(620, 260));
        setLocationRelativeTo(owner);
        getRootPane().setDefaultButton(run);
    }

    BatchDetails showDialog() {
        pack();
        setVisible(true);
        return result;
    }

    private void addLine(JPanel form, GridBagConstraints constraints, String label,
                         java.awt.Component field) {
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.NONE;
        constraints.weightx = 0;
        form.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        form.add(field, constraints);
        constraints.gridy++;
    }

    private void addOutput(JPanel form, GridBagConstraints constraints) {
        JPanel line = new JPanel(new BorderLayout(4, 0));
        line.add(output, BorderLayout.CENTER);
        JButton browse = new JButton("...");
        browse.addActionListener(event -> chooseOutput());
        line.add(browse, BorderLayout.EAST);
        addLine(form, constraints, "Output folder:", line);
    }

    private void chooseOutput() {
        JFileChooser chooser = new JFileChooser(output.getText());
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            output.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void accept() {
        String folder = output.getText() == null ? "" : output.getText().trim();
        if (folder.isEmpty()) {
            status.setText("Choose an output folder.");
            return;
        }
        Path folderPath;
        try {
            folderPath = Path.of(folder);
        } catch (InvalidPathException invalid) {
            status.setText("That output folder is not a valid path.");
            return;
        }
        double factor = switch (String.valueOf(speed.getSelectedItem())) {
            case "1x" -> 1.0;
            case "5x" -> 5.0;
            case "30x" -> 30.0;
            case "60x" -> 60.0;
            default -> 10.0;
        };
        result = new BatchDetails(folderPath, factor);
        dispose();
    }

    /** What the dialog gathers for the run. */
    record BatchDetails(Path outputRoot, double speed) {
    }
}
