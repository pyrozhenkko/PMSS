package com.example.lab1.data.repository

import com.example.lab1.core.coroutines.DispatcherProvider
import com.example.lab1.core.logging.AppLog
import com.example.lab1.data.local.db.dao.ScenarioRuleDao
import com.example.lab1.data.local.db.entity.SCENARIO_RULES_TABLE
import com.example.lab1.data.mapper.toDomainOrNull
import com.example.lab1.data.mapper.toEntity
import com.example.lab1.domain.model.ScenarioRule
import com.example.lab1.domain.repository.ScenarioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "SafeBox/ScenarioRepository"

/**
 * The rules live in Room, so they survive a restart and work without the Internet. One instance per app:
 * the Scenarios screen edits the data and SafeGuard executes it, both through the same Flow.
 */
@Singleton
class ScenarioRepositoryImpl @Inject constructor(
    private val dao: ScenarioRuleDao,
    private val dispatchers: DispatcherProvider
) : ScenarioRepository {

    // Two quick taps on "Add rule" must not insert the same rule twice
    private val addMutex = Mutex()

    override val rules: Flow<List<ScenarioRule>> =
        dao.observeAll().map { rows -> rows.mapNotNull { it.toDomainOrNull() } }

    override suspend fun count(): Int = withContext(dispatchers.io) { dao.count() }

    override suspend fun add(rule: ScenarioRule): Long? = withContext(dispatchers.io) {
        addMutex.withLock {
            if (dao.getAll().mapNotNull { it.toDomainOrNull() }.any { it.isSameAs(rule) }) {
                AppLog.d(TAG, "Duplicate ignored: ${rule.describe()}")
                return@withLock null
            }
            dao.insert(rule.toEntity()).also { AppLog.d(TAG, "INSERT $SCENARIO_RULES_TABLE #$it: ${rule.describe()}") }
        }
    }

    override suspend fun setEnabled(id: Long, enabled: Boolean) = withContext(dispatchers.io) {
        dao.setEnabled(id, enabled)
    }

    override suspend fun delete(id: Long) = withContext(dispatchers.io) { dao.delete(id) }
}
