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
package org.apache.plc4x.malbec.s88.impl;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.openide.filesystems.FileObject;
import org.openide.filesystems.FileUtil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Plc4xProjectMetadataTest {

    @Test
    void anEmptyPlantCfgGivesDefaults() throws IOException {
        FileObject folder = FileUtil.createMemoryFileSystem().getRoot()
                .createFolder("MyProject");
        folder.createData(Plc4xProjectMetadata.FILE_NAME);

        Plc4xProjectMetadata metadata = Plc4xProjectMetadata.load(folder);

        assertEquals("MyProject", metadata.getProjectName());
        assertNotNull(metadata.getCreationDate());
        assertEquals(System.getProperty("user.name", "unknown"), metadata.getAuthor());
    }

    @Test
    void metadataSurvivesThePlantCfgFile() throws IOException {
        FileObject folder = FileUtil.createMemoryFileSystem().getRoot()
                .createFolder("MyProject");
        folder.createData(Plc4xProjectMetadata.FILE_NAME);
        Plc4xProjectMetadata metadata = Plc4xProjectMetadata.load(folder);
        metadata.setProjectName("Planta Norte");
        metadata.setAuthor("operator");
        metadata.setDescription("A batch project");
        metadata.setPlantName("North");
        metadata.setLocation("Caracas");
        metadata.setMobile("+58 412 000 0000");
        metadata.setEmail("plant@example.com");

        metadata.save(folder);
        Plc4xProjectMetadata read = Plc4xProjectMetadata.load(folder);

        assertEquals("Planta Norte", read.getProjectName());
        assertEquals("operator", read.getAuthor());
        assertEquals("A batch project", read.getDescription());
        assertEquals("North", read.getPlantName());
        assertEquals("Caracas", read.getLocation());
        assertEquals("+58 412 000 0000", read.getMobile());
        assertEquals("plant@example.com", read.getEmail());
        assertTrue(folder.getFileObject(Plc4xProjectMetadata.FILE_NAME).getSize() > 0);
    }

    @Test
    void unreadableContentFallsBackToDefaults() throws IOException {
        FileObject folder = FileUtil.createMemoryFileSystem().getRoot()
                .createFolder("MyProject");
        FileObject file = folder.createData(Plc4xProjectMetadata.FILE_NAME);
        try (OutputStream output = file.getOutputStream()) {
            output.write("not xml".getBytes(StandardCharsets.UTF_8));
        }

        Plc4xProjectMetadata metadata = Plc4xProjectMetadata.load(folder);

        assertEquals("MyProject", metadata.getProjectName());
    }
}
