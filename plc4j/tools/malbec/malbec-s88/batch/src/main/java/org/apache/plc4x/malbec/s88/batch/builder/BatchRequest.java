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
package org.apache.plc4x.malbec.s88.batch.builder;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.plc4x.malbec.s88.api.S88ControlRecipe;
import org.apache.plc4x.malbec.s88.api.S88MasterRecipe;
import org.apache.plc4x.malbec.s88.api.S88PlantSnapshot;
import org.apache.plc4x.malbec.s88.batch.model.SimulationProfile;
import org.apache.plc4x.malbec.s88.core.SetControlRecipeUseCase;

/**
 * What the caller asks the batch builder to prepare.
 *
 * @param equipmentOverrides step element id mapped to the instance id to use
 */
public record BatchRequest(S88ControlRecipe control, S88PlantSnapshot plant,
                           Map<String, String> equipmentOverrides, SimulationProfile profile) {

    /**
     * Compatibility constructor for the old master-based batch tests.
     *
     * @deprecated use the canonical constructor with a control recipe
     */
    @Deprecated
    public BatchRequest(S88MasterRecipe master, S88PlantSnapshot plant, String batchId,
                        Map<String, String> equipmentOverrides, SimulationProfile profile) {
        this(controlFrom(master, batchId), plant, equipmentOverrides, profile);
    }

    private static S88ControlRecipe controlFrom(S88MasterRecipe master, String batchId) {
        if (master == null) {
            return null;
        }
        if (batchId == null || batchId.isBlank()) {
            return new S88ControlRecipe(master.getId(), batchId, master.getKind());
        }
        S88ControlRecipe control = new SetControlRecipeUseCase().from(master, batchId);
        control.setKind(master.getKind());
        return control;
    }

    public BatchRequest {
        Map<String, String> copy = new LinkedHashMap<>();
        if (equipmentOverrides != null) {
            equipmentOverrides.forEach((key, value) -> {
                if (key != null && value != null) {
                    copy.put(key, value);
                }
            });
        }
        equipmentOverrides = Collections.unmodifiableMap(copy);
    }
}
