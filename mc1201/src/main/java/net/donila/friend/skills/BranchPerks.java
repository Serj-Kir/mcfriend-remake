/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.skills;

import net.donila.friend.skills.OpenSkills;

public final class BranchPerks {
    private BranchPerks() {
    }

    public static boolean есть(String ветка, String id) {
        return OpenSkills.открыт(ветка, id);
    }
}

