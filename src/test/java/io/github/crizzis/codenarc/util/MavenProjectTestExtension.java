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
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.apache.commons.io.FileUtils;
import org.apache.maven.model.Model;
import org.apache.maven.model.io.xpp3.MavenXpp3Reader;
import org.apache.maven.shared.verifier.VerificationException;
import org.apache.maven.shared.verifier.Verifier;
import org.apache.maven.shared.verifier.util.ResourceExtractor;
import org.codehaus.plexus.util.xml.pull.XmlPullParserException;
import org.junit.jupiter.api.extension.*;

/**
 * The Class MavenProjectTestExtension.
 */
public class MavenProjectTestExtension
        implements BeforeTestExecutionCallback, AfterTestExecutionCallback, ParameterResolver {

    /** The verifier. */
    private static final String VERIFIER = "verifier";
    /** The project root. */
    private static final String PROJECT_ROOT = "projectRoot";
    /** The model. */
    public static final String MODEL = "model";

    @Override
    public void afterTestExecution(ExtensionContext context) throws Exception {
        ExtensionContext.Store methodScopedStore = getMethodScopedStore(context);
        Verifier verifier = (Verifier) methodScopedStore.remove(VERIFIER);
        removeGeneratedArtifact((Model) methodScopedStore.remove(MODEL), verifier);
        File projectRoot = (File) methodScopedStore.remove(PROJECT_ROOT);
        FileUtils.forceDelete((projectRoot == null ? Path.of("") : projectRoot.toPath()).resolve("target").toFile());
        verifier.resetStreams();
    }

    @Override
    public void beforeTestExecution(ExtensionContext context) throws Exception {
        ExtensionContext.Store methodScopedStore = getMethodScopedStore(context);
        File projectRoot = ResourceExtractor.simpleExtractResources(context.getRequiredTestClass(),
                getTestResourceProjectRoot(context));
        methodScopedStore.put(PROJECT_ROOT, projectRoot);
        methodScopedStore.put(VERIFIER, prepareVerifier(projectRoot, context));
        methodScopedStore.put(MODEL, parsePomXml(projectRoot));
    }

    /**
     * Prepare verifier.
     *
     * @param projectRoot
     *            the project root
     * @param context
     *            the context
     *
     * @return the verifier
     *
     * @throws VerificationException
     *             the verification exception
     */
    private Verifier prepareVerifier(File projectRoot, ExtensionContext context) throws VerificationException {
        Verifier verifier = new Verifier(projectRoot.getAbsolutePath());
        verifier.setAutoclean(context.getRequiredTestMethod().getAnnotation(MavenProjectTest.class).autoClean());
        return verifier;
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
        Path projectPath = projectRoot == null ? Path.of("") : projectRoot.toPath();
        return new MavenXpp3Reader()
                .read(Files.newBufferedReader(projectPath.resolve("pom.xml"), StandardCharsets.UTF_8));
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
        return isVerifier(parameterContext) || isProjectRoot(parameterContext) || isModel(parameterContext);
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
        if (isVerifier(parameterContext)) {
            return getMethodScopedStore(extensionContext).get(VERIFIER);
        } else if (isProjectRoot(parameterContext)) {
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
     * Is verifier.
     *
     * @param parameterContext
     *            the parameter context
     *
     * @return true, if successful
     */
    private boolean isVerifier(ParameterContext parameterContext) {
        return isParameterType(parameterContext, Verifier.class);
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
     * @return the extension context. store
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
     * @return the extension context. namespace
     */
    private ExtensionContext.Namespace methodScopedNamespace(ExtensionContext extensionContext) {
        return ExtensionContext.Namespace.create(extensionContext.getRequiredTestMethod());
    }

    /**
     * Remove generated artifact.
     *
     * @param model
     *            the model
     * @param verifier
     *            the verifier
     *
     * @throws IOException
     *             the io exception
     */
    private void removeGeneratedArtifact(Model model, Verifier verifier) throws IOException {
        verifier.deleteArtifact(model.getGroupId(), model.getArtifactId(), model.getVersion(), model.getPackaging());
    }
}
