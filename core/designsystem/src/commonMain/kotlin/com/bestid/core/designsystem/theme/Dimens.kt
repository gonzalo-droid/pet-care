package com.bestid.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Espaciado base de 4 (sección 7). */
@Immutable
data class BestIdSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    /** Margen lateral de pantalla. */
    val screen: Dp = 20.dp,
)

/** Elevación de las superficies: sombra suave en lugar de borde. */
@Immutable
data class BestIdElevation(val card: Dp = 6.dp)

/** Tamaños de la sección 7: alto táctil mínimo 48, botón principal 58, secundario 52, íconos 24. */
@Immutable
data class BestIdSizes(
    val minTouch: Dp = 48.dp,
    /** Disco "+" de la barra de abajo y cuánto sobresale. */
    val barDisc: Dp = 60.dp,
    val barLift: Dp = 14.dp,
    /** Marca de una dosis en su cuadrícula y tramo de un día en la barra de avance. */
    val doseMark: Dp = 24.dp,
    val dayBar: Dp = 8.dp,
    /** Línea chica del peso en Salud. */
    val sparkWidth: Dp = 72.dp,
    val sparkHeight: Dp = 28.dp,
    /** Dibujo de un documento en su tarjeta. */
    val documentArt: Dp = 104.dp,
    /** Retrato de "Agregar", hasta donde sube la hoja. */
    val addPortrait: Dp = 220.dp,
    /** Ancho máximo del contenido en tablets e iPad (TAB-01): se centra y el resto es fondo. */
    val contentMaxWidth: Dp = 720.dp,
    val primaryButton: Dp = 58.dp,
    /** Alto de campos y opciones de selección (prototipo: 52 a 54). */
    val field: Dp = 54.dp,
    val secondaryButton: Dp = 52.dp,
    val icon: Dp = 24.dp,
    val iconSmall: Dp = 18.dp,
    val avatarSmall: Dp = 40.dp,
    val avatarMedium: Dp = 56.dp,
    val avatarLarge: Dp = 96.dp,
    val thumb: Dp = 72.dp,
    /** Ojal del botón principal: distancia de su centro al borde, radio y grosor del aro. */
    val eyeletInset: Dp = 27.dp,
    val eyelet: Dp = 9.dp,
    val eyeletRing: Dp = 4.dp,
    /** Correa del collar, su gancho y la placa grande que cuelga de ella. */
    val strap: Dp = 16.dp,
    val hookWidth: Dp = 13.dp,
    val hookHeight: Dp = 28.dp,
    val collarTag: Dp = 132.dp,
    val medal: Dp = 72.dp,
    val sticker: Dp = 82.dp,
    /** Sticker de la Cartilla y el hueco del próximo. */
    val albumSticker: Dp = 116.dp,
    /** Encabezado de Inicio: el retrato (o la foto), dónde empieza la hoja que lo tapa y dónde cuelga la placa. */
    val heroPortrait: Dp = 300.dp,
    val heroPhoto: Dp = 236.dp,
    val heroSheetTop: Dp = 270.dp,
    val heroTagTop: Dp = 190.dp,
    /** Marca: placa con el nombre al lado. */
    val brandLogo: Dp = 44.dp,
    /** Escena con la mascota (primer uso): el alto al que se dibuja y entre cuáles se escala. */
    val heroScene: Dp = 430.dp,
    val heroMin: Dp = 240.dp,
    val heroMax: Dp = 520.dp,
    /** Puntos del indicador de páginas: el activo es una placa más grande (no solo cambia el color). */
    val pageDot: Dp = 14.dp,
    val pageDotActive: Dp = 26.dp,
    val border: Dp = 2.dp,
    val chartHeight: Dp = 200.dp,
    val dateTile: Dp = 60.dp,
    /** Cuadro con el ícono de una StatCard. */
    val statIcon: Dp = 34.dp,
    val actionPill: Dp = 40.dp,
    /** Retrato del carnet. */
    val idCardPortrait: Dp = 152.dp,
)
