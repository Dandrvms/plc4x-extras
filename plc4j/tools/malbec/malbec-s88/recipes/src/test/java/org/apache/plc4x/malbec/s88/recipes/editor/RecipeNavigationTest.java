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
package org.apache.plc4x.malbec.s88.recipes.editor;

import java.io.IOException;
import org.apache.plc4x.malbec.s88.api.S88RecipeElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RecipeNavigationTest {

    @Test
    void navigatingToAUnitProcedureShowsItsChart() throws IOException {
        RecipeEditorModel model = model();
        S88RecipeElement tramo = model.getRecipe().findElement("TRAMO").orElseThrow();

        model.navigateTo(tramo);

        assertEquals("TRAMO", model.currentStep().getId());
        assertNull(model.takePendingChartNode());
    }

    @Test
    void navigatingToAPhaseShowsTheParentChartAndSelectsThePhase() throws IOException {
        RecipeEditorModel model = model();
        S88RecipeElement pulso = model.getRecipe().findElement("PULSO").orElseThrow();

        model.navigateTo(pulso);

        assertEquals("PASO", model.currentStep().getId());
        assertEquals("PULSO", model.takePendingChartNode());
    }

    @Test
    void navigatingToTheRecipeShowsTheRecipeChart() throws IOException {
        RecipeEditorModel model = model();
        S88RecipeElement tramo = model.getRecipe().findElement("TRAMO").orElseThrow();
        model.navigateTo(tramo);

        model.navigateTo(null);

        assertNull(model.currentStep());
    }

    private static RecipeEditorModel model() throws IOException {
        return RecipeBytes.openOn(RecipeBytes.holding(SfcFixtures.twoLevelsOfSubchart()));
    }
}
