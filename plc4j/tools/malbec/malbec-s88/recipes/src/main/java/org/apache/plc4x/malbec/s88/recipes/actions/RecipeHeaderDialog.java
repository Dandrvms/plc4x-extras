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
import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import org.apache.plc4x.malbec.s88.api.S88RecipeHeader;
import org.apache.plc4x.malbec.s88.api.S88RecipeType;
import org.apache.plc4x.malbec.s88.recipes.editor.RecipeEditorModel;
import org.openide.DialogDisplayer;
import org.openide.NotifyDescriptor;

/** Shows and edits the ISA-88 header of a recipe. */
final class RecipeHeaderDialog extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    private final Map<String, JTextField> fields = new LinkedHashMap<>();
    private final JTextField version;
    private final JTextArea description;
    private final RecipeEditorModel model;

    RecipeHeaderDialog(Window owner, RecipeEditorModel model) {
        super(owner, "Recipe Header", ModalityType.APPLICATION_MODAL);
        this.model = model;
        S88RecipeHeader header = model.header();
        version = new JTextField(header.version() == null ? "" : header.version(), 32);
        description = new JTextArea(header.description() == null ? "" : header.description(),
                5, 36);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);

        JPanel form = form();
        GridBagConstraints constraints = constraints(0);
        add(form, constraints, "Recipe", readOnly(model.getRecipe().getId()));
        add(form, constraints, "Version", version);
        add(form, constraints, "Creation date", readOnly(date(header.creationDate())));
        add(form, constraints, "Last modified", readOnly(date(header.lastModifiedDate())));
        add(form, constraints, "Author", readOnly(text(header.author())));
        addDescription(form, constraints, "Description", description);
        add(form, constraints, "Type", readOnly(type(header.type())));
        if (header.type() == S88RecipeType.CONTROL) {
            add(form, constraints, "Batch", readOnly(text(header.batchId())));
            add(form, constraints, "Source recipe", readOnly(text(header.sourceRecipeId())));
            add(form, constraints, "Source version", readOnly(text(header.sourceRecipeVersion())));
        }
        add(form, constraints, "Area model", readOnly(text(header.areaModelFile())));
        String fileName = header.fileName() == null || header.fileName().isBlank()
                ? (model.getRecipeFile() == null ? null : model.getRecipeFile().getNameExt())
                : header.fileName();
        add(form, constraints, "File name", readOnly(text(fileName)));

        JPanel south = new JPanel(new BorderLayout(8, 0));
        south.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));
        JPanel buttons = new JPanel();
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(event -> dispose());
        buttons.add(cancel);
        JButton save = new JButton("Save");
        save.addActionListener(event -> save());
        buttons.add(save);
        south.add(buttons, BorderLayout.EAST);

        add(new JScrollPane(form), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        setSize(new Dimension(640, 520));
        setLocationRelativeTo(owner);
        getRootPane().setDefaultButton(save);
    }

    private void save() {
        String newVersion = version.getText() == null ? "" : version.getText().trim();
        if (newVersion.isEmpty()) {
            say("The recipe needs a version.");
            return;
        }
        S88RecipeHeader header = model.header();
        S88RecipeHeader edited = new S88RecipeHeader(
                newVersion, header.creationDate(), header.lastModifiedDate(), header.author(),
                description.getText(), header.type(), header.batchId(), header.sourceRecipeId(),
                header.sourceRecipeVersion(), header.areaModelFile(), header.fileName());
        try {
            model.updateHeader(edited);
            dispose();
        } catch (IOException | RuntimeException failure) {
            say("The recipe header could not be saved.\n" + failure.getMessage());
        }
    }

    private void say(String message) {
        DialogDisplayer.getDefault().notify(new NotifyDescriptor.Message(
                message, NotifyDescriptor.ERROR_MESSAGE));
    }

    private static JPanel form() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        return form;
    }

    private static GridBagConstraints constraints(int row) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.insets = new Insets(3, 3, 3, 3);
        constraints.gridx = 0;
        constraints.gridy = row;
        return constraints;
    }

    private void add(JPanel form, GridBagConstraints constraints, String label, JTextField field) {
        fields.put(label, field);
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.NONE;
        constraints.weightx = 0;
        form.add(new JLabel(label + ":"), constraints);
        constraints.gridx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        form.add(field, constraints);
        constraints.gridy++;
    }

    private static void addDescription(JPanel form, GridBagConstraints constraints,
                                       String label, JTextArea field) {
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.NONE;
        constraints.weightx = 0;
        form.add(new JLabel(label + ":"), constraints);
        constraints.gridx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.weightx = 1;
        constraints.weighty = 1;
        form.add(new JScrollPane(field), constraints);
        constraints.gridy++;
        constraints.weighty = 0;
    }

    private static JTextField readOnly(String value) {
        JTextField field = new JTextField(value, 32);
        field.setEditable(false);
        return field;
    }

    private static String text(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private static String type(S88RecipeType type) {
        if (type == null) {
            return "—";
        }
        return switch (type) {
            case MASTER -> "Master";
            case CONTROL -> "Control";
            case LEGACY -> "Legacy instance";
        };
    }

    private static String date(String value) {
        if (value == null || value.isBlank()) {
            return "—";
        }
        try {
            return DATE.format(OffsetDateTime.parse(value).toInstant());
        } catch (DateTimeParseException notAnInstant) {
            return value;
        }
    }
}
