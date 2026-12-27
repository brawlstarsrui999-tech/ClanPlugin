package ru.clanplugin.clan;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class ClanTest {
    private final Clan clan = new Clan("id", "Имя", UUID.randomUUID());

    @Test void rejectsInvalidMoney() {
        clan.deposit(250.50);
        for (double invalid : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, -1}) {
            assertFalse(clan.withdraw(invalid));
            assertThrows(IllegalArgumentException.class, () -> clan.deposit(invalid));
        }
        assertFalse(clan.withdraw(251));
        assertTrue(clan.withdraw(0));
        assertTrue(clan.withdraw(.50));
        assertEquals(250, clan.getBalance());
    }

    @Test void removesOfficerAndGlowWhenLeaving() {
        UUID member = UUID.randomUUID();
        clan.addMember(member);
        clan.addOfficer(member);
        clan.setGlowColor(member, Clan.GLOW_NONE);
        clan.setOfficerPerm(Clan.PERM_PVP, true);
        assertTrue(clan.hasOfficerPerm(member, Clan.PERM_PVP));
        clan.removeMember(member);
        assertFalse(clan.hasOfficerPerm(member, Clan.PERM_PVP));
        assertTrue(clan.isGlowEnabled(member));
    }

    @Test void dailyLimitExpires() {
        clan.incrementDailyPurchase("item");
        assertFalse(clan.canPurchaseDaily("item", 1));
        clan.setLastDailyReset(System.currentTimeMillis() - 86_400_001L);
        assertTrue(clan.canPurchaseDaily("item", 1));
    }
}
