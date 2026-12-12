
/*
 *    Copyright 2020-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package io.github.crizzis.codenarc.util;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.commons.io.FileUtils;
import org.apache.maven.model.Model;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.codehaus.plexus.util.xml.pull.XmlPullParserException;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * The Class MavenProjectTestExtension.
 */
public class MavenProjectTestExtension
        implements BeforeTestExecutionCallback, AfterTestExecutionCallback, ParameterResolver {

    /** The project root. */
    private static final String PROJECT_ROOT = "projectRoot";

    /** The temporary root. */
    private static final String TEMP_ROOT = "tempRoot";

    /** The model. */
    public static final String MODEL = "model";

    /**
     * Instantiates a new maven project test extension.
     */
    public MavenProjectTestExtension() {
    }

    @Override
    public void afterTestExecution(ExtensionContext context) throws Exception {
        ExtensionContext.Store methodScopedStore = getMethodScopedStore(context);
        File tempRoot = methodScopedStore.remove(TEMP_ROOT, File.class);
        methodScopedStore.remove(PROJECT_ROOT);
        methodScopedStore.remove(MODEL);

        if (tempRoot != null) {
            FileUtils.deleteDirectory(tempRoot);
        }
    }

    @Override
    public void beforeTestExecution(ExtensionContext context) throws Exception {
        ExtensionContext.Store methodScopedStore = getMethodScopedStore(context);
        File tempRoot = extractProjects(context);
        File projectRoot = tempRoot.toPath().resolve(getProjectRelativePath(context)).toFile();

        if (!projectRoot.isDirectory()) {
            FileUtils.deleteDirectory(tempRoot);
            throw new IOException("Project directory not found: " + projectRoot);
        }

        methodScopedStore.put(TEMP_ROOT, tempRoot);
        methodScopedStore.put(PROJECT_ROOT, projectRoot);
        methodScopedStore.put(MODEL, parsePomXml(projectRoot));
    }

    /**
     * Extract the common projects resource directory.
     *
     * @param context
     *            the context
     *
     * @return the temporary root
     *
     * @throws IOException
     *             the io exception
     * @throws URISyntaxException
     *             the uri syntax exception
     */
    private File extractProjects(ExtensionContext context) throws IOException, URISyntaxException {
        String resourcePath = getTestResourceProjectRoot(context);
        String normalizedPath = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;

        int separator = normalizedPath.indexOf('/');
        if (separator < 0) {
            throw new IOException("Expected a project resource below a common directory: " + resourcePath);
        }

        String resourceRoot = "/" + normalizedPath.substring(0, separator);
        URL resource = context.getRequiredTestClass().getResource(resourceRoot);
        if (resource == null) {
            throw new IOException("Project resource directory not found: " + resourceRoot);
        }

        Path sourceRoot = Path.of(resource.toURI());
        File tempRoot = Files.createTempDirectory("codenarc-maven-projects-").toFile();

        try {
            FileUtils.copyDirectory(sourceRoot.toFile(), tempRoot);
            return tempRoot;
        } catch (IOException | RuntimeException e) {
            FileUtils.deleteDirectory(tempRoot);
            throw e;
        }
    }

    /**
     * Get the project path relative to the common projects resource directory.
     *
     * @param context
     *            the context
     *
     * @return the relative project path
     */
    private Path getProjectRelativePath(ExtensionContext context) {
        String resourcePath = getTestResourceProjectRoot(context);
        String normalizedPath = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;

        int separator = normalizedPath.indexOf('/');
        return Path.of(normalizedPath.substring(separator + 1));
    }

    /**
     * Parse pom xml.
     *
     * @param projectRoot
     *            the project root
     *
     * @return the model
     *
     * @throws IOException
     *             the io exception
     * @throws XmlPullParserException
     *             the xml pull parser exception
     */
    private Model parsePomXml(File projectRoot) throws IOException, XmlPullParserException {
        Path pom = projectRoot.toPath().resolve("pom.xml");

        try (var reader = Files.newBufferedReader(pom, StandardCharsets.UTF_8)) {
            return new MavenXpp3Reader().read(reader);
        }
    }

    /**
     * Get test resource project root.
     *
     * @param context
     *            the context
     *
     * @return the string
     */
    private String getTestResourceProjectRoot(ExtensionContext context) {
        return context.getRequiredTestMethod().getAnnotation(MavenProjectTest.class).value();
    }

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
            throws ParameterResolutionException {
        return isProjectRoot(parameterContext) || isModel(parameterContext);
    }

    /**
     * Is model.
     *
     * @param parameterContext
     *            the parameter context
     *
     * @return true, if successful
     */
    private boolean isModel(ParameterContext parameterContext) {
        return isParameterType(parameterContext, Model.class);
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext)
            throws ParameterResolutionException {
        if (isProjectRoot(parameterContext)) {
            return getMethodScopedStore(extensionContext).get(PROJECT_ROOT);
        } else if (isModel(parameterContext)) {
            return getMethodScopedStore(extensionContext).get(MODEL);
        }

        return null;
    }

    /**
     * Is project root.
     *
     * @param parameterContext
     *            the parameter context
     *
     * @return true, if successful
     */
    private boolean isProjectRoot(ParameterContext parameterContext) {
        return isParameterType(parameterContext, File.class) && parameterContext.isAnnotated(ProjectRoot.class);
    }

    /**
     * Is parameter type.
     *
     * @param parameterContext
     *            the parameter context
     * @param type
     *            the type
     *
     * @return true, if successful
     */
    private boolean isParameterType(ParameterContext parameterContext, Class<?> type) {
        return parameterContext.getParameter().getType().equals(type);
    }

    /**
     * Get method scoped store.
     *
     * @param context
     *            the context
     *
     * @return the extension context store
     */
    private ExtensionContext.Store getMethodScopedStore(ExtensionContext context) {
        return context.getStore(methodScopedNamespace(context));
    }

    /**
     * Method scoped namespace.
     *
     * @param extensionContext
     *            the extension context
     *
     * @return the extension context namespace
     */
    private ExtensionContext.Namespace methodScopedNamespace(ExtensionContext extensionContext) {
        return ExtensionContext.Namespace.create(extensionContext.getRequiredTestMethod());
    }
}
