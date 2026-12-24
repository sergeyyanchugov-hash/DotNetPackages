package com.example.dotnetpackages

import com.example.dotnetpackages.data.model.PackageDetail
import com.example.dotnetpackages.data.model.PackagePage
import com.example.dotnetpackages.data.model.PackageSummary
import com.example.dotnetpackages.data.repository.PackageRepository
import com.example.dotnetpackages.data.storage.CatalogStorage
import com.example.dotnetpackages.data.storage.PlatformStorage
import com.example.dotnetpackages.data.storage.read
import com.example.dotnetpackages.data.storage.write
import com.example.dotnetpackages.ui.common.UiState
import com.example.dotnetpackages.ui.detail.PackageDetailViewModel
import com.example.dotnetpackages.ui.export.favoritesJson
import com.example.dotnetpackages.ui.list.PackageListViewModel
import com.example.dotnetpackages.ui.localization.AppLanguage
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class CatalogStorageTest {
    @get:Rule val folder = TemporaryFolder()
    private fun store() = PlatformStorage(folder.root.toPath())
    private val pkg = PackageDetail("Demo", "1.0", "Пример", listOf("1.0"), null)
    private val page = PackagePage(listOf(PackageSummary(pkg.id, pkg.description, null)), 20)
    private val offline = object : PackageRepository {
        override suspend fun getPackages(query: String, offset: Int): PackagePage = error("offline")
        override suspend fun getPackageDetail(id: String): PackageDetail = error("offline")
    }

    @Test fun exportPreservesFavoriteDetailsAndOrder() {
        val favorites = listOf(pkg, pkg.copy(id = "Demo.Core", versions = listOf("1.0", "0.9")))
        val cache = CatalogStorage(store())
        cache.saveFavorites(favorites)
        cache.saveDetail(pkg.copy(id = "RecentOnly"))
        val json = favoritesJson(cache.favorites())
        assertEquals(favorites, Json.decodeFromString<List<PackageDetail>>(json))
        assertEquals("[]", favoritesJson(emptyList()))
    }

    @Test fun preferencesAndFavoritesSurviveRestartAndEviction() {
        val disk = store()
        disk.write("dark", false)
        disk.write("language", AppLanguage.EN)
        val cache = CatalogStorage(disk)
        cache.saveFavorites(listOf(pkg))
        cache.saveDetail(pkg)
        repeat(20) { cache.saveDetail(pkg.copy(id = "New$it")) }

        val reopened = store()
        assertEquals(false, reopened.read<Boolean>("dark"))
        assertEquals(AppLanguage.EN, reopened.read<AppLanguage>("language"))
        assertEquals(pkg, CatalogStorage(reopened).cachedDetail("DEMO"))
        CatalogStorage(reopened).saveFavorites(emptyList())
        assertNull(CatalogStorage(store()).cachedDetail("Demo"))
    }

    @Test fun offlineRestartRestoresMatchingSearchAndDetail() = runBlocking {
        val cache = CatalogStorage(store())
        cache.saveQuery("demo")
        cache.savePage("demo", page)
        cache.saveDetail(pkg)
        val reopened = CatalogStorage(store())
        assertNull(reopened.cachedPage("other"))
        val list = PackageListViewModel(reopened, offline, this)
        val detail = PackageDetailViewModel(reopened, "demo", offline, this)
        list.retry()
        detail.loadDetail()
        yield()
        assertEquals("demo", list.state.value.query)
        assertEquals(UiState.Success(page.copy(nextOffset = null), cached = true), list.state.value.result)
        assertEquals(UiState.Success(pkg, cached = true), detail.state.value)
    }

    @Test fun brokenDataBehavesLikeEmptyStorage() = runBlocking {
        val disk = store()
        for (key in listOf("catalog", "favorites", "recent", "language", "query")) disk.put(key, "{")
        val cache = CatalogStorage(disk)
        assertNull(disk.read<AppLanguage>("language"))
        assertTrue(cache.favorites().isEmpty())
        assertNull(cache.cachedDetail("Demo"))
        val list = PackageListViewModel(cache, offline, this)
        list.retry()
        yield()
        assertTrue(list.state.value.result is UiState.Error)
    }
}
