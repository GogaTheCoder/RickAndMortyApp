package com.rickandmortyapp.data.mappers

import com.rickandmortyapp.data.local.entity.CharacterEntity
import com.rickandmortyapp.data.remote.dto.CharacterDto

fun CharacterDto.toEntity() = CharacterEntity(
    id = id,
    name = name,
    image = image,
    status = status,
    species = species
)