package com.yori3o.yo_relics.common.util;

import java.util.*;

/** Input/state logic independent of Minecraft rendering and keyboard APIs. */
public final class SelectionModel<T> {
  private List<T> entries = List.of();
  private int index;
  private double scroll;
  private boolean open;

  public boolean isOpen() {
    return open;
  }

  public List<T> entries() {
    return entries;
  }

  public int index() {
    return index;
  }

  public T selected() {
    return entries.isEmpty() ? null : entries.get(index);
  }

  public void open(List<T> available, T preferred) {
    entries = List.copyOf(new LinkedHashSet<>(available));
    index = preferred == null ? 0 : Math.max(0, entries.indexOf(preferred));
    scroll = 0;
    open = !entries.isEmpty();
  }

  public void reconcile(List<T> available) {
    var selected = selected();
    entries = List.copyOf(new LinkedHashSet<>(available));
    int found = selected == null ? -1 : entries.indexOf(selected);
    index = found >= 0 ? found : Math.max(0, Math.min(index, entries.size() - 1));
    if (entries.isEmpty()) close();
  }

  public boolean scroll(double amount) {
    if (!open || !Double.isFinite(amount)) return false;
    scroll += Math.clamp(amount, -1024, 1024);
    int steps = (int) scroll;
    scroll -= steps;
    index = Math.floorMod(index - steps, entries.size());
    return true;
  }

  public void close() {
    open = false;
    scroll = 0;
  }

  public void reset() {
    close();
    entries = List.of();
    index = 0;
  }
}
