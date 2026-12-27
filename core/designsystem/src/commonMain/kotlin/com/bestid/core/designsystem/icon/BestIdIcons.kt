package com.bestid.core.designsystem.icon

import com.bestid.core.designsystem.resources.Res
import com.bestid.core.designsystem.resources.*
import org.jetbrains.compose.resources.DrawableResource

/**
 * Material Symbols Rounded (peso 400, 24 dp) importados como vectores en Compose Resources.
 * Elegidos para parecerse a los del prototipo (docs/design): casa, portapapeles con check, corazón, huella.
 */
object BestIdIcons {
    val Home: DrawableResource get() = Res.drawable.ic_home
    val Vaccines: DrawableResource get() = Res.drawable.ic_vaccines
    val Album: DrawableResource get() = Res.drawable.ic_album
    val Tag: DrawableResource get() = Res.drawable.ic_tag
    val Weight: DrawableResource get() = Res.drawable.ic_weight
    val Health: DrawableResource get() = Res.drawable.ic_health
    val Pets: DrawableResource get() = Res.drawable.ic_pets
    val PetsFilled: DrawableResource get() = Res.drawable.ic_pets_filled
    val Add: DrawableResource get() = Res.drawable.ic_add
    val Close: DrawableResource get() = Res.drawable.ic_close
    val ArrowBack: DrawableResource get() = Res.drawable.ic_arrow_back
    val ChevronRight: DrawableResource get() = Res.drawable.ic_chevron_right
    val ExpandMore: DrawableResource get() = Res.drawable.ic_expand_more
    val ExpandLess: DrawableResource get() = Res.drawable.ic_expand_less
    val Calendar: DrawableResource get() = Res.drawable.ic_calendar
    val Check: DrawableResource get() = Res.drawable.ic_check
    val CheckCircle: DrawableResource get() = Res.drawable.ic_check_circle
    val Error: DrawableResource get() = Res.drawable.ic_error
    val Info: DrawableResource get() = Res.drawable.ic_info
    val Warning: DrawableResource get() = Res.drawable.ic_warning
    val Notifications: DrawableResource get() = Res.drawable.ic_notifications
    val PhotoCamera: DrawableResource get() = Res.drawable.ic_photo_camera
    val Image: DrawableResource get() = Res.drawable.ic_image
    val Share: DrawableResource get() = Res.drawable.ic_share
    val Settings: DrawableResource get() = Res.drawable.ic_settings
    val Delete: DrawableResource get() = Res.drawable.ic_delete
    val Edit: DrawableResource get() = Res.drawable.ic_edit
    val Undo: DrawableResource get() = Res.drawable.ic_undo
    val Celebration: DrawableResource get() = Res.drawable.ic_celebration

    val Person: DrawableResource get() = Res.drawable.ic_person
    val Globe: DrawableResource get() = Res.drawable.ic_globe
    val Clock: DrawableResource get() = Res.drawable.ic_clock
    val Archive: DrawableResource get() = Res.drawable.ic_archive
    val Star: DrawableResource get() = Res.drawable.ic_star
    val Mail: DrawableResource get() = Res.drawable.ic_mail
    val Lock: DrawableResource get() = Res.drawable.ic_lock
    val Document: DrawableResource get() = Res.drawable.ic_document
    val Code: DrawableResource get() = Res.drawable.ic_code
    val Medicine: DrawableResource get() = Res.drawable.ic_medicine
    val Visit: DrawableResource get() = Res.drawable.ic_visit
    val Symptom: DrawableResource get() = Res.drawable.ic_symptom
    val Cycle: DrawableResource get() = Res.drawable.ic_cycle
    val Food: DrawableResource get() = Res.drawable.ic_food
    val Phone: DrawableResource get() = Res.drawable.ic_phone
    val Travel: DrawableResource get() = Res.drawable.ic_travel
    val Surgery: DrawableResource get() = Res.drawable.ic_surgery
    val Care: DrawableResource get() = Res.drawable.ic_care
    val Water: DrawableResource get() = Res.drawable.ic_water

    val BrandLogo: DrawableResource get() = Res.drawable.brand_logo
    val LogoApple: DrawableResource get() = Res.drawable.logo_apple
    val LogoGoogle: DrawableResource get() = Res.drawable.logo_google

    // Mascotas dibujadas de frente (240 x 300, con su collar); una por especie.
    val PetCat: DrawableResource get() = Res.drawable.pet_cat
    val PetCatHappy: DrawableResource get() = Res.drawable.pet_cat_happy
    val PetDog: DrawableResource get() = Res.drawable.pet_dog
    val PetRabbit: DrawableResource get() = Res.drawable.pet_rabbit
    val PetSmallMammal: DrawableResource get() = Res.drawable.pet_small_mammal
    val PetBird: DrawableResource get() = Res.drawable.pet_bird
    val PetReptile: DrawableResource get() = Res.drawable.pet_reptile
    val PetFish: DrawableResource get() = Res.drawable.pet_fish
    val PetTurtle: DrawableResource get() = Res.drawable.pet_turtle
    val PetOther: DrawableResource get() = Res.drawable.pet_other

    // Las mismas mascotas recortadas como sticker, con borde blanco.
    val StickerCat: DrawableResource get() = Res.drawable.pet_sticker_cat
    val StickerDog: DrawableResource get() = Res.drawable.pet_sticker_dog
    val StickerBird: DrawableResource get() = Res.drawable.pet_sticker_bird
    val StickerRabbit: DrawableResource get() = Res.drawable.pet_sticker_rabbit
    val StickerSmallMammal: DrawableResource get() = Res.drawable.pet_sticker_small_mammal
    val StickerFish: DrawableResource get() = Res.drawable.pet_sticker_fish
    val StickerTurtle: DrawableResource get() = Res.drawable.pet_sticker_turtle
    val StickerReptile: DrawableResource get() = Res.drawable.pet_sticker_reptile
    val StickerOther: DrawableResource get() = Res.drawable.pet_sticker_other

    // Stickers del álbum de vacunas.
    val VaccineTriple: DrawableResource get() = Res.drawable.vaccine_triple
    val VaccineRabies: DrawableResource get() = Res.drawable.vaccine_rabies
    val VaccineLeukemia: DrawableResource get() = Res.drawable.vaccine_leukemia
    val VaccineOther: DrawableResource get() = Res.drawable.vaccine_other

    // Stickers de cuidados y visitas, para las especies sin vacunas.
    val StickerCare: DrawableResource get() = Res.drawable.sticker_care
    val StickerWater: DrawableResource get() = Res.drawable.sticker_water
    val StickerVisit: DrawableResource get() = Res.drawable.sticker_visit
}
