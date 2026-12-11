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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.table.AbstractTableModel;
import org.apache.plc4x.malbec.s88.api.S88ParameterValue;
import org.apache.plc4x.malbec.s88.api.S88Recipe;
import org.apache.plc4x.malbec.s88.api.S88RecipeElement;
import org.apache.plc4x.malbec.s88.api.S88RecipeParameter;
import org.apache.plc4x.malbec.s88.core.RecipeFlowAnalyzer;

final class StepSetpointTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final int STEP_COLUMN = 0;
    private static final int NAME_COLUMN = 1;
    private static final int FIRST_SETPOINT_COLUMN = 2;

    private List<Row> rows = List.of();
    private int setpointColumns;

    void read(S88Recipe recipe) {
        List<S88RecipeElement> steps = StepOrder.of(recipe);
        List<Row> read = new ArrayList<>(steps.size());
        int columns = 0;
        for (S88RecipeElement step : steps) {
            List<S88RecipeParameter> setpoints = setpointsOf(step);
            columns = Math.max(columns, setpoints.size());
            read.add(new Row(step, setpoints));
        }
        rows = List.copyOf(read);
        setpointColumns = columns;
        fireTableStructureChanged();
    }

    S88RecipeParameter parameterAt(int row, int column) {
        if (row < 0 || row >= rows.size() || column < FIRST_SETPOINT_COLUMN) {
            return null;
        }
        List<S88RecipeParameter> setpoints = rows.get(row).setpoints();
        int index = column - FIRST_SETPOINT_COLUMN;
        return index < setpoints.size() ? setpoints.get(index) : null;
    }

    S88RecipeElement stepAt(int row) {
        return row >= 0 && row < rows.size() ? rows.get(row).element() : null;
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return FIRST_SETPOINT_COLUMN + setpointColumns;
    }

    @Override
    public String getColumnName(int column) {
        if (column == STEP_COLUMN) {
            return "Step";
        }
        if (column == NAME_COLUMN) {
            return "Name";
        }
        return "Setpoint " + (column - FIRST_SETPOINT_COLUMN + 1);
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == STEP_COLUMN ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int row, int column) {
        Row step = rows.get(row);
        if (column == STEP_COLUMN) {
            return row + 1;
        }
        if (column == NAME_COLUMN) {
            return nameOf(step.element());
        }
        S88RecipeParameter parameter = parameterAt(row, column);
        return parameter == null ? "" : valueOf(parameter);
    }

    private static String nameOf(S88RecipeElement element) {
        String id = element.getId();
        return id == null ? "" : id;
    }

    private static String valueOf(S88RecipeParameter parameter) {
        S88ParameterValue value = parameter.getFirstValue();
        if (value == null) {
            return "";
        }
        String text = value.getFirstValueString();
        if (text == null || text.isBlank()) {
            return "";
        }
        String unit = value.getUnitOfMeasure();
        return unit == null || unit.isBlank() ? text : text + " " + unit;
    }

    private static List<S88RecipeParameter> setpointsOf(S88RecipeElement step) {
        List<S88RecipeParameter> setpoints = new ArrayList<>();
        for (S88RecipeParameter parameter : step.getParameters()) {
            if (isSetpoint(parameter)) {
                setpoints.add(parameter);
            }
        }
        return List.copyOf(setpoints);
    }

    private static boolean isSetpoint(S88RecipeParameter parameter) {
        String id = parameter.getId();
        if (id == null) {
            return true;
        }
        String address = id.trim();
        return !isCommand(address) && !isReport(address);
    }

    private static boolean isCommand(String address) {
        int slash = Math.max(address.lastIndexOf('/'), address.lastIndexOf('\\'));
        String name = slash < 0 ? address : address.substring(slash + 1);
        return "COMMAND".equalsIgnoreCase(name) || name.regionMatches(true, 0, "COMMAND_", 0, 8);
    }

    private static boolean isReport(String address) {
        return address.equalsIgnoreCase("Reports")
                || address.startsWith("Reports/")
                || address.startsWith("Reports\\")
                || address.contains("/Reports/")
                || address.contains("\\Reports\\");
    }

    private record Row(S88RecipeElement element, List<S88RecipeParameter> setpoints) {

        private Row {
            setpoints = List.copyOf(setpoints);
        }
    }

    private static final class StepOrder {

        private StepOrder() {
        }

        static List<S88RecipeElement> of(S88Recipe recipe) {
            List<S88RecipeElement> steps = new ArrayList<>();
            Set<S88RecipeElement> seen = new HashSet<>();
            if (recipe == null) {
                return steps;
            }
            for (RecipeFlowAnalyzer.Row row : routeOf(recipe).rows()) {
                if (row.kind() == RecipeFlowAnalyzer.RowKind.STEP && row.elementId() != null) {
                    recipe.findElement(row.elementId())
                            .ifPresent(element -> add(element, steps, seen));
                }
            }
            collect(recipe.getRecipeElements(), steps, seen);
            return steps;
        }

        private static RecipeFlowAnalyzer.Route routeOf(S88Recipe recipe) {
            try {
                return RecipeFlowAnalyzer.analyze(recipe);
            } catch (RuntimeException failure) {
                return new RecipeFlowAnalyzer.Route(List.of(), List.of());
            }
        }

        private static void collect(List<S88RecipeElement> elements,
                                    List<S88RecipeElement> steps,
                                    Set<S88RecipeElement> seen) {
            for (S88RecipeElement element : elements) {
                add(element, steps, seen);
                collect(element.getRecipeElements(), steps, seen);
            }
        }

        private static void add(S88RecipeElement element, List<S88RecipeElement> steps,
                                Set<S88RecipeElement> seen) {
            if (element == null || !isStep(element) || !seen.add(element)) {
                return;
            }
            steps.add(element);
        }

        private static boolean isStep(S88RecipeElement element) {
            return (element.getKind() == null || !element.getKind().isTerminal())
                    && element.getRecipeElements().isEmpty();
        }
    }
}
