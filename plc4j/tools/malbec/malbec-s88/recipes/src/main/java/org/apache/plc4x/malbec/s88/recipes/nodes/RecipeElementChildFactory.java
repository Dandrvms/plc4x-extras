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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.apache.plc4x.malbec.s88.api.S88Recipe;
import org.apache.plc4x.malbec.s88.api.S88RecipeElement;
import org.apache.plc4x.malbec.s88.recipes.data.RecipeDataObject;
import org.apache.plc4x.malbec.s88.recipes.services.RecipeElementOrder;
import org.openide.nodes.ChildFactory;
import org.openide.nodes.Node;

final class RecipeElementChildFactory extends ChildFactory<S88RecipeElement> {

    private final RecipeDataObject dataObject;
    private final String parentId;

    RecipeElementChildFactory(RecipeDataObject dataObject, String parentId) {
        this.dataObject = dataObject;
        this.parentId = parentId;
    }

    @Override
    protected boolean createKeys(List<S88RecipeElement> toPopulate) {
        try {
            toPopulate.addAll(childrenOf(dataObject.model().getRecipe(), parentId));
        } catch (RuntimeException failure) {
            return true;
        }
        return true;
    }

    static List<S88RecipeElement> childrenOf(S88Recipe recipe, String parentId) {
        if (recipe == null) {
            return List.of();
        }
        List<S88RecipeElement> source;
        if (parentId == null) {
            source = recipe.getRecipeElements();
        } else {
            S88RecipeElement parent = recipe.findElement(parentId).orElse(null);
            if (parent == null) {
                return List.of();
            }
            source = parent.getRecipeElements();
        }
        List<S88RecipeElement> shown = new ArrayList<>();
        for (S88RecipeElement element : source) {
            if (element != null
                    && (element.getKind() == null || !element.getKind().isTerminal())) {
                shown.add(element);
            }
        }
        if (shown.size() > 1) {
            Map<S88RecipeElement, Integer> order = new IdentityHashMap<>();
            List<S88RecipeElement> ordered = RecipeElementOrder.ordered(recipe);
            for (int index = 0; index < ordered.size(); index++) {
                order.put(ordered.get(index), index);
            }
            shown.sort(Comparator.comparingInt(
                    element -> order.getOrDefault(element, Integer.MAX_VALUE)));
        }
        return shown;
    }

    @Override
    protected Node createNodeForKey(S88RecipeElement key) {
        return new RecipeElementNode(dataObject, key);
    }
}
