package com.gemma.mentorai.data.local

import androidx.room.TypeConverter

class VaultTypeConverter {
    @TypeConverter
    fun fromVaultType(value: VaultType): String {
        return value.name
    }

    @TypeConverter
    fun toVaultType(value: String): VaultType {
        return VaultType.valueOf(value)
    }
}
