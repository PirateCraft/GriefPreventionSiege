package me.ryanhamshire.GriefPrevention.tasks;

import me.ryanhamshire.GriefPrevention.GriefPrevention;
import me.ryanhamshire.GriefPrevention.data.DataStore;
import me.ryanhamshire.GriefPrevention.data.SiegeData;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.jetbrains.annotations.NotNull;

public class SiegeBossBarTask implements Runnable
{

    private final SiegeData siegeData;
    private final BossBar attackerBossBar;
    private final BossBar defenderBossBar;
    private final BossBar attenderBossBar;

    private final String attackerTitle;
    private final String defenderTitle;
    private final String attenderTitle;

    private final String attackerName;
    private final String defenderName;

    private int time = GriefPrevention.instance.config_piratecraft_siege_duration + 1;

    public SiegeBossBarTask(@NotNull SiegeData siegeData, String attackerName, String defenderName)
    {
        this.siegeData = siegeData;
        this.attackerName = attackerName;
        this.defenderName = defenderName;

        attackerTitle = color(GriefPrevention.instance.config_piratecraft_siege_attacker_bossbar_title).replace("{defender}", defenderName);
        defenderTitle = color(GriefPrevention.instance.config_piratecraft_siege_defender_bossbar_title).replace("{attacker}", attackerName);
        attenderTitle = color(GriefPrevention.instance.config_piratecraft_siege_attender_bossbar_title).replace("{defender}", defenderName);


        this.attackerBossBar = Bukkit.createBossBar(attackerTitle, BarColor.YELLOW, BarStyle.SOLID);
        this.defenderBossBar = Bukkit.createBossBar(defenderTitle, BarColor.YELLOW, BarStyle.SOLID);
        this.attenderBossBar = Bukkit.createBossBar(attenderTitle, BarColor.YELLOW, BarStyle.SOLID);

        this.attackerBossBar.addPlayer(siegeData.attacker);
        this.defenderBossBar.addPlayer(siegeData.defender);

        siegeData.getAllPermittedPlayers().forEach(player -> {
            if (!player.getName().equalsIgnoreCase(attackerName) && !player.getName().equalsIgnoreCase(defenderName)) {
                this.attenderBossBar.addPlayer(player);
            }
        });
    }

    private static String color(String text)
    {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    @Override
    public void run()
    {
        time--;
        attackerBossBar.setTitle(attackerTitle.replace("{time}", time + " minutes"));
        defenderBossBar.setTitle(defenderTitle.replace("{time}", time + " minutes"));
        attenderBossBar.setTitle(attenderTitle.replace("{time}", time + " minutes"));
        int duration = Math.max(1, GriefPrevention.instance.config_piratecraft_siege_duration);
        double progress = Math.max(0.0, Math.min(1.0, (double) time / duration));
        attackerBossBar.setProgress(progress);
        defenderBossBar.setProgress(progress);
        attenderBossBar.setProgress(progress);
        if (time <= 0)
        {
            DataStore dataStore = GriefPrevention.instance.dataStore;
            //time is up: the defender held out and wins
            dataStore.endSiege(siegeData, defenderName, attackerName, null, true);
        }
    }

    public void removeBossBars()
    {
        attackerBossBar.removeAll();
        defenderBossBar.removeAll();
        attenderBossBar.removeAll();
    }
}
