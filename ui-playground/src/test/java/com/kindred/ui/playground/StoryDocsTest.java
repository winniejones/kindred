package com.kindred.ui.playground;

import com.kindred.ui.design.KindredTheme;
import javax.swing.*;
import org.junit.jupiter.api.Test;

class StoryDocsTest {
    @Test void allEntriesHaveCompleteDocumentation() {
        for (var entry : Story.Entry.values()) {
            var docs = StoryDocs.forEntry(entry);
            assert docs.owner() != null && docs.example() != null;
            assert !docs.code().isBlank();
        }
    }

    @Test void docsFollowCommittedSelectionAndEscapeKeepsTheModalOpen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var catalog = new Catalog(KindredTheme.FOREST, Story.Entry.CONFIRM);
            var original = catalog.preview.currentStory();
            original.controls().emit("Existing event");
            catalog.help.doClick(0);
            assert catalog.docs.content.getText().contains("KindredDialog.confirm");
            catalog.search.setText("Skills");
            assert catalog.docs.content.getText().contains("KindredDialog.confirm");
            catalog.docs.content.getActionMap().get("ESCAPE").actionPerformed(null);
            assert !catalog.help.isSelected();
            assert catalog.preview.currentStory() == original;
            assert catalog.inspector.events.size() == 1;
            assert original.stage().closeModal();
            catalog.help.doClick(0);
            catalog.search.getActionMap().get("ENTER").actionPerformed(null);
            assert catalog.docs.content.getText().contains("SkillsStory");
            assert catalog.docs.content.getText().contains("Show percentage");
            assert !catalog.docs.content.isEditable();
        });
    }
}
