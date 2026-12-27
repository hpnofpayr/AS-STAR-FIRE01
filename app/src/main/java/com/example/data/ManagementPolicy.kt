package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/**
 * Complete Management Hierarchy, Commission Policy, Target Lists,
 * Agency 40-Level Table, and Host 10-Day Cycle Engine for AS Star Fire.
 *
 * Hierarchy Rule (strictly enforced):
 *   MANAGER -> SUPER_ADMIN -> ADMIN -> BD -> AGENCY -> HOST
 * No role can create an equal or higher role.
 */
object ManagementHierarchy {

    /** Top-most Official root ID (above Manager). Removed members' teams transfer directly here. */
    const val OFFICIAL_ROOT_ID = "official_root"

    fun rankOf(role: ManagerRole): Int = when (role) {
        ManagerRole.OFFICIAL -> 0
        ManagerRole.MANAGER -> 1
        ManagerRole.SUPER_ADMIN -> 2
        ManagerRole.ADMIN -> 3
        ManagerRole.BD -> 4
        ManagerRole.AGENCY -> 5
        ManagerRole.HOST -> 6
    }

    /** Exact roles a given role is permitted to create (strictly lower only). */
    fun allowedRolesToCreate(creator: ManagerRole): List<ManagerRole> = when (creator) {
        ManagerRole.OFFICIAL -> listOf(
            ManagerRole.MANAGER,
            ManagerRole.SUPER_ADMIN,
            ManagerRole.ADMIN,
            ManagerRole.BD,
            ManagerRole.AGENCY,
            ManagerRole.HOST,
        )
        ManagerRole.MANAGER -> listOf(ManagerRole.SUPER_ADMIN, ManagerRole.ADMIN, ManagerRole.BD, ManagerRole.AGENCY)
        ManagerRole.SUPER_ADMIN -> listOf(ManagerRole.ADMIN, ManagerRole.BD, ManagerRole.AGENCY)
        ManagerRole.ADMIN -> listOf(ManagerRole.BD, ManagerRole.AGENCY)
        ManagerRole.BD -> listOf(ManagerRole.AGENCY)
        ManagerRole.AGENCY -> listOf(ManagerRole.HOST)
        ManagerRole.HOST -> emptyList()
    }

    fun canViewRole(viewer: ManagerRole, target: ManagerRole): Boolean =
        rankOf(target) > rankOf(viewer)

    fun canCreateRole(creator: ManagerRole, target: ManagerRole): Boolean =
        target in allowedRolesToCreate(creator)

    /**
     * Exact Agency Level 1..40 target coin thresholds (10-day cycle).
     * Instant commission = 12% of completed level coins in diamonds.
     * 11th-day bonus = 200% of the 12% (= 24% of level coins) in diamonds.
     * Total = 36% of completed level coins in diamonds.
     */
    val agencyLevelTargets: List<Pair<Int, Long>> = listOf(
        1 to 100_000L,
        2 to 225_000L,
        3 to 450_000L,
        4 to 800_000L,
        5 to 1_300_000L,
        6 to 1_750_000L,
        7 to 3_000_000L,
        8 to 4_300_000L,
        9 to 6_650_000L,
        10 to 8_000_000L,
        11 to 12_850_000L,
        12 to 15_750_000L,
        13 to 20_900_000L,
        14 to 26_000_000L,
        15 to 32_750_000L,
        16 to 43_500_000L,
        17 to 52_000_000L,
        18 to 68_500_000L,
        19 to 100_000_000L,
        20 to 120_000_000L,
        21 to 145_000_000L,
        22 to 180_000_000L,
        23 to 230_000_000L,
        24 to 300_000_000L,
        25 to 380_000_000L,
        26 to 500_000_000L,
        27 to 650_000_000L,
        28 to 850_000_000L,
        29 to 1_100_000_000L,
        30 to 1_400_000_000L,
        31 to 1_750_000_000L,
        32 to 2_200_000_000L,
        33 to 2_750_000_000L,
        34 to 3_500_000_000L,
        35 to 4_500_000_000L,
        36 to 5_700_000_000L,
        37 to 7_500_000_000L,
        38 to 9_500_000_000L,
        39 to 12_000_000_000L,
        40 to 15_000_000_000L,
    )

    /** Host 10-day cycle reference slabs (instant 100% + 11th-day 200% bonus = 300% total). */
    val hostReferenceSlabs: List<Long> = listOf(
        100_000L,
        450_000L,
        1_300_000L,
        8_000_000L,
        100_000_000L,
    )
}

@Keep
@IgnoreExtraProperties
data class ManagementPolicyConfig(
    @DocumentId val id: String = "default",
    val coinRatePerUsd: Long = 250_000L,
    val diamondRatePerUsd: Long = 250_000L,
    val minAgencyCoins: Long = 100_000L,
    val minHostCoins: Long = 100_000L,
    val managerBaseTargetUsd: Long = 10_000L,
    val managerCommissionPct: Double = 2.0,
    val superAdminBaseTargetUsd: Long = 8_000L,
    val superAdminCommissionPct: Double = 3.0,
    val adminBaseTargetUsd: Long = 6_000L,
    val adminCommissionPct: Double = 4.0,
    val bdBaseTargetUsd: Long = 5_000L,
    val bdCommissionPct: Double = 4.0,
    val agencyInstantPct: Double = 12.0,
    val agencyBonusMultiplierPct: Double = 200.0,
    val hostInstantPct: Double = 100.0,
    val hostBonusPct: Double = 200.0,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun baseTargetUsd(role: ManagerRole): Long = when (role) {
        ManagerRole.OFFICIAL -> 0L
        ManagerRole.MANAGER -> managerBaseTargetUsd.coerceAtLeast(100L)
        ManagerRole.SUPER_ADMIN -> superAdminBaseTargetUsd.coerceAtLeast(100L)
        ManagerRole.ADMIN -> adminBaseTargetUsd.coerceAtLeast(100L)
        ManagerRole.BD -> bdBaseTargetUsd.coerceAtLeast(100L)
        ManagerRole.AGENCY, ManagerRole.HOST -> 0L
    }

    fun commissionPct(role: ManagerRole): Double = when (role) {
        ManagerRole.OFFICIAL -> 0.0
        ManagerRole.MANAGER -> managerCommissionPct.coerceIn(0.0, 50.0)
        ManagerRole.SUPER_ADMIN -> superAdminCommissionPct.coerceIn(0.0, 50.0)
        ManagerRole.ADMIN -> adminCommissionPct.coerceIn(0.0, 50.0)
        ManagerRole.BD -> bdCommissionPct.coerceIn(0.0, 50.0)
        ManagerRole.AGENCY -> agencyInstantPct.coerceIn(0.0, 50.0)
        ManagerRole.HOST -> hostInstantPct.coerceIn(0.0, 100.0)
    }

    /** Multipliers for the 5 monthly slabs: 0.5x (half target), 1x, 2x, 3x, 5x. */
    fun targetSlabs(role: ManagerRole): List<MonthlyTargetSlab> {
        val base = baseTargetUsd(role)
        val pct = commissionPct(role)
        if (base <= 0L) return emptyList()
        val rate = coinRatePerUsd.coerceAtLeast(1L)
        val dRate = diamondRatePerUsd.coerceAtLeast(1L)
        val multipliers = listOf(0.5, 1.0, 2.0, 3.0, 5.0)
        return multipliers.map { m ->
            val usd = (base * m).toLong()
            val coins = usd * rate
            val commUsd = (usd * pct / 100.0).toLong()
            val diamonds = commUsd * dRate
            MonthlyTargetSlab(
                targetUsd = usd,
                coinsRequired = coins,
                commissionUsd = commUsd,
                diamonds = diamonds,
                isHalfTarget = m == 0.5,
            )
        }
    }
}

data class MonthlyTargetSlab(
    val targetUsd: Long,
    val coinsRequired: Long,
    val commissionUsd: Long,
    val diamonds: Long,
    val isHalfTarget: Boolean,
)

data class RoleMetrics(
    val totalMonthlyCoins: Long,
    val totalCycle10Coins: Long,
    val totalUsd: Double,
    val baseTargetUsd: Long,
    val commissionPct: Double,
    val achievedTargetUsd: Long,
    val commissionUsd: Long,
    val commissionDiamonds: Long,
    val progressPercent: Int,
    val remainingToBaseUsd: Long,
    val nextTargetUsd: Long?,
    val remainingToNextUsd: Long,
    val withdrawnDiamonds: Long,
    val availableDiamonds: Long,
)

data class AgencyMetrics(
    val totalCoins: Long,
    val cycle10Coins: Long,
    val level: Int,
    val levelCoins: Long,
    val instantDiamonds: Long,
    val upcomingBonusDiamonds: Long,
    val totalDiamonds: Long,
    val totalUsd: Double,
    val withdrawnDiamonds: Long,
    val availableDiamonds: Long,
)

data class HostMetrics(
    val totalCoins: Long,
    val cycle10Coins: Long,
    val instantDiamonds: Long,
    val receivedBonusDiamonds: Long,
    val upcomingBonusDiamonds: Long,
    val totalDiamonds: Long,
    val totalUsd: Double,
    val withdrawnDiamonds: Long,
    val availableDiamonds: Long,
)

@Keep
@IgnoreExtraProperties
data class ManagementWithdrawalRequest(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val memberId: String = "",
    val memberCode: String = "",
    val memberName: String = "",
    val memberRole: String = "",
    val diamondsAmount: Long = 0L,
    val estimatedUsd: Double = 0.0,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

/** Collects all descendants strictly below [rootId] (preventing cycles). */
fun collectSubtree(rootId: String, all: List<ManagerMember>): List<ManagerMember> {
    val visited = mutableSetOf(rootId)
    val result = mutableListOf<ManagerMember>()
    val queue = ArrayDeque<String>()
    queue.add(rootId)
    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        val children = all.filter { it.parentId == current }
        for (child in children) {
            if (child.id.isNotBlank() && visited.add(child.id)) {
                result.add(child)
                queue.add(child.id)
            }
        }
    }
    return result
}

fun directChildrenOf(parentId: String, all: List<ManagerMember>): List<ManagerMember> =
    all.filter { it.parentId == parentId }

/** Rolls up coins from the entire subtree + member's own coins (without double-counting). */
fun computeSubtreeCoins(member: ManagerMember, all: List<ManagerMember>, cycle10: Boolean = false): Long {
    val descendants = collectSubtree(member.id, all)
    val selfCoins = if (cycle10) member.cycle10Coins else member.monthlyCoins
    // Sum leaf contributions (hosts or any node with no children of its own)
    val leafCoins = descendants
        .filter { d -> all.none { it.parentId == d.id } }
        .sumOf { if (cycle10) it.cycle10Coins else it.monthlyCoins }
    return selfCoins + leafCoins
}

fun computeRoleMetrics(
    member: ManagerMember,
    all: List<ManagerMember>,
    policy: ManagementPolicyConfig,
): RoleMetrics {
    val role = member.safeRole
    val rate = policy.coinRatePerUsd.coerceAtLeast(1L).toDouble()
    val dRate = policy.diamondRatePerUsd.coerceAtLeast(1L)
    val totalMonthly = computeSubtreeCoins(member, all, cycle10 = false)
    val totalCycle10 = computeSubtreeCoins(member, all, cycle10 = true)
    val totalUsd = totalMonthly / rate
    val baseTarget = policy.baseTargetUsd(role)
    val pct = policy.commissionPct(role)
    val slabs = policy.targetSlabs(role)
    val completed = slabs.lastOrNull { totalUsd >= it.targetUsd.toDouble() }
    val next = slabs.firstOrNull { totalUsd < it.targetUsd.toDouble() }
    val achievedUsd = completed?.targetUsd ?: 0L
    val commUsd = completed?.commissionUsd ?: 0L
    val commDiamonds = commUsd * dRate
    val progress = if (baseTarget > 0L) ((totalUsd / baseTarget) * 100.0).toInt().coerceIn(0, 100) else 0
    val remainingBase = (baseTarget - totalUsd.toLong()).coerceAtLeast(0L)
    val remainingNext = next?.let { (it.targetUsd - totalUsd.toLong()).coerceAtLeast(0L) } ?: 0L
    val avail = (commDiamonds - member.withdrawnDiamonds).coerceAtLeast(0L)
    return RoleMetrics(
        totalMonthlyCoins = totalMonthly,
        totalCycle10Coins = totalCycle10,
        totalUsd = totalUsd,
        baseTargetUsd = baseTarget,
        commissionPct = pct,
        achievedTargetUsd = achievedUsd,
        commissionUsd = commUsd,
        commissionDiamonds = commDiamonds,
        progressPercent = progress,
        remainingToBaseUsd = remainingBase,
        nextTargetUsd = next?.targetUsd,
        remainingToNextUsd = remainingNext,
        withdrawnDiamonds = member.withdrawnDiamonds,
        availableDiamonds = avail,
    )
}

fun computeAgencyMetrics(
    agency: ManagerMember,
    all: List<ManagerMember>,
    policy: ManagementPolicyConfig,
): AgencyMetrics {
    val dRate = policy.diamondRatePerUsd.coerceAtLeast(1L).toDouble()
    val hosts = collectSubtree(agency.id, all).filter { it.safeRole == ManagerRole.HOST }
    val totalCoins = agency.monthlyCoins + hosts.sumOf { it.monthlyCoins }
    val cycleCoins = agency.cycle10Coins + hosts.sumOf { it.cycle10Coins }
    val matchedLevel = ManagementHierarchy.agencyLevelTargets.lastOrNull { totalCoins >= it.second }
    val level = matchedLevel?.first ?: 0
    val levelCoins = matchedLevel?.second ?: 0L
    val instant = if (totalCoins >= policy.minAgencyCoins && levelCoins > 0L) {
        (levelCoins * (policy.agencyInstantPct / 100.0)).toLong()
    } else 0L
    val upcomingBonus = (instant * (policy.agencyBonusMultiplierPct / 100.0)).toLong()
    val totalDiamonds = instant + upcomingBonus
    val available = (totalDiamonds - agency.withdrawnDiamonds).coerceAtLeast(0L)
    return AgencyMetrics(
        totalCoins = totalCoins,
        cycle10Coins = cycleCoins,
        level = level,
        levelCoins = levelCoins,
        instantDiamonds = instant,
        upcomingBonusDiamonds = upcomingBonus,
        totalDiamonds = totalDiamonds,
        totalUsd = totalDiamonds / dRate,
        withdrawnDiamonds = agency.withdrawnDiamonds,
        availableDiamonds = available,
    )
}

fun computeHostMetrics(
    host: ManagerMember,
    policy: ManagementPolicyConfig,
): HostMetrics {
    val dRate = policy.diamondRatePerUsd.coerceAtLeast(1L).toDouble()
    val instant = (host.monthlyCoins * (policy.hostInstantPct / 100.0)).toLong()
    val upcoming = if (host.cycle10Coins >= policy.minHostCoins) {
        (host.cycle10Coins * (policy.hostBonusPct / 100.0)).toLong()
    } else 0L
    val total = instant + host.receivedBonusDiamonds + upcoming
    val available = (total - host.withdrawnDiamonds).coerceAtLeast(0L)
    return HostMetrics(
        totalCoins = host.monthlyCoins,
        cycle10Coins = host.cycle10Coins,
        instantDiamonds = instant,
        receivedBonusDiamonds = host.receivedBonusDiamonds,
        upcomingBonusDiamonds = upcoming,
        totalDiamonds = total,
        totalUsd = total / dRate,
        withdrawnDiamonds = host.withdrawnDiamonds,
        availableDiamonds = available,
    )
}

/** Formats numbers in Indian comma grouping (e.g. 2,50,00,000) matching the reference panel. */
fun formatIndianNumber(value: Long): String {
    val negative = value < 0
    val digits = abs(value).toString()
    if (digits.length <= 3) return if (negative) "-$digits" else digits
    val last3 = digits.takeLast(3)
    val rest = digits.dropLast(3)
    val grouped = rest.reversed().chunked(2).joinToString(",").reversed()
    return (if (negative) "-" else "") + "$grouped,$last3"
}

fun formatUsdWhole(value: Double): String {
    val fmt = DecimalFormat("#,##0", DecimalFormatSymbols(Locale.US))
    return "$${fmt.format(value.toLong())}"
}

fun formatUsdExact(value: Double): String {
    val fmt = DecimalFormat("#,##0.00", DecimalFormatSymbols(Locale.US))
    return "$${fmt.format(value)}"
}
