package com.kikomola.creatisfactory.data;

import com.kikomola.creatisfactory.Creatisfactory;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** Traducción es_es. Las claves deben coincidir con las que Registrate genera en en_us. */
public class CSSpanishLangProvider extends LanguageProvider {
    public CSSpanishLangProvider(PackOutput output) {
        super(output, Creatisfactory.ID, "es_es");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.creatisfactory.main", "Create: Creatisfactory");
    }
}
