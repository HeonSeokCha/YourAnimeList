package com.chs.youranimelist.data.mapper

import com.chs.youranimelist.data.ActorDetailQuery
import com.chs.youranimelist.data.CharacterDetailAnimeListQuery
import com.chs.youranimelist.data.CharacterDetailQuery
import com.chs.youranimelist.data.Util
import com.chs.youranimelist.data.source.db.entity.CharacterEntity
import com.chs.youranimelist.domain.model.CharacterDetailInfo
import com.chs.youranimelist.domain.model.CharacterInfo
import com.chs.youranimelist.data.fragment.CharacterBasicInfo
import com.chs.youranimelist.data.model.LoadQuality
import com.chs.youranimelist.domain.model.VoiceActorDetailInfo
import com.chs.youranimelist.domain.model.VoiceActorInfo


fun CharacterBasicInfo?.toCharacterInfo(quality: LoadQuality): CharacterInfo {
    return CharacterInfo(
        id = this?.id ?: 0,
        name = this?.name?.full ?: "",
        nativeName = this?.name?.native ?: "",
        imageUrl = this?.image?.toLoadQuality(quality),
        favourites = this?.favourites ?: 0
    )
}

fun CharacterDetailQuery.Character.toCharacterDetailInfo(quality: LoadQuality): CharacterDetailInfo {
    return CharacterDetailInfo(
        characterInfo = with(this.characterBasicInfo) {
            CharacterInfo(
                id = this.id,
                name = this.name?.full ?: "",
                nativeName = this.name?.native ?: "",
                imageUrl = this.image?.toLoadQuality(quality),
                favourites = this.favourites ?: 0
            )
        },
        spoilerDesc = Util.convertSpoilerFromHtml(
            desc = this.description?.replace("\"", "'") ?: "",
            list = Util.findSpoilerFromHtml(this.description?.replace("\"", "'") ?: "")
        ),
        birthDay = with(this.dateOfBirth) {
            Util.convertToDateFormat(this?.year, this?.month, this?.day)
        },
        bloodType = this.bloodType ?: "",
        gender = this.gender ?: "",
        age = this.age ?: "",
        voiceActorInfo = this.media?.edges?.mapNotNull {
            it?.voiceActors?.mapNotNull { voiceActor ->
                voiceActor.toVoiceActorInfo(quality)
            }
        }!!.flatten().distinctBy { it.name }
    )
}

fun CharacterDetailQuery.VoiceActor?.toVoiceActorInfo(quality: LoadQuality): VoiceActorInfo {
    return VoiceActorInfo(
        id = this?.id ?: 0,
        name = this?.name?.userPreferred ?: "",
        nativeName = this?.name?.native ?: "",
        imageUrl = this?.image?.toLoadQuality(quality),
        language = this?.languageV2 ?: ""
    )
}

fun CharacterEntity.toCharacterInfo(): CharacterInfo {
    return CharacterInfo(
        id = this.id,
        name = this.name,
        nativeName = this.nativeName,
        imageUrl = this.imageUrl,
        favourites = this.favorite
    )
}

fun CharacterInfo.toCharacterEntity(): CharacterEntity {
    return CharacterEntity(
        id = this.id,
        name = this.name,
        nativeName = this.nativeName,
        imageUrl = this.imageUrl,
        favorite = this.favourites
    )
}

fun ActorDetailQuery.Data?.toVoiceActorDetailInfo(quality: LoadQuality): VoiceActorDetailInfo {
    return VoiceActorDetailInfo(
        voiceActorInfo = VoiceActorInfo(
            id = this?.Staff?.id ?: 0,
            name = this?.Staff?.name?.userPreferred ?: "",
            nativeName = this?.Staff?.name?.native ?: "",
            language = this?.Staff?.language ?: "",
            imageUrl = this?.Staff?.image?.toLoadQuality(quality)
        ),
        gender = this?.Staff?.gender ?: "",
        birthDate = Util.convertToDateFormat(
            year = this?.Staff?.dateOfBirth?.year,
            month = this?.Staff?.dateOfBirth?.month,
            day = this?.Staff?.dateOfBirth?.day
        ),
        deathDate = Util.convertToDateFormat(
            year = this?.Staff?.dateOfDeath?.year,
            month = this?.Staff?.dateOfDeath?.month,
            day = this?.Staff?.dateOfDeath?.day
        ),
        homeTown = this?.Staff?.homeTown,
        dateActive = this?.Staff?.yearsActive?.run {
            if (this.isNotEmpty()) {
                if (this.size == 1) {
                    "${this.first()} - Present"
                } else {
                    "${this.first()} - ${this.last()}"
                }
            } else ""
        } ?: "",
        favorite = this?.Staff?.favourites ?: 0,
        description = this?.Staff?.description ?: "",
    )
}

fun ActorDetailQuery.Image.toLoadQuality(quality: LoadQuality): String? {
    return when (quality) {
        LoadQuality.MEDIUM -> this.medium
        else -> this.large
    }
}

fun CharacterDetailQuery.Image.toLoadQuality(quality: LoadQuality): String? {
    return when (quality) {
        LoadQuality.MEDIUM -> this.medium
        else -> this.large
    }
}

fun CharacterBasicInfo.Image.toLoadQuality(quality: LoadQuality): String? {
    return when (quality) {
        LoadQuality.MEDIUM -> this.medium
        LoadQuality.LARGE -> this.large
        LoadQuality.EXTRA_LARGE -> this.large
    }
}