# People Finder & Organizer

## Purpose
Let a user choose one or more reference photos for one or more people, find likely matching faces throughout the device gallery, review the results, and organize approved photos into person-specific albums.

## User flows
1. Open **People Finder**.
2. Choose **Find one person** or **Find multiple people**.
3. Pick one or more reference photos per person using Android's system photo picker.
4. Run an on-device scan of accessible gallery media.
5. Review candidate matches grouped by person. Show match confidence as an understandable hint, not a guarantee.
6. Deselect false positives and protect important photos.
7. Create or choose a destination album for each person.
8. Move/copy only after explicit confirmation and use Android-supported media APIs. Never delete originals as part of organization.

## Functional requirements
- Support multiple reference images for a person to improve matching across pose, lighting and age/appearance variation.
- Support multiple people in one session, with separate result groups and destination albums.
- Scan only media the user has granted access to.
- Keep reference images, face templates/embeddings and scan results on-device.
- Do not upload images, face data, embeddings or identifiers to a server.
- Allow users to remove a person profile and its derived face data.
- Allow manual correction: mark a match as incorrect or add a missed photo.
- Exclude protected/favourite media from automatic selection.
- Handle photos with multiple faces by allowing the user to assign the same photo to more than one person.
- Provide progress, pause/cancel, permission-denied and no-match states.
- Do not claim perfect recognition. Surface uncertain matches for careful review.

## Privacy and safety
- Face representations are sensitive biometric-like data. Keep them private and local; do not log them or include them in analytics/crash reports.
- Request only the media access required for the selected workflow and respect Android's selected-photo access model.
- Store derived face data in app-private storage, encrypted where practical, and clear it when a profile is deleted.
- Never move, overwrite or delete media silently.
- For organization, prefer creating albums and copying/moving approved items with clear user consent. Explain Android permission/system confirmation steps before executing.
- Keep cleanup deletion separate from People Finder organization.

## Technical direction
- Android Kotlin + Jetpack Compose UI.
- Android Photo Picker for selecting reference images.
- MediaStore for gallery enumeration and album operations.
- On-device face detection followed by a separately evaluated on-device face-embedding/matching model. Face detection alone does not identify a person.
- Use threshold bands calibrated on representative device data; do not present similarity scores as probabilities unless calibrated.
- Run scans off the main thread, support cancellation, and avoid loading full-resolution images when thumbnails/crops are sufficient.
- Add unit tests for grouping, threshold handling, profile deletion and approval gating; add instrumentation tests for picker and MediaStore flows.

## Current implementation status
The repository now includes a first-pass Compose screen and UI model only. Gallery scanning, face detection/embedding, identity matching, persistence, album organization and device testing are not implemented yet.
