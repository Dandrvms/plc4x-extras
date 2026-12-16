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
package org.apache.plc4x.malbec.s88.recipes.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.plc4x.malbec.s88.api.S88Recipe;
import org.apache.plc4x.malbec.s88.api.S88RecipeElement;
import org.apache.plc4x.malbec.s88.core.RecipeFlowAnalyzer;

public final class RecipeElementOrder {

    private RecipeElementOrder() {
    }

    public static List<S88RecipeElement> ordered(S88Recipe recipe) {
        List<S88RecipeElement> elements = new ArrayList<>();
        Set<S88RecipeElement> seen = new HashSet<>();
        if (recipe == null) {
            return elements;
        }
        for (RecipeFlowAnalyzer.Row row : routeOf(recipe).rows()) {
            if (row.kind() == RecipeFlowAnalyzer.RowKind.STEP && row.elementId() != null) {
                recipe.findElement(row.elementId())
                        .ifPresent(element -> add(element, elements, seen));
            }
        }
        collect(recipe.getRecipeElements(), elements, seen);
        return elements;
    }

    private static RecipeFlowAnalyzer.Route routeOf(S88Recipe recipe) {
        try {
            return RecipeFlowAnalyzer.analyze(recipe);
        } catch (RuntimeException failure) {
            return new RecipeFlowAnalyzer.Route(List.of(), List.of());
        }
    }

    private static void collect(List<S88RecipeElement> source,
                                List<S88RecipeElement> elements,
                                Set<S88RecipeElement> seen) {
        for (S88RecipeElement element : source) {
            add(element, elements, seen);
            collect(element.getRecipeElements(), elements, seen);
        }
    }

    private static void add(S88RecipeElement element,
                            List<S88RecipeElement> elements,
                            Set<S88RecipeElement> seen) {
        if (element == null
                || (element.getKind() != null && element.getKind().isTerminal())
                || !seen.add(element)) {
            return;
        }
        elements.add(element);
    }
}
