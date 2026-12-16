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
package org.apache.plc4x.malbec.s88.recipes.nodes;

import java.util.List;
import org.apache.plc4x.malbec.s88.api.S88MasterRecipe;
import org.apache.plc4x.malbec.s88.api.S88RecipeElement;
import org.apache.plc4x.malbec.s88.api.S88RecipeElementKind;
import org.apache.plc4x.malbec.s88.api.S88RecipeKind;
import org.apache.plc4x.malbec.s88.core.CreateChartUseCase;
import org.apache.plc4x.malbec.s88.core.CreateMasterRecipeUseCase;
import org.apache.plc4x.malbec.s88.core.EditProcedureLogicUseCase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RecipeElementChildFactoryTest {

    @Test
    void rootChildrenAreTheUnitProceduresWithoutTheTerminals() {
        S88MasterRecipe recipe = recipe();

        assertEquals(List.of("TQ"), ids(RecipeElementChildFactory.childrenOf(recipe, null)));
    }

    @Test
    void unitProcedureChildrenAreThePhases() {
        S88MasterRecipe recipe = recipe();

        assertEquals(List.of("PURGA", "MANTENER"),
                ids(RecipeElementChildFactory.childrenOf(recipe, "TQ")));
    }

    @Test
    void aLegacyOperationStaysAsTheMiddleLevel() {
        S88MasterRecipe recipe = new S88MasterRecipe("LEGACY", S88RecipeKind.CLASS);
        S88RecipeElement operation = new S88RecipeElement("CALENTAR", S88RecipeElementKind.OPERATION);
        recipe.addRecipeElement(operation);
        operation.addRecipeElement(new S88RecipeElement("PULSO", S88RecipeElementKind.PHASE));

        assertEquals(List.of("CALENTAR"),
                ids(RecipeElementChildFactory.childrenOf(recipe, null)));
        assertEquals(List.of("PULSO"),
                ids(RecipeElementChildFactory.childrenOf(recipe, "CALENTAR")));
    }

    @Test
    void phasesFollowTheChartOrderNotTheDeclarationOrder() {
        S88MasterRecipe recipe = CreateMasterRecipeUseCase.execute("ORDER", S88RecipeKind.CLASS);
        S88RecipeElement unit = EditProcedureLogicUseCase.insertStepAfter(recipe, null,
                "BEGIN", "TQ", "TQ", "T_TQ", "TQ_CLASS");
        CreateChartUseCase.forStep(recipe, unit);
        EditProcedureLogicUseCase.insertStepAfter(recipe, unit,
                "BEGIN", "B", "B", "T_B", "B_CLASS");
        EditProcedureLogicUseCase.insertStepAfter(recipe, unit,
                "BEGIN", "A", "A", "T_A", "A_CLASS");

        assertEquals(List.of("A", "B"),
                ids(RecipeElementChildFactory.childrenOf(recipe, "TQ")));
    }

    private static S88MasterRecipe recipe() {
        S88MasterRecipe recipe = new S88MasterRecipe("RECIPE", S88RecipeKind.CLASS);
        recipe.addRecipeElement(new S88RecipeElement("BEGIN", S88RecipeElementKind.BEGIN));
        recipe.addRecipeElement(new S88RecipeElement("END", S88RecipeElementKind.END));
        S88RecipeElement unit = new S88RecipeElement("TQ", S88RecipeElementKind.UNIT_PROCEDURE);
        recipe.addRecipeElement(unit);
        unit.addRecipeElement(new S88RecipeElement("PURGA", S88RecipeElementKind.PHASE));
        unit.addRecipeElement(new S88RecipeElement("MANTENER", S88RecipeElementKind.PHASE));
        return recipe;
    }

    private static List<String> ids(List<S88RecipeElement> elements) {
        return elements.stream().map(S88RecipeElement::getId).toList();
    }
}
