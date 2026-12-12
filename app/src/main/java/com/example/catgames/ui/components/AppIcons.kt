package com.example.catgames.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp
import com.example.catgames.CatAccessory
import com.example.catgames.CatMood
import com.example.catgames.CatTvChannel
import com.example.catgames.CollectibleSticker
import com.example.catgames.HouseRoom
import com.example.catgames.PetAction
import com.example.catgames.SecretCategory
import com.example.catgames.WorldWeather

/**
 * Consistent Material Symbols Rounded icon library (24dp viewport) used throughout Cutie Kat,
 * replacing all emoji-based UI controls, buttons, menus, navigation, and status indicators.
 */
object AppIcons {

    private fun roundedIcon(name: String, pathData: String): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).addPath(
            pathData = addPathNodes(pathData),
            pathFillType = PathFillType.NonZero,
            fill = SolidColor(Color.Black)
        ).build()

    val Home: ImageVector by lazy {
        roundedIcon(
            "Home",
            "M10 19v-5h4v5c0 .55.45 1 1 1h3c.55 0 1-.45 1-1v-7h1.7c.46 0 .68-.57.33-.87L12.67 3.6c-.38-.34-.96-.34-1.34 0l-8.36 7.53c-.34.3-.13.87.33.87H5v7c0 .55.45 1 1 1h3c.55 0 1-.45 1-1z"
        )
    }

    val Pets: ImageVector by lazy {
        roundedIcon(
            "Pets",
            "M4.5 12c1.38 0 2.5-1.12 2.5-2.5S5.88 7 4.5 7 2 8.12 2 9.5 3.12 12 4.5 12zm4.5-4c1.38 0 2.5-1.12 2.5-2.5S10.38 3 9 3 6.5 4.12 6.5 5.5 7.62 8 9 8zm6 0c1.38 0 2.5-1.12 2.5-2.5S16.38 3 15 3s-2.5 1.12-2.5 2.5S13.62 8 15 8zm4.5 4c1.38 0 2.5-1.12 2.5-2.5S20.88 7 19.5 7 17 8.12 17 9.5s1.12 2.5 2.5 2.5zm-2.16 2.86c-.87-1.02-1.6-1.89-2.48-2.91-.46-.54-1.05-1.08-1.75-1.32-.11-.04-.22-.07-.33-.09-.25-.04-.52-.04-.78-.04s-.53 0-.79.05c-.11.02-.22.05-.33.09-.7.24-1.28.78-1.75 1.32-.87 1.02-1.6 1.89-2.48 2.91-1.31 1.31-2.92 2.76-2.62 4.79.29 1.02 1.02 2.03 2.33 2.32.73.15 3.06-.44 5.54-.44h.18c2.48 0 4.81.58 5.54.44 1.31-.29 2.04-1.31 2.33-2.32.31-2.04-1.3-3.49-2.61-4.8z"
        )
    }

    val LiveTv: ImageVector by lazy {
        roundedIcon(
            "LiveTv",
            "M21 6h-7.59l2.94-2.94c.2-.2.2-.51 0-.71-.2-.2-.51-.2-.71 0L12 5.99 8.36 2.35c-.2-.2-.51-.2-.71 0-.2.2-.2.51 0 .71L10.59 6H3c-1.1 0-2 .89-2 2v12c0 1.1.9 2 2 2h18c1.1 0 2-.9 2-2V8c0-1.11-.9-2-2-2zm-1 14H4c-.55 0-1-.45-1-1V9c0-.55.45-1 1-1h16c.55 0 1 .45 1 1v10c0 .55-.45 1-1 1zM10.52 17.25l5.15-3.09c.64-.38.64-1.3 0-1.68l-5.15-3.09c-.66-.4-1.52.08-1.52.84v6.18c0 .76.86 1.24 1.52.84z"
        )
    }

    val Journal: ImageVector by lazy {
        roundedIcon(
            "Journal",
            "M19 2H8c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h11c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-6 2h5v7l-2.5-1.5L13 11V4zM8 4h3v9.5l3.5-2.1 3.5 2.1V4h1v16H8V4z"
        )
    }

    val Rooms: ImageVector by lazy {
        roundedIcon(
            "Rooms",
            "M19 19V5c0-1.1-.9-2-2-2H7c-1.1 0-2 .9-2 2v14H4c-.55 0-1 .45-1 1s.45 1 1 1h16c.55 0 1-.45 1-1s-.45-1-1-1h-1zm-4-6c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1z"
        )
    }

    val Catio: ImageVector by lazy {
        roundedIcon(
            "Catio",
            "M17 8C8 10 5.9 16.17 3.82 21.34l1.89.66.95-2.3c.48.17.98.3 1.34.3C19 20 22 3 22 3c-1 2-8 2.25-13 3.25S2 11.5 2 13.5s1.75 3.75 1.75 3.75C7 8 17 8 17 8z"
        )
    }

    val Studio: ImageVector by lazy {
        roundedIcon(
            "Studio",
            "M12 3c-4.97 0-9 4.03-9 9 0 3.92 2.51 7.24 6 8.48.36.13.75-.14.75-.52V19c0-1.1.9-2 2-2h1.25c2.28 0 4.25-1.57 4.75-3.8C18.92 7.91 15.86 3 12 3zm-5.5 9c-.83 0-1.5-.67-1.5-1.5S5.67 9 6.5 9 8 9.67 8 10.5 7.33 12 6.5 12zm3-4C8.67 8 8 7.33 8 6.5S8.67 5 9.5 5s1.5.67 1.5 1.5S10.33 8 9.5 8zm5 0c-.83 0-1.5-.67-1.5-1.5S13.67 5 14.5 5s1.5.67 1.5 1.5S15.33 8 14.5 8zm3 4c-.83 0-1.5-.67-1.5-1.5S16.67 9 17.5 9s1.5.67 1.5 1.5-.67 1.5-1.5 1.5z"
        )
    }

    val VolumeUp: ImageVector by lazy {
        roundedIcon(
            "VolumeUp",
            "M3 10v4c0 .55.45 1 1 1h3l3.29 3.29c.63.63 1.71.18 1.71-.71V6.41c0-.89-1.08-1.34-1.71-.71L7 9H4c-.55 0-1 .45-1 1zm13.5 2c0-1.77-1.02-3.29-2.5-4.03v8.05c1.48-.73 2.5-2.25 2.5-4.02zM14 4.45v.2c0 .38.25.71.6.85C17.18 6.53 19 9.06 19 12s-1.82 5.47-4.4 6.5c-.36.14-.6.47-.6.85v.2c0 .63.63 1.07 1.21.85C18.6 19.11 21 15.84 21 12s-2.4-7.11-5.79-8.4c-.58-.23-1.21.22-1.21.85z"
        )
    }

    val VolumeOff: ImageVector by lazy {
        roundedIcon(
            "VolumeOff",
            "M3.63 3.63c-.39.39-.39 1.02 0 1.41L7.29 8.7 7 9H4c-.55 0-1 .45-1 1v4c0 .55.45 1 1 1h3l3.29 3.29c.63.63 1.71.18 1.71-.71v-4.17l4.18 4.18c-.49.37-1.02.68-1.6.91-.36.15-.58.53-.58.92 0 .72.73 1.18 1.39.91.8-.33 1.55-.77 2.22-1.31l1.34 1.34c.39.39 1.02.39 1.41 0 .39-.39.39-1.02 0-1.41L5.05 3.63c-.39-.39-1.02-.39-1.42 0zM19 12c0 .82-.15 1.61-.41 2.34l1.53 1.53c.56-1.17.88-2.48.88-3.87 0-3.83-2.4-7.11-5.78-8.4-.59-.23-1.22.23-1.22.86v.19c0 .38.25.71.61.85C17.18 6.54 19 9.06 19 12zm-8.71-6.29l-.17.17L12 7.76V6.41c0-.89-1.08-1.33-1.71-.7zM16.5 12c0-1.77-1.02-3.29-2.5-4.03v1.79l2.48 2.48c.01-.08.02-.16.02-.24z"
        )
    }

    val Language: ImageVector by lazy {
        roundedIcon(
            "Language",
            "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zm6.93 6h-2.95c-.32-1.25-.78-2.45-1.38-3.56 1.84.63 3.37 1.91 4.33 3.56zM12 4.04c.83 1.2 1.48 2.53 1.91 3.96h-3.82c.43-1.43 1.08-2.76 1.91-3.96zM4.26 14C4.1 13.36 4 12.69 4 12s.1-1.36.26-2h3.38c-.08.66-.14 1.32-.14 2s.06 1.34.14 2H4.26zm.82 2h2.95c.32 1.25.78 2.45 1.38 3.56-1.84-.63-3.37-1.9-4.33-3.56zm2.95-8H5.08c.96-1.66 2.49-2.93 4.33-3.56C8.81 5.55 8.35 6.75 8.03 8zM12 19.96c-.83-1.2-1.48-2.53-1.91-3.96h3.82c-.43 1.43-1.08 2.76-1.91 3.96zM14.34 14H9.66c-.09-.66-.16-1.32-.16-2s.07-1.35.16-2h4.68c.09.65.16 1.32.16 2s-.07 1.34-.16 2zm.25 5.56c.6-1.11 1.06-2.31 1.38-3.56h2.95c-.96 1.65-2.49 2.93-4.33 3.56zM16.36 14c.08-.66.14-1.32.14-2s-.06-1.34-.14-2h3.38c.16.64.26 1.31.26 2s-.1 1.36-.26 2h-3.38z"
        )
    }

    val ChevronRight: ImageVector by lazy {
        roundedIcon(
            "ChevronRight",
            "M9.29 6.71c-.39.39-.39 1.02 0 1.41L13.17 12l-3.88 3.88c-.39.39-.39 1.02 0 1.41.39.39 1.02.39 1.41 0l4.59-4.59c.39-.39.39-1.02 0-1.41L10.7 6.7c-.38-.38-1.02-.38-1.41.01z"
        )
    }

    val ChevronLeft: ImageVector by lazy {
        roundedIcon(
            "ChevronLeft",
            "M14.71 6.71c-.39-.39-1.02-.39-1.41 0L8.71 11.3c-.39.39-.39 1.02 0 1.41l4.59 4.59c.39.39 1.02.39 1.41 0 .39-.39.39-1.02 0-1.41L10.83 12l3.88-3.88c.39-.39.38-1.03 0-1.41z"
        )
    }

    val Close: ImageVector by lazy {
        roundedIcon(
            "Close",
            "M18.3 5.71c-.39-.39-1.02-.39-1.41 0L12 10.59 7.11 5.7c-.39-.39-1.02-.39-1.41 0-.39.39-.39 1.02 0 1.41L10.59 12 5.7 16.89c-.39.39-.39 1.02 0 1.41.39.39 1.02.39 1.41 0L12 13.41l4.89 4.89c.39.39 1.02.39 1.41 0 .39-.39.39-1.02 0-1.41L13.41 12l4.89-4.89c.38-.38.38-1.02 0-1.4z"
        )
    }

    val Check: ImageVector by lazy {
        roundedIcon(
            "Check",
            "M9 16.17L5.53 12.7c-.39-.39-1.02-.39-1.41 0-.39.39-.39 1.02 0 1.41l4.18 4.18c.39.39 1.02.39 1.41 0L20.29 7.71c.39-.39.39-1.02 0-1.41-.39-.39-1.02-.39-1.41 0L9 16.17z"
        )
    }

    val Sparkles: ImageVector by lazy {
        roundedIcon(
            "Sparkles",
            "M19 9l1.25-2.75L23 5l-2.75-1.25L19 1l-1.25 2.75L15 5l2.75 1.25L19 9zm-7.5.5L9 4 6.5 9.5 1 12l5.5 2.5L9 20l2.5-5.5L17 12l-5.5-2.5zM19 15l-1.25 2.75L15 19l2.75 1.25L19 23l1.25-2.75L23 19l-2.75-1.25L19 15z"
        )
    }

    val Favorite: ImageVector by lazy {
        roundedIcon(
            "Favorite",
            "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"
        )
    }

    val Wardrobe: ImageVector by lazy {
        roundedIcon(
            "Wardrobe",
            "M19.86 15.63l-7.14-5.28V9.5c1.14-.33 1.98-1.39 1.94-2.64-.04-1.35-1.15-2.46-2.5-2.5-1.47-.05-2.66 1.13-2.66 2.59 0 .55.45 1 1 1s1-.45 1-1c0-.35.29-.62.64-.6.32.02.58.29.59.61.01.36-.28.65-.64.65-.55 0-1 .45-1 1v1.74l-7.14 5.28c-.7.52-.34 1.63.53 1.63H19.33c.87 0 1.23-1.11.53-1.63zM6.9 15.26L12 11.5l5.1 3.76H6.9z"
        )
    }

    val Album: ImageVector by lazy {
        roundedIcon(
            "Album",
            "M20 2H8c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm-1.47 9.21L16.5 14l-2.03-2.45c-.38-.46-1.07-.46-1.45 0l-1.57 1.95L10.35 12c-.39-.51-1.15-.51-1.54 0l-1.28 1.67c-.25.33-.01.83.41.83h11.12c.43 0 .67-.5.41-.83l-1.94-2.46c-.39-.5-1.15-.5-1.54 0zM3 6c-.55 0-1 .45-1 1v13c0 1.1.9 2 2 2h13c.55 0 1-.45 1-1s-.45-1-1-1H5c-.55 0-1-.45-1-1V7c0-.55-.45-1-1-1z"
        )
    }

    val Lock: ImageVector by lazy {
        roundedIcon(
            "Lock",
            "M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2zm3.1-9H8.9V6c0-1.71 1.39-3.1 3.1-3.1 1.71 0 3.1 1.39 3.1 3.1v2z"
        )
    }

    val LockOpen: ImageVector by lazy {
        roundedIcon(
            "LockOpen",
            "M18 8h-1V6c0-2.76-2.24-5-5-5S7 3.24 7 6h2c0-1.66 1.34-3 3-3s3 1.34 3 3v2H6c-1.1 0-2 .9-2 2v10c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V10c0-1.1-.9-2-2-2zm-6 9c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2z"
        )
    }

    val Star: ImageVector by lazy {
        roundedIcon(
            "Star",
            "M12 17.27l4.15 2.51c.76.46 1.69-.22 1.49-1.08l-1.1-4.72 3.67-3.18c.67-.58.31-1.68-.57-1.75l-4.83-.41-1.89-4.46c-.34-.81-1.5-.81-1.84 0L9.19 8.63l-4.83.41c-.88.07-1.24 1.17-.57 1.75l3.67 3.18-1.1 4.72c-.2.86.73 1.54 1.49 1.08l4.15-2.5z"
        )
    }

    val Refresh: ImageVector by lazy {
        roundedIcon(
            "Refresh",
            "M17.65 6.35c-1.63-1.63-3.94-2.57-6.48-2.31-3.67.37-6.69 3.35-7.1 7.02C3.52 15.91 7.27 20 12 20c3.19 0 5.93-1.87 7.21-4.56.32-.67-.16-1.44-.9-1.44-.37 0-.72.2-.88.53-1.13 2.43-3.84 3.97-6.8 3.31-2.22-.49-4.01-2.3-4.48-4.52C5.31 9.44 8.26 6 12 6c1.66 0 3.14.69 4.22 1.78l-1.51 1.51c-.63.63-.19 1.71.7 1.71H19c.55 0 1-.45 1-1V6.41c0-.89-1.08-1.34-1.71-.71l-.64.65z"
        )
    }

    val Search: ImageVector by lazy {
        roundedIcon(
            "Search",
            "M15.5 14h-.79l-.28-.27c1.2-1.4 1.82-3.31 1.48-5.34-.47-2.78-2.79-5-5.59-5.34-4.23-.52-7.79 3.04-7.27 7.27.34 2.8 2.56 5.12 5.34 5.59 2.03.34 3.94-.28 5.34-1.48l.27.28v.79l4.25 4.25c.41.41 1.08.41 1.49 0 .41-.41.41-1.08 0-1.49L15.5 14zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"
        )
    }

    val PlayAction: ImageVector by lazy {
        roundedIcon(
            "PlayAction",
            "M10.59 9.17L5.41 4 4 5.41l5.17 5.17 1.42-1.41zM14.5 4l2.04 2.04L4 18.59 5.41 20 17.96 7.46 20 9.5V4h-5.5zm.33 9.41l-1.41 1.41 3.13 3.13L14.5 20H20v-5.5l-2.04 2.04-3.13-3.13z"
        )
    }

    val Milk: ImageVector by lazy {
        roundedIcon(
            "Milk",
            "M18 5H6c-.55 0-1 .45-1 1v3c0 .55.45 1 1 1h1v7c0 1.66 1.34 3 3 3h4c1.66 0 3-1.34 3-3v-7h1c.55 0 1-.45 1-1V6c0-.55-.45-1-1-1zm-2 12c0 .55-.45 1-1 1h-6c-.55 0-1-.45-1-1v-7h8v7zm1-9H7V7h10v1z"
        )
    }

    val Fish: ImageVector by lazy {
        roundedIcon(
            "Fish",
            "M19.5 12c0-2.76-3.13-5-7-5-2.85 0-5.3 1.22-6.4 3L3 7.5v9l3.1-2.5c1.1 1.78 3.55 3 6.4 3 3.87 0 7-2.24 7-5zm-4.5 1c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1z"
        )
    }

    val Toilet: ImageVector by lazy {
        roundedIcon(
            "Toilet",
            "M4 13c0-.55.45-1 1-1h14c.55 0 1 .45 1 1v4c0 1.66-1.34 3-3 3H7c-1.66 0-3-1.34-3-3v-4zm5-5l1.25-2.75L13 4l-2.75-1.25L9 0 7.75 2.75 5 4l2.75 1.25L9 8zm7 1l.9-1.9L19 6l-2.1-.9L16 3l-.9 2.1L13 6l2.1.9L16 9z"
        )
    }

    val Shower: ImageVector by lazy {
        roundedIcon(
            "Shower",
            "M12 3.1c-1.32 1.57-5.5 6.84-5.5 10.4 0 3.04 2.46 5.5 5.5 5.5s5.5-2.46 5.5-5.5c0-3.56-4.18-8.83-5.5-10.4zm-2 12.4c-1.1-.45-1.8-1.52-1.8-2.7 0-.41.34-.75.75-.75s.75.34.75.75c0 .59.35 1.12.9 1.35.38.16.56.6.4.98-.16.38-.6.53-1 .37z"
        )
    }

    val Sleep: ImageVector by lazy {
        roundedIcon(
            "Sleep",
            "M11.1 3.06c-4.78.47-8.44 4.74-8.06 9.69.37 4.74 4.21 8.46 8.95 8.69 3.63.17 6.83-1.8 8.39-4.79.31-.59-.19-1.28-.85-1.15-.69.14-1.42.19-2.16.14-4.18-.28-7.43-3.85-7.25-8.04.07-1.44.52-2.77 1.24-3.91.37-.58-.08-1.32-.77-1.25l-.5.62z"
        )
    }

    val Sun: ImageVector by lazy {
        roundedIcon(
            "Sun",
            "M12 7c-2.76 0-5 2.24-5 5s2.24 5 5 5 5-2.24 5-5-2.24-5-5-5zm0-5c-.55 0-1 .45-1 1v2c0 .55.45 1 1 1s1-.45 1-1V3c0-.55-.45-1-1-1zm0 16c-.55 0-1 .45-1 1v2c0 .55.45 1 1 1s1-.45 1-1v-2c0-.55-.45-1-1-1zm9-7h-2c-.55 0-1 .45-1 1s.45 1 1 1h2c.55 0 1-.45 1-1s-.45-1-1-1zM5 11H3c-.55 0-1 .45-1 1s.45 1 1 1h2c.55 0 1-.45 1-1s-.45-1-1-1zm13.36-5.36l-1.41 1.41c-.39.39-.39 1.02 0 1.41.39.39 1.02.39 1.41 0l1.41-1.41c.39-.39.39-1.02 0-1.41-.39-.39-1.02-.39-1.41 0zM7.05 16.95l-1.41 1.41c-.39.39-.39 1.02 0 1.41.39.39 1.02.39 1.41 0l1.41-1.41c.39-.39.39-1.02 0-1.41-.39-.39-1.02-.39-1.41 0zm12.72 1.41l-1.41-1.41c-.39-.39-1.02-.39-1.41 0-.39.39-.39 1.02 0 1.41l1.41 1.41c.39.39 1.02.39 1.41 0 .39-.39.39-1.02 0-1.41zM7.05 7.05L5.64 5.64c-.39-.39-1.02-.39-1.41 0-.39.39-.39 1.02 0 1.41l1.41 1.41c.39.39 1.02.39 1.41 0 .39-.39.39-1.02 0-1.41z"
        )
    }

    val Rain: ImageVector by lazy {
        roundedIcon(
            "Rain",
            "M19.35 10.04C18.67 6.59 15.64 4 12 4 9.11 4 6.6 5.64 5.35 8.04 2.34 8.36 0 10.91 0 14c0 3.31 2.69 6 6 6h13c2.76 0 5-2.24 5-5 0-2.64-2.05-4.78-4.65-4.96zM8 22c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1zm4 0c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1zm4 0c-.55 0-1-.45-1-1s.45-1 1-1 1 .45 1 1-.45 1-1 1z"
        )
    }

    val Sunset: ImageVector by lazy {
        roundedIcon(
            "Sunset",
            "M19 15H5c-.55 0-1 .45-1 1s.45 1 1 1h14c.55 0 1-.45 1-1s-.45-1-1-1zm-4 3H9c-.55 0-1 .45-1 1s.45 1 1 1h6c.55 0 1-.45 1-1s-.45-1-1-1zm2-4c0-2.76-2.24-5-5-5s-5 2.24-5 5h10zm-5-8c.55 0 1-.45 1-1V3c0-.55-.45-1-1-1s-1 .45-1 1v2c0 .55.45 1 1 1zm5.66 1.75l1.41-1.41c.39-.39.39-1.02 0-1.41-.39-.39-1.02-.39-1.41 0l-1.41 1.41c-.39.39-.39 1.02 0 1.41.39.39 1.02.39 1.41 0zM6.34 7.75c.39-.39.39-1.02 0-1.41L4.93 4.93c-.39-.39-1.02-.39-1.41 0-.39.39-.39 1.02 0 1.41l1.41 1.41c.39.39 1.02.39 1.41 0z"
        )
    }

    val Crown: ImageVector by lazy {
        roundedIcon(
            "Crown",
            "M5 16L3 6l5.5 4.5L12 5l3.5 5.5L21 6l-2 10H5zm14 3c0 .55-.45 1-1 1H6c-.55 0-1-.45-1-1v-1h14v1z"
        )
    }

    val Couch: ImageVector by lazy {
        roundedIcon(
            "Couch",
            "M20 9V7c0-1.65-1.35-3-3-3H7C5.35 4 4 5.35 4 7v2c-1.1 0-2 .9-2 2v5c0 1.1.9 2 2 2v1c0 .55.45 1 1 1s1-.45 1-1v-1h12v1c0 .55.45 1 1 1s1-.45 1-1v-1c1.1 0 2-.9 2-2v-5c0-1.1-.9-2-2-2zM6 7c0-.55.45-1 1-1h10c.55 0 1 .45 1 1v2.28c-.59.35-1 .98-1 1.72v2H7v-2c0-.74-.41-1.37-1-1.72V7z"
        )
    }

    val Bed: ImageVector by lazy {
        roundedIcon(
            "Bed",
            "M20 10V7c0-1.1-.9-2-2-2H6c-1.1 0-2 .9-2 2v3c-1.1 0-2 .9-2 2v5h1.33L4 19h1l.67-2h12.67L19 19h1l.67-2H22v-5c0-1.1-.9-2-2-2zm-9 0H6V7h5v3zm7 0h-5V7h5v3z"
        )
    }

    val Plant: ImageVector by lazy {
        roundedIcon(
            "Plant",
            "M12 22c4.97 0 9-4.03 9-9 0-4.97-9-11-9-11S3 8.03 3 13c0 4.97 4.03 9 9 9zm-1-8.59V17c0 .55.45 1 1 1s1-.45 1-1v-3.59l2.3-2.3c.39-.39.39-1.02 0-1.41-.39-.39-1.02-.39-1.41 0L13 10.59V8c0-.55-.45-1-1-1s-1 .45-1 1v2.59l-.89-.89c-.39-.39-1.02-.39-1.41 0-.39.39-.39 1.02 0 1.41l2.3 2.3z"
        )
    }

    val Coins: ImageVector by lazy {
        roundedIcon(
            "Coins",
            "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 15c-2.76 0-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"
        )
    }

    val Gift: ImageVector by lazy {
        roundedIcon(
            "Gift",
            "M20 6h-2.18c.11-.31.18-.65.18-1 0-1.66-1.34-3-3-3-1.05 0-1.96.54-2.5 1.35l-.5.67-.5-.68C10.96 2.54 10.05 2 9 2 7.34 2 6 3.34 6 5c0 .35.07.69.18 1H4c-1.11 0-1.99.89-1.99 2L2 19c0 1.11.89 2 2 2h16c1.11 0 2-.89 2-2V8c0-1.11-.89-2-2-2zm-5-2c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zM9 4c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1zm11 15H4v-2h16v2zm0-5H4V8h5.08L7 10.83 8.62 12 12 7.4l3.38 4.6L17 10.83 14.92 8H20v6z"
        )
    }

    val History: ImageVector by lazy {
        roundedIcon(
            "History",
            "M13 3c-4.97 0-9 4.03-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06-.39-.39-1.02-.39-1.42 0-.39.39-.39 1.02 0 1.41C8.27 19.99 10.51 21 13 21c4.97 0 9-4.03 9-9s-4.03-9-9-9zm-1 5v5l4.28 2.54c.43.25.97.12 1.23-.3.25-.43.12-.97-.3-1.23L13.5 12.2V8c0-.55-.45-1-1-1s-1 .45-1 1z"
        )
    }

    val Chain: ImageVector by lazy {
        roundedIcon(
            "Chain",
            "M17 7h-3c-.55 0-1 .45-1 1s.45 1 1 1h3c1.65 0 3 1.35 3 3s-1.35 3-3 3h-3c-.55 0-1 .45-1 1s.45 1 1 1h3c2.76 0 5-2.24 5-5s-2.24-5-5-5zm-9 5c0 .55.45 1 1 1h6c.55 0 1-.45 1-1s-.45-1-1-1H9c-.55 0-1 .45-1 1zm2 3H7c-1.65 0-3-1.35-3-3s1.35-3 3-3h3c.55 0 1-.45 1-1s-.45-1-1-1H7c-2.76 0-5 2.24-5 5s2.24 5 5 5h3c.55 0 1-.45 1-1s-.45-1-1-1z"
        )
    }

    val MoodHappy: ImageVector by lazy {
        roundedIcon(
            "MoodHappy",
            "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm3.5-9c.83 0 1.5-.67 1.5-1.5S16.33 8 15.5 8 14 8.67 14 9.5s.67 1.5 1.5 1.5zm-7 0c.83 0 1.5-.67 1.5-1.5S9.33 8 8.5 8 7 8.67 7 9.5 7.67 11 8.5 11zm3.5 6.5c2.33 0 4.31-1.46 5.11-3.5H6.89c.8 2.04 2.78 3.5 5.11 3.5z"
        )
    }

    val MoodCurious: ImageVector by lazy {
        roundedIcon(
            "MoodCurious",
            "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm0-11c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z"
        )
    }

    fun iconForRoom(room: HouseRoom): ImageVector = when (room) {
        HouseRoom.LIVING_ROOM -> Couch
        HouseRoom.SUNNY_BEDROOM -> Bed
        HouseRoom.GARDEN_SUNROOM -> Plant
        HouseRoom.ROYAL_CASTLE -> Crown
        HouseRoom.OUTDOOR_CATIO -> Catio
    }

    fun iconForCareAction(action: PetAction): ImageVector = when (action) {
        PetAction.FEED_MILK -> Milk
        PetAction.FEED_FISH -> Fish
        PetAction.TOILET_BREAK -> Toilet
        PetAction.SHOWER_BREAK -> Shower
        PetAction.SLEEP_NAP -> Sleep
        else -> PlayAction
    }

    fun iconForWeather(weather: WorldWeather): ImageVector = when (weather) {
        WorldWeather.SUNNY_BREEZE -> Sun
        WorldWeather.GENTLE_RAIN -> Rain
        WorldWeather.GOLDEN_HOUR -> Sunset
        WorldWeather.FULL_MOON -> Sleep
    }

    fun iconForMood(mood: CatMood): ImageVector = when (mood) {
        CatMood.HAPPY -> MoodHappy
        CatMood.MISCHIEVOUS -> PlayAction
        CatMood.SLEEPY -> Sleep
        CatMood.CURIOUS -> MoodCurious
        CatMood.ROYAL -> Crown
    }

    fun iconForSecretCategory(category: SecretCategory): ImageVector = when (category) {
        SecretCategory.PETTING -> Favorite
        SecretCategory.ROOM -> Home
        SecretCategory.HIDE_AND_BURST -> Search
        SecretCategory.FEEDING -> Fish
        SecretCategory.TOY -> PlayAction
        SecretCategory.OUTFIT -> Wardrobe
        SecretCategory.BEHAVIOUR -> Pets
        SecretCategory.SEASONAL -> Sun
        SecretCategory.EVENT -> Sparkles
        SecretCategory.EXPLORATION -> Catio
        SecretCategory.EASTER_EGG -> Star
    }

    fun iconForSticker(sticker: CollectibleSticker): ImageVector = when (sticker) {
        CollectibleSticker.SAKURA_PETAL -> Catio
        CollectibleSticker.MATCHA_TEACUP -> Milk
        CollectibleSticker.LUCKY_MANEKI_BELL -> Gift
        CollectibleSticker.GOLDEN_BUTTERFLY_PIN -> Sparkles
        CollectibleSticker.GHOST_MOUSE_CHARM -> Search
        CollectibleSticker.ROYAL_CROWN_CREST -> Crown
        CollectibleSticker.RAINBOW_TRAIL_BADGE -> Star
        CollectibleSticker.GALAXY_STAR_CHARM -> Sleep
        CollectibleSticker.PIRATE_COMPASS -> MoodCurious
        CollectibleSticker.HIDE_SEEK_RIBBON -> Search
        CollectibleSticker.DREAM_CLOUD_STAMP -> Sleep
        CollectibleSticker.RAINDROP_GEM -> Rain
    }

    fun iconForAccessory(accessory: CatAccessory): ImageVector = when (accessory) {
        CatAccessory.NONE -> Pets
        CatAccessory.SAKURA_RIBBON -> Catio
        CatAccessory.PIRATE_HAT -> MoodCurious
        CatAccessory.STARLIGHT_SCARF -> Sleep
        CatAccessory.KING_CROWN -> Crown
    }

    fun iconForTvChannel(channel: CatTvChannel): ImageVector = when (channel) {
        CatTvChannel.BIRD_GARDEN -> Catio
        CatTvChannel.AQUARIUM_REEF -> Fish
        CatTvChannel.MOUSE_CHASE -> PlayAction
        CatTvChannel.BUTTERFLY_MEADOW -> Sun
    }
}

/**
 * Strips decorative UI emojis, pictographs, regional flags, and variation selectors
 * while preserving letters, numbers, spaces, and punctuation across all 18 languages.
 */
fun stripUiEmojis(raw: String): String {
    if (raw.isEmpty()) return ""
    val sb = StringBuilder(raw.length)
    var i = 0
    while (i < raw.length) {
        val cp = raw.codePointAt(i)
        val count = Character.charCount(cp)
        val isEmoji = cp == 0xFE0F ||
            cp == 0xFE0E ||
            cp == 0x200D ||
            cp in 0x1F1E6..0x1F1FF || // flags
            cp in 0x1F300..0x1FAFF || // pictographs & symbols
            cp in 0x2600..0x27BF ||   // misc symbols & dingbats
            cp in 0x2300..0x23FF ||   // misc technical (e.g. stopwatch)
            cp == 0x2B50 ||
            cp == 0x2764
        if (!isEmoji) {
            sb.appendCodePoint(cp)
        }
        i += count
    }
    return sb.toString()
        .replace(Regex(" {2,}"), " ")
        .replace(Regex("^[•\\s]+|[•\\s]+$"), "")
        .trim()
}
