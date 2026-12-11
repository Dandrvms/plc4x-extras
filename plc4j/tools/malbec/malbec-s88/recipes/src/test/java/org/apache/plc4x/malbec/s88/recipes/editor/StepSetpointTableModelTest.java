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

import java.util.List;
import java.util.stream.IntStream;
import org.apache.plc4x.malbec.s88.api.DataType;
import org.apache.plc4x.malbec.s88.api.S88MasterRecipe;
import org.apache.plc4x.malbec.s88.api.S88RecipeElement;
import org.apache.plc4x.malbec.s88.api.S88RecipeParameter;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class StepSetpointTableModelTest {

    @Test
    void listsEachStepWithItsSetpointsByPosition() {
        StepSetpointTableModel model = new StepSetpointTableModel();

        model.read(recipeWithSetpoints());

        assertEquals(List.of("Step", "Name", "Setpoint 1", "Setpoint 2"), columns(model));
        assertEquals(3, model.getRowCount());
        assertEquals(1, ((Number) model.getValueAt(0, 0)).intValue());
        assertEquals("HEAT", model.getValueAt(0, 1));
        assertEquals("50 C", model.getValueAt(0, 2));
        assertEquals("5 MIN", model.getValueAt(0, 3));
        assertEquals("MIX", model.getValueAt(1, 1));
        assertEquals("100 RPM", model.getValueAt(1, 2));
        assertEquals("", model.getValueAt(1, 3));
        assertEquals("PACK", model.getValueAt(2, 1));
        assertEquals("", model.getValueAt(2, 2));
        assertEquals("", model.getValueAt(2, 3));
    }

    @Test
    void hidesCommandsAndReports() {
        StepSetpointTableModel model = new StepSetpointTableModel();

        model.read(recipeWithSetpoints());

        assertEquals("TEMPERATURA", model.parameterAt(0, 2).getId());
        assertEquals("TIEMPO", model.parameterAt(0, 3).getId());
    }

    @Test
    void addsColumnsForTheStepWithTheMostSetpoints() {
        S88MasterRecipe recipe = SfcFixtures.lineal();
        S88RecipeElement mix = recipe.findElement("MIX").orElseThrow();
        mix.addParameter(S88RecipeParameter.of("VELOCIDAD", "100", DataType.INTEGER, "RPM"));
        mix.addParameter(S88RecipeParameter.of("TIEMPO", "3", DataType.INTEGER, "MIN"));
        mix.addParameter(S88RecipeParameter.of("SENTIDO", "YES", DataType.ENUMERATION, null));

        StepSetpointTableModel model = new StepSetpointTableModel();
        model.read(recipe);

        assertEquals(List.of("Step", "Name", "Setpoint 1", "Setpoint 2", "Setpoint 3"),
                columns(model));
        assertEquals("100 RPM", model.getValueAt(1, 2));
        assertEquals("3 MIN", model.getValueAt(1, 3));
        assertEquals("YES", model.getValueAt(1, 4));
    }

    @Test
    void leavesOutBeginEndAndContainers() {
        StepSetpointTableModel model = new StepSetpointTableModel();

        model.read(SfcFixtures.twoLevelsOfSubchart());

        assertEquals(List.of("PULSO"), names(model));
    }

    @Test
    void readingAnotherRecipeDropsTheOldRows() {
        StepSetpointTableModel model = new StepSetpointTableModel();
        model.read(recipeWithSetpoints());

        model.read(SfcFixtures.parallelDivergence());

        assertEquals(4, model.getRowCount());
        assertNull(model.stepAt(4));
    }

    private static S88MasterRecipe recipeWithSetpoints() {
        S88MasterRecipe recipe = SfcFixtures.lineal();
        S88RecipeElement heat = recipe.findElement("HEAT").orElseThrow();
        heat.addParameter(S88RecipeParameter.of("COMMAND_HEAT", "NONE", DataType.ENUMERATION, null));
        heat.addParameter(S88RecipeParameter.of("Reports/STATE", "IDLE", DataType.ENUMERATION, null));
        heat.addParameter(S88RecipeParameter.of("TEMPERATURA", "50", DataType.REAL, "C"));
        heat.addParameter(S88RecipeParameter.of("TIEMPO", "5", DataType.INTEGER, "MIN"));
        S88RecipeElement mix = recipe.findElement("MIX").orElseThrow();
        mix.addParameter(S88RecipeParameter.of("VELOCIDAD", "100", DataType.INTEGER, "RPM"));
        return recipe;
    }

    private static List<String> columns(StepSetpointTableModel model) {
        return IntStream.range(0, model.getColumnCount())
                .mapToObj(model::getColumnName)
                .toList();
    }

    private static List<String> names(StepSetpointTableModel model) {
        return IntStream.range(0, model.getRowCount())
                .mapToObj(row -> (String) model.getValueAt(row, 1))
                .toList();
    }
}
