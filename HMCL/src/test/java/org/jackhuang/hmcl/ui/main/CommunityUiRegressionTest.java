/*
 * Hello Minecraft! Launcher
 * Copyright (C) 2026 huangyuhui <huanghongxun2008@126.com> and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package org.jackhuang.hmcl.ui.main;

import com.jfoenix.controls.JFXButton;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.jackhuang.hmcl.FXThreadTestSupport;
import org.jackhuang.hmcl.setting.LauncherSettings;
import org.jackhuang.hmcl.setting.SettingsManager;
import org.jackhuang.hmcl.ui.FXUtils;
import org.jackhuang.hmcl.ui.construct.ComponentList;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/// Guards CE-specific feedback content and theme-aware action button colors.
@EnabledIf("org.jackhuang.hmcl.JavaFXLauncher#isStarted")
@NotNullByDefault
public final class CommunityUiRegressionTest {
    /// Dark surface used by the README theme-style assertions.
    private static final Color DARK_SURFACE = Color.web("#101010");

    /// Dark on-surface text color used by the README theme-style assertions.
    private static final Color DARK_ON_SURFACE = Color.web("#f1f1f1");

    /// Keeps the feedback page focused on the maintained GitHub contact without upstream chat links.
    @Test
    public void feedbackPageContainsOnlyGitHubFeedbackSection() throws ReflectiveOperationException {
        Field launcherSettingsField = SettingsManager.class.getDeclaredField("launcherSettings");
        launcherSettingsField.setAccessible(true);
        @Nullable Object previousLauncherSettings = launcherSettingsField.get(null);
        try {
            launcherSettingsField.set(null, new LauncherSettings());
            FXThreadTestSupport.runOnFxThread(() -> {
                FeedbackPage page = new FeedbackPage();
                ScrollPane scrollPane = assertInstanceOf(ScrollPane.class, page.getContent());
                VBox content = assertInstanceOf(VBox.class, scrollPane.getContent());

                assertEquals(2, content.getChildren().size());
                ComponentList feedback = assertInstanceOf(ComponentList.class, content.getChildren().get(1));
                assertEquals(1, feedback.getContent().size());
            });
        } finally {
            launcherSettingsField.set(null, previousLauncherSettings);
        }
    }

    /// Resolves ordinary action button text from the active surface color in a dark palette.
    @Test
    public void ordinaryButtonUsesThemeSurfaceTextColor() {
        FXThreadTestSupport.runOnFxThread(() -> {
            JFXButton button = new JFXButton("Uninstall");
            StackPane root = new StackPane(button);
            root.setStyle("-monet-on-surface: #f1f1f1;"
                    + "-monet-on-primary-container: #202020;"
                    + "-monet-on-primary: #101010;"
                    + "-monet-primary: #d0d0d0;");
            Scene scene = new Scene(root);
            scene.getStylesheets().add(FXUtils.class.getResource("/assets/css/root.css").toExternalForm());

            root.applyCss();

            assertEquals(Color.web("#f1f1f1"), button.getTextFill());
        });
    }

    /// Renders the plugin README text area with the active theme surface and text colors.
    @Test
    public void pluginReadmeTextAreaUsesThemeColors() {
        FXThreadTestSupport.runOnFxThread(() -> {
            TextArea area = PluginStorePage.newReadmeTextArea("# Plugin README");
            StackPane root = createDarkRoot(area);
            root.applyCss();
            root.layout();

            Region content = assertInstanceOf(Region.class, area.lookup(".content"));
            assertNotNull(content.getBackground());
            assertEquals(DARK_SURFACE, content.getBackground().getFills().get(0).getFill());
            assertTrue(area.lookupAll(".text").stream()
                    .filter(Text.class::isInstance)
                    .map(Text.class::cast)
                    .anyMatch(text -> DARK_ON_SURFACE.equals(text.getFill())));
        });
    }

    /// Renders HTML plugin README text with the active theme text color.
    @Test
    public void pluginReadmeHtmlUsesThemeTextColor() {
        FXThreadTestSupport.runOnFxThread(() -> {
            Node rendered = PluginStorePage.renderHtmlReadme(
                    "<p>Plugin README</p>",
                    "https://example.com/README.md"
            );
            StackPane root = createDarkRoot(rendered);
            root.applyCss();
            root.layout();

            TextFlow flow = assertInstanceOf(TextFlow.class, rendered);
            Text text = assertInstanceOf(Text.class, flow.getChildren().get(0));
            assertEquals(DARK_ON_SURFACE, text.getFill());
        });
    }

    /// Creates a dark-themed scene root for README CSS assertions.
    ///
    /// @param content node that should resolve the plugin README theme styles
    /// @return root attached to a scene loading the launcher stylesheet
    private static StackPane createDarkRoot(Node content) {
        StackPane root = new StackPane(content);
        root.setStyle("-monet-surface: #101010;"
                + "-monet-on-surface: #f1f1f1;"
                + "-monet-primary: #d0d0d0;"
                + "-monet-on-primary: #101010;");
        Scene scene = new Scene(root, 400, 300);
        scene.getStylesheets().add(FXUtils.class.getResource("/assets/css/root.css").toExternalForm());
        return root;
    }
}
