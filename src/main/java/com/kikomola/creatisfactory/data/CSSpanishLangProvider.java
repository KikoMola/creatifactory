package com.kikomola.creatisfactory.data;

import com.kikomola.creatisfactory.Creatisfactory;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** Traducción es_es. Las claves deben coincidir con las de {@link CSLang} y las que Registrate genera en en_us. */
public class CSSpanishLangProvider extends LanguageProvider {
    public CSSpanishLangProvider(PackOutput output) {
        super(output, Creatisfactory.ID, "es_es");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.creatisfactory.main", "Create: Creatisfactory");

        add("item.creatisfactory.unpolished_ball_bearing", "Rodamiento sin pulir");
        add("item.creatisfactory.unpolished_ball_bearing.tooltip.summary",
                "Una pepita de hierro prensada. Líjala para obtener un _Rodamiento de bolas_.");
        add("item.creatisfactory.ball_bearing", "Rodamiento de bolas");
        add("item.creatisfactory.ball_bearing.tooltip.summary",
                "Pieza básica de los _sensores_ y del Astrolabio. Se fabrica _prensando_ una pepita de hierro y _lijando_ el resultado.");

        add("block.creatisfactory.belt_counter", "Contador de cinta");
        add("block.creatisfactory.belt_counter.tooltip.summary",
                "Se coloca sobre una _cinta_, como un túnel, y mide cuántos _items por minuto_ pasan por ella.");
        add("block.creatisfactory.belt_counter.tooltip.condition1", "Con items en la cinta");
        add("block.creatisfactory.belt_counter.tooltip.behaviour1",
                "Muestra el caudal en sus pantallas y con las _gafas de ingeniero_, y emite _redstone_ proporcional a él.");
        add("block.creatisfactory.belt_counter.tooltip.condition2", "Con un Display Link");
        add("block.creatisfactory.belt_counter.tooltip.behaviour2",
                "Envía el caudal a pantallas y _Display Boards_.");

        add("creatisfactory.belt_counter.max_rate", "Caudal para señal máxima (items/min)");
        add("creatisfactory.belt_counter.max_rate.fine", "Hasta 100");
        add("creatisfactory.belt_counter.max_rate.coarse", "Hasta 1000");
        add("creatisfactory.belt_counter.goggles.title", "Contador de cinta:");
        add("creatisfactory.belt_counter.goggles.total", "Caudal: %s items/min");
        add("creatisfactory.belt_counter.goggles.empty", "No pasa nada por la cinta");
        add("creatisfactory.belt_counter.goggles.signal", "Redstone %s/15 (máximo a %s/min)");
        add("creatisfactory.display_source.belt_counter", "Caudal de la cinta");
    }
}
