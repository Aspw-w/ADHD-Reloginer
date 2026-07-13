package net.aspw.adhd_reloginer.client.integration;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.aspw.adhd_reloginer.client.config.AdhdReloginerConfigScreen;

public final class AdhdReloginerModMenuApi implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return AdhdReloginerConfigScreen::new;
    }
}
