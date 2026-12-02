package roey.apel.flydubaiapp.feature.auth.data.mapper

import roey.apel.flydubaiapp.core.domain.model.User
import roey.apel.flydubaiapp.feature.auth.data.remote.model.UserDto

// same thing .toDomain()
fun UserDto.toUser(): User = User(id = id, name = name, email = email)
