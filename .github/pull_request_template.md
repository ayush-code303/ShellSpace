## Summary
Describe what changed and why.

## Verification Checklist
- [ ] `bash -n` passes for modified shell scripts
- [ ] `bash scripts/verify_rootfs_shas.sh` passes (if touching rootfs pins)
- [ ] `./gradlew :app:testDebugUnitTest -PskipBootstrapCheck=true` passes (Android changes)
- [ ] `npm run lint && npm run build` passes inside `web/` (Web changes)
- [ ] Legal notices (`THIRD_PARTY_NOTICES.md` / `NOTICE.md`) updated if adding third-party code or assets
