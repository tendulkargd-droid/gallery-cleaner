# Gallery Cleaner — Development Plan

## Goal
Build a privacy-first Android gallery cleanup assistant that helps people identify removable media without risking important memories.

## Non-negotiable safety rules
- Scan and analyze media on-device.
- Never upload personal photos or videos to a server.
- Never delete automatically or in the background.
- Require the user to review and approve every deletion batch.
- Use Android's system confirmation dialog for deletion.
- Exclude protected/favourite items from cleanup suggestions.

## Planned milestones

### Milestone 1 — Safe scanning and review
- [ ] Kotlin + Jetpack Compose Android project
- [ ] Request photo/video access using the appropriate Android permission flow
- [ ] Read media metadata through MediaStore
- [ ] Show photo and video review lists
- [ ] Sort large videos and media by size
- [ ] Select items manually
- [ ] Request deletion through Android's system confirmation UI

### Milestone 2 — Smarter suggestions
- [ ] Exact duplicate detection using local fingerprints
- [ ] Similar-photo grouping
- [ ] Screenshot grouping
- [ ] Blur/quality suggestions
- [ ] Protected memories and albums

### Milestone 3 — Polish and release readiness
- [ ] Storage recovery estimates
- [ ] Accessibility and empty/error states
- [ ] Performance and permission testing on real devices
- [ ] Build and verify a release APK

## Initial device target
Android phone with 128 GB total storage. The app should read device capacity at runtime rather than assume it is 128 GB.
