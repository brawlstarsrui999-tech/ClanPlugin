package ru.clanplugin.clan;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ru.clanplugin.ClanPlugin;
import ru.clanplugin.commands.ClanCommand;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClanIntegrationTest {
    @TempDir Path folder;
    private final ClanPlugin plugin = mock(ClanPlugin.class);

    private ClanManager manager() {
        when(plugin.getDataFolder()).thenReturn(folder.toFile());
        when(plugin.getLogger()).thenReturn(Logger.getAnonymousLogger());
        Server server = mock(Server.class);
        when(server.getScheduler()).thenReturn(mock(BukkitScheduler.class));
        when(plugin.getServer()).thenReturn(server);
        ClanManager manager = new ClanManager(plugin);
        when(plugin.getClanManager()).thenReturn(manager);
        return manager;
    }

    @Test void similarNamesAndDataSurviveRestart() {
        ClanManager manager = manager();
        UUID owner = UUID.randomUUID();
        Clan first = manager.createClan("A-B", owner);
        first.deposit(80.5);
        first.addFeature("clan-tp");
        first.setGlowColor(owner, "RED");
        first.incrementDailyPurchase("diamond");
        Clan other = manager.createClan("AB", UUID.randomUUID());
        assertNotEquals(first.getId(), other.getId());
        ClanManager loaded = manager();
        assertEquals(2, loaded.getAllClans().size());
        Clan restored = loaded.getPlayerClan(owner);
        assertEquals("A-B", restored.getName());
        assertEquals(first.getCreatedAt(), restored.getCreatedAt());
        assertEquals(80.5, restored.getBalance());
        assertTrue(restored.hasFeature("clan-tp"));
        assertEquals("RED", restored.getGlowColor(owner));
        assertEquals(1, restored.getDailyPurchased("diamond"));
    }

    @Test void unloadedWorldSurvivesSave() {
        UUID owner = UUID.randomUUID();
        ClanManager first = manager();
        Clan clan = first.createClan("Home", owner);
        clan.setHome("mine", "unloaded", new org.bukkit.Location(null, 13, 70, 2));
        first.saveAll();
        manager().saveAll();
        Clan loaded = manager().getPlayerClan(owner);
        assertEquals("unloaded", loaded.getHomeWorld("mine"));
        assertEquals(13, loaded.getHomes().get("mine").getX());
    }

    @Test void malformedYamlIsNotOverwritten() throws Exception {
        Path file = folder.resolve("clans.yml");
        String invalid = "clans: [broken";
        Files.writeString(file, invalid);
        assertThrows(IllegalStateException.class, this::manager);
        assertEquals(invalid, Files.readString(file));
    }

    @Test void refusedVaultTransfersLeaveTreasuryIntact() {
        ClanManager manager = manager();
        UUID owner = UUID.randomUUID();
        Clan clan = manager.createClan("Twix", owner);
        clan.deposit(100);
        Economy economy = mock(Economy.class);
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(owner);
        when(plugin.getPrefix()).thenReturn("");
        when(plugin.hasEconomy()).thenReturn(true);
        when(plugin.getEconomy()).thenReturn(economy);
        when(economy.has(player, 25)).thenReturn(true);
        EconomyResponse failure = new EconomyResponse(0, 0, EconomyResponse.ResponseType.FAILURE, "declined");
        when(economy.withdrawPlayer(player, 25)).thenReturn(failure);
        when(economy.depositPlayer(player, 25)).thenReturn(failure);
        ClanCommand command = new ClanCommand(plugin);
        for (String action : new String[]{"invest", "withdraw"}) {
            command.onCommand(player, null, "clan", new String[]{action, "25"});
            assertEquals(100, clan.getBalance());
        }
        verify(economy).withdrawPlayer(player, 25);
        verify(economy).depositPlayer(player, 25);
    }
}
