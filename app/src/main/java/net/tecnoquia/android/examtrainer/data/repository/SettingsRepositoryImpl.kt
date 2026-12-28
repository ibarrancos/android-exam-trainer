package net.tecnoquia.android.examtrainer.data.repository

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import net.tecnoquia.android.examtrainer.data.local.dao.AppSettingDao
import net.tecnoquia.android.examtrainer.data.local.entity.AppSetting
import net.tecnoquia.android.examtrainer.domain.InvalidBackendUrlException
import net.tecnoquia.android.examtrainer.domain.SettingsRepository
import net.tecnoquia.android.examtrainer.domain.SettingsRepository.Companion.DEFAULT_BACKEND_URL
import net.tecnoquia.android.examtrainer.domain.model.ThemeMode
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

class SettingsRepositoryImpl @Inject constructor(
    private val dao: AppSettingDao,
) : SettingsRepository {

    override val backendUrl: Flow<String> =
        dao.observe(KEY_BACKEND_URL).map { it ?: DEFAULT_BACKEND_URL }

    override suspend fun getBackendUrl(): String = dao.get(KEY_BACKEND_URL) ?: DEFAULT_BACKEND_URL

    override suspend fun setBackendUrl(url: String): Result<Unit> {
        val normalized = normalize(url)
            ?: return Result.failure(InvalidBackendUrlException())
        dao.put(AppSetting(KEY_BACKEND_URL, normalized))
        return Result.success(Unit)
    }

    override suspend fun resetBackendUrl() = dao.delete(KEY_BACKEND_URL)

    /** Un valor ausente o desconocido se trata como "seguir al sistema". */
    override val themeMode: Flow<ThemeMode> = dao.observe(KEY_THEME_MODE).map { value ->
        ThemeMode.entries.firstOrNull { it.name == value } ?: ThemeMode.SYSTEM
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dao.put(AppSetting(KEY_THEME_MODE, mode.name))
    }

    /**
     * `HttpUrl` solo acepta `http`/`https` con host. Se rechazan además consultas y
     * fragmentos, y se asegura la barra final que exige Retrofit en la URL base.
     */
    private fun normalize(input: String): String? {
        val url = input.trim().toHttpUrlOrNull() ?: return null
        if (url.query != null || url.fragment != null) return null
        val text = url.toString()
        return if (text.endsWith("/")) text else "$text/"
    }

    private companion object {
        const val KEY_BACKEND_URL = "backend_url"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
