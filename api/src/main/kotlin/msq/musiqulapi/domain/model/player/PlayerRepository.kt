package msq.musiqulapi.domain.model.player

interface PlayerIdentityRepository {
  fun findPlayerId(identity: LoginIdentity): PlayerId?

  fun tryCreatePlayer(playerId: PlayerId, identity: LoginIdentity): Boolean
}

interface PlayerProfileRepository {
  fun find(playerId: PlayerId): PlayerProfile?

  fun exists(playerId: PlayerId): Boolean

  fun save(profile: PlayerProfile)
}
