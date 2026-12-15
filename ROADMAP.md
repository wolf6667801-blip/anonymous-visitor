# План разработки Anonymous

## Текущая рабочая основа
- [x] Fabric 1.21.1 / Java 21 project skeleton
- [x] Registered custom entity type
- [x] Summon command: /anonymous summon
- [x] Vanilla hostile navigation/combat baseline
- [x] Display name Anonymous
- [x] Stalking observation: looks toward nearby player
- [x] Varied, infrequent whisper messages

## Следующие milestones
- [ ] Replace temporary zombie renderer with custom entity model and texture
- [ ] Rig/body proportions and facial emotion poses
- [ ] Emotion state sync and animations
- [ ] Player-like disguise and skin system
- [ ] Additional scripted horror events and sound design
- [ ] World-safe fake disconnect screen (never corrupt or delete saves)
- [ ] Test on Minecraft 1.21.1 Fabric and Zalith Launcher

## Release policy
Do not call a build a release until GitHub Actions succeeds and the JAR has been tested in-game. Always back up worlds before testing.
