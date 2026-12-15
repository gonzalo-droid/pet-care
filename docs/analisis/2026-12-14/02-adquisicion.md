# BestID: estrategia de adquisición de los primeros usuarios (Perú)

Fecha: 2026-12-14. Investigación web; lo que no pude confirmar va marcado **[sin verificar]**. Las cifras de costo y esfuerzo de la sección 2 son estimaciones mías (no de una fuente) y se validan en la práctica.

## 1. Contexto con fuente

| Dato | Valor | Fuente |
|---|---|---|
| Hogares peruanos con al menos una mascota | 64 % (rural 72,7 %, urbano 61,8 %, Lima Metropolitana 59,6 %) | INEI, *Tenencia y crianza de mascotas 2025* (ENAHO), vía [Andina](https://andina.pe/agencia/noticia-inei-perros-y-gatos-son-las-mascotas-preferidas-los-peruanos-1090863.aspx) |
| Hogares con perro / con gato | 52,2 % / 33 % (22,1 % tiene ambos, según [El Popular](https://elpopular.pe/actualidad/2026/09/17/mas-mascotas-y-menos-ninos-inei-revela-como-estan-cambiando-los-hogares-peruanos-cifras-sorprenden-744175)) | Andina (INEI) |
| Mascotas en total | 17,26 millones (todas las especies; 2,5 por hogar) | INEI vía [Diario Correo](https://diariocorreo.pe/miscelanea/mascotas-en-peru-ubicacion-y-atencion-veterinaria-son-nuevas-prioridades-de-las-familias-noticia/) y Andina |
| Referencia anterior (Ipsos) | ~58 % de hogares, 88 % de ellos con perro; cifra antigua, sobre todo Lima | [Ipsos Perú](https://www.ipsos.com/es-pe/entre-patas) |
| Gasto del hogar | 5,2 % del presupuesto familiar y S/ 51,2 mensuales per cápita **[cifra citada de segunda mano; sin verificar]** | Resumen de búsqueda sobre INEI/ENAHO; no abrí el informe |
| Alimento anual por hogar | S/ 255 (perro) y S/ 155 (gato) | Kantar vía [Infobae](https://www.infobae.com/peru/2025/04/06/los-peruanos-gastan-mas-en-perros-o-en-gatos-diferencia-es-de-s-100-en-promedio/) |
| Mercado pet care | US$ 456 M (2023) y US$ 680 M proyectado a 2028 (Euromonitor); otra estimación ~US$ 800 M, ~25 % servicios veterinarios. Los perímetros difieren: no sumar | [Forbes Perú](https://forbes.pe/negocios/2024-04-29/el-mercado-de-mascotas-en-peru-facturaria-us680-millones-hacia-el-2028-estas-son-las-razones-de-su-continuo-crecimiento/), [Infomercado](https://infomercado.pe/el-70-de-hogares-peruanos-tienen-mascotas-y-mercado-pet-care-mueve-mas-de-us800-millones-al-ano/) |
| Campaña antirrábica VanCan | Anual, gratuita, masiva. 2024: meta >3 millones de perros y 3,5 M de dosis. 2026: 22 y 23 de agosto, 26 549 brigadistas y supervisores | [Minsa](https://www.gob.pe/institucion/minsa/noticias/1432712-van-can-2026-por-un-peru-sin-rabia-vacuna-a-tu-perro) (la página no cargó para mí; datos del resumen de búsqueda **[sin verificar en la fuente]**) |
| Meta nacional VanCan 2025 | No la encontré **[sin verificar]** | |
| Redes en Perú | Facebook 86,2 %, Instagram 67,7 %, WhatsApp 42,6 % **[medida poco clara, sin verificar]**; TikTok crece rápido | [wmtips](https://www.wmtips.com/technologies/social-media/country/pe/), [DataReportal 2026](https://datareportal.com/reports/digital-2026-peru) (no pude leer el detalle) |
| Costo por instalación (CPI) en Perú | **No hay dato público para Perú.** Referencias globales antiguas: Android ~US$ 1,20 e iOS ~US$ 3,60 (AppsFlyer); LatAm más barato (Brasil: Android ~0,44 y iOS ~0,86). Úsalo solo como orden de magnitud | [Business of Apps](https://www.businessofapps.com/news/much-cost-get-app-install/), [glosario de AppsFlyer](https://appsflyer.com/glossary/cost-per-install) |

Lectura rápida: el mercado existe (unos 3 de cada 5 hogares tienen mascota y la mitad tiene perro), pero esas cifras son hogares, no usuarios de app. La app solo sirve a quien tiene smartphone y una cartilla que cuidar. El gasto es sobre todo alimento; ahí no hay evidencia de que el dueño pague por una app, y eso condiciona el plan de pago.

**Restricción crítica de Google Play (verificada):** una cuenta personal creada después del 13-nov-2023 necesita una prueba cerrada con al menos 12 testers inscritos de forma continua durante 14 días antes de pedir producción ([Google Play Help](https://support.google.com/googleplay/android-developer/answer/14151465)). Las cuentas de organización no la tienen, según blogs (secundario). **La beta de 10 dueños no alcanza**: apunta a 20 a 25 testers en Android para tener margen de bajas.

## 2. Canales (estimaciones propias, a validar)

Costo en soles (S/); esfuerzo en horas por semana.

| Canal | Cómo, concreto | Costo | Esfuerzo | Velocidad | Riesgo |
|---|---|---|---|---|---|
| **Veterinarias** (el canal principal) | Visitar 10 a 15 clínicas de barrios cercanos. Llevar el PDF de ficha de ejemplo y un flyer o sticker con QR. Pedir que lo dejen en el mostrador y que lo mencionen al vacunar. Ofrecer a cambio la ficha que el dueño les manda por WhatsApp (les ahorra pedir datos). Seguimiento por WhatsApp a la semana | S/ 100 a 250 en flyers y stickers (impresión) | 4 a 6 | 2 a 4 semanas. Pocos usuarios por clínica, pero alta calidad | Rechazo o indiferencia. Dependes de que el vete lo recomiende. No prometer integración ni nada que la app no hace |
| **Tiendas de mascotas y peluquerías** | Igual que arriba: flyer en mostrador, QR en el espejo de espera. Peluquería: el dueño espera con el celular en la mano | S/ 50 a 100 | 2 a 3 | 2 a 4 semanas | Bajo. Poca conversión por contacto |
| **Grupos de Facebook** (mascotas, adopción, perdidos, por distrito) | Unirse, aportar valor 2 semanas (calendario de vacunas por edad, cómo leer una cartilla) y luego publicar el caso de uso. Respetar las reglas de cada grupo; preguntar al admin antes de enlazar | S/ 0 | 3 a 4 | 1 a 2 semanas | Baneo por autopromoción, rechazo de moderadores. Publicar sin spam. Facebook es la red más usada del país **[sin verificar]** |
| **TikTok e Instagram** (Nekodojo + cuenta de BestID) | 3 reels/semana: "¿cuándo toca la vacuna de tu cachorro?", "cómo leer la cartilla", "ficha para el vete en 10 s". Gancho en 2 s, enlace en bio. Reusar el flujo de reels que ya tienes | S/ 0 (tu tiempo) | 4 a 5 | 4 a 8 semanas para ver tracción; es acumulativo | Resultados muy variables, sin garantía. No inventar datos médicos: citar fuentes y no dar consejos clínicos |
| **Albergues y campañas** (municipalidades, VanCan) | Contactar 3 a 5 albergues con una oferta útil: cargar su historial de vacunas gratis. Para VanCan, **solo presencia o difusión ligera**; es una jornada de agosto 2026 ya pasada, la próxima es aprox. agosto 2027. Antes, contactar la DIRESA o municipalidad de tu distrito | S/ 0 a 100 | 2 a 3 | 1 a 3 meses; los albergues dan usuarios con muchas mascotas, pero no son su público principal | Los albergues tienen pocos recursos y rotación. Las municipalidades son lentas |
| **ASO en Google Play y App Store (es-PE)** | Título y subtítulo con "cartilla de vacunación mascotas", palabras clave en español; capturas con el flujo (el skill `store-screenshots`); descripción con "sin cuenta, funciona sin internet"; pedir reseñas dentro de la app tras una acción exitosa (ver sección 4) | S/ 0 | 3 a 4 al inicio, luego 1 | Lento: el volumen orgánico es bajo hasta tener reseñas | Poco volumen al inicio. Si hay conversión baja, revisar capturas |
| **Referidos dentro de la app** | Botón "Compartir BestID" en la ficha PDF (pie con enlace corto) y en el aviso de la próxima vacuna. Sin cuentas: no hay códigos; basta un enlace de tienda | S/ 0 (desarrollo pequeño) | 2 (una vez) | Depende de la base; el PDF por WhatsApp es el vector viral natural, porque llega a la veterinaria y a la familia | Bajo. Cuidar que el pie del PDF no moleste ni al dueño ni al vete |
| **Anuncios pagados** (Meta, Google App Campaigns) | Solo después de la retención de la fase 2. Prueba con S/ 300 a 500 y audiencia de Lima, dueños de perro, 25 a 45 años, creativo con la ficha PDF | S/ 300 a 500 de prueba. CPI **desconocido para Perú** (ver sección 1) | 2 | Rápido, pero compra instalaciones, no hábito | Quemar presupuesto antes de tener retención. Pagado sin sistema de atribución (sin cuenta ni SDK) mide poco |
| **Nekodojo y red personal** | Publicar en nekodojo.app y en sus redes. Pedir a amigos con mascota y a la familia que prueben (son los primeros 20 testers) | S/ 0 | 1 a 2 | Inmediato | Sesgo: amigos no son el mercado |

Prioridad: veterinarias y tiendas (confianza local) + grupos de Facebook + contenido propio. Pagado y VanCan se dejan para después. Con una sola persona, 3 canales a la vez es el máximo.

## 3. Plan de 90 días (un desarrollador)

Supuesto: la beta con carga a mano (0.6.0) ya está en TestFlight; el lanzamiento público espera la lectura con foto (D60 en `docs/DECISIONS.md`). Si la lectura con foto se atrasa, las fases 1 y 2 siguen igual y el lanzamiento se mueve.

**Fase 1: beta cerrada (semanas 1 a 4). Meta: 20 testers activos, 12 o más con 14 días continuos en Android.**
- S1: reclutar 20 a 25 testers (amigos, familia, Nekodojo, 1 grupo de Facebook). Diseñar flyer, QR y ficha PDF de ejemplo. Medir: testers inscritos.
- S2: prueba cerrada Android activa. Entrevista corta (10 min) a 5 testers por WhatsApp. Visitar 3 veterinarias de tu zona.
- S3: corregir los 3 problemas más repetidos. Empezar contenido (1 reel por semana). Medir: ¿cuántos agregaron mascota y ≥1 vacuna?
- S4: cumplir los 14 días continuos; pedir producción en Play si se cumple. Metas: ≥ 70 % de testers con ≥1 mascota guardada; ≥ 40 % activos en la semana 4; 5 reseñas o testimonios escritos (para la ficha de la tienda, con permiso).

**Fase 2: preparación y lanzamiento suave (semanas 5 a 8). Meta: 100 instalaciones acumuladas.**
- S5: ASO completo (palabras clave, capturas, descripción) y ficha en ambas tiendas. Referido en el PDF.
- S6: 10 veterinarias y 5 tiendas/peluquerías con flyer. 3 grupos de Facebook con aporte útil.
- S7: lanzamiento suave (sin pagado): publicar en redes de Nekodojo y BestID, grupos y tu lista de testers. 3 reels por semana.
- S8: revisar. Metas: 100 instalaciones; retención día 7 ≥ 25 % y día 30 ≥ 15 % (referencia mía, **[sin verificar]**: ajustar con tus datos); calificación ≥ 4,5 con ≥ 10 reseñas.

**Fase 3: crecimiento (semanas 9 a 13). Meta: 300 instalaciones acumuladas.**
- S9: añadir la lectura con foto si está lista (el diferenciador): reel de demo y relanzamiento en grupos.
- S10: contactar 3 a 5 albergues y la DIRESA o municipalidad para la próxima campaña de VanCan.
- S11: prueba pagada pequeña (S/ 300 a 500) **solo si** la retención día 7 supera 25 %. Medir CPI real por país y plataforma desde la consola del anunciante.
- S12: repetir lo que funcionó; cortar lo que no (un canal que no dio ≥ 10 instalaciones en 4 semanas se deja).
- S13: balance. Decidir plan de pago (D63) con evidencia: ¿cuántos activos mensuales, qué piden? Metas: 300 instalaciones, ≥ 15 reseñas, ≥ 100 usuarios activos al mes.

Las metas son puntos de partida míos, no benchmarks verificados: reajústalas tras la fase 1.

## 4. Métricas mínimas sin datos personales

Coherente con D5 y D40 (`docs/DECISIONS.md`): sin analítica de terceros por defecto, sin cuenta, nada de nombres ni fotos en logs.

**Sin código nuevo (consolas de las tiendas):** instalaciones, desinstalaciones, calificación y reseñas, retención y fuentes de tráfico (Google Play Console y App Store Connect). Es agregado y anónimo.

**Manual durante la beta (`docs/BETA.md`):** encuesta de 5 preguntas por WhatsApp (¿guardaste una mascota?, ¿te llegó el aviso?, ¿mandaste la ficha?, ¿qué falló?, ¿la recomendarías?).

**Si decides agregar analítica propia** (decisión tuya; D40 sugiere PostHog con ID aleatorio): solo eventos contadores, sin texto libre ni IDs de mascota ni datos de contacto:

| Evento | Para qué |
|---|---|
| `app_open` (día) | Retención D1/D7/D30 con ID aleatorio local |
| `pet_created`, `vaccine_saved` | Activación: ¿llegó a su primer valor? |
| `reminder_scheduled`, `reminder_opened` | ¿El aviso funciona y se usa? |
| `pdf_generated`, `pdf_shared` | Mide el vector viral (WhatsApp) |
| `card_scan_started/confirmed/discarded` | Calidad de la lectura con foto, sin guardar la imagen |
| `review_prompt_shown` | Momento de pedir reseña (tras `pdf_shared`, nunca al abrir) |

Reglas: sin identificadores de dispositivo publicitario, sin IP guardada si el proveedor lo permite, aviso en la política de privacidad y en la ficha de tienda (el formulario de seguridad de datos de Google Play y la etiqueta de privacidad de App Store deben coincidir).

Atribución de canal sin SDK: enlaces distintos por canal (Play: parámetro `referrer` en el enlace de la tienda; App Store: tokens de campaña o páginas de producto personalizadas). Esto es una función estándar de las tiendas, **no la verifiqué en esta investigación**.

## 5. Riesgos del plan

1. La beta de 10 no cumple la regla de Play (12 testers × 14 días): reclutar 20 a 25 o usar una cuenta de organización.
2. Sin lectura con foto, el diferenciador no existe aún: el mensaje inicial es "avisos sin internet y ficha por WhatsApp".
3. Si las veterinarias no lo recomiendan, el canal principal cae: probar con 10 clínicas antes de imprimir más.
4. Disposición a pagar sin evidencia: el gasto del hogar es sobre todo alimento (Kantar); validar antes de D63.
5. Cifras de mercado y de redes tienen perímetros distintos; no las uses en la ficha de tienda sin citar la fuente.

## Fuentes consultadas

- INEI vía Andina: https://andina.pe/agencia/noticia-inei-perros-y-gatos-son-las-mascotas-preferidas-los-peruanos-1090863.aspx
- Diario Correo (17,26 M): https://diariocorreo.pe/miscelanea/mascotas-en-peru-ubicacion-y-atencion-veterinaria-son-nuevas-prioridades-de-las-familias-noticia/
- El Popular: https://elpopular.pe/actualidad/2026/09/17/mas-mascotas-y-menos-ninos-inei-revela-como-estan-cambiando-los-hogares-peruanos-cifras-sorprenden-744175
- Ipsos: https://www.ipsos.com/es-pe/entre-patas
- Infobae (Kantar): https://www.infobae.com/peru/2025/04/06/los-peruanos-gastan-mas-en-perros-o-en-gatos-diferencia-es-de-s-100-en-promedio/
- Forbes Perú (Euromonitor): https://forbes.pe/negocios/2024-04-29/el-mercado-de-mascotas-en-peru-facturaria-us680-millones-hacia-el-2028-estas-son-las-razones-de-su-continuo-crecimiento/
- Infomercado: https://infomercado.pe/el-70-de-hogares-peruanos-tienen-mascotas-y-mercado-pet-care-mueve-mas-de-us800-millones-al-ano/
- Minsa VanCan 2026: https://www.gob.pe/institucion/minsa/noticias/1432712-van-can-2026-por-un-peru-sin-rabia-vacuna-a-tu-perro
- Minsa campaña antirrábica: https://www.gob.pe/institucion/minsa/campa%C3%B1as/12349-campana-de-prevencion-antirrabica-canina
- Google Play (prueba cerrada): https://support.google.com/googleplay/android-developer/answer/14151465
- Business of Apps (CPI): https://www.businessofapps.com/news/much-cost-get-app-install/
- AppsFlyer (CPI): https://appsflyer.com/glossary/cost-per-install
- wmtips (redes en Perú): https://www.wmtips.com/technologies/social-media/country/pe/
- DataReportal Perú: https://datareportal.com/reports/digital-2026-peru
