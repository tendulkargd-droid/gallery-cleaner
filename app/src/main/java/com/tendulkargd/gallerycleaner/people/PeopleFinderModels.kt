package com.tendulkargd.gallerycleaner.people

/**
 * UI/domain models for People Finder.
 *
 * These models intentionally contain no face templates or biometric data.
 * Keep any future embeddings in app-private storage and out of UI state/logs.
 */
data class PersonProfile(
    val id: String,
    val displayName: String,
    val referenceCount: Int,
    val matchedPhotoCount: Int = 0,
)

data class PeopleFinderUiState(
    val people: List<PersonProfile> = emptyList(),
    val isScanning: Boolean = false,
    val scanProgress: Float? = null,
    val statusMessage: String? = null,
)

enum class PeopleFinderMode {
    SINGLE_PERSON,
    MULTIPLE_PEOPLE,
}
