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

import org.apache.plc4x.malbec.s88.api.S88RecipeElement;
import org.apache.plc4x.malbec.s88.recipes.data.RecipeDataObject;
import org.apache.plc4x.malbec.s88.recipes.editor.RecipeChartView;
import org.apache.plc4x.malbec.s88.recipes.editor.RecipeEditorModel;
import org.netbeans.core.api.multiview.MultiViewHandler;
import org.netbeans.core.api.multiview.MultiViewPerspective;
import org.netbeans.core.api.multiview.MultiViews;
import org.openide.filesystems.FileObject;
import org.openide.windows.TopComponent;
import org.openide.windows.WindowManager;

final class RecipeNavigation {

    private RecipeNavigation() {
    }

    static void navigateIfOpen(RecipeDataObject dataObject, String elementId) {
        if (dataObject == null) {
            return;
        }
        TopComponent window = findOpen(dataObject);
        if (window == null) {
            return;
        }
        RecipeEditorModel model = dataObject.model();
        S88RecipeElement target = elementId == null
                ? null : model.getRecipe().findElement(elementId).orElse(null);
        window.requestActive();
        model.navigateTo(target);
        showChart(window);
    }

    private static TopComponent findOpen(RecipeDataObject dataObject) {
        FileObject file = dataObject.getPrimaryFile();
        for (TopComponent window : WindowManager.getDefault().getRegistry().getOpened()) {
            if (window.getLookup().lookup(RecipeDataObject.class) == dataObject
                    || window.getLookup().lookup(FileObject.class) == file) {
                return window;
            }
        }
        return null;
    }

    private static void showChart(TopComponent window) {
        MultiViewHandler handler = MultiViews.findMultiViewHandler(window);
        if (handler == null) {
            return;
        }
        for (MultiViewPerspective perspective : handler.getPerspectives()) {
            if (RecipeChartView.PREFERRED_ID.equals(perspective.preferredID())) {
                handler.requestActive(perspective);
                return;
            }
        }
    }
}
