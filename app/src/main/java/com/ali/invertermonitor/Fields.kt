package com.ali.invertermonitor

/** Field names in the realData response, with labels and units from the i.Solar app. */
data class Field(val key: String, val label: String, val unit: String)

data class Section(val title: String, val fields: List<Field>)

val SECTIONS = listOf(
    Section("Solar", listOf(
        Field("pvInputPower1", "PV1 power", "W"),
        Field("pvInputVoltage1", "PV1 voltage", "V"),
        Field("currentInput1", "PV1 current", "A"),
        Field("pvInputPower2", "PV2 power", "W"),
        Field("pvInputVoltage2", "PV2 voltage", "V"),
        Field("currentInput2", "PV2 current", "A"),
    )),
    Section("Battery", listOf(
        Field("batteryCapacity", "Battery capacity", "%"),
        Field("batterySoc", "Battery SOC", "%"),
        Field("batteryVoltage", "Battery voltage", "V"),
        Field("chargingCurrent", "Charging current", "A"),
        Field("dischargingCurrent", "Discharging current", "A"),
        Field("batteryChargingPower", "Charging power", "W"),
        Field("batteryDischargingPower", "Discharging power", "W"),
        Field("statusBms", "BMS status", ""),
    )),
    Section("Grid", listOf(
        Field("gridVoltageR", "Grid voltage", "V"),
        Field("gridFrequency", "Grid frequency", "Hz"),
        Field("gridPower", "Grid power", "W"),
        Field("gridPowerInputActiveTotal", "Grid input power", "W"),
    )),
    Section("Load", listOf(
        Field("acOutputActivePowerTotal", "Output active power", "W"),
        Field("acOutputActivePowerR", "Output active power", "W"),
        Field("acOutputApparentPowerTotal", "Output apparent power", "VA"),
        Field("acOutputLoadTotal", "Load", "%"),
        Field("acOutputLoadR", "Load", "%"),
        Field("acOutputVoltageR", "Output voltage", "V"),
        Field("acOutputFrequency", "Output frequency", "Hz"),
    )),
    Section("Inverter", listOf(
        Field("innerTemperature", "Inner temperature", "°C"),
        Field("maxTemperature", "Max temperature", "°C"),
        Field("currentTime", "Inverter time", ""),
    )),
)
