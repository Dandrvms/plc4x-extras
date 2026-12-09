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
package org.apache.plc4x.malbec.s88.panels;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import org.apache.plc4x.malbec.s88.impl.Plc4xProjectMetadata;
import org.netbeans.api.project.Project;
import org.netbeans.spi.project.ui.support.ProjectCustomizer;
import org.netbeans.spi.project.ui.support.ProjectCustomizer.Category;
import org.openide.DialogDisplayer;
import org.openide.NotifyDescriptor;
import org.openide.filesystems.FileObject;
import org.openide.util.Lookup;
import org.openide.util.NbBundle;

public class Plc4xGeneralPropertiesImpl
        implements ProjectCustomizer.CompositeCategoryProvider {

    private static final String GENERAL = "General";

    @ProjectCustomizer.CompositeCategoryProvider.Registration(
            projectType = "org-plc4x-s88-project", position = 10)
    public static Plc4xGeneralPropertiesImpl createGeneral() {
        return new Plc4xGeneralPropertiesImpl();
    }

    @NbBundle.Messages("LBL_Config_General=General")
    @Override
    public Category createCategory(Lookup lkp) {
        return ProjectCustomizer.Category.create(
                GENERAL,
                Bundle.LBL_Config_General(),
                null);
    }

    @Override
    public JComponent createComponent(Category category, Lookup lkp) {
        Project project = lkp.lookup(Project.class);
        Plc4xProjectMetadata metadata = project == null ? null
                : project.getLookup().lookup(Plc4xProjectMetadata.class);
        if (project == null || metadata == null) {
            return new JPanel();
        }
        Plc4xProjectMetadata draft = metadata.copy();
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Project", projectTab(draft, project, category));
        tabs.addTab("Plant", plantTab(draft, category));
        tabs.addTab("Directories", directoriesTab(project));
        category.setStoreListener(event -> save(project, metadata, draft, category));
        return tabs;
    }

    private JComponent projectTab(Plc4xProjectMetadata draft, Project project,
                                  Category category) {
        JPanel form = form();
        JTextField name = text(draft.getProjectName());
        JTextField author = text(draft.getAuthor());
        JTextField creation = readOnly(draft.getCreationDate());
        JTextField directory = readOnly(project.getProjectDirectory().getPath());
        JTextArea description = area(draft.getDescription());

        bind(name, value -> {
            draft.setProjectName(value);
            validate(category, draft);
        });
        bind(author, draft::setAuthor);
        bind(description, draft::setDescription);

        add(form, "Project name", name);
        add(form, "Author", author);
        add(form, "Creation date", creation);
        add(form, "Project directory", directory);
        addArea(form, "Description", description);
        validate(category, draft);
        return form;
    }

    private JComponent plantTab(Plc4xProjectMetadata draft, Category category) {
        JPanel form = form();
        JTextField name = text(draft.getPlantName());
        JTextField location = text(draft.getLocation());
        JTextField mobile = text(draft.getMobile());
        JTextField email = text(draft.getEmail());

        bind(name, draft::setPlantName);
        bind(location, draft::setLocation);
        bind(mobile, draft::setMobile);
        bind(email, value -> {
            draft.setEmail(value);
            validate(category, draft);
        });

        add(form, "Plant name", name);
        add(form, "Location", location);
        add(form, "Mobile", mobile);
        add(form, "Email", email);
        return form;
    }

    private JComponent directoriesTab(Project project) {
        JPanel form = form();
        add(form, "Project", readOnly(project.getProjectDirectory().getPath()));
        add(form, "Area models", readOnly(join(plantDirectories(project))));
        add(form, "Recipes", readOnly(join(recipeDirectories(project))));
        return form;
    }

    private static List<String> plantDirectories(Project project) {
        List<String> directories = new ArrayList<>();
        for (FileObject child : project.getProjectDirectory().getChildren()) {
            if (child.isFolder() && child.getFileObject("plant.xml") != null) {
                directories.add(child.getPath());
            }
        }
        return directories;
    }

    private static List<String> recipeDirectories(Project project) {
        List<String> directories = new ArrayList<>();
        for (FileObject child : project.getProjectDirectory().getChildren()) {
            if (!child.isFolder()) {
                continue;
            }
            FileObject recipes = child.getFileObject("recipes");
            if (recipes != null && recipes.isFolder()) {
                directories.add(recipes.getPath());
            }
            if (child.getFileObject("recipes.cfg") != null) {
                directories.add(child.getPath());
            }
        }
        return directories;
    }

    private static String join(List<String> values) {
        return values.isEmpty() ? "—" : String.join(System.lineSeparator(), values);
    }

    private static void save(Project project, Plc4xProjectMetadata metadata,
                             Plc4xProjectMetadata draft, Category category) {
        if (!validate(category, draft)) {
            return;
        }
        metadata.assignFrom(draft);
        try {
            metadata.save(project.getProjectDirectory());
        } catch (IOException failure) {
            DialogDisplayer.getDefault().notify(new NotifyDescriptor.Message(
                    "The project metadata could not be saved.\n" + failure.getMessage(),
                    NotifyDescriptor.ERROR_MESSAGE));
        }
    }

    private static boolean validate(Category category, Plc4xProjectMetadata draft) {
        boolean name = draft.getProjectName() != null && !draft.getProjectName().isBlank();
        boolean email = draft.getEmail() == null || draft.getEmail().isBlank()
                || draft.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
        boolean valid = name && email;
        category.setValid(valid);
        category.setErrorMessage(!name ? "The project needs a name."
                : !email ? "The email is not valid." : null);
        return valid;
    }

    private static JPanel form() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        return form;
    }

    private static JTextField text(String value) {
        return new JTextField(value == null ? "" : value, 32);
    }

    private static JTextField readOnly(String value) {
        JTextField field = text(value);
        field.setEditable(false);
        return field;
    }

    private static JTextArea area(String value) {
        JTextArea area = new JTextArea(value == null ? "" : value, 4, 32);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private static void add(JPanel form, String label, JComponent field) {
        GridBagConstraints constraints = constraints(form);
        form.add(new JLabel(label + ":"), constraints);
        constraints.gridx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        form.add(field, constraints);
    }

    private static void addArea(JPanel form, String label, JTextArea field) {
        GridBagConstraints constraints = constraints(form);
        form.add(new JLabel(label + ":"), constraints);
        constraints.gridx = 1;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.weightx = 1;
        constraints.weighty = 1;
        form.add(new JScrollPane(field), constraints);
        constraints.weighty = 0;
    }

    private static GridBagConstraints constraints(JPanel form) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.insets = new Insets(3, 3, 3, 3);
        constraints.gridx = 0;
        constraints.gridy = form.getComponentCount() / 2;
        return constraints;
    }

    private static void bind(JTextField field, java.util.function.Consumer<String> target) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                changed();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                changed();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                changed();
            }

            private void changed() {
                target.accept(field.getText());
            }
        });
    }

    private static void bind(JTextArea field, java.util.function.Consumer<String> target) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                changed();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                changed();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                changed();
            }

            private void changed() {
                target.accept(field.getText());
            }
        });
    }
}
