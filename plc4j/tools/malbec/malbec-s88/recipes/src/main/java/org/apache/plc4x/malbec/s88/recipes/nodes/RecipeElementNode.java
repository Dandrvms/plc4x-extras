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

import java.awt.Image;
import javax.swing.Action;
import org.apache.plc4x.malbec.s88.api.S88RecipeElement;
import org.apache.plc4x.malbec.s88.recipes.data.RecipeDataObject;
import org.openide.nodes.AbstractNode;
import org.openide.nodes.Children;
import org.openide.util.ImageUtilities;
import org.openide.util.lookup.Lookups;

final class RecipeElementNode extends AbstractNode {

    private static final String ICON =
            "org/apache/plc4x/malbec/s88/recipes/nodes/Receta_1.png";

    private final String elementId;
    private final String label;
    private final Action navigate;

    RecipeElementNode(RecipeDataObject dataObject, S88RecipeElement element) {
        super(childrenOf(dataObject, element), Lookups.fixed(dataObject, element));
        this.elementId = element.getId();
        this.label = labelOf(element);
        this.navigate = new RecipeNavigateAction(dataObject, elementId);
        setDisplayName(label);
    }

    private static Children childrenOf(RecipeDataObject dataObject, S88RecipeElement element) {
        if (element.getRecipeElements().isEmpty()) {
            return Children.LEAF;
        }
        return Children.create(new RecipeElementChildFactory(dataObject, element.getId()), true);
    }

    private static String labelOf(S88RecipeElement element) {
        String id = element.getId();
        if (id != null && !id.isBlank()) {
            return id;
        }
        return element.getKind() == null ? "" : element.getKind().getXmlName();
    }

    @Override
    public String getName() {
        return elementId == null ? label : elementId;
    }

    @Override
    public String getDisplayName() {
        return label;
    }

    @Override
    public Image getIcon(int type) {
        return ImageUtilities.loadImage(ICON);
    }

    @Override
    public Image getOpenedIcon(int type) {
        return getIcon(type);
    }

    @Override
    public Action getPreferredAction() {
        return navigate;
    }

    @Override
    public Action[] getActions(boolean context) {
        return new Action[0];
    }
}
