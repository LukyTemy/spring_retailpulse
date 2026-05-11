package cz.mendelu.ea;

import static org.junit.jupiter.api.Assertions.fail;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;

public class AnnotationStructureTest {

  @Test
  public void annotationStructure() throws Exception {
    PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
    Resource[] resources = resolver.getResources("classpath*:cz/mendelu/ea/**/*.class");
    MetadataReaderFactory metadataReaderFactory = new CachingMetadataReaderFactory(resolver);
    List<String> violations = new ArrayList<>();

    for (Resource resource : resources) {
      if (!resource.isReadable()) continue;
      MetadataReader reader = metadataReaderFactory.getMetadataReader(resource);
      String className = reader.getClassMetadata().getClassName();
      if (className.contains("$")) continue;
      Class<?> cls = Class.forName(className);
      String simpleName = cls.getSimpleName();
      Set<String> annNames = getAnnotationNames(cls.getAnnotations());

      // Controllers
      boolean isController =
          annNames.contains("org.springframework.web.bind.annotation.RestController")
              || simpleName.endsWith("Controller");
      if (isController) {
        if (!annNames.contains("org.springframework.web.bind.annotation.RestController")) {
          violations.add(cls.getName() + ": missing @RestController");
        }
        if (!annNames.contains("org.springframework.web.bind.annotation.RequestMapping")) {
          violations.add(cls.getName() + ": missing @RequestMapping");
        }
        if (!(annNames.contains("io.swagger.v3.oas.annotations.tags.Tag")
            || annNames.contains("io.swagger.v3.oas.annotations.tags.Tags"))) {
          violations.add(cls.getName() + ": missing @Tag(s)");
        }
        if (!annNames.contains("org.springframework.validation.annotation.Validated")) {
          violations.add(cls.getName() + ": missing @Validated");
        }

        for (Method m : cls.getDeclaredMethods()) {
          if (java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
            Set<String> mans = getAnnotationNames(m.getAnnotations());
            boolean isMapping =
                mans.stream()
                    .anyMatch(
                        n ->
                            n.startsWith("org.springframework.web.bind.annotation.")
                                && (n.endsWith("GetMapping")
                                    || n.endsWith("PostMapping")
                                    || n.endsWith("PutMapping")
                                    || n.endsWith("DeleteMapping")
                                    || n.endsWith("PatchMapping")
                                    || n.endsWith("RequestMapping")));
            if (isMapping) {
              if (!mans.contains("io.swagger.v3.oas.annotations.Operation")) {
                violations.add(cls.getName() + "#" + m.getName() + ": missing @Operation");
              }
              boolean hasApiResponses =
                  mans.contains("io.swagger.v3.oas.annotations.responses.ApiResponses")
                      || mans.contains("io.swagger.v3.oas.annotations.responses.ApiResponse");
              if (!hasApiResponses) {
                violations.add(
                    cls.getName() + "#" + m.getName() + ": missing @ApiResponses/@ApiResponse");
              }
              if (mans.contains("org.springframework.web.bind.annotation.PostMapping")
                  && !mans.contains("org.springframework.web.bind.annotation.ResponseStatus")) {
                violations.add(
                    cls.getName() + "#" + m.getName() + ": @PostMapping without @ResponseStatus");
              }
            }
          }
        }
      }

      // Services
      boolean isService = simpleName.endsWith("Service");
      if (isService) {
        if (!annNames.contains("org.springframework.stereotype.Service")) {
          violations.add(cls.getName() + ": missing @Service");
        }
      }

      // Entities / models and field checks
      boolean isEntity = annNames.contains("jakarta.persistence.Entity");
      if (isEntity) {
        if (!annNames.contains("jakarta.persistence.Table")) {
          violations.add(cls.getName() + ": @Entity missing @Table");
        }

        if (!hasNoArgsConstructor(cls)) {
          violations.add(cls.getName() + ": missing no-args constructor");
        }

        if (!cls.isInterface() && !java.lang.reflect.Modifier.isAbstract(cls.getModifiers())) {
          Field[] fields = cls.getDeclaredFields();
          for (Field f : fields) {
            if (f.isSynthetic()) continue;
            if (Modifier.isStatic(f.getModifiers())) continue;
            if (f.getAnnotations().length == 0) {
              violations.add(cls.getName() + "." + f.getName() + ": field has no annotations");
            }
            if (!hasGetter(cls, f)) {
              violations.add(cls.getName() + "." + f.getName() + ": missing getter");
            }
            if (!hasSetter(cls, f)) {
              violations.add(cls.getName() + "." + f.getName() + ": missing setter");
            }
          }
        }
      }
    }

    if (!violations.isEmpty()) {
      StringBuilder sb = new StringBuilder();
      sb.append("Annotation structure violations found:\n");
      for (String v : violations) sb.append(" - ").append(v).append("\n");
      fail(sb.toString());
    }
  }

  private Set<String> getAnnotationNames(Annotation[] anns) {
    Set<String> s = new HashSet<>();
    for (Annotation a : anns) {
      s.add(a.annotationType().getName());
    }
    return s;
  }

  private boolean hasNoArgsConstructor(Class<?> cls) {
    try {
      Constructor<?> c = cls.getDeclaredConstructor();
      return Modifier.isPublic(c.getModifiers()) || Modifier.isProtected(c.getModifiers());
    } catch (NoSuchMethodException e) {
      return false;
    }
  }

  private boolean hasGetter(Class<?> cls, Field field) {
    String suffix = capitalize(field.getName());
    String getter = "get" + suffix;
    try {
      cls.getMethod(getter);
      return true;
    } catch (NoSuchMethodException e) {
      if (field.getType().equals(boolean.class) || field.getType().equals(Boolean.class)) {
        try {
          cls.getMethod("is" + suffix);
          return true;
        } catch (NoSuchMethodException ignored) {
          return false;
        }
      }
      return false;
    }
  }

  private boolean hasSetter(Class<?> cls, Field field) {
    String setter = "set" + capitalize(field.getName());
    try {
      cls.getMethod(setter, field.getType());
      return true;
    } catch (NoSuchMethodException e) {
      return false;
    }
  }

  private String capitalize(String input) {
    if (input == null || input.isEmpty()) return input;
    return Character.toUpperCase(input.charAt(0)) + input.substring(1);
  }
}
