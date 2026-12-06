# Create: Creatisfactory

Addon para [Create](https://www.curseforge.com/minecraft/mc-mods/create) que da a tu fábrica objetivos: produces materiales, los entregas a un proyecto central (el **Gran Astrolabio**) y desbloqueas el siguiente tier. Todo se mide en tiempo real con sensores y una sala de control.

- Documento de diseño: https://claude.ai/artifact/XnkACoiA7Qk6Us4DTeHvWj
- Página del concepto: https://claude.ai/artifact/UAw2i1VaA7tezzWFyW2EUP

---

## Versiones objetivo

| Componente | Versión |
| --- | --- |
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.x |
| Create | 6.0.10 (dependencia obligatoria) |
| Java | 21 |
| Build | Gradle + ModDevGradle |

## Principios del desarrollo

1. **Cada versión se puede jugar.** No se cierra un hito con contenido a medias: lo que entra, funciona en survival de principio a fin.
2. **Data-driven desde el día 1.** Tiers, entregas, recetas alternativas y capacidades van en JSON de datapack, nunca hardcodeados.
3. **Reutilizar Create.** Carcasas, ejes y engranajes se referencian desde Create (`create:block/...`) y se usan sus partial models para las piezas que giran.
4. **Estrés, no electricidad.** Toda la energía del addon es SU de Create.

---

## Fase A: MVP

> Objetivo: un jugador en survival completa los tiers 0, 1 y 2 entregando items en la Mesa de hitos, y puede ver cuántos items por minuto pasan por una cinta.

### Hito 0 · Proyecto base (v0.0)

- [x] Proyecto NeoForge 1.21.1 con ModDevGradle y mod id `creatisfactory`.
- [x] Create 6.0.10 como dependencia en `build.gradle` y en `neoforge.mods.toml`.
- [x] Registro con Registrate (el mismo sistema que usa Create) y una pestaña de creativo propia.
- [x] Datagen funcionando: modelos, blockstates, lang `en_us` y `es_es`, recetas y loot tables.
- [x] CI en GitHub Actions que compila y adjunta el `.jar` en cada push.

**Hecho cuando:** el mod arranca junto a Create en un mundo nuevo, sin errores en el log, y aparece su pestaña de creativo vacía.

### Hito 1 · Contador de cinta (v0.1-alpha)

El primer bloque de verdad. Es pequeño, pero valida la integración con las cintas, el render y los Display Links.

- [x] Bloque **Contador de cinta** que se coloca sobre una cinta, como un túnel.
- [x] Cuenta items por tipo en una ventana deslizante de 60 s y calcula items/min.
- [x] Muestra el valor en su cara frontal (renderer con texto) y al mirarlo con las gafas de ingeniero.
- [x] Emite redstone proporcional al caudal (0–15) con un máximo configurable.
- [x] Fuente para los **Display Links** de Create.
- [x] Item **Rodamiento de bolas** con receta de prensado y lijado de Create (datagen): pepita de hierro → prensa → *Rodamiento sin pulir* → lija.
- [x] Modelo en Blockbench reutilizando texturas de andesita de Create.

Prueba automática: `./gradlew runGameTestServer` monta una cinta con motor creativo, mete 120 items/min y comprueba caudal y redstone.

**Hecho cuando:** pones el contador en una cinta con 120 items/min y muestra 120 ± 2 en el bloque, en las gafas y en un Display Board.

### Hito 2 · Hitos y tiers 0–2 (v0.1)

- [ ] Formato JSON de tier en `data/<namespace>/creatisfactory/tiers/*.json`: número, nombre, entregas (item + cantidad) y contenido desbloqueado.
- [ ] Carga con un reload listener, para que un datapack pueda reequilibrar sin tocar código.
- [ ] Progreso guardado por mundo con `SavedData`: tier actual y cantidades entregadas.
- [ ] Bloque **Mesa de hitos** que acepta items por mano, embudo y cinta y muestra una barra de progreso por entrega.
- [ ] Bloqueo de contenido: los bloques del addon de un tier no desbloqueado no se pueden colocar (mensaje en la action bar).
- [ ] Tiers 0, 1 y 2 definidos con las entregas del documento de diseño.
- [ ] Pantalla (GUI) de la Mesa de hitos con el tier actual, el siguiente y lo que desbloquea.
- [ ] Sincronización servidor → cliente con payloads de red.
- [ ] Una escena de Ponder para el Contador de cinta y otra para la Mesa de hitos.

**Hecho cuando:** en survival y en un servidor con dos jugadores se completan los tiers 0–2, el progreso sobrevive a reiniciar el servidor y un datapack de prueba cambia las cantidades sin recompilar.

---

## Fase B: Contenido

> Objetivo: la fábrica se mide, se alimenta y se mejora. Se juega hasta el tier 4 con monitorización, baterías y cilindros de memoria.

### Hito 3 · Monitorización (v0.2)

- [ ] **Caudalímetro** para tuberías (mB/min).
- [ ] **Monitor de red** acoplado a un eje: capacidad, uso, porcentaje y los cinco mayores consumidores de la red cinética.
- [ ] **Sensor de almacén** para bóvedas, depósitos y Stock Keeper, con umbral de alerta.
- [ ] Sistema de frecuencias con dos items, como los Redstone Links, para enlazar sensores con pantallas.
- [ ] **Pantalla de control** multibloque: gráficas de items/min, niveles de almacén, histórico de 10 minutos y alertas.
- [ ] **Tablilla del ingeniero**: item de mano con los datos de los sensores enlazados.
- [ ] Ponder de cada bloque nuevo.

**Hecho cuando:** una fábrica de prueba con tres líneas muestra en la pantalla sus caudales, el estrés de la red y una alerta cuando se corta el suministro de una línea.

### Hito 4 · Energía y tiers 3–4 (v0.3)

- [ ] Items **Muelle templado**, **Acero** (con la etiqueta `c:ingots/steel`) y **Engranaje de precisión**, con recetas de Create.
- [ ] **Volante de inercia**: buffer rápido que se carga con el estrés sobrante y lo devuelve en picos.
- [ ] **Batería de muelle**: multibloque apilable, carga lenta y mucha capacidad, con aguja de carga en el modelo.
- [ ] **Embrague de prioridad**: desconecta su rama cuando la red se sobrecarga y la reconecta cuando vuelve a sobrar.
- [ ] Las baterías aparecen en el Monitor de red y como fuente de Display Link.
- [ ] Tiers 3 y 4 en JSON, de momento sin la fase 1 del Astrolabio entre medias (se añade en el hito 6).
- [ ] Pruebas de estrés con redes grandes: el cálculo de baterías no debe notarse en los TPS.

**Hecho cuando:** una red con molinos sigue funcionando cuando el viento para, gracias a la batería, y al sobrecargarla solo se detiene la rama del embrague.

### Hito 5 · Exploración y cilindros de memoria (v0.4)

- [ ] Item **Cilindro de memoria**.
- [ ] Estructuras **Taller abandonado** y **Globo sonda caído** por jigsaw/datapack, con loot tables.
- [ ] **Analizador de cilindros**: consume estrés durante el análisis y se pausa si falta.
- [ ] GUI de elección entre 3 opciones al azar; la elegida se guarda en el progreso del mundo.
- [ ] Pool de mejoras en JSON: recetas alternativas, mejoras de máquina y cosméticos.
- [ ] Primeras recetas alternativas, desbloqueadas por progreso.
- [ ] **Regulador centrífugo**: mejora de overclock que acelera una máquina y multiplica su consumo de estrés.

**Hecho cuando:** encuentras un cilindro explorando, lo analizas con la red cargada y la receta alternativa elegida aparece en JEI/EMI y funciona.

---

## Fase C: Final

> Objetivo: el Gran Astrolabio da a la partida un principio y un final. Versión 1.0 publicada.

### Hito 6 · Terminal y Astrolabio, fases 1–2 (v0.5)

- [ ] **Terminal del Astrolabio**: recibe entregas por cinta, embudo y paquetes de Create 6.
- [ ] Multibloque del Astrolabio que se amplía solo al completar cada fase.
- [ ] Fase 1 (Cimientos, anillos armilares) y fase 2 (Mecanismo, engranajes astronómicos), con animación de anillos y engranajes que giran.
- [ ] Las fases bloquean el paso entre etapas: la fase 1 abre los tiers 3–4 y la fase 2 los tiers 5–6.
- [ ] Contenido de los tiers 5 y 6: **Tarjeta perforada**, **Perforadora de tarjetas**, **Vidrio óptico**, **Lente pulida** y **Lente principal**.

**Hecho cuando:** se juega del tier 0 al 6 con las dos primeras fases construidas y el multibloque crece en el mundo.

### Hito 7 · Meteoritos y endgame (v0.6)

- [ ] Fase 3 (Óptica): telescopio en el Astrolabio y activación de las lluvias de meteoritos.
- [ ] Evento de meteoritos: caída visible, cráter pequeño y fragmentos minables.
- [ ] **Detector de meteoritos**: avisa y marca dónde caerá el siguiente.
- [ ] **Hierro meteórico**, **Aleación celeste** y **Núcleo celeste**; tier 7.
- [ ] Fase 4 (Ignición): núcleo encendido, haz de luz al cielo, cinemática corta y créditos.
- [ ] Recetas de tier creativo desbloqueadas tras el final.

**Hecho cuando:** una partida completa en survival llega a los créditos sin comandos.

### Hito 8 · Pulido y lanzamiento (v1.0)

- [ ] Balance de todas las entregas con una partida completa de prueba (objetivo orientativo: entre 15 y 30 horas).
- [ ] Ponder de todos los bloques y traducciones completas en inglés y español.
- [ ] Archivo de configuración: cantidades globales, progreso por mundo o por equipo, meteoritos sí/no.
- [ ] Compatibilidad: JEI/EMI, otros mods con acero, Create Crafts & Additions (estudiar conversión SU ↔ FE).
- [ ] Texturas definitivas, logo con fondo transparente e icono cuadrado.
- [ ] Páginas en CurseForge y Modrinth, changelog y licencia.

**Hecho cuando:** el `.jar` está publicado y un modpack de prueba con otros addons de Create arranca sin conflictos.

---

## Resumen

| Fase | Versión | Hito | Jugable hasta |
| --- | --- | --- | --- |
| A · MVP | v0.0 | Proyecto base | — |
| A · MVP | v0.1-alpha | Contador de cinta | — |
| A · MVP | v0.1 | Hitos y tiers 0–2 | Tier 2 |
| B · Contenido | v0.2 | Monitorización | Tier 2 |
| B · Contenido | v0.3 | Energía y tiers 3–4 | Tier 4 |
| B · Contenido | v0.4 | Cilindros de memoria | Tier 4 |
| C · Final | v0.5 | Astrolabio, fases 1–2 | Tier 6 |
| C · Final | v0.6 | Meteoritos y endgame | Final |
| C · Final | v1.0 | Pulido y lanzamiento | Final |

## Fuera de alcance

- Nodos de recursos infinitos: las granjas de Create ya cubren cada recurso.
- Un sistema eléctrico propio.
- Versiones de Minecraft distintas de 1.21.1 hasta que Create publique oficialmente para una más reciente.