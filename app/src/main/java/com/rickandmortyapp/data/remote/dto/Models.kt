package com.rickandmortyapp.data.remote.dto

data class CharactersResponse(
    val info: PageInfo,
    val results: List<CharacterDto>
    )

data class PageInfo (
    val next: String?
)

data class CharacterDto(
    val id: Int,
    val name: String,
    val image: String,
    val status: String?,
    val species: String?
)
