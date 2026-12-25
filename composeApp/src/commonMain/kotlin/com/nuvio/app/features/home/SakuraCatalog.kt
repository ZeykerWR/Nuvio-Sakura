package com.nuvio.app.features.home

import com.nuvio.app.features.catalog.CatalogTarget
import com.nuvio.app.features.library.LibraryItem
import com.nuvio.app.features.player.isAnimeContent

private val animeCatalog = Regex("""(?i)(^|[^a-z0-9])(anime|anilist|kitsu|myanimelist|ova|ona)([^a-z0-9]|$)""")

internal fun CatalogTarget.animeSource(): Boolean =
    animeCatalog.containsMatchIn(contentType) ||
        (this is CatalogTarget.Addon && (animeCatalog.containsMatchIn(catalogId) || genre.equals("anime", true)))

internal fun MetaPreview.isSakuraAnime(): Boolean =
    animeCatalog.containsMatchIn(type) || isAnimeContent(id, genres, null) ||
        (genres.any { it.equals("animation", true) } &&
            (language.equals("ja", true) || language.equals("Japanese", true)))

internal fun LibraryItem.isSakuraAnime(): Boolean =
    mediaCategory.equals("anime", true) || trackingProviderId.equals("anilist", true) ||
        animeCatalog.containsMatchIn(type) || isAnimeContent(id, genres, null)

// Project only the displayed rows. Provider keys, page offsets and sync data stay intact.
internal fun List<HomeCatalogSection>.animeRows(): List<HomeCatalogSection> = mapNotNull { row ->
    if (row.target.animeSource() || animeCatalog.containsMatchIn(row.title)) return@mapNotNull row
    val matches = row.items.filter { it.isSakuraAnime() }
    if (matches.isEmpty()) null else row.copy(items = matches)
}
