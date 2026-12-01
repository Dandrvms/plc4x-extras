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
package org.apache.plc4x.malbec.s88.recipes.actions;

import java.awt.event.ActionEvent;
import java.io.IOException;
import java.time.Instant;
import javax.swing.AbstractAction;
import javax.swing.Action;
import org.apache.plc4x.malbec.s88.api.S88ControlRecipe;
import org.apache.plc4x.malbec.s88.api.S88MasterRecipe;
import org.apache.plc4x.malbec.s88.api.S88RecipeHeader;
import org.apache.plc4x.malbec.s88.core.SetControlRecipeUseCase;
import org.apache.plc4x.malbec.s88.data.FileObjectStorage;
import org.apache.plc4x.malbec.s88.recipes.data.RecipeDataObject;
import org.apache.plc4x.malbec.s88.recipes.services.S88RecipeProjectServices;
import org.openide.DialogDisplayer;
import org.openide.NotifyDescriptor;
import org.openide.awt.ActionID;
import org.openide.awt.ActionReference;
import org.openide.awt.ActionRegistration;
import org.openide.cookies.OpenCookie;
import org.openide.filesystems.FileObject;
import org.openide.loaders.DataObject;
import org.openide.util.ContextAwareAction;
import org.openide.util.Lookup;

/** Creates a control recipe from the master recipe in focus. */
@ActionID(category = "Recipe",
        id = "org.apache.plc4x.malbec.s88.recipes.actions.CreateControlRecipeAction")
@ActionRegistration(displayName = "Create Control Recipe")
@ActionReference(path = "Loaders/text/b2mml-recipe+xml/Actions", position = 1200)
public final class CreateControlRecipeAction extends AbstractAction
        implements ContextAwareAction {

    private static final long serialVersionUID = 1L;

    private final Lookup context;

    public CreateControlRecipeAction() {
        this(Lookup.EMPTY);
    }

    private CreateControlRecipeAction(Lookup context) {
        super("Create Control Recipe");
        this.context = context;
    }

    @Override
    public boolean isEnabled() {
        RecipeDataObject dataObject = context.lookup(RecipeDataObject.class);
        if (dataObject == null) {
            return false;
        }
        try {
            return !(dataObject.model().getRecipe() instanceof S88ControlRecipe);
        } catch (RuntimeException notReadable) {
            return false;
        }
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        RecipeDataObject dataObject = context.lookup(RecipeDataObject.class);
        if (dataObject == null) {
            return;
        }
        S88MasterRecipe master = dataObject.model().getRecipe();
        if (master instanceof S88ControlRecipe) {
            say("A control recipe is already an instance and cannot create another control recipe.",
                    NotifyDescriptor.WARNING_MESSAGE);
            return;
        }

        NotifyDescriptor.InputLine input =
                new NotifyDescriptor.InputLine("Batch ID:", "Create Control Recipe");
        if (DialogDisplayer.getDefault().notify(input) != NotifyDescriptor.OK_OPTION) {
            return;
        }
        String batchId = input.getInputText() == null ? "" : input.getInputText().trim();
        String fileName;
        try {
            fileName = controlFileName(batchId);
        } catch (IllegalArgumentException invalid) {
            say(invalid.getMessage(), NotifyDescriptor.WARNING_MESSAGE);
            return;
        }

        FileObject folder = dataObject.getPrimaryFile().getParent();
        if (folder == null || folder.getFileObject(fileName) != null) {
            say("'" + fileName + "' already exists in this recipe set.",
                    NotifyDescriptor.WARNING_MESSAGE);
            return;
        }

        FileObject controlFile = null;
        try {
            controlFile = folder.createData(fileName);
            S88ControlRecipe control = new SetControlRecipeUseCase().from(master, batchId);
            S88RecipeHeader header = S88RecipeHeader.createdControl(
                    System.getProperty("user.name", S88RecipeHeader.UNKNOWN_AUTHOR),
                    master.getDescriptions().isEmpty() ? null : master.getDescriptions().get(0),
                    batchId, master.getId(), master.getVersion(), S88RecipeHeader.PLANT_FILE,
                    fileName, Instant.now());
            header.applyTo(control);
            S88RecipeProjectServices.createRepository("xml", new FileObjectStorage(controlFile))
                    .saveRecipe(control);
            folder.refresh();
            OpenCookie open = DataObject.find(controlFile).getCookie(OpenCookie.class);
            if (open != null) {
                open.open();
            }
        } catch (IOException | RuntimeException failure) {
            if (controlFile != null) {
                try {
                    controlFile.delete();
                } catch (IOException ignored) {
                }
            }
            say(failure.getMessage(), NotifyDescriptor.WARNING_MESSAGE);
        }
    }

    private static String controlFileName(String batchId) {
        if (batchId.isEmpty()) {
            throw new IllegalArgumentException("A control recipe needs a batch id.");
        }
        if (batchId.contains("/") || batchId.contains("\\")
                || batchId.contains(":") || batchId.contains("*")
                || batchId.contains("?") || batchId.contains("\"")
                || batchId.contains("<") || batchId.contains(">")
                || batchId.contains("|")) {
            throw new IllegalArgumentException(
                    "The batch id cannot contain characters that are not valid in a file name.");
        }
        return "CTL_" + batchId + ".xml";
    }

    private static void say(String message, int type) {
        DialogDisplayer.getDefault().notify(new NotifyDescriptor.Message(message, type));
    }

    @Override
    public Action createContextAwareInstance(Lookup otherContext) {
        return new CreateControlRecipeAction(otherContext);
    }
}
