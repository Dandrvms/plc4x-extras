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
import java.io.InputStream;
import java.io.OutputStream;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.Date;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.openide.filesystems.FileObject;
import org.openide.xml.XMLUtil;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/**
 * Metadata stored in the project's plant.cfg file.
 */
public final class Plc4xProjectMetadata {

    public static final String FILE_NAME = "plant.cfg";
    private static final String ROOT = "malbecProject";
    private static final String PLANT = "plant";

    private String projectName;
    private String creationDate;
    private String author;
    private String description;
    private String plantName;
    private String location;
    private String mobile;
    private String email;

    public static Plc4xProjectMetadata load(FileObject projectDirectory) {
        Plc4xProjectMetadata metadata = defaults(projectDirectory);
        if (projectDirectory == null) {
            return metadata;
        }
        FileObject file = projectDirectory.getFileObject(FILE_NAME);
        if (file == null || file.getSize() == 0) {
            return metadata;
        }
        try (InputStream input = file.getInputStream()) {
            Document document = XMLUtil.parse(
                    new InputSource(input), false, false, null, null);
            Element root = document.getDocumentElement();
            if (root == null || !ROOT.equals(root.getTagName())) {
                return metadata;
            }
            metadata.projectName = textOr(root, "name", metadata.projectName);
            metadata.creationDate = utcDate(textOr(root, "creationDate", metadata.creationDate));
            metadata.author = textOr(root, "author", metadata.author);
            metadata.description = textOr(root, "description", metadata.description);
            Element plant = child(root, PLANT);
            if (plant != null) {
                metadata.plantName = textOr(plant, "name", metadata.plantName);
                metadata.location = textOr(plant, "location", metadata.location);
                metadata.mobile = textOr(plant, "mobile", metadata.mobile);
                metadata.email = textOr(plant, "email", metadata.email);
            }
        } catch (Exception unreadable) {
            return metadata;
        }
        return metadata;
    }

    private static Plc4xProjectMetadata defaults(FileObject projectDirectory) {
        Plc4xProjectMetadata metadata = new Plc4xProjectMetadata();
        String name = projectDirectory == null ? "Project" : projectDirectory.getName();
        metadata.projectName = name;
        metadata.creationDate = creationDate(projectDirectory);
        metadata.author = System.getProperty("user.name", "unknown");
        metadata.description = "";
        metadata.plantName = "";
        metadata.location = "";
        metadata.mobile = "";
        metadata.email = "";
        return metadata;
    }

    private static String creationDate(FileObject projectDirectory) {
        FileObject file = projectDirectory == null
                ? null : projectDirectory.getFileObject(FILE_NAME);
        Date date = file == null ? null : file.lastModified();
        Instant instant = date == null ? Instant.now() : date.toInstant();
        return instant.toString();
    }

    private static String utcDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(value.trim()).toInstant().toString();
        } catch (DateTimeParseException notAnOffset) {
            return value;
        }
    }

    public Plc4xProjectMetadata copy() {
        Plc4xProjectMetadata copy = new Plc4xProjectMetadata();
        copy.assignFrom(this);
        return copy;
    }

    public void assignFrom(Plc4xProjectMetadata other) {
        if (other == null) {
            return;
        }
        projectName = other.projectName;
        creationDate = other.creationDate;
        author = other.author;
        description = other.description;
        plantName = other.plantName;
        location = other.location;
        mobile = other.mobile;
        email = other.email;
    }

    public void save(FileObject projectDirectory) throws IOException {
        if (projectDirectory == null) {
            throw new IOException("A project needs a directory to keep its metadata in.");
        }
        try {
            Document document = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder().newDocument();
            Element root = document.createElement(ROOT);
            document.appendChild(root);
            append(document, root, "name", projectName);
            append(document, root, "creationDate", utcDate(creationDate));
            append(document, root, "author", author);
            append(document, root, "description", description);
            Element plant = document.createElement(PLANT);
            root.appendChild(plant);
            append(document, plant, "name", plantName);
            append(document, plant, "location", location);
            append(document, plant, "mobile", mobile);
            append(document, plant, "email", email);

            FileObject file = projectDirectory.getFileObject(FILE_NAME);
            if (file == null) {
                file = projectDirectory.createData(FILE_NAME);
            }
            try (OutputStream output = file.getOutputStream()) {
                XMLUtil.write(document, output, "UTF-8");
            }
        } catch (ParserConfigurationException impossible) {
            throw new IOException("The project metadata could not be written.", impossible);
        }
    }

    private static void append(Document document, Element parent, String name, String value) {
        Element child = document.createElement(name);
        child.setTextContent(value == null ? "" : value);
        parent.appendChild(child);
    }

    private static Element child(Element parent, String name) {
        for (org.w3c.dom.Node node = parent.getFirstChild(); node != null;
                node = node.getNextSibling()) {
            if (node instanceof Element element && name.equals(element.getTagName())) {
                return element;
            }
        }
        return null;
    }

    private static String textOr(Element parent, String name, String fallback) {
        Element child = child(parent, name);
        if (child == null) {
            return fallback;
        }
        String text = child.getTextContent();
        return text == null || text.isBlank() ? fallback : text.trim();
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(String creationDate) {
        this.creationDate = creationDate;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPlantName() {
        return plantName;
    }

    public void setPlantName(String plantName) {
        this.plantName = plantName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
