# Gallery Cleaner

A privacy-first Android app for reviewing photos and videos that may be safe to remove, while keeping important memories protected.

## Product principles

- Scan media locally on the device; do not upload personal photos or videos to a cloud service.
- Identify candidates such as duplicate or similar photos, blurry images, screenshots, and large videos.
- Let the user review and approve every item before deletion.
- Use Android's system deletion confirmation flow. Never silently delete media.
- Make it easy to protect important photos and albums from cleanup suggestions.

## Planned MVP

- [ ] Android app built with Kotlin and Jetpack Compose
- [ ] Local photo and video library scan
- [ ] Review screen with selection controls
- [ ] Estimated storage recovery
- [ ] Android system confirmation before deletion
- [ ] Duplicate and similar-photo detection
- [ ] Blur detection and screenshot grouping
- [ ] Protected memories and albums

## Development status

Repository setup and initial development plan are in place. Implementation and device testing are in progress.

See [the development plan](docs/DEVELOPMENT_PLAN.md).

## Privacy

Gallery Cleaner is intended to process the user's media on-device. Deletion must always require explicit user approval.


## People Finder & Organizer

People Finder supports individual and multi-person workflows: add reference photos, scan the accessible gallery for likely face matches, review results, and organize approved photos into person-specific albums.

- [People Finder feature specification](docs/PEOPLE_FINDER_SPEC.md)
- Initial Jetpack Compose screen and UI models are in `app/src/main/java/com/tendulkargd/gallerycleaner/people/`.
- Face detection, on-device identity matching, persistence, MediaStore album operations and device testing are still planned; the UI is not a complete working feature yet.

All matching is intended to remain on-device. Users must review matches and approve organization. Organization must not silently delete originals.
