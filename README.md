<div align="center">

# Yori3o's Relics 'n Jewelry

Want to enhance your adventures with magical powers and unique gear? This mod introduces relics, jewelry, and spellbooks.

[![Modrinth downloads](https://img.shields.io/modrinth/dt/yori3os-relics?logo=modrinth&label=Modrinth)](https://modrinth.com/mod/yori3os-relics)
[![License](https://img.shields.io/github/license/yori3o/Yori3os-Relics-n-Jewelry)](LICENSE)
[![Issues](https://img.shields.io/github/issues/yori3o/Yori3os-Relics-n-Jewelry)](https://github.com/yori3o/Yori3os-Relics-n-Jewelry/issues)

</div>

<p align="center">
  <img src="https://cdn.modrinth.com/data/YsVtiAfm/images/250097187c4fc7adfe62cc591e0578cd1d52c4ab.gif" width="32%" alt="Void Amulet in action">
  <img src="https://cdn.modrinth.com/data/YsVtiAfm/images/3e7e06a5fb1af7663ccc4d086d1403dd5e807d0a.gif" width="32%" alt="Distorted Shield in action">
  <img src="https://cdn.modrinth.com/data/YsVtiAfm/images/071fcb0c383886731a3a97f49089abcc9af9f17b.gif" width="32%" alt="Fire Spell">
</p>

## 📅 Version support and dependencies

|Minecraft       |Receives updates|Required accessory API|
|----------------|----------------|----------------------|
| 1.21.1 Fabric  |✔️             |[Trinkets](https://modrinth.com/mod/trinkets)|
| 1.21.1 Neoforge|✔️             |[Curios API](https://modrinth.com/mod/curios)|
| 1.21.11        |❌             |[Trinkets Continued](https://modrinth.com/mod/trinkets-continued)|
| 26.1           |✔️             |[Trinkets Updated](https://modrinth.com/mod/trinkets-updated)|
| 26.2           |✔️             |[Trinkets Updated](https://modrinth.com/mod/trinkets-updated)|
| 26.3           |✔️             |[Trinkets Updated](https://modrinth.com/mod/trinkets-updated)|

## Usage analytics

This mod bundles Yori3o's Telemetry. Basic analytics are **on by default** for new profiles. Open the mod's settings in Mod Menu (Fabric) or Mods (Forge or NeoForge) and choose Off to opt out. The same setting applies to all participating Yori3o mods in this profile. No separate library download is required.

When enabled, the client sends one session to yori3o.com per launch, shared across supported mods in the same game directory. The report includes random installation and session IDs, launch time, Minecraft and loader versions, game language, supported yori3o projects and versions, total session length and time in worlds. No hardware ID, account name, other mods, world name or server address is included. When no supported mods are installed, the report lists only yo_telemetry. The server requires at least one project ID.

The installation UUID is generated at random for this profile, stored locally and sent over HTTPS as sender_uuid. The server stores its digest. The deletion secret is sent only to delete data.

Extended mode adds only the region code from the system locale at session start. Switching from Basic to Extended mid-session applies to the next session. Switching back stops region uploads, including queued retries. The mode is stored in config/yori3o-telemetry/mode.txt (off, basic or extended). Set it to off before launch to prevent collection. Older opt-in.txt and enabled.txt preferences are migrated on first use. Checkpoints are written locally every minute. Undelivered sessions are retried on later launches. Disabling clears queued sessions and keeps the deletion credentials. Confirming deletion turns off collection and queues a request that retries after network failure, including after a restart. A new opt-in after deletion creates a fresh identity. Keep the directory until deletion is confirmed and never share it with a modpack or bug report.

Session details expire after 30 days and activity days after 61 days. Deletion removes these records. A hash of the old ID prevents late uploads for eight days. Totals without identifiers remain.
