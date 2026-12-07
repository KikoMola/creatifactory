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
        // Progresión y Mesa de hitos
        add("block.creatisfactory.milestone_table", "Mesa de hitos");
        add("block.creatisfactory.milestone_table.tooltip.summary", "Acepta las _entregas_ del tier en curso. Al completarlas se desbloquea el _siguiente tier_.");
        add("block.creatisfactory.milestone_table.tooltip.condition1", "Al hacer clic derecho con un item");
        add("block.creatisfactory.milestone_table.tooltip.behaviour1", "Entrega el stack si el tier lo necesita. Con _mayúsculas_ entrega todos los iguales del inventario.");
        add("block.creatisfactory.milestone_table.tooltip.condition2", "Con cintas, embudos o tolvas");
        add("block.creatisfactory.milestone_table.tooltip.behaviour2", "Coge solo lo que le falta al tier.");
        add("creatisfactory.tier.0", "Arranque");
        add("creatisfactory.tier.1", "Mecanización");
        add("creatisfactory.tier.2", "Latón");
        add("creatisfactory.tier.3", "Precisión");
        add("creatisfactory.tier.4", "Industria pesada");
        add("creatisfactory.tier.5", "Automatización");
        add("creatisfactory.tier.6", "Óptica");
        add("creatisfactory.tier.7", "Celeste");
        add("creatisfactory.progress.tier_completed", "Tier completado: %s");
        add("creatisfactory.progress.needs_phase", "Necesita la fase %s del Gran Astrolabio");
        add("creatisfactory.progress.locked", "%s se desbloquea al completar el tier %s");
        add("creatisfactory.progress.all_done", "¡Todos los tiers completados!");
        add("creatisfactory.progress.current", "Tier %s (%s): %s%% entregado, fase del Astrolabio %s");
        add("creatisfactory.milestone.tier_title", "Tier %s: %s");
        add("creatisfactory.milestone.no_tiers", "No hay tiers cargados. Revisa los datapacks.");
        add("creatisfactory.milestone.deliveries", "Entregas");
        add("creatisfactory.milestone.unlocks", "Al completarlo se desbloquea");
        add("creatisfactory.milestone.unlocks_nothing", "Ningún bloque nuevo");
        add("creatisfactory.milestone.last_tier", "Es el último tier.");
        add("creatisfactory.milestone.next", "Siguiente: tier %s, %s");

        // Ponder: Contador de cinta y Mesa de hitos
        add("creatisfactory.ponder.belt_counter.header", "Medir el caudal con el Contador de cinta");
        add("creatisfactory.ponder.belt_counter.text_1", "El Contador de cinta se coloca sobre una cinta plana, como un túnel");
        add("creatisfactory.ponder.belt_counter.text_2", "Cuenta cada item que lo cruza y muestra el caudal en items por minuto, con la media de los últimos 60 segundos");
        add("creatisfactory.ponder.belt_counter.text_3", "Emite una señal de redstone que crece con el caudal");
        add("creatisfactory.ponder.belt_counter.text_4", "El caudal que da la señal máxima se ajusta con el panel de valores de su parte superior");
        add("creatisfactory.ponder.belt_counter.text_5", "Las gafas de ingeniero muestran el caudal de cada item, y los Display Links lo envían a cualquier pantalla");
        add("creatisfactory.ponder.milestone_table.header", "Completar tiers en la Mesa de hitos");
        add("creatisfactory.ponder.milestone_table.text_1", "La Mesa de hitos recibe las entregas del tier en curso. Al completarlas se desbloquea el siguiente");
        add("creatisfactory.ponder.milestone_table.text_2", "Haz clic derecho con los items pedidos para entregarlos");
        add("creatisfactory.ponder.milestone_table.text_3", "Si lo haces agachado, entregas todos los items iguales de tu inventario");
        add("creatisfactory.ponder.milestone_table.text_4", "También se puede alimentar con cintas, embudos y tolvas. Solo coge lo que le falta al tier");
        add("creatisfactory.ponder.milestone_table.text_5", "Con la mano vacía muestra el progreso de todos los tiers, el siguiente y lo que desbloquea");
        add("creatisfactory.ponder.milestone_table.text_6", "Los bloques de un tier aún no desbloqueado no se pueden colocar en survival");

        // @lang-end
    }
}
