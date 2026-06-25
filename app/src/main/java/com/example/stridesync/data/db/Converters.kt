package com.example.stridesync.data.db

import androidx.room.TypeConverter
import com.example.stridesync.data.model.*

class Converters {
    @TypeConverter fun fromRaceCategory(v: RaceCategory): String = v.name
    @TypeConverter fun toRaceCategory(v: String): RaceCategory =
        runCatching { RaceCategory.valueOf(v) }.getOrDefault(RaceCategory.CUSTOM)

    @TypeConverter fun fromApparelSize(v: ApparelSize): String = v.name
    @TypeConverter fun toApparelSize(v: String): ApparelSize = ApparelSize.valueOf(v)

    @TypeConverter fun fromGender(v: Gender): String = v.name
    @TypeConverter fun toGender(v: String): Gender = Gender.valueOf(v)

    @TypeConverter fun fromKitStatus(v: KitCollectionStatus): String = v.name
    @TypeConverter fun toKitStatus(v: String): KitCollectionStatus =
        runCatching { KitCollectionStatus.valueOf(v) }.getOrDefault(KitCollectionStatus.ISSUED)

    @TypeConverter fun fromUserRole(v: UserRole): String = v.name
    @TypeConverter fun toUserRole(v: String): UserRole = UserRole.valueOf(v)

    @TypeConverter fun fromPaymentStatus(v: PaymentStatus): String = v.name
    @TypeConverter fun toPaymentStatus(v: String): PaymentStatus = PaymentStatus.valueOf(v)

    @TypeConverter fun fromKitDeliveryMethod(v: KitDeliveryMethod): String = v.name
    @TypeConverter fun toKitDeliveryMethod(v: String): KitDeliveryMethod =
        runCatching { KitDeliveryMethod.valueOf(v) }.getOrDefault(KitDeliveryMethod.SELF_COLLECT)
}