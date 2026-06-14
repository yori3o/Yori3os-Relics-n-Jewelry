package com.yori3o.yo_relics.common.util;


public interface PlayerCustomData {

    boolean isCrimsonCovenantRingWasReceived();
    void setCrimsonCovenantRingWasReceived(boolean bool);

    long getVoidAmuletLastUse();
    void setVoidAmuletLastUse(long ticks);

}
