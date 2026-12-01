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
package org.apache.plc4x.malbec.s88.api;

/**
 * A master recipe that has been set for one batch and is on its way to the equipment.
 * <p>
 * This is the recipe that runs. It carries the identifier of the batch it belongs to, which is what
 * makes it different from every other recipe on disk: a master recipe may be edited and reused as
 * often as the process needs, while a control recipe belongs to one run and is what the plant is
 * working on right now.
 * <p>
 * A control recipe names particular equipment. It starts as a copy of the master, keeps the class
 * hints the master used, and is not runnable until those hints have been bound to equipment.
 */
public class S88ControlRecipe extends S88MasterRecipe {

    /**
     * The id of the master recipe this one was set from, held as an
     * {@link S88OtherInformation} entry under this name. Kept on the recipe so that a change to the
     * master can be traced to the runs already made from it.
     */
    public static final String SOURCE_RECIPE_ID = "SourceRecipeID";

    /** The version of the master recipe this one was set from. */
    public static final String SOURCE_RECIPE_VERSION = "SourceRecipeVersion";

    private String batchId;

    public S88ControlRecipe() {
        this(null, null, null);
    }

    /**
     * @param id     id of the control recipe
     * @param batchId batch this run is for
     * @param kind   how the recipe names its equipment
     */
    public S88ControlRecipe(String id, String batchId, S88RecipeKind kind) {
        super(id, kind);
        this.batchId = batchId;
    }

    /** True when this recipe names a class of equipment rather than particular modules. */
    @Override
    public boolean addressesByClass() {
        return getKind() == S88RecipeKind.CLASS;
    }

    /** The batch this recipe was set for. This is what ties the recipe to one run. */
    public String getBatchId() {
        return batchId;
    }

    public void setBatchId(String batchId) {
        this.batchId = batchId;
    }

    public boolean hasBatchId() {
        return batchId != null && !batchId.isBlank();
    }

    /**
     * The master recipe this one was set from.
     *
     * @return the id of the master recipe, or {@code null} when this recipe does not say
     */
    public String getSourceRecipeId() {
        S88OtherInformation info = S88OtherInformation.find(getOtherInformation(), SOURCE_RECIPE_ID);
        return info != null ? info.getFirstValue() : null;
    }

    /**
     * Records the master recipe this one was set from, replacing any already held.
     *
     * @param sourceRecipeId id of the master recipe, {@code null} to remove it
     */
    public void setSourceRecipeId(String sourceRecipeId) {
        S88OtherInformation existing = S88OtherInformation.find(getOtherInformation(), SOURCE_RECIPE_ID);
        if (existing != null) {
            removeOtherInformation(existing);
        }
        if (sourceRecipeId != null && !sourceRecipeId.isBlank()) {
            addOtherInformation(S88OtherInformation.of(SOURCE_RECIPE_ID, sourceRecipeId));
        }
    }

    /**
     * The version of the master recipe this one was set from.
     *
     * @return the version, or {@code null} when this recipe does not say
     */
    public String getSourceRecipeVersion() {
        S88OtherInformation info =
                S88OtherInformation.find(getOtherInformation(), SOURCE_RECIPE_VERSION);
        return info != null ? info.getFirstValue() : null;
    }

    /**
     * Records the version of the master recipe this one was set from.
     *
     * @param sourceRecipeVersion version of the master, {@code null} to remove it
     */
    public void setSourceRecipeVersion(String sourceRecipeVersion) {
        S88OtherInformation existing =
                S88OtherInformation.find(getOtherInformation(), SOURCE_RECIPE_VERSION);
        if (existing != null) {
            removeOtherInformation(existing);
        }
        if (sourceRecipeVersion != null && !sourceRecipeVersion.isBlank()) {
            addOtherInformation(S88OtherInformation.of(
                    SOURCE_RECIPE_VERSION, sourceRecipeVersion));
        }
    }
}
