package com.Guzvowi6.Didlin.data.sample

import com.Guzvowi6.Didlin.R
import com.Guzvowi6.Didlin.core.config.GameConfig
import com.Guzvowi6.Didlin.domain.model.Mission
import com.Guzvowi6.Didlin.domain.model.MissionKind
import com.Guzvowi6.Didlin.domain.model.Stage
import com.Guzvowi6.Didlin.domain.model.Stamp
import com.Guzvowi6.Didlin.domain.model.StampKind

object SampleData {

    const val DISTRICT_HARBOUR = 0
    const val DISTRICT_MARKET = 1
    const val DISTRICT_GLASS = 2
    const val DISTRICT_NIGHT = 3

    val districtNames = listOf(
        R.string.district_harbour,
        R.string.district_market,
        R.string.district_glass,
        R.string.district_night
    )

    val stages = listOf(
        Stage(1, DISTRICT_HARBOUR, R.string.district_harbour, 5, 6, 4, GameConfig.kioskRates, 1, 160, 256),
        Stage(2, DISTRICT_HARBOUR, R.string.district_harbour, 5, 6, 5, GameConfig.kioskRates, 2, 190, 304),
        Stage(3, DISTRICT_MARKET, R.string.district_market, 5, 7, 6, GameConfig.kioskRates, 2, 230, 368),
        Stage(4, DISTRICT_MARKET, R.string.district_market, 5, 7, 7, listOf(2.0f, 2.0f, 2.5f), 3, 270, 432),
        Stage(5, DISTRICT_GLASS, R.string.district_glass, 6, 7, 8, listOf(1.5f, 2.0f, 2.0f, 2.5f), 3, 310, 496),
        Stage(6, DISTRICT_GLASS, R.string.district_glass, 6, 7, 9, listOf(1.5f, 2.0f, 2.5f, 2.5f), 4, 350, 560),
        Stage(7, DISTRICT_NIGHT, R.string.district_night, 6, 8, 11, listOf(2.0f, 2.0f, 2.5f, 2.5f), 4, 390, 624),
        Stage(8, DISTRICT_NIGHT, R.string.district_night, 6, 8, 12, listOf(2.0f, 2.5f, 2.5f, 2.5f), 5, 430, 688)
    )

    val stamps = listOf(
        Stamp(1, StampKind.FIRST_DELIVERY, R.string.stamp_first_title, R.string.stamp_first_cond, 1),
        Stamp(2, StampKind.CLEAN_LINE, R.string.stamp_clean_title, R.string.stamp_clean_cond, 1),
        Stamp(3, StampKind.MINT_MOGUL, R.string.stamp_mogul_title, R.string.stamp_mogul_cond, GameConfig.MINT_MOGUL_TARGET),
        Stamp(4, StampKind.RATE_HUNTER, R.string.stamp_rate_title, R.string.stamp_rate_cond, 1),
        Stamp(5, StampKind.DOUBLE_DIP, R.string.stamp_double_title, R.string.stamp_double_cond, GameConfig.DOUBLE_DIP_TARGET),
        Stamp(6, StampKind.TOLL_PAYER, R.string.stamp_tollpayer_title, R.string.stamp_tollpayer_cond, GameConfig.TOLL_PAYER_TARGET),
        Stamp(7, StampKind.TOLL_DODGER, R.string.stamp_dodger_title, R.string.stamp_dodger_cond, 1),
        Stamp(8, StampKind.SURGE_RIDER, R.string.stamp_surge_title, R.string.stamp_surge_cond, GameConfig.SURGE_RIDER_TARGET),
        Stamp(9, StampKind.OVERTIME_ACE, R.string.stamp_overtime_title, R.string.stamp_overtime_cond, GameConfig.OVERTIME_ACE_TARGET),
        Stamp(10, StampKind.HARBOUR_REGULAR, R.string.stamp_harbour_title, R.string.stamp_harbour_cond, 3),
        Stamp(11, StampKind.NIGHT_LOOP, R.string.stamp_night_title, R.string.stamp_night_cond, 1),
        Stamp(12, StampKind.DISPATCHER, R.string.stamp_dispatcher_title, R.string.stamp_dispatcher_cond, GameConfig.DISPATCHER_TARGET)
    )

    val missions = listOf(
        Mission(1, MissionKind.RELAYS, R.string.mission_relays_title, R.string.mission_relays_desc, 3, 120, -1),
        Mission(2, MissionKind.CREDITS_ONE_RELAY, R.string.mission_credits_title, R.string.mission_credits_desc, 400, 160, -1),
        Mission(3, MissionKind.KIOSKS_ONE_ROUTE, R.string.mission_kiosks_title, R.string.mission_kiosks_desc, 2, 140, -1),
        Mission(4, MissionKind.SECONDS_LEFT, R.string.mission_seconds_title, R.string.mission_seconds_desc, 40, 150, -1),
        Mission(5, MissionKind.TOLLS_PASSED, R.string.mission_tolls_title, R.string.mission_tolls_desc, 2, 130, -1),
        Mission(6, MissionKind.TOKENS_ONE_RELAY, R.string.mission_tokens_title, R.string.mission_tokens_desc, 80, 170, -1),
        Mission(7, MissionKind.THREE_STARS, R.string.mission_stars_title, R.string.mission_stars_desc, 3, 200, -1),
        Mission(8, MissionKind.DISTRICT_DELIVER, R.string.mission_glass_title, R.string.mission_glass_desc, 1, 180, DISTRICT_GLASS),
        Mission(9, MissionKind.NO_MISROUTE, R.string.mission_clean_title, R.string.mission_clean_desc, 1, 150, -1)
    )

    val tutorialSteps = listOf(
        R.string.tutorial_step1_title to R.string.tutorial_step1_body,
        R.string.tutorial_step2_title to R.string.tutorial_step2_body,
        R.string.tutorial_step3_title to R.string.tutorial_step3_body,
        R.string.tutorial_step4_title to R.string.tutorial_step4_body
    )
}
