package com.sammy.malum.client.screen.codex;

import com.sammy.malum.client.screen.codex.chapters.BookChapter;
import com.sammy.malum.client.screen.codex.chapters.IntroductionChapter;
import com.sammy.malum.client.screen.codex.display.CodexIconRenderer;
import com.sammy.malum.client.screen.codex.old.VoidCodexEntries;
import com.sammy.malum.client.screen.codex.screens.AbstractMalumCodexScreen;
import com.sammy.malum.client.screen.codex.screens.progression.VoidProgressionScreen;
import com.sammy.malum.registry.common.MalumContent.Enscription;
import com.sammy.malum.registry.common.MalumResearchNotes;

import static com.sammy.malum.client.screen.codex.display.gizmo.DisplayedItem.item;
import static com.sammy.malum.client.screen.codex.display.gizmo.DisplayedTexture.texture;
import static com.sammy.malum.client.screen.codex.pages.text.HeadlineTextGizmoPage.headlineTextGizmo;

public class CodexCommons {

    public static final IntroductionChapter INTRODUCTION = new IntroductionChapter();

    public static final BookChapter CHRONICLES_OF_THE_VOID = BookChapter.create(c -> c
            .addScreenOpenerEntry("chronicles_of_the_void", 0, -1, () -> VoidProgressionScreen.SCREEN, AbstractMalumCodexScreen::isVoidTouched)
            .setIcon(texture(CodexIconRenderer.create("void_button", 20, 20).setOffset(2)))
             .setDesign(EntryWidgetDesign.LARGE));

    public static final VoidCodexEntries VOID = new VoidCodexEntries();

    public static final BookChapter MYRIAD_GATEWAY = BookChapter.create(c -> c
            .addEntry("void.myriad_gateway", 2, 2)
            .setIcon(item(Enscription.MYRIAD_GATEWAY))
            .addPage(headlineTextGizmo("void.myriad_gateway", item(Enscription.MYRIAD_GATEWAY))))
            .requiresResearch(MalumResearchNotes.MYRIAD_GATEWAY);
}
