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

        // Monitorización (hito 3)
        add("block.creatisfactory.fluid_meter", "Caudalímetro");
        add("block.creatisfactory.fluid_meter.tooltip.summary", "Un tramo recto de _tubería_ que mide cuánto _fluido por minuto_ pasa por él.");
        add("block.creatisfactory.fluid_meter.tooltip.condition1", "Con una frecuencia");
        add("block.creatisfactory.fluid_meter.tooltip.behaviour1", "Envía su lectura a las _Pantallas de control_ y _Tablillas del ingeniero_ de la misma frecuencia.");
        add("block.creatisfactory.network_monitor", "Monitor de red");
        add("block.creatisfactory.network_monitor.tooltip.summary", "Se coloca en un _eje_ y lee toda la _red cinética_: capacidad, uso y los mayores consumidores.");
        add("block.creatisfactory.network_monitor.tooltip.condition1", "Cuando la red está sobrecargada");
        add("block.creatisfactory.network_monitor.tooltip.behaviour1", "Lanza una _alerta_ en su frecuencia.");
        add("block.creatisfactory.storage_sensor", "Sensor de almacén");
        add("block.creatisfactory.storage_sensor.tooltip.summary", "Pégalo a una _bóveda_, un _depósito_, un cofre o un _Stock Keeper_ para leer cuánto contiene.");
        add("block.creatisfactory.storage_sensor.tooltip.condition1", "Por debajo del umbral o lleno");
        add("block.creatisfactory.storage_sensor.tooltip.behaviour1", "Emite _redstone_ y lanza una _alerta_ en su frecuencia. La ranura de _filtro_ cuenta solo un item.");
        add("block.creatisfactory.control_display", "Pantalla de control");
        add("block.creatisfactory.control_display.tooltip.summary", "Paneles de pared que se unen en una pantalla grande con todos los _sensores_ de sus frecuencias y _10 minutos de histórico_.");
        add("block.creatisfactory.control_display.tooltip.condition1", "Cuando un sensor lanza una alerta");
        add("block.creatisfactory.control_display.tooltip.behaviour1", "Lo marca en _rojo_ y emite una señal de _redstone_.");
        add("item.creatisfactory.engineers_tablet", "Tablilla del ingeniero");
        add("item.creatisfactory.engineers_tablet.tooltip.summary", "Muestra los _sensores_ de una frecuencia estés donde estés.");
        add("item.creatisfactory.engineers_tablet.tooltip.condition1", "Clic derecho en un sensor o pantalla");
        add("item.creatisfactory.engineers_tablet.tooltip.behaviour1", "Copia su _frecuencia_. Clic derecho al aire para ver las lecturas.");
        add("creatisfactory.fluid_meter.goggles.flow", "Caudal: %s mB/min");
        add("creatisfactory.sensor.alert.stopped", "Alerta: el caudal se ha parado");
        add("creatisfactory.sensor.alert.overstressed", "Alerta: la red está sobrecargada");
        add("creatisfactory.sensor.alert.full", "Alerta: el almacén está lleno");
        add("creatisfactory.sensor.alert.low", "Alerta: por debajo del umbral");
        add("creatisfactory.network_monitor.label", "Red cinética");
        add("creatisfactory.network_monitor.usage", "Estrés: %s / %s SU (%s)");
        add("creatisfactory.network_monitor.stored", "Almacenado: %s / %s SU·s");
        add("creatisfactory.network_monitor.top", "Mayores consumidores:");
        add("creatisfactory.storage_sensor.threshold", "Alerta por debajo de (% lleno)");
        add("creatisfactory.storage_sensor.no_target", "No hay nada que leer detrás");
        add("creatisfactory.control_display.empty", "No hay sensores en sus frecuencias");
        add("creatisfactory.control_display.title", "%s sensores");
        add("creatisfactory.tablet.linked", "Tablilla enlazada a esta frecuencia");
        add("creatisfactory.tablet.unlinked", "Clic derecho en un sensor para enlazarla");
        add("creatisfactory.tablet.frequency", "Frecuencia: %s + %s");
        add("creatisfactory.tablet.loading", "Leyendo sensores...");
        add("creatisfactory.tablet.empty", "No hay sensores cargados en esta frecuencia. Haz clic derecho en un sensor para enlazar la tablilla a su frecuencia.");
        add("creatisfactory.display_source.sensor", "Lectura del sensor");

        // Energía (hito 4)
        add("item.creatisfactory.steel_ingot", "Lingote de acero");
        add("item.creatisfactory.incomplete_tempered_spring", "Muelle templado incompleto");
        add("item.creatisfactory.tempered_spring", "Muelle templado");
        add("item.creatisfactory.incomplete_precision_gear", "Engranaje de precisión incompleto");
        add("item.creatisfactory.precision_gear", "Engranaje de precisión");
        add("block.creatisfactory.flywheel", "Volante de inercia");
        add("block.creatisfactory.flywheel.tooltip.summary", "Un _almacén de energía_ pequeño y rápido. Guarda el _estrés_ sobrante de la red y lo devuelve en los picos o cuando se para la fuente.");
        add("block.creatisfactory.flywheel.tooltip.condition1", "Con señal de redstone");
        add("block.creatisfactory.flywheel.tooltip.behaviour1", "Deja de cargar y de descargar.");
        add("block.creatisfactory.spring_battery", "Batería de muelle");
        add("block.creatisfactory.spring_battery.tooltip.summary", "Un _almacén de energía_ grande y lento. _Apila_ hasta 8 para multiplicar su capacidad; la aguja marca la carga.");
        add("block.creatisfactory.spring_battery.tooltip.condition1", "Cuando para el viento");
        add("block.creatisfactory.spring_battery.tooltip.behaviour1", "Mantiene la red girando a su última velocidad hasta que se agota.");
        add("block.creatisfactory.priority_clutch", "Embrague de prioridad");
        add("block.creatisfactory.priority_clutch.tooltip.summary", "Corta su _rama_ cuando la red se _sobrecarga_, para que el resto siga funcionando.");
        add("block.creatisfactory.priority_clutch.tooltip.condition1", "Cuando vuelve a sobrar fuerza");
        add("block.creatisfactory.priority_clutch.tooltip.behaviour1", "Reconecta la rama solo.");
        add("creatisfactory.buffer.stored", "Almacenado: %s / %s SU·s (%s)");
        add("creatisfactory.buffer.charging", "Cargando: %s SU");
        add("creatisfactory.buffer.discharging", "Descargando: %s SU");
        add("creatisfactory.buffer.idle", "En espera");
        add("creatisfactory.priority_clutch.connected", "Rama conectada");
        add("creatisfactory.priority_clutch.disconnected", "Rama cortada: red sobrecargada");
        add("creatisfactory.priority_clutch.branch", "La rama necesita %s SU para reconectarse");

        // Cilindros de memoria (hito 5)
        add("item.creatisfactory.memory_cylinder", "Cilindro de memoria");
        add("item.creatisfactory.memory_cylinder.tooltip.summary", "Las notas de un viejo ingeniero perforadas en latón. Se encuentra en _talleres abandonados_ y _globos sonda caídos_.");
        add("item.creatisfactory.memory_cylinder.tooltip.condition1", "En un Analizador de cilindros");
        add("item.creatisfactory.memory_cylinder.tooltip.behaviour1", "Revela _tres mejoras_ para elegir.");
        add("block.creatisfactory.cylinder_analyzer", "Analizador de cilindros");
        add("block.creatisfactory.cylinder_analyzer.tooltip.summary", "Descifra _Cilindros de memoria_ con la _fuerza rotacional_ de un eje por debajo. Se pausa si falta estrés.");
        add("block.creatisfactory.cylinder_analyzer.tooltip.condition1", "Al terminar el análisis");
        add("block.creatisfactory.cylinder_analyzer.tooltip.behaviour1", "Clic derecho para _elegir una mejora_ para todo el mundo.");
        add("block.creatisfactory.centrifugal_governor", "Regulador centrífugo");
        add("block.creatisfactory.centrifugal_governor.tooltip.summary", "Overclock: el lado _contrario a la fuente_ gira al _doble_, a cambio de _estrés_ extra.");
        add("creatisfactory.analyzer.choose", "Elige una mejora");
        add("creatisfactory.analyzer.ready", "Análisis terminado: clic derecho para elegir");
        add("creatisfactory.analyzer.empty", "Mete un Cilindro de memoria");
        add("creatisfactory.analyzer.paused", "En pausa: necesita giro");
        add("creatisfactory.analyzer.progress", "Analizando: %s");
        add("creatisfactory.analyzer.taken", "Alguien ya eligió esa mejora");
        add("creatisfactory.upgrade.unlocked", "Nueva mejora: %s");
        add("creatisfactory.upgrade.type.recipe", "Receta alternativa");
        add("creatisfactory.upgrade.type.modifier", "Mejora de máquina");
        add("creatisfactory.upgrade.type.item", "Suministros");
        add("creatisfactory.upgrade.alt_ball_bearing", "Atajo del amolador");
        add("creatisfactory.upgrade.alt_ball_bearing.desc", "Fabrica 6 rodamientos con un lingote de hierro y papel de lija.");
        add("creatisfactory.upgrade.alt_steel", "Cementación");
        add("creatisfactory.upgrade.alt_steel.desc", "Fabrica 4 lingotes de acero con 4 de hierro y un bloque de carbón.");
        add("creatisfactory.upgrade.alt_tempered_spring", "Baño de temple");
        add("creatisfactory.upgrade.alt_tempered_spring.desc", "Fabrica 2 muelles templados con 2 lingotes de acero y un cubo de agua.");
        add("creatisfactory.upgrade.alt_precision_gear", "Apuntes de tallado");
        add("creatisfactory.upgrade.alt_precision_gear.desc", "Fabrica un engranaje de precisión con 2 lingotes de acero, un engranaje y un rodamiento.");
        add("creatisfactory.upgrade.reinforced_springs", "Muelles reforzados");
        add("creatisfactory.upgrade.reinforced_springs.desc", "Los volantes y baterías de muelle guardan un 25% más de energía.");
        add("creatisfactory.upgrade.fast_reader", "Lectura rápida");
        add("creatisfactory.upgrade.fast_reader.desc", "Los analizadores de cilindros trabajan un 50% más rápido.");
        add("creatisfactory.upgrade.workshop_cache", "Alijo del taller");
        add("creatisfactory.upgrade.workshop_cache.desc", "16 lingotes de latón y 16 rodamientos, directos a tu inventario.");
        add("creatisfactory.upgrade.engineers_stash", "Reserva del ingeniero");
        add("creatisfactory.upgrade.engineers_stash.desc", "8 mecanismos de precisión y 8 tubos de electrones, directos a tu inventario.");

        // Astrolabio (hito 6)
        add("block.creatisfactory.astrolabe_terminal", "Terminal del Astrolabio");
        add("block.creatisfactory.astrolabe_terminal.tooltip.summary", "El corazón del _Gran Astrolabio_. Entrega aquí cada _fase_ a mano, por cinta, embudo o _paquetes_ de Create; el Astrolabio crece encima.");
        add("block.creatisfactory.astrolabe_terminal.tooltip.condition1", "Clic derecho con la mano vacía");
        add("block.creatisfactory.astrolabe_terminal.tooltip.behaviour1", "Indica lo que le falta a la siguiente fase.");
        add("block.creatisfactory.card_punch", "Perforadora de tarjetas");
        add("block.creatisfactory.card_punch.tooltip.summary", "Perfora _papel_ para hacer _Tarjetas perforadas_ con el giro de un eje por debajo.");
        add("item.creatisfactory.punched_card", "Tarjeta perforada");
        add("item.creatisfactory.optical_glass", "Vidrio óptico");
        add("item.creatisfactory.polished_lens", "Lente pulida");
        add("item.creatisfactory.incomplete_main_lens", "Lente principal incompleta");
        add("item.creatisfactory.main_lens", "Lente principal");
        add("item.creatisfactory.main_lens.tooltip.summary", "La lente del _telescopio_ del Astrolabio. Hace falta para la fase de _Óptica_.");
        add("creatisfactory.card_punch.status", "Papel: %s · Tarjetas: %s");
        add("creatisfactory.astrolabe.built", "Fases construidas: %s");
        add("creatisfactory.astrolabe.phase_title", "Fase %s: %s");
        add("creatisfactory.astrolabe.needs_tier", "Disponible al llegar al tier %s");
        add("creatisfactory.astrolabe.complete", "El Gran Astrolabio está completo");
        add("creatisfactory.astrolabe.phase_completed", "¡El Gran Astrolabio crece! Fase %s completada: %s");
        add("creatisfactory.astrolabe.phase.1", "Cimientos");
        add("creatisfactory.astrolabe.phase.1.desc", "Anillos armilares sobre una base firme. Abre los tiers 3 y 4.");
        add("creatisfactory.astrolabe.phase.2", "Mecanismo");
        add("creatisfactory.astrolabe.phase.2.desc", "Engranajes astronómicos que mueven los anillos. Abre los tiers 5 y 6.");
        add("creatisfactory.astrolabe.phase.3", "Óptica");
        add("creatisfactory.astrolabe.phase.3.desc", "Un telescopio que vigila el cielo. Empiezan las lluvias de meteoritos y se abre el tier 7.");
        add("creatisfactory.astrolabe.phase.4", "Ignición");
        add("creatisfactory.astrolabe.phase.4.desc", "Enciende el Núcleo celeste y termina el Gran Astrolabio.");

        // Meteoritos y final (hito 7)
        add("block.creatisfactory.meteorite_fragment", "Fragmento de meteorito");
        add("block.creatisfactory.meteorite_fragment.tooltip.summary", "Lo deja un _meteorito_ al caer. Pícalo con un _pico de hierro_ o mejor para sacar _Hierro meteórico_.");
        add("block.creatisfactory.meteor_detector", "Detector de meteoritos");
        add("block.creatisfactory.meteor_detector.tooltip.summary", "Vigila el cielo cuando el Astrolabio tiene _telescopio_. Muestra la _cuenta atrás_ y la _distancia_ al próximo impacto.");
        add("block.creatisfactory.meteor_detector.tooltip.condition1", "Mientras se acerca un meteorito");
        add("block.creatisfactory.meteor_detector.tooltip.behaviour1", "Emite _redstone_. Clic derecho para ver las coordenadas exactas.");
        add("item.creatisfactory.meteoric_iron", "Hierro meteórico");
        add("item.creatisfactory.celestial_alloy", "Aleación celeste");
        add("item.creatisfactory.incomplete_celestial_core", "Núcleo celeste incompleto");
        add("item.creatisfactory.celestial_core", "Núcleo celeste");
        add("item.creatisfactory.celestial_core.tooltip.summary", "El corazón de una estrella, forjado a mano. Entrégalo en la _Terminal del Astrolabio_ para encender el Gran Astrolabio.");
        add("entity.creatisfactory.meteor", "Meteorito");
        add("creatisfactory.meteor.warning", "¡El telescopio del Astrolabio ha visto un meteorito que viene hacia aquí!");
        add("creatisfactory.meteor_detector.inactive", "El cielo está en calma. Los meteoritos empiezan tras la fase de Óptica.");
        add("creatisfactory.meteor_detector.quiet", "Ahora mismo no se ve ningún meteorito.");
        add("creatisfactory.meteor_detector.incoming", "Meteorito en camino a %s %s %s (a %s m) dentro de %s");
        add("creatisfactory.ending.title", "El Gran Astrolabio");
        add("creatisfactory.ending.subtitle", "El núcleo está encendido. El cielo responde.");
        add("creatisfactory.ending.creative", "Recetas de tier creativo desbloqueadas: motor, depósito y cajón creativos.");
        add("creatisfactory.credits.0", "Create: Creatisfactory");
        add("creatisfactory.credits.1", "La fábrica zumbó por última vez antes del amanecer.");
        add("creatisfactory.credits.2", "Cintas contadas, muelles tensados, cilindros recordados.");
        add("creatisfactory.credits.3", "Y en lo más alto, el Gran Astrolabio giró sus anillos hacia el cielo.");
        add("creatisfactory.credits.4", "— Diseño y código —");
        add("creatisfactory.credits.5", "Kiko");
        add("creatisfactory.credits.6", "— Hecho sobre —");
        add("creatisfactory.credits.7", "Create, de los Creators of Create");
        add("creatisfactory.credits.8", "NeoForge y Registrate");
        add("creatisfactory.credits.9", "— Gracias a —");
        add("creatisfactory.credits.10", "Todos los que alguna vez construyeron una fábrica solo para verla funcionar.");
        add("creatisfactory.credits.11", "El mundo sigue siendo tuyo. Sigue construyendo.");
        add("creatisfactory.credits.12", "");
        add("creatisfactory.credits.13", "Gracias por jugar.");

        // Ponder (hito 8)
        add("creatisfactory.ponder.astrolabe_terminal.header", "El Gran Astrolabio");
        add("creatisfactory.ponder.astrolabe_terminal.text_1", "Algunos tiers esperan a una fase del Gran Astrolabio. Entrega cada fase en la Terminal del Astrolabio");
        add("creatisfactory.ponder.astrolabe_terminal.text_2", "Acepta items a mano, por cinta, embudo o paquetes de Create; clic derecho para ver lo que falta");
        add("creatisfactory.ponder.astrolabe_terminal.text_3", "Cada fase hace crecer el Astrolabio sobre ella: anillos, engranajes, un telescopio y por último el núcleo encendido");
        add("creatisfactory.ponder.card_punch.header", "Perforar tarjetas");
        add("creatisfactory.ponder.card_punch.text_1", "La Perforadora de tarjetas convierte papel en Tarjetas perforadas con giro desde abajo");
        add("creatisfactory.ponder.card_punch.text_2", "Aliméntala a mano, por cinta o embudo, y saca las tarjetas con un embudo o a mano");
        add("creatisfactory.ponder.centrifugal_governor.header", "Acelerar con un Regulador");
        add("creatisfactory.ponder.centrifugal_governor.text_1", "El Regulador centrífugo duplica la velocidad en el lado opuesto a la fuente");
        add("creatisfactory.ponder.centrifugal_governor.text_2", "Las máquinas tras él van el doble de rápido, pero gastan el doble de estrés, más el del propio regulador");
        add("creatisfactory.ponder.control_display.header", "Montar una Pantalla de control");
        add("creatisfactory.ponder.control_display.text_1", "Los paneles de Pantalla de control mirando al mismo lado se unen en una pantalla grande");
        add("creatisfactory.ponder.control_display.text_2", "Dale una frecuencia a cada panel: la pantalla lista todos sus sensores, con 10 minutos de historial");
        add("creatisfactory.ponder.control_display.text_3", "Cualquier sensor en alerta se pone en rojo y hace que la pantalla emita redstone");
        add("creatisfactory.ponder.cylinder_analyzer.header", "Analizar cilindros de memoria");
        add("creatisfactory.ponder.cylinder_analyzer.text_1", "Los Cilindros de memoria aparecen en talleres abandonados y globos sonda caídos");
        add("creatisfactory.ponder.cylinder_analyzer.text_2", "Mete uno en un Analizador de cilindros con giro desde abajo; sin giro se detiene");
        add("creatisfactory.ponder.cylinder_analyzer.text_3", "Al terminar, haz clic derecho y elige una de tres mejoras para todo el mundo");
        add("creatisfactory.ponder.fluid_meter.header", "Medir el caudal de fluidos");
        add("creatisfactory.ponder.fluid_meter.text_1", "El Medidor de fluidos es un tramo de tubería recto que mide cuánto fluido pasa por minuto");
        add("creatisfactory.ponder.fluid_meter.text_2", "La lectura se ve en ambos lados y, con una frecuencia, llega a Pantallas de control y Tabletas de ingeniero");
        add("creatisfactory.ponder.fluid_meter.text_3", "Si el caudal se corta después de haber circulado, da una alerta");
        add("creatisfactory.ponder.flywheel.header", "Guardar energía en un Volante");
        add("creatisfactory.ponder.flywheel.text_1", "El Volante de inercia se carga con el estrés sobrante mientras la red lo tiene");
        add("creatisfactory.ponder.flywheel.text_2", "Si la fuente se para o la red se sobrecarga, pasa a ser un generador a la última velocidad que vio");
        add("creatisfactory.ponder.flywheel.text_3", "Una señal de redstone le impide cargar o descargar");
        add("creatisfactory.ponder.meteor_detector.header", "Seguir meteoritos");
        add("creatisfactory.ponder.meteor_detector.text_1", "En cuanto el Astrolabio tiene telescopio, empiezan a caer meteoritos cerca de los jugadores");
        add("creatisfactory.ponder.meteor_detector.text_2", "El Detector de meteoritos muestra la cuenta atrás y la distancia, y emite redstone mientras uno se acerca");
        add("creatisfactory.ponder.meteor_detector.text_3", "Clic derecho para ver el punto exacto. Pica los fragmentos del cráter para sacar Hierro meteórico");
        add("creatisfactory.ponder.network_monitor.header", "Vigilar una red cinética");
        add("creatisfactory.ponder.network_monitor.text_1", "Colocado en un eje, el Monitor de red lee toda la red cinética a la que pertenece");
        add("creatisfactory.ponder.network_monitor.text_2", "Con gafas se ve la capacidad, el uso, la energía guardada y los cinco mayores consumidores");
        add("creatisfactory.ponder.network_monitor.text_3", "Cuando la red se sobrecarga, da una alerta en su frecuencia");
        add("creatisfactory.ponder.priority_clutch.header", "Dar prioridad a ramas");
        add("creatisfactory.ponder.priority_clutch.text_1", "El Embrague de prioridad vigila la red del lado por el que llega la energía");
        add("creatisfactory.ponder.priority_clutch.text_2", "Si sigue sobrecargada durante un segundo, el embrague corta el otro lado");
        add("creatisfactory.ponder.priority_clutch.text_3", "Se vuelve a conectar solo cuando sobra estrés suficiente para esa rama");
        add("creatisfactory.ponder.spring_battery.header", "Apilar Baterías de muelle");
        add("creatisfactory.ponder.spring_battery.text_1", "Las Baterías de muelle se apilan hasta 8 de alto y funcionan como una batería grande y lenta");
        add("creatisfactory.ponder.spring_battery.text_2", "La aguja de cada lado muestra la carga de toda la columna");
        add("creatisfactory.ponder.spring_battery.text_3", "Perfectas para que las redes de molinos sigan funcionando cuando para el viento");
        add("creatisfactory.ponder.storage_sensor.header", "Leer almacenes");
        add("creatisfactory.ponder.storage_sensor.text_1", "Pon un Sensor de almacén en un cofre, bóveda, depósito o Stock Keeper");
        add("creatisfactory.ponder.storage_sensor.text_2", "La ranura de filtro cuenta un solo item; el panel de valores fija el umbral de alerta en porcentaje");
        add("creatisfactory.ponder.storage_sensor.text_3", "Por debajo del umbral, o al llenarse, emite redstone y da una alerta");

        // Logística de cintas
        add("block.creatisfactory.proportional_splitter", "Divisor proporcional");
        add("block.creatisfactory.proportional_splitter.tooltip.summary", "Reparte lo que entra por _detrás_ entre su _izquierda_, _frente_ y _derecha_ en una proporción exacta, item a item.");
        add("block.creatisfactory.proportional_splitter.tooltip.condition1", "Pesos en la tapa");
        add("block.creatisfactory.proportional_splitter.tooltip.behaviour1", "Cada salida recibe su parte: 1:2:3 manda exactamente 1, 2 y 3 de cada 6 items. Con _0_ la salida se apaga.");
        add("block.creatisfactory.proportional_splitter.tooltip.condition2", "Si falta una salida o se atasca");
        add("block.creatisfactory.proportional_splitter.tooltip.behaviour2", "Se salta, y las demás mantienen su proporción.");
        add("block.creatisfactory.priority_merger", "Fusionador con prioridad");
        add("block.creatisfactory.priority_merger.tooltip.summary", "Junta hasta tres líneas. Lo que entra por _detrás_ sale siempre primero; lo de los _lados_ solo pasa cuando detrás no hay nada esperando.");
        add("block.creatisfactory.priority_merger.tooltip.condition1", "Cuando la salida es el cuello de botella");
        add("block.creatisfactory.priority_merger.tooltip.behaviour1", "La entrada principal se lleva todo el hueco que necesite y las de los lados rellenan el resto.");
        add("creatisfactory.splitter.left", "Izquierda");
        add("creatisfactory.splitter.front", "Frente");
        add("creatisfactory.splitter.right", "Derecha");
        add("creatisfactory.splitter.weight.left", "Peso de la salida izquierda");
        add("creatisfactory.splitter.weight.front", "Peso de la salida frontal");
        add("creatisfactory.splitter.weight.right", "Peso de la salida derecha");
        add("creatisfactory.merger.primary", "Principal (detrás)");
        add("creatisfactory.merger.secondary", "Secundaria (lados)");
        add("creatisfactory.merger.empty", "vacía");
        add("creatisfactory.merger.sent", "%s items enviados");
        add("creatisfactory.ponder.proportional_splitter.header", "Repartir en proporción");
        add("creatisfactory.ponder.proportional_splitter.text_1", "El Divisor proporcional recibe items por detrás y los reparte entre izquierda, frente y derecha");
        add("creatisfactory.ponder.proportional_splitter.text_2", "Las tres casillas de la tapa son los pesos de cada salida: con 1, 2 y 3 salen exactamente 1, 2 y 3 de cada 6 items");
        add("creatisfactory.ponder.proportional_splitter.text_3", "Una salida con peso 0, sin nada delante o atascada se salta; las demás mantienen su proporción");
        add("creatisfactory.ponder.priority_merger.header", "Juntar líneas con prioridad");
        add("creatisfactory.ponder.priority_merger.text_1", "El Fusionador con prioridad junta lo que llega por detrás y por los lados en una sola salida, por delante");
        add("creatisfactory.ponder.priority_merger.text_2", "Lo de detrás sale siempre primero; lo de los lados solo pasa cuando detrás no hay nada esperando");
        add("creatisfactory.ponder.priority_merger.text_3", "Úsalo para gastar primero subproductos o sobrantes y completar con material nuevo solo lo que falte");

        // Engranajes del Astrolabio
        add("item.creatisfactory.incomplete_large_steel_cogwheel", "Engranaje grande de acero incompleto");
        add("item.creatisfactory.large_steel_cogwheel", "Engranaje grande de acero");
        add("item.creatisfactory.large_steel_cogwheel.tooltip.summary", "Un Engranaje grande forrado de _acero_. Uno de los tres engranajes del _Gran Astrolabio_ (fase 2).");
        add("item.creatisfactory.incomplete_large_brass_cogwheel", "Engranaje grande de latón incompleto");
        add("item.creatisfactory.large_brass_cogwheel", "Engranaje grande de latón");
        add("item.creatisfactory.large_brass_cogwheel.tooltip.summary", "Un Engranaje grande forrado de _latón_ con eje de _oro_. Uno de los tres engranajes del _Gran Astrolabio_ (fase 2).");

        // @lang-end
    }
}
