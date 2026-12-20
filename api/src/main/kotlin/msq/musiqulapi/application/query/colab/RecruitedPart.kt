package msq.musiqulapi.application.query.colab

import msq.musiqulapi.domain.model.util.Instrument

data class RecruitedPart(val instrument: Instrument, val approved: Int, val capacity: Int)
