package com.yori3o.yo_relics.common.util;

/** Equipment transitions outlive temporary ability unavailability, including death. */
public final class EquipSoundState {
  private boolean equipped;
  private boolean initialized;

  public boolean update(boolean value, boolean alive) {
    // The first packet establishes the login baseline, not a new equipment action.
    if (!initialized) {
      initialized = true;
      equipped = value;
      return false;
    }
    if (!alive) return false;
    boolean play = value && !equipped;
    equipped = value;
    return play;
  }

  public void reset() {
    equipped = false;
    initialized = false;
  }
}
