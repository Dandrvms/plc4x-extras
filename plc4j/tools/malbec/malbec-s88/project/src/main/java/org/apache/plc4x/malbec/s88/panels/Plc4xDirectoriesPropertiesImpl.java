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
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import org.netbeans.api.project.Project;
import org.netbeans.spi.project.ui.support.ProjectCustomizer;
import org.netbeans.spi.project.ui.support.ProjectCustomizer.Category;
import org.openide.filesystems.FileObject;
import org.openide.util.Lookup;
import org.openide.util.NbBundle;

public class Plc4xDirectoriesPropertiesImpl
        implements ProjectCustomizer.CompositeCategoryProvider {

    private static final String DIRECTORIES = "Directories";

    @ProjectCustomizer.CompositeCategoryProvider.Registration(
            projectType = "org-plc4x-s88-project", position = 20)
    public static Plc4xDirectoriesPropertiesImpl createDirectories() {
        return new Plc4xDirectoriesPropertiesImpl();
    }

    @NbBundle.Messages("LBL_Config_Directories=Directories")
    @Override
    public Category createCategory(Lookup lkp) {
        return ProjectCustomizer.Category.create(
                DIRECTORIES,
                Bundle.LBL_Config_Directories(),
                null);
    }

    @Override
    public JComponent createComponent(Category category, Lookup lkp) {
        Project project = lkp.lookup(Project.class);
        if (project == null) {
            return new JPanel();
        }
        return directoriesPanel(project);
    }

    private static JComponent directoriesPanel(Project project) {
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
        return values.isEmpty() ? "" : String.join(System.lineSeparator(), values);
    }

    private static JPanel form() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        return form;
    }

    private static JTextField readOnly(String value) {
        JTextField field = new JTextField(value == null ? "" : value, 32);
        field.setEditable(false);
        return field;
    }

    private static void add(JPanel form, String label, JComponent field) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.insets = new Insets(3, 3, 3, 3);
        constraints.gridx = 0;
        constraints.gridy = form.getComponentCount() / 2;
        form.add(new JLabel(label + ":"), constraints);
        constraints.gridx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        form.add(field, constraints);
    }
}
