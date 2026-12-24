package com.bestid.feature.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bestid.core.designsystem.component.BrandLogo
import com.bestid.core.designsystem.component.CollarTag
import com.bestid.core.designsystem.component.EmptyCollarTag
import com.bestid.core.designsystem.component.HangingMedal
import com.bestid.core.designsystem.component.HeroPage
import com.bestid.core.designsystem.component.HeroScope
import com.bestid.core.designsystem.component.PageIndicator
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.PrimaryButton
import com.bestid.core.designsystem.component.SecondaryButton
import com.bestid.core.designsystem.component.SmallButton
import com.bestid.core.designsystem.component.Strap
import com.bestid.core.designsystem.component.TextAction
import com.bestid.core.designsystem.component.dashedCircle
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.designsystem.theme.PetPalette
import com.bestid.core.designsystem.theme.isLargeFont
import com.bestid.core.domain.port.IdentitySource
import com.bestid.core.platform.account.rememberIdentitySource
import com.bestid.core.platform.links.AppLinks
import com.bestid.core.platform.links.rememberExternalActions
import com.bestid.core.ui.SignInButtons
import com.bestid.core.ui.SignInViewModel
import com.bestid.feature.onboarding.resources.Res
import com.bestid.feature.onboarding.resources.enter_body
import com.bestid.feature.onboarding.resources.enter_guest
import com.bestid.feature.onboarding.resources.enter_legal
import com.bestid.feature.onboarding.resources.enter_local
import com.bestid.feature.onboarding.resources.enter_privacy
import com.bestid.feature.onboarding.resources.enter_terms
import com.bestid.feature.onboarding.resources.enter_title
import com.bestid.feature.onboarding.resources.start_add_pet
import com.bestid.feature.onboarding.resources.start_body
import com.bestid.feature.onboarding.resources.start_privacy
import com.bestid.feature.onboarding.resources.start_restore
import com.bestid.feature.onboarding.resources.start_tag
import com.bestid.feature.onboarding.resources.start_title
import com.bestid.feature.onboarding.resources.start_with_card
import com.bestid.feature.onboarding.resources.welcome_album
import com.bestid.feature.onboarding.resources.welcome_begin
import com.bestid.feature.onboarding.resources.welcome_body
import com.bestid.feature.onboarding.resources.welcome_example_body
import com.bestid.feature.onboarding.resources.welcome_example_title
import com.bestid.feature.onboarding.resources.welcome_history_body
import com.bestid.feature.onboarding.resources.welcome_history_title
import com.bestid.feature.onboarding.resources.welcome_medal_care
import com.bestid.feature.onboarding.resources.welcome_medal_sheet
import com.bestid.feature.onboarding.resources.welcome_medal_vaccines
import com.bestid.feature.onboarding.resources.welcome_medal_weight
import com.bestid.feature.onboarding.resources.welcome_next
import com.bestid.feature.onboarding.resources.welcome_page
import com.bestid.feature.onboarding.resources.welcome_reminders_body
import com.bestid.feature.onboarding.resources.welcome_reminders_title
import com.bestid.feature.onboarding.resources.welcome_skip
import com.bestid.feature.onboarding.resources.welcome_slot_day
import com.bestid.feature.onboarding.resources.welcome_slot_month
import com.bestid.feature.onboarding.resources.welcome_tag_unit
import com.bestid.feature.onboarding.resources.welcome_tag_value
import com.bestid.feature.onboarding.resources.welcome_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Páginas que cuentan qué es la app; después vienen [EnterPage] y [StartPage]. */
private const val INTRO_PAGES = 3

/**
 * Bienvenida (O1), cuando no hay mascotas: tres páginas, cada una con una mascota y sus colores;
 * "Entra a BestID", que es opcional, y al final "Empieza con tu mascota", con las acciones. "Saltar"
 * pasa las tres primeras. Al entrar, o si este teléfono no puede (Firebase sin configurar), la página
 * de entrar ya no está y en su lugar queda la última.
 */
@Composable
fun WelcomeScreen(onStartWithCard: () -> Unit, onStartWithoutCard: () -> Unit, onRestore: () -> Unit) {
    val source = rememberIdentitySource()
    val signIn: SignInViewModel = koinViewModel()
    val account by signIn.account.collectAsStateWithLifecycle()
    val canEnter = account == null && source.providers.isNotEmpty()
    val pager = rememberPagerState { INTRO_PAGES + if (canEnter) 2 else 1 }
    val scope = rememberCoroutineScope()
    fun goTo(page: Int) {
        scope.launch { pager.animateScrollToPage(page) }
    }

    HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
        val colors = BestIdTheme.colors
        val next = { goTo(page + 1) }
        val skip = { goTo(INTRO_PAGES) }
        when (page) {
            0 -> IntroPage(page, colors.cat, Res.string.welcome_title, Res.string.welcome_body, next, skip) { AlbumHero() }
            1 -> IntroPage(page, colors.dog, Res.string.welcome_history_title, Res.string.welcome_history_body, next, skip) { HistoryHero() }
            2 -> IntroPage(page, colors.rabbit, Res.string.welcome_reminders_title, Res.string.welcome_reminders_body, next, skip) { ReminderHero() }
            INTRO_PAGES if canEnter -> EnterPage(source, signIn, onGuest = next)
            else -> StartPage(onStartWithCard, onStartWithoutCard, onRestore)
        }
    }
}

@Composable
private fun IntroPage(
    page: Int,
    palette: PetPalette,
    title: StringResource,
    body: StringResource,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    hero: @Composable HeroScope.() -> Unit,
) {
    val last = page == INTRO_PAGES - 1
    HeroPage(
        palette = palette,
        hero = hero,
        top = {
            // Con letra grande el nombre no entra al lado de "Saltar".
            if (page == 0 && !isLargeFont()) BrandLogo(Modifier.align(Alignment.CenterStart))
            if (!last) SmallButton(stringResource(Res.string.welcome_skip), onSkip, Modifier.align(Alignment.CenterEnd))
        },
        bottom = {
            PageIndicator(INTRO_PAGES, page, stringResource(Res.string.welcome_page, page + 1, INTRO_PAGES))
            PrimaryButton(stringResource(if (last) Res.string.welcome_begin else Res.string.welcome_next), onClick = onNext)
        },
    ) { PageText(title, body) }
}

/** Entrar con Apple o Google, o seguir como invitado (D66). */
@Composable
private fun EnterPage(source: IdentitySource, viewModel: SignInViewModel, onGuest: () -> Unit) {
    val external = rememberExternalActions()
    HeroPage(
        palette = BestIdTheme.colors.brand,
        hero = { EnterHero() },
        heroFraction = 0.46f,
        top = { if (!isLargeFont()) BrandLogo(Modifier.align(Alignment.CenterStart)) },
        bottom = {
            SignInButtons(source, viewModel)
            TextAction(stringResource(Res.string.enter_guest), onClick = onGuest)
            Note(Res.string.enter_local)
            Note(Res.string.enter_legal)
            Row {
                TextAction(stringResource(Res.string.enter_terms), onClick = { external.openWebPage(AppLinks.TERMS) })
                TextAction(stringResource(Res.string.enter_privacy), onClick = { external.openWebPage(AppLinks.PRIVACY) })
            }
        },
    ) { PageText(Res.string.enter_title, Res.string.enter_body) }
}

@Composable
private fun Note(text: StringResource) {
    Text(stringResource(text), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted, textAlign = TextAlign.Center)
}

/** Fin del primer uso y también lo que se ve al quedarse sin mascotas. */
@Composable
private fun StartPage(onStartWithCard: () -> Unit, onStartWithoutCard: () -> Unit, onRestore: () -> Unit) {
    HeroPage(
        palette = BestIdTheme.colors.brand,
        hero = { StartHero() },
        heroFraction = 0.46f,
        bottom = {
            PrimaryButton(stringResource(Res.string.start_add_pet), onClick = onStartWithoutCard, icon = BestIdIcons.Add)
            // Pide primero la mascota y sigue a las fotos; la lectura automática llega después (D29, D64).
            SecondaryButton(stringResource(Res.string.start_with_card), onClick = onStartWithCard, icon = BestIdIcons.Image)
            // Teléfono nuevo: importar el respaldo del anterior (sección 13).
            TextAction(stringResource(Res.string.start_restore), onClick = onRestore)
            Note(Res.string.start_privacy)
        },
    ) { PageText(Res.string.start_title, Res.string.start_body) }
}

@Composable
private fun PageText(title: StringResource, body: StringResource) {
    Text(
        stringResource(title),
        style = BestIdTheme.typography.display,
        color = BestIdTheme.colors.ink,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { heading() },
    )
    Text(stringResource(body), style = BestIdTheme.typography.body, color = BestIdTheme.colors.muted, textAlign = TextAlign.Center)
}

/** Lilith y su álbum: dos vacunas puestas y el hueco de la próxima. */
@Composable
private fun HeroScope.AlbumHero() {
    val palette = BestIdTheme.colors.cat
    val sticker = Modifier.size(BestIdTheme.sizes.sticker)
    Sheet(palette, from = 0.82f)
    Portrait(BestIdIcons.PetCatHappy, top = 0.13f, size = 0.62f)
    PlainCard(Modifier.top(0.55f).padding(horizontal = BestIdTheme.spacing.xxl).rotate(-3f)) {
        Text(stringResource(Res.string.welcome_album), style = BestIdTheme.typography.subtitle)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Image(painterResource(BestIdIcons.VaccineTriple), contentDescription = null, modifier = sticker.rotate(-5f))
            Image(painterResource(BestIdIcons.VaccineRabies), contentDescription = null, modifier = sticker.rotate(4f))
            Column(sticker.dashedCircle(palette.strap), Arrangement.Center, Alignment.CenterHorizontally) {
                Text(stringResource(Res.string.welcome_slot_day), style = BestIdTheme.typography.subtitle)
                Text(stringResource(Res.string.welcome_slot_month), style = BestIdTheme.typography.label)
            }
        }
    }
}

/** Toby y, colgado de su correa, lo que guarda la app. */
@Composable
private fun HeroScope.HistoryHero() {
    val palette = BestIdTheme.colors.dog
    Portrait(BestIdIcons.PetDog, top = 0.12f, size = 0.7f)
    Sheet(palette, from = 0.72f, shape = RectangleShape)
    Strap(palette.strap, Modifier.top(0.7f))
    Row(Modifier.top(0.715f).fillMaxWidth().padding(horizontal = BestIdTheme.spacing.sm)) {
        listOf(
            BestIdIcons.Vaccines to Res.string.welcome_medal_vaccines,
            BestIdIcons.Health to Res.string.welcome_medal_care,
            BestIdIcons.Weight to Res.string.welcome_medal_weight,
            BestIdIcons.Share to Res.string.welcome_medal_sheet,
        ).forEach { (icon, label) -> HangingMedal(icon, stringResource(label), Modifier.weight(1f)) }
    }
}

/** Nube, la placa con los días que faltan y un aviso como llega al teléfono. */
@Composable
private fun HeroScope.ReminderHero() {
    Portrait(BestIdIcons.PetRabbit, top = 0.06f, size = 0.62f)
    Sheet(BestIdTheme.colors.rabbit, from = 0.66f)
    CollarTag(
        stringResource(Res.string.welcome_tag_value),
        stringResource(Res.string.welcome_tag_unit),
        Modifier.align(Alignment.TopCenter).top(0.46f),
    )
    Row(
        modifier = Modifier
            .top(0.83f)
            .padding(horizontal = BestIdTheme.spacing.screen)
            .fillMaxWidth()
            .background(BestIdTheme.colors.surface, BestIdTheme.shapes.card)
            .padding(horizontal = BestIdTheme.spacing.md, vertical = BestIdTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(BestIdIcons.BrandLogo), contentDescription = null, modifier = Modifier.size(BestIdTheme.sizes.brandLogo))
        Column {
            Text(stringResource(Res.string.welcome_example_title), style = BestIdTheme.typography.bodyStrong, color = BestIdTheme.colors.ink)
            Text(stringResource(Res.string.welcome_example_body), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
        }
    }
}

/** Todas las mascotas juntas, para una foto de grupo. */
@Composable
private fun HeroScope.EnterHero() {
    Portrait(BestIdIcons.StickerFish, top = 0.19f, size = 0.28f, bias = -1.19f, tilt = -8f)
    Portrait(BestIdIcons.StickerTurtle, top = 0.17f, size = 0.29f, bias = 1.17f, tilt = 9f)
    Portrait(BestIdIcons.StickerReptile, top = 0.45f, size = 0.3f, bias = -1.11f, tilt = -6f)
    Portrait(BestIdIcons.StickerSmallMammal, top = 0.43f, size = 0.3f, bias = 1.11f, tilt = 7f)
    Portrait(BestIdIcons.StickerRabbit, top = 0.15f, size = 0.3f, bias = -0.06f, tilt = -5f)
    Portrait(BestIdIcons.StickerBird, top = 0.16f, size = 0.29f, bias = 0.52f, tilt = 6f)
    Portrait(BestIdIcons.StickerOther, top = 0.45f, size = 0.32f, bias = 0.66f, tilt = 6f)
    Portrait(BestIdIcons.StickerDog, top = 0.47f, size = 0.34f, bias = -0.58f, tilt = -6f)
    Portrait(BestIdIcons.StickerCat, top = 0.4f, size = 0.36f, bias = 0.03f)
    Sheet(BestIdTheme.colors.brand, from = 0.84f)
}

/** Tres mascotas detrás de la correa y una placa que espera el nombre. */
@Composable
private fun HeroScope.StartHero() {
    val palette = BestIdTheme.colors.brand
    Portrait(BestIdIcons.StickerDog, top = 0.22f, size = 0.4f, bias = -0.85f, tilt = -7f)
    Portrait(BestIdIcons.StickerBird, top = 0.21f, size = 0.39f, bias = 0.9f, tilt = 8f)
    Portrait(BestIdIcons.StickerCat, top = 0.13f, size = 0.45f)
    Sheet(palette, from = 0.58f, shape = RectangleShape)
    Strap(palette.strap, Modifier.top(0.56f))
    EmptyCollarTag(stringResource(Res.string.start_tag), Modifier.align(Alignment.TopCenter).top(0.575f))
}
