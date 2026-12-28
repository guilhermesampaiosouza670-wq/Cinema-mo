package br.com.cinema.gui.client;

import br.com.cinema.media.CinemaPlayback;
import br.com.cinema.media.MediaLibrary;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.math.BlockPos;

public class GuiMediaLibrary extends GuiScreen {
    private static final int PAGE_SIZE = 5;
    private final BlockPos screenPosition;
    private final List<File> entries = new ArrayList<File>();
    private int page;

    public GuiMediaLibrary(BlockPos position) {
        this.screenPosition = position;
        CinemaPlayback.bindScreen(position);
    }

    @Override
    public void initGui() {
        refreshEntries();
        rebuildButtons();
    }

    private void refreshEntries() {
        entries.clear();
        entries.addAll(MediaLibrary.getVideos());
        entries.addAll(MediaLibrary.getMusic());
        int maxPage = Math.max(0, (entries.size() - 1) / PAGE_SIZE);
        page = Math.min(page, maxPage);
    }

    private void rebuildButtons() {
        buttonList.clear();
        int left = width / 2 - 105;
        int y = 54;
        for (int i = 0; i < PAGE_SIZE; i++) {
            int index = page * PAGE_SIZE + i;
            if (index < entries.size()) {
                File file = entries.get(index);
                String prefix = file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".mp4")
                        ? "[MP4] " : "[MP3] ";
                String label = prefix + file.getName();
                if (label.length() > 33) {
                    label = label.substring(0, 30) + "...";
                }
                buttonList.add(new GuiButton(100 + i, left, y + i * 23, 210, 20, label));
            }
        }
        buttonList.add(new GuiButton(1, left, height - 54, 48, 20, "<"));
        buttonList.add(new GuiButton(2, left + 52, height - 54, 48, 20, ">"));
        buttonList.add(new GuiButton(3, left + 104, height - 54, 48, 20, "Atualizar"));
        buttonList.add(new GuiButton(4, left + 156, height - 54, 54, 20, "Pausa"));
        buttonList.add(new GuiButton(5, left, height - 30, 64, 20, "Parar"));
        buttonList.add(new GuiButton(6, left + 70, height - 30, 140, 20, "Fechar"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id >= 100 && button.id < 100 + PAGE_SIZE) {
            int index = page * PAGE_SIZE + button.id - 100;
            if (index >= 0 && index < entries.size()) {
                File selected = entries.get(index);
                if (selected.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".mp4")) {
                    CinemaPlayback.playVideo(selected);
                } else {
                    CinemaPlayback.playAudio(selected);
                }
            }
        } else if (button.id == 1) {
            page = Math.max(0, page - 1);
            rebuildButtons();
        } else if (button.id == 2) {
            int maxPage = Math.max(0, (entries.size() - 1) / PAGE_SIZE);
            page = Math.min(maxPage, page + 1);
            rebuildButtons();
        } else if (button.id == 3) {
            refreshEntries();
            rebuildButtons();
        } else if (button.id == 4) {
            CinemaPlayback.togglePause();
        } else if (button.id == 5) {
            CinemaPlayback.stop();
        } else if (button.id == 6) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "MINECRAFT CINEMA", width / 2, 18, 0xFFFFFF);
        drawCenteredString(fontRenderer, "MP4 em Cinema/videos | MP3 em Cinema/music",
                width / 2, 34, 0xAAAAAA);
        if (entries.isEmpty()) {
            drawCenteredString(fontRenderer, "Nenhum arquivo compatível encontrado.",
                    width / 2, 82, 0xFFCC66);
            drawCenteredString(fontRenderer, "Formatos: MP4 (H.264) e MP3.",
                    width / 2, 96, 0xAAAAAA);
        }
        drawCenteredString(fontRenderer, "Página " + (page + 1) + " | Arquivos: " + entries.size(),
                width / 2, height - 70, 0xCCCCCC);
        drawCenteredString(fontRenderer, CinemaPlayback.getStatus(),
                width / 2, height - 62, 0x55FF55);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
