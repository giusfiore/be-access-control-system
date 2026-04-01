package com.msccruises.host.app.acs;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.msccruises.host.app.acs.entities.resource.ResourceType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.lang.NonNull;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

public class ResourceEditor {
    private static final String INPUT_FILE_PATH = ".\\resources.yaml";
    private static final String OUTPUT_FILE_PATH = ".\\edited-resources.yaml";
    private static final ObjectMapper YAML_MAPPER = new YAMLMapper().setDefaultPropertyInclusion(JsonInclude.Include.NON_ABSENT);

    //Administrator, Viewer, Content Editor, Surveys Editor
    public static void main(String[] args) throws IOException {
        Collection<Group> groups = YAML_MAPPER.readValue(new File(INPUT_FILE_PATH), new TypeReference<>() {
        });

        process(groups, r -> r.getTemplates() == null, (g, r) -> r.setTemplates(new HashSet<>()));
        process(groups, ResourceEditor::addAdministrator);
        process(groups, r -> r.getGrants().contains("view"), ResourceEditor::addViewer);
        process(groups, ResourceEditor::addContentEditor);
        process(groups, ResourceEditor::addSurveysEditor);

        YAML_MAPPER.writeValue(new File(OUTPUT_FILE_PATH), groups);

        process(groups, (g, r) -> {
            g.setId(null);
            g.setKey(null);
            r.setId(null);
            r.setKey(null);
        });
        YAML_MAPPER.writeValue(new File(OUTPUT_FILE_PATH + "1"), groups);
    }

    private static void process(Collection<Group> groups, BiConsumer<Group, Resource> consumer) {
        process(groups, r -> true, consumer);
    }

    private static void process(Collection<Group> groups, Predicate<Resource> predicate, BiConsumer<Group, Resource> consumer) {
        groups.forEach(group -> group
                .getResources()
                .stream()
                .filter(predicate)
                .forEach(resource -> consumer.accept(group, resource)));
    }

    private static void addAdministrator(Group group, Resource resource) {
        final var template = getTemplate(resource, "Administrator");
        template.getGrants().addAll(resource.getGrants());
    }

    private static void addViewer(Group group, Resource resource) {
        final var template = getTemplate(resource, "Viewer");
        template.getGrants().add("view");
    }

    private static void addContentEditor(Group group, Resource resource) {
        if (!("News".equals(group.getName()) || "Events".equals(group.getName())))
            return;

        final var template = getTemplate(resource, "Content Editor");
        template.getGrants().addAll(resource.getGrants());
    }


    private static void addSurveysEditor(Group group, Resource resource) {
        if (!"Survey".equals(group.getName()))
            return;

        final var template = getTemplate(resource, "Surveys Editor");
        template.getGrants().addAll(resource.getGrants());
    }

    private static Template getTemplate(Resource resource, @NonNull String templateName) {
        return resource
                .getTemplates()
                .stream()
                .filter(t -> t.getName().equals(templateName))
                .findFirst()
                .orElseGet(() -> {
                    var t = new Template(templateName, new ArrayList<>());
                    resource.getTemplates().add(t);
                    return t;
                });
    }

    @Getter
    @Setter
    public static class Group {
        private String name;
        private String key;
        private UUID id;
        private List<Resource> resources;
    }

    @Getter
    @Setter
    public static class Resource {
        private String name;
        private String key;
        private UUID id;
        private ResourceType type;
        private List<String> grants;
        private Set<Template> templates;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Template {
        private String name;
        private List<String> grants;

        @Override
        public final boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof final Template template)) return false;

            return Objects.equals(name, template.name);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(name);
        }
    }
}
