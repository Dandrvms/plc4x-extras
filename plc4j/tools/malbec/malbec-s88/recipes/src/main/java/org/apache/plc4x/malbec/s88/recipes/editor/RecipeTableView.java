/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.apache.plc4x.malbec.s88.recipes.editor;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.MouseEvent;
import javax.swing.*;
import org.apache.plc4x.malbec.s88.api.S88RecipeParameter;
import org.netbeans.core.spi.multiview.MultiViewElement;
import org.openide.util.Lookup;
import org.openide.util.lookup.Lookups;
import org.openide.windows.TopComponent;

/**
 * The steps of a recipe and the setpoints each one sends.
 */
@MultiViewElement.Registration(
        displayName = "Steps",
        iconBase = "org/apache/plc4x/malbec/s88/recipes/nodes/recipe.png",
        mimeType = "text/b2mml-recipe+xml",
        persistenceType = TopComponent.PERSISTENCE_ONLY_OPENED,
        preferredID = "RecipeTable",
        position = 100
)
public final class RecipeTableView extends AbstractRecipeView {

    public static final String PREFERRED_ID = "RecipeTable";

    private static final int STEP_COLUMN_WIDTH = 60;
    private static final int NAME_COLUMN_WIDTH = 240;
    private static final int SETPOINT_COLUMN_WIDTH = 140;

    private final StepSetpointTableModel tableModel = new StepSetpointTableModel();
    private final JTable table;

    public RecipeTableView(Lookup context) {
        super(context);
        table = new JTable(tableModel) {
            private static final long serialVersionUID = 1L;

            @Override
            public String getToolTipText(MouseEvent event) {
                int row = rowAtPoint(event.getPoint());
                int column = columnAtPoint(event.getPoint());
                if (row < 0 || column < 0) {
                    return null;
                }
                S88RecipeParameter parameter = tableModel.parameterAt(
                        convertRowIndexToModel(row), convertColumnIndexToModel(column));
                return parameter == null ? null : parameter.getId();
            }
        };
        table.setFont(table.getFont().deriveFont(Font.PLAIN));
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    public RecipeTableView(RecipeEditorModel model) {
        this(Lookups.singleton(model));
    }

    @Override
    public String viewName() {
        return "Steps";
    }

    @Override
    protected void redraw() {
        tableModel.read(model.getRecipe());
        sizeColumns();
    }

    private void sizeColumns() {
        if (table.getColumnModel().getColumnCount() == 0) {
            return;
        }
        table.getColumnModel().getColumn(0).setPreferredWidth(STEP_COLUMN_WIDTH);
        table.getColumnModel().getColumn(1).setPreferredWidth(NAME_COLUMN_WIDTH);
        for (int column = 2; column < table.getColumnModel().getColumnCount(); column++) {
            table.getColumnModel().getColumn(column).setPreferredWidth(SETPOINT_COLUMN_WIDTH);
        }
    }
}
