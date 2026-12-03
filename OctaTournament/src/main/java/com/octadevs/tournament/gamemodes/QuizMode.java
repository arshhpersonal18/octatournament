package com.octadevs.tournament.gamemodes;

import com.octadevs.tournament.OctaTournamentPlugin;
import com.octadevs.tournament.maps.ArenaMap;
import com.octadevs.tournament.utilities.MessageUtil;
import com.octadevs.tournament.utilities.SoundUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

@SuppressWarnings("deprecation")
public class QuizMode extends AbstractArenaGameMode {
    private static final List<String[]> QUESTIONS = Arrays.asList(
            new String[]{"What material is stronger than Diamond in Minecraft?", "netherite"},
            new String[]{"How many obsidian blocks (minimum) are needed for a Nether portal?", "10"},
            new String[]{"What boss drops the Dragon Egg?", "ender dragon"},
            new String[]{"Which item cures a Zombie Villager alongside a Potion of Weakness?", "golden apple"},
            new String[]{"What is the maximum Enchanting Table level?", "30"}
    );

    private int questionIdx = 0;
    private String currentAnswer = "";
    private boolean answeredCurrent = false;

    public QuizMode(OctaTournamentPlugin plugin) {
        super(plugin);
    }

    @Override
    public String id() { return "QUIZ"; }

    @Override
    protected void onModeStart(ArenaMap arena, List<Player> participants) {
        questionIdx = 0;
        askNext();
        tasks.add(new BukkitRunnable() {
            @Override
            public void run() {
                if (!running) { cancel(); return; }
                askNext();
            }
        }.runTaskTimer(plugin, 300L, 300L));
    }

    private void askNext() {
        if (questionIdx >= QUESTIONS.size()) {
            this.finished = true;
            return;
        }
        String[] qa = QUESTIONS.get(questionIdx++);
        currentAnswer = qa[1];
        answeredCurrent = false;
        MessageUtil.broadcast("&b&lQUIZ #" + questionIdx + ": &e" + qa[0] + " &7(Type answer in chat!)");
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        if (!running || answeredCurrent || currentAnswer.isEmpty()) return;
        if (!activeParticipants.contains(event.getPlayer().getUniqueId())) return;
        if (event.getMessage().trim().equalsIgnoreCase(currentAnswer)) {
            answeredCurrent = true;
            addPoints(event.getPlayer().getUniqueId(), 50);
            MessageUtil.broadcast("&a✔ &e" + event.getPlayer().getName() + " &aanswered correctly! (&e+50 pts&a)");
            SoundUtil.play(event.getPlayer(), "ENTITY_EXPERIENCE_ORB_PICKUP", 1.0f, 1.3f);
        }
    }
}
